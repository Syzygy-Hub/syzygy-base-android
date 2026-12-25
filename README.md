[![Android](https://img.shields.io/badge/Android-Kotlin-7F77DD?style=flat)](https://developer.android.com/) [![CI](https://img.shields.io/github/actions/workflow/status/Syzygy-Hub/syzygy-base-android/ci.yml?label=ci&style=flat)](https://github.com/Syzygy-Hub/syzygy-base-android/actions/workflows/ci.yml) [![Version](https://img.shields.io/badge/version-3.5.0-D85A30?style=flat)](https://github.com/Syzygy-Hub/syzygy-base-android/releases) [![License](https://img.shields.io/badge/License-MIT-green?style=flat)](LICENSE)

<picture>
  <source media="(prefers-color-scheme: dark)" srcset="https://raw.githubusercontent.com/Syzygy-Hub/.github/main/brand/assets/banners/syzygy-banner-dark-1200.png">
  <img src="https://raw.githubusercontent.com/Syzygy-Hub/.github/main/brand/assets/banners/syzygy-banner-light-1200.png" alt="Syzygy" width="600">
</picture>

# syzygy-base-android

Template Android app (Kotlin, Jetpack Compose) with login, home and settings screens, built on the Syzygy
Foundation, Core, Services and UI libraries at 3.5.0 (from JitPack).

## Requirements

- Android 10 (API 29) or later on the device
- Android SDK 37.1 to build, with an Android Studio version that supports Android Gradle Plugin 9.3
- JDK 17 or later

## Getting started

```
git clone https://github.com/Syzygy-Hub/syzygy-base-android.git
cd syzygy-base-android
./setup.sh --name "My App" --id com.example.myapp
./gradlew build
```

`setup.sh` changes the display name, application id, namespace, source packages and the project, theme and
Application class names. Run it once, on macOS or Linux. It stops without changing anything if the project is
not the unmodified template.

## Running the app

Open the project in Android Studio and run the `debug` variant. With no API base URL the app is in
**demo mode** (the login screen says so): sign in with `demo@syzygy.dev` / `demo1234`. The demo backend is
compiled into debug builds only. A release build with no base URL refuses login with
"API base URL not configured".

## Pointing at your server

Set the URLs in `gradle.properties` (or pass them with `-P`). They must be `https`.

```
app.apiBaseUrl.dev=https://dev.api.your-domain.com
app.apiBaseUrl.prod=https://api.your-domain.com
```

`dev` is used by `debug`, `prod` by `release`.

| Request | Body | Response |
|---|---|---|
| `POST {base}/auth/login` | JSON `{"email","password"}` | `{"access_token","refresh_token","expires_in"}` |
| `POST {base}/auth/refresh` | form `grant_type=refresh_token&refresh_token=…` | the same shape |
| `POST {base}/auth/logout` | none; `Authorization: Bearer <access token>` | any; best effort |

- Login answered with 400, 401 or 403 shows "Wrong email or password".
- Redirects are not followed.
- The session is restored at launch, also offline. Only a token refresh rejected with 400 or 401 signs the
  user out; offline or server errors keep the session.
- For your own API calls, resolve `NetworkClientProtocol` from `AppModule.container`: it adds the access token
  for your API host only, and refreshes it on 401.

## Release builds

- R8 is on. Rules are in `app/src/main/keepRules`. Keep `app/build/outputs/mapping` for each release.
- Release builds are unsigned until you set `RELEASE_STORE_FILE`, `RELEASE_STORE_PASSWORD`,
  `RELEASE_KEY_ALIAS` and `RELEASE_KEY_PASSWORD` in `~/.gradle/gradle.properties` or with `-P`.
  Never commit them.
- Crash reporting: `NoOpCrashReporter` does nothing. Register your own `CrashReporter` in `AppModule`.
- Nothing is logged by the app's `Logger`.
- Replace the placeholder icon in `app/src/main/res`.

## Folders

Under `app/src/main/java/com/syzygyhub/base`:

| Folder | Contents |
|---|---|
| `config/` | `AppConfig`: base URL and environment |
| `crash/` | Crash-reporting hook |
| `di/` | `AppModule`: the one registration list on Core's `Container` |
| `features/auth/` | `data/`, `domain/` and `presentation/` of login and the session |
| `features/home/`, `features/settings/` | The signed-in screens |
| `navigation/` | Chooses the screen from the auth state |

`app/src/debug` holds the demo backend; `app/src/release` returns none.

## Changes and licence

See [CHANGELOG.md](CHANGELOG.md). MIT © [Ayush Kumar Sethi](https://github.com/aks5686). See [LICENSE](LICENSE).
