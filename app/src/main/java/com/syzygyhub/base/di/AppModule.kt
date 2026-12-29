package com.syzygyhub.base.di

import android.content.Context
import com.syzygy.ai.contracts.llm.LLMProvider
import com.syzygy.ai.contracts.memory.NamespacedMemoryManager
import com.syzygy.ai.memory.InMemoryMemoryManager
import com.syzygy.ai.providers.FakeLLMProvider
import com.syzygy.services.auth.JWTAuthProvider
import com.syzygy.services.auth.TokenRefreshConfig
import com.syzygy.services.connectivity.AndroidConnectivityProvider
import com.syzygy.services.crashreporting.CrashReporter
import com.syzygy.services.networking.AuthenticatedNetworkClient
import com.syzygy.services.networking.OkHttpNetworkClient
import com.syzygy.services.persistence.SecureStorageProvider
import com.syzygy.services.persistence.SharedPreferencesStorageProvider
import com.syzygy.services.testing.ConsoleAnalyticsProvider
import com.syzygyhub.base.BuildConfig
import com.syzygyhub.base.config.API_BASE_URL
import com.syzygyhub.base.config.AppConfig
import com.syzygyhub.base.crash.NoOpCrashReporter
import com.syzygyhub.base.navigation.Navigator
import com.syzygyhub.base.navigation.Routes
import com.syzygyhub.base.storage.SecureStore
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
import com.syzygyhub.foundation.contracts.analytics.AnalyticsProvider
import com.syzygyhub.foundation.contracts.auth.AuthProvider
import com.syzygyhub.foundation.contracts.connectivity.ConnectivityProvider
import com.syzygyhub.foundation.contracts.logging.LogLevel
import com.syzygyhub.foundation.contracts.network.NetworkClientProtocol
import com.syzygyhub.foundation.contracts.storage.StorageProvider
import com.syzygyhub.foundation.sharedtypes.SyzygyEnvironment
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import okhttp3.OkHttpClient
import kotlin.reflect.KClass

/**
 * The composition root: the app's only registration list, on Core's [Container]. Entries are
 * registered in dependency order and [start] resolves them in that same order. Creating them
 * sends nothing over the network.
 *
 * The parameters exist so that tests can replace platform and network pieces.
 */
class AppModule(
    context: Context,
    private val config: AppConfig = AppConfig(BuildConfig.API_BASE_URL, BuildConfig.ENVIRONMENT),
    private val storage: () -> StorageProvider = { SharedPreferencesStorageProvider(context.applicationContext) },
    private val secureStorage: () -> StorageProvider = { SecureStorageProvider(context.applicationContext) },
    private val connectivity: () -> ConnectivityProvider = {
        AndroidConnectivityProvider(context.applicationContext)
    },
    private val transport: NetworkClientProtocol? = null,
    private val appScope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.Default),
) {
    val container = Container()

    private val types = mutableListOf<KClass<*>>()

    /** Every registered type, in registration order. */
    val registeredTypes: List<KClass<*>> get() = types

    // Shared by the API client and token refresh.
    private val network: NetworkClientProtocol by lazy {
        transport ?: OkHttpNetworkClient(
            // A redirect could carry credentials to another host.
            client = OkHttpClient.Builder().followRedirects(false).followSslRedirects(false).build(),
        )
    }

    init {
        // Logging, configuration, crash reporting and analytics.
        register(Logger::class) {
            Logger().apply {
                // Release builds have no destination, so nothing is logged.
                if (BuildConfig.DEBUG) addDestination(ConsoleLogDestination(), LogLevel.DEBUG)
            }
        }
        register(AppConfig::class) { config }
        register(ConfigRegistry::class) {
            val environment = if (BuildConfig.DEBUG) SyzygyEnvironment.DEBUG else SyzygyEnvironment.PRODUCTION
            ConfigRegistry(environment).apply { set(API_BASE_URL, config.baseUrl.orEmpty()) }
        }
        register(CrashReporter::class) { NoOpCrashReporter() }
        register(AnalyticsProvider::class) { ConsoleAnalyticsProvider(debugLogging = BuildConfig.DEBUG) }

        // Core pieces.
        register(EventBus::class) { EventBus() }
        register(InMemoryFeatureFlagProvider::class) { InMemoryFeatureFlagProvider() }
        register(FeatureFlagProvider::class) { it.resolve(InMemoryFeatureFlagProvider::class) }
        register(Scheduler::class) { CoroutineScheduler(appScope) }
        register(AppLifecycleTracker::class) { AppLifecycleTracker() }
        register(Router::class) { Router() }
        register(Navigator::class) { Navigator(it.resolve(Router::class), Routes.START) }

        // Storage and network.
        register(StorageProvider::class) { storage() }
        register(SecureStore::class) { SecureStore(secureStorage()) }
        register(ConnectivityProvider::class) { connectivity() }
        register(AuthProvider::class) {
            JWTAuthProvider(
                storage = it.resolve(SecureStore::class),
                // Without an https base URL there is nothing to refresh against.
                refreshConfig = config.secureBaseUrl?.let { url -> TokenRefreshConfig("$url/auth/refresh") },
                refreshClient = network,
                logger = it.resolve(Logger::class),
            )
        }
        register(NetworkClientProtocol::class) {
            AuthenticatedNetworkClient(
                base = network,
                auth = it.resolve(AuthProvider::class),
                allowedHosts = listOfNotNull(config.apiHost),
            )
        }

        // AI. The fake provider needs no key or network; replace it with a real one when you have a server.
        register(LLMProvider::class) { FakeLLMProvider() }
        register(NamespacedMemoryManager::class) { InMemoryMemoryManager() }
    }

    /** Resolves everything in registration order, so that a wiring mistake shows at launch. */
    suspend fun start() {
        registeredTypes.forEach { container.resolve(it) }
        container.resolve(Logger::class).info("App started")
    }

    private fun <T : Any> register(
        type: KClass<T>,
        factory: suspend (Container) -> T,
    ) {
        types.add(type)
        container.register(type, Lifetime.SINGLETON, factory)
    }
}
