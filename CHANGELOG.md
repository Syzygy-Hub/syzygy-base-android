# Changelog

All notable changes to this project will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.0.0/).

## [3.5.7] - 2027-01-01

The template is now a skeleton. The 3.5.0 release is unchanged.

### Added
- One composition root that also sets up analytics (console, debug only), online/offline, secure storage and AI
  (`FakeLLMProvider` and in-memory memory)
- Navigation shell on Core's `Router`, and a blank start screen
- Off-by-default switches for building against local Syzygy libraries

### Changed
- Libraries are at exactly 3.5.7
- Builds with Gradle 9.6.1, the Android Gradle Plugin 9.3.1 and Kotlin 2.4.21
- Debug builds also accept an `http` server address on `localhost` or `127.0.0.1` (release builds: `https` only); the access token is only attached, and a refresh only set up, over `https`
- The crash handler is installed before the app starts
- `setup.sh` refuses the name of a Syzygy library as the app name

### Removed
- Sign-in, home and settings screens, their logic, the demo backend, and their tests and strings

## [3.5.0] - 2026-12-26

### Added
- Working login, session restore, token refresh and logout against `{base}/auth/...`, using Services 3.5.0
- Demo mode in debug builds with no API base URL
- Settings screen, crash-reporting hook, release signing placeholders, `setup-script` CI job
- Tests for the login flow, the DI container and demo mode in debug and release

### Changed (breaking)
- Syzygy Foundation, Core, Services and UI 3.5.0; screens use Syzygy UI components and follow the system theme
- `setup.sh` now takes `--name` and `--id` (was one positional name)
- `BASE_URL` build field replaced by `API_BASE_URL`, set from `app.apiBaseUrl.dev` / `app.apiBaseUrl.prod`
- `AppModule` registers in its constructor; `setup()` and `provideLoginViewModel()` are replaced by `start()`
- `AuthUseCase` removed; view models use `AuthRepositoryProtocol`
- Only a token refresh rejected with 400 or 401 signs the user out

### Removed (breaking)
- AI layer
- Retrofit, Gson, the OkHttp logging interceptor and AndroidX Security
- `TokenRefreshNetworkClient`, `ApiError`, the extension files, stub modules and template tests

## [3.0.0] - 2026-10-06

### Added
- All 5 Syzygy layers declared as dependencies at v3.0.0 (Foundation, Core, Services, AI, UI)
- Core DI Container wiring for Logger, NetworkClient, AuthProvider, StorageProvider, StateStore, EventBus, Router, Scheduler, FeatureFlagProvider, ConfigRegistry, AppLifecycleTracker
- SyzygyThemeProvider wrapping the app root
- Hub reusable CI workflow (android-ci.yml@main)
- EditorConfig lint configuration
- JitPack repository for layer dependencies
- syzygy.yml layer manifest

### Changed
- applicationId renamed from com.aks.boilerplate to com.syzygyhub.base
- App name renamed from Boilerplate to SyzygyBase
- Version set to 3.0.0

### Removed
- Inline CI workflow (android.yml) replaced by Hub reusable workflow
- Android Studio template theme files (Color.kt, Theme.kt, Type.kt, Spacing.kt)
- Local shadow copies of NetworkClient, ApiError, SecureStorage
- Hand-rolled DI container replaced by Core DI Container

[3.5.7]: https://github.com/Syzygy-Hub/syzygy-base-android/compare/3.5.0...3.5.7
[3.5.0]: https://github.com/Syzygy-Hub/syzygy-base-android/compare/3.0.0...3.5.0
[3.0.0]: https://github.com/Syzygy-Hub/syzygy-base-android/releases/tag/3.0.0
