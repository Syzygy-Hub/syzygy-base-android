package com.syzygyhub.base.di

import android.content.Context
import com.syzygy.services.crashreporting.CrashReporter
import com.syzygy.services.networking.AuthenticatedNetworkClient
import com.syzygy.services.networking.OkHttpNetworkClient
import com.syzygy.services.persistence.SecureStorageProvider
import com.syzygyhub.base.BuildConfig
import com.syzygyhub.base.config.AppConfig
import com.syzygyhub.base.crash.NoOpCrashReporter
import com.syzygyhub.base.demo.demoBackend
import com.syzygyhub.base.features.auth.data.AuthRepository
import com.syzygyhub.base.features.auth.domain.AuthRepositoryProtocol
import com.syzygyhub.core.configuration.ConfigKey
import com.syzygyhub.core.configuration.ConfigRegistry
import com.syzygyhub.core.di.Container
import com.syzygyhub.core.di.Lifetime
import com.syzygyhub.core.eventbus.EventBus
import com.syzygyhub.core.featureflags.FeatureFlagProvider
import com.syzygyhub.core.featureflags.InMemoryFeatureFlagProvider
import com.syzygyhub.core.lifecycle.AppLifecycleTracker
import com.syzygyhub.core.logging.ConsoleLogDestination
import com.syzygyhub.core.logging.Logger
import com.syzygyhub.core.navigation.Router
import com.syzygyhub.core.scheduling.CoroutineScheduler
import com.syzygyhub.core.scheduling.Scheduler
import com.syzygyhub.foundation.contracts.auth.AuthProvider
import com.syzygyhub.foundation.contracts.logging.LogLevel
import com.syzygyhub.foundation.contracts.network.NetworkClientProtocol
import com.syzygyhub.foundation.contracts.storage.StorageProvider
import com.syzygyhub.foundation.sharedtypes.SyzygyEnvironment
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import okhttp3.OkHttpClient
import java.net.URI
import kotlin.reflect.KClass

private val API_BASE_URL = ConfigKey("api.base_url", "")

/** Host of the demo backend. It never leaves the process. */
private const val DEMO_BASE_URL = "https://demo.invalid"

/**
 * The app's only registration list, on Core's [Container]. Entries are registered in
 * dependency order and [start] resolves them in that same order.
 *
 * The parameters exist so that tests can replace platform and network pieces.
 */
class AppModule(
    context: Context,
    private val config: AppConfig = AppConfig(BuildConfig.API_BASE_URL, BuildConfig.ENVIRONMENT),
    private val storage: () -> StorageProvider = { SecureStorageProvider(context.applicationContext) },
    private val transport: NetworkClientProtocol? = null,
    private val appScope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.Default),
) {
    val container = Container()

    private val types = mutableListOf<KClass<*>>()

    /** Every registered type, in registration order. */
    val registeredTypes: List<KClass<*>> get() = types

    init {
        register(AppConfig::class) { config }
        register(Logger::class) {
            Logger().apply {
                // Release builds have no destination, so nothing is logged.
                if (BuildConfig.DEBUG) addDestination(ConsoleLogDestination(), LogLevel.DEBUG)
            }
        }
        register(CrashReporter::class) { NoOpCrashReporter() }
        register(ConfigRegistry::class) {
            val environment = if (BuildConfig.DEBUG) SyzygyEnvironment.DEBUG else SyzygyEnvironment.PRODUCTION
            ConfigRegistry(environment).apply { set(API_BASE_URL, config.baseUrl.orEmpty()) }
        }
        register(EventBus::class) { EventBus() }
        register(Router::class) { Router() }
        register(Scheduler::class) { CoroutineScheduler(appScope) }
        register(InMemoryFeatureFlagProvider::class) { InMemoryFeatureFlagProvider() }
        register(FeatureFlagProvider::class) { it.resolve(InMemoryFeatureFlagProvider::class) }
        register(AppLifecycleTracker::class) { AppLifecycleTracker() }
        register(StorageProvider::class) { storage() }
        register(AuthRepository::class) { authRepository(it.resolve(StorageProvider::class)) }
        register(AuthRepositoryProtocol::class) { it.resolve(AuthRepository::class) }
        register(AuthProvider::class) { it.resolve(AuthRepository::class).authProvider }
        register(NetworkClientProtocol::class) {
            val host = if (demo != null) URI(DEMO_BASE_URL).host else config.apiHost
            AuthenticatedNetworkClient(
                base = network,
                auth = it.resolve(AuthProvider::class),
                allowedHosts = listOfNotNull(host),
            )
        }
    }

    /**
     * Resolves everything in registration order and restores the stored session. The first
     * screen is shown once the session leaves `LOADING`.
     */
    suspend fun start() {
        registeredTypes.forEach { container.resolve(it) }
        container.resolve(AuthRepository::class).restore()
    }

    private fun <T : Any> register(
        type: KClass<T>,
        factory: suspend (Container) -> T,
    ) {
        types.add(type)
        container.register(type, Lifetime.SINGLETON, factory)
    }

    // Debug builds without a base URL talk to the demo backend; release has none.
    private val demo: NetworkClientProtocol? by lazy { if (config.apiBaseUrl.isBlank()) demoBackend() else null }

    private val network: NetworkClientProtocol by lazy {
        transport ?: demo ?: OkHttpNetworkClient(
            // A redirect could carry credentials to another host.
            client = OkHttpClient.Builder().followRedirects(false).followSslRedirects(false).build(),
        )
    }

    private fun authRepository(storage: StorageProvider) =
        AuthRepository(
            baseUrl = if (demo != null) DEMO_BASE_URL else config.baseUrl,
            transport = network,
            storage = storage,
            scope = appScope,
            isDemoMode = demo != null,
        )
}
