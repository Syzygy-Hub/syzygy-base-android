[![Android](https://img.shields.io/badge/Android-Kotlin-7F77DD?style=flat)](https://developer.android.com/) [![CI](https://img.shields.io/github/actions/workflow/status/Syzygy-Hub/syzygy-base-android/ci.yml?label=ci&style=flat)](https://github.com/Syzygy-Hub/syzygy-base-android/actions/workflows/ci.yml) [![Version](https://img.shields.io/badge/version-3.5.7-D85A30?style=flat)](https://github.com/Syzygy-Hub/syzygy-base-android/releases) [![License](https://img.shields.io/badge/License-MIT-green?style=flat)](LICENSE)

<picture>
  <source media="(prefers-color-scheme: dark)" srcset="https://raw.githubusercontent.com/Syzygy-Hub/.github/main/brand/assets/banners/syzygy-banner-dark-1200.png">
  <img src="https://raw.githubusercontent.com/Syzygy-Hub/.github/main/brand/assets/banners/syzygy-banner-light-1200.png" alt="Syzygy" width="600">
</picture>

# syzygy-base-android

A skeleton Android app (Kotlin, Jetpack Compose) on the Syzygy Foundation, Core, Services, UI and AI libraries.
It has no feature screens: it launches to a blank start screen that shows the app's name. Every layer is set up
in one place, so that you only add your features.

## About

Base is the starting point for a new app on the Syzygy libraries: the folder structure, configuration, navigation shell, crash reporting and every layer wired in one place. For a full app grown from this skeleton (sign-in, home, settings, AI chat and demo mode), see the
[Example app](https://github.com/Syzygy-Hub/syzygy-example-android).

## Platforms

| Platform | Min Version | Package Manager | Status |
|---|---|---|---|
| Android | API 29+ | Gradle (libraries from JitPack) | ✅ Supported |

## Requirements

- Android 10 (API 29) or later on the device
- Android SDK 37.1 to build, with an Android Studio version that supports Android Gradle Plugin 9.3
- JDK 17 or later

## Installation

```
git clone https://github.com/Syzygy-Hub/syzygy-base-android.git
cd syzygy-base-android
./setup.sh --name "My App" --id com.example.myapp
./gradlew build
```

`setup.sh` changes the display name, application id, namespace, source packages and the project, theme and
Application class names. The Syzygy library names stay. The name has at most 40 characters and must not contain
`SyzygyBase` or be the name of a Syzygy library, and the id must not be a `syzygy` or `syzygyhub` package. Run it once, on macOS or Linux. It stops without changing anything if
the project is not the unmodified template.

The paths and packages below are the template's (`com.syzygyhub.base`); after `setup.sh` they are yours.

### Building against local libraries

The app asks for the published libraries, from JitPack. To build against local checkouts instead, set any of
`SYZYGY_LOCAL_FOUNDATION`, `SYZYGY_LOCAL_CORE`, `SYZYGY_LOCAL_SERVICES`, `SYZYGY_LOCAL_UI` and
`SYZYGY_LOCAL_AI` to that library's folder (or `syzygy.localFoundation` and so on in the untracked
`local.properties`). They are off by default. The 3.5.7 skeleton needs the 3.5.7 libraries; until they are
published, turn all five on.

## Architecture

**Depends on:** syzygy-foundation-android, syzygy-core-android, syzygy-services-android, syzygy-ui-android, syzygy-ai-android

**Used by:** your app

### Start-up order

1. `SyzygyBaseApplication.onCreate` creates `AppModule`, which only records registrations.
2. It installs the crash handler, which passes uncaught exceptions to `CrashReporter`, then calls `AppModule.start()`, which creates every registered object in order.
3. It binds `AppLifecycleTracker` to the process lifecycle.
4. `MainActivity` applies `SyzygyThemeProvider` (light or dark follows the system) and shows `AppNavigation`.
5. `AppNavigation` resolves the `Navigator` and shows the screen of its current route.

Nothing is sent over the network at launch. A release build launches to the start screen with no configuration.

### What is registered

Everything is a singleton. Get one with `container.resolve(Type::class)`, which is a `suspend` function.

| Type | Implementation | What it is for |
|---|---|---|
| `Logger` | Core's, to the console in debug only | Logging |
| `AppConfig` | Built from `BuildConfig` | Base URL and environment |
| `ConfigRegistry` | Core's, holding `API_BASE_URL` | Settings by environment |
| `CrashReporter` | `NoOpCrashReporter` | Replace with your crash-reporting backend |
| `AnalyticsProvider` | `ConsoleAnalyticsProvider`, output in debug only | Replace with your analytics backend |
| `EventBus` | Core's | Messages between parts that do not know each other |
| `InMemoryFeatureFlagProvider`, `FeatureFlagProvider` | Core's, the same object | Setting flags, reading flags |
| `Scheduler` | `CoroutineScheduler` | Delayed work |
| `AppLifecycleTracker` | Core's | Foreground and background changes |
| `Router`, `Navigator` | Core's, and the shell's wrapper | The route stack |
| `StorageProvider` | `SharedPreferencesStorageProvider` | Plain values |
| `SecureStore` | `SecureStorageProvider` (Android Keystore) | Tokens and keys |
| `ConnectivityProvider` | `AndroidConnectivityProvider` | Online or offline |
| `AuthProvider` | `JWTAuthProvider` on `SecureStore` | Signed-in state and tokens; refreshes only with an `https` base URL |
| `NetworkClientProtocol` | `AuthenticatedNetworkClient` | Your API: adds the token for your API host only |
| `LLMProvider` | `FakeLLMProvider` | AI replies with no key or network |
| `NamespacedMemoryManager` | `InMemoryMemoryManager` | What the AI remembers, until the app stops |

To change an implementation, change its line in `AppModule`. There is no sign-in: a sign-in feature calls
`AuthProvider.authenticate(token)` with the tokens its server returns.

## Contents

Under `app/src/main/java/com/syzygyhub/base`:

| Folder | Contents |
|---|---|
| `config/` | `AppConfig` (base URL and environment) and the `API_BASE_URL` configuration key |
| `crash/` | `NoOpCrashReporter` and the uncaught-exception handler |
| `di/` | `AppModule`: the composition root, the one registration list on Core's `Container` |
| `features/` | One folder per feature, with `data/`, `domain/` and `presentation/` as needed. Only `start/` exists |
| `navigation/` | The navigation shell: `Routes`, `Navigator` and `AppNavigation` |
| `storage/` | `SecureStore`, the encrypted storage |

`SyzygyBaseApplication` and `MainActivity` sit beside these folders. Tests are in `app/src/test`.

## Usage

### Using the Core pieces

`Router` is used by the shell through `Navigator`, `AppLifecycleTracker` by the Application, and `ConfigRegistry`
holds the base URL. The rest are ready for your first feature.

```kotlin
package com.syzygyhub.base

import com.syzygyhub.base.config.API_BASE_URL
import com.syzygyhub.base.navigation.Navigator
import com.syzygyhub.base.navigation.Routes
import com.syzygyhub.core.configuration.ConfigRegistry
import com.syzygyhub.core.di.Container
import com.syzygyhub.core.eventbus.EventBus
import com.syzygyhub.core.eventbus.SubscriptionToken
import com.syzygyhub.core.featureflags.FeatureFlag
import com.syzygyhub.core.featureflags.FeatureFlagProvider
import com.syzygyhub.core.featureflags.InMemoryFeatureFlagProvider
import com.syzygyhub.core.lifecycle.AppLifecycleObserver
import com.syzygyhub.core.lifecycle.AppLifecycleState
import com.syzygyhub.core.lifecycle.AppLifecycleTracker
import com.syzygyhub.core.scheduling.Scheduler

data class NoteAdded(val text: String)

val NOTES_ENABLED = FeatureFlag("notes.enabled", false)

suspend fun coreExamples(container: Container): SubscriptionToken {
    // Event bus: publish to whoever subscribed to the type. Events arrive a moment later.
    val events = container.resolve(EventBus::class)
    val token = events.subscribe(NoteAdded::class) { println(it.text) }
    events.publish(NoteAdded("Hello"))

    // Configuration: read a typed value.
    val baseUrl = container.resolve(ConfigRegistry::class).get(API_BASE_URL)
    println("Server: ${baseUrl.ifEmpty { "none" }}")

    // Feature flags: the default applies until a value is set.
    container.resolve(InMemoryFeatureFlagProvider::class).setValue(NOTES_ENABLED, true)
    println(container.resolve(FeatureFlagProvider::class).value(NOTES_ENABLED))

    // Scheduler: run something later. Call cancel() on the returned task if it is no longer wanted.
    container.resolve(Scheduler::class).schedule(delayMs = 5_000) { println("Five seconds later") }

    // Lifecycle: hear about foreground and background.
    container.resolve(AppLifecycleTracker::class).addObserver(
        object : AppLifecycleObserver {
            override fun onLifecycleChange(state: AppLifecycleState) {
                if (state == AppLifecycleState.BACKGROUND) println("In the background")
            }
        },
    )

    // Router: go to a route and back, through the Navigator so that the screen follows.
    val navigator = container.resolve(Navigator::class)
    navigator.go(Routes.START)
    navigator.back()

    // Call cancel() on the token when you no longer want the events; one not yet delivered is dropped.
    return token
}
```

### Configuration

The base URL is empty by default. Set it in `gradle.properties` (or pass it with `-P`). Release builds accept `https` only; debug builds
also accept `http` to `localhost` or `127.0.0.1`. Anything else counts as not set. To reach a server on your computer
from an emulator or device, run `adb reverse tcp:8080 tcp:8080` and use `http://localhost:8080`.

```
app.apiBaseUrl.dev=https://dev.api.your-domain.com
app.apiBaseUrl.prod=https://api.your-domain.com
```

`dev` is used by `debug`, `prod` by `release`. With a base URL:

- `NetworkClientProtocol` adds the access token to requests for that host, and refreshes it on 401. The access
  token is only ever attached over `https`, and a refresh is only set up for an `https` address.
- A refresh is `POST {base}/auth/refresh`, a form with `grant_type=refresh_token&refresh_token=…`, answered with
  `{"access_token","refresh_token","expires_in"}`.
- Redirects are not followed.

### Add your first feature

A list of notes, kept on the device.

**1. State**

`app/src/main/java/com/syzygyhub/base/features/notes/data/NotesRepository.kt`:

```kotlin
package com.syzygyhub.base.features.notes.data

import com.syzygyhub.foundation.contracts.storage.StorageKey
import com.syzygyhub.foundation.contracts.storage.StorageProvider

private val NOTES = StorageKey.string("notes.text")

class NotesRepository(private val storage: StorageProvider) {
    suspend fun notes(): List<String> = storage.get(NOTES).orEmpty().lines().filter { it.isNotBlank() }

    suspend fun add(note: String) = storage.set((notes() + note).joinToString("\n"), NOTES)
}
```

`app/src/main/java/com/syzygyhub/base/features/notes/presentation/NotesViewModel.kt`:

```kotlin
package com.syzygyhub.base.features.notes.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.syzygyhub.base.features.notes.data.NotesRepository
import com.syzygyhub.foundation.contracts.storage.SyzygyStorageError
import com.syzygyhub.foundation.primitives.state.LoadState
import com.syzygyhub.foundation.primitives.state.succeed
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class NotesViewModel(private val repository: NotesRepository) : ViewModel() {
    private val mutableState = MutableStateFlow(LoadState.initial<List<String>>())
    val state = mutableState.asStateFlow()

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            mutableState.value = mutableState.value.startLoading()
            mutableState.value =
                try {
                    val notes = repository.notes()
                    mutableState.value.succeed(notes, isEmpty = notes.isEmpty())
                } catch (error: SyzygyStorageError) {
                    mutableState.value.fail(error)
                }
        }
    }

    fun add(note: String) {
        viewModelScope.launch {
            repository.add(note)
            load()
        }
    }
}
```

**2. Screen**

`app/src/main/java/com/syzygyhub/base/features/notes/presentation/NotesScreen.kt`:

```kotlin
package com.syzygyhub.base.features.notes.presentation

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.syzygyhub.ui.android.components.buttons.PrimaryButton
import com.syzygyhub.ui.android.components.feedback.LoadStateView

@Composable
fun NotesScreen(viewModel: NotesViewModel) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    Column(Modifier.safeDrawingPadding()) {
        PrimaryButton(text = "Add a note", onClick = { viewModel.add("A new note") })
        LoadStateView(state = state, retry = viewModel::load) { notes ->
            Column { notes.forEach { Text(it) } }
        }
    }
}
```

**3. Registration**

In `AppModule`, add to the end of the `init` block, with its two imports:

```kotlin
register(NotesRepository::class) { NotesRepository(it.resolve(StorageProvider::class)) }
```

**4. Route**

Add to `Routes`:

```kotlin
val NOTES = SimpleRoute("notes")
```

In `AppNavigation`, pass `appModule` to `Shell` (`navigator?.let { Shell(appModule, it) }`), and replace `Shell` with:

```kotlin
@Composable
private fun Shell(
    appModule: AppModule,
    navigator: Navigator,
) {
    val destination by navigator.destination.collectAsStateWithLifecycle()
    BackHandler(enabled = destination.depth > 1) { navigator.back() }

    when (destination.route.path) {
        Routes.START.path -> StartScreen()
        Routes.NOTES.path -> {
            val repository by produceState<NotesRepository?>(null) {
                value = appModule.container.resolve(NotesRepository::class)
            }
            repository?.let { found -> NotesScreen(viewModel { NotesViewModel(found) }) }
        }
    }
}
```

Add these imports to `AppNavigation.kt`:

```kotlin
import androidx.lifecycle.viewmodel.compose.viewModel
import com.syzygyhub.base.features.notes.data.NotesRepository
import com.syzygyhub.base.features.notes.presentation.NotesScreen
import com.syzygyhub.base.features.notes.presentation.NotesViewModel
```

The start screen has no buttons. To open the notes, call `navigator.go(Routes.NOTES)` from a screen of yours, or,
to try them now, register the `Navigator` with `Routes.NOTES` in `AppModule`.

**5. Test**

`app/src/test/java/com/syzygyhub/base/features/notes/NotesRepositoryTest.kt`:

```kotlin
package com.syzygyhub.base.features.notes

import com.syzygy.services.testing.InMemoryStorageProvider
import com.syzygyhub.base.features.notes.data.NotesRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class NotesRepositoryTest {
    @Test
    fun `an added note is kept`() =
        runTest {
            val repository = NotesRepository(InMemoryStorageProvider())
            repository.add("Hello")
            assertEquals(listOf("Hello"), repository.notes())
        }
}
```

Run `./gradlew testDebugUnitTest`.

### Release builds

- R8 is on. Rules are in `app/src/main/keepRules`. Keep `app/build/outputs/mapping` for each release.
- Release builds are unsigned until you set `RELEASE_STORE_FILE`, `RELEASE_STORE_PASSWORD`,
  `RELEASE_KEY_ALIAS` and `RELEASE_KEY_PASSWORD` in `~/.gradle/gradle.properties` or with `-P`.
  Never commit them.
- Replace the placeholder icon in `app/src/main/res`.

## Contributing

Contributions are welcome. Please follow the [Syzygy engineering standards](https://github.com/Syzygy-Hub/.github/tree/main/engineering/standards) when submitting pull requests.

## Releases

Releases follow a tag-based flow: a `release/X.X.X` branch, the version in `app/build.gradle.kts` and `syzygy.yml` and an entry in [CHANGELOG.md](CHANGELOG.md), a pull request to `main`, then the version tag. See the [Syzygy Release Standard](https://github.com/Syzygy-Hub/.github/blob/main/engineering/standards/release-standard.md).

## License

MIT © [Ayush Kumar Sethi](https://github.com/aks5686). See [LICENSE](LICENSE).
