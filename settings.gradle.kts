pluginManagement {
    repositories {
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}
plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
        maven { url = uri("https://jitpack.io") }
    }
}

rootProject.name = "SyzygyBase"
include(":app")

// Off by default: builds against a local Foundation checkout instead of the published library.
// Turn on with the SYZYGY_LOCAL_FOUNDATION environment variable, or with syzygy.localFoundation
// in the untracked local.properties. The value is the path to the Foundation folder. Never commit it.
val localFoundation: String? =
    System.getenv("SYZYGY_LOCAL_FOUNDATION")
        ?: java.util.Properties()
            .apply { file("local.properties").takeIf { it.isFile }?.reader()?.use { load(it) } }
            .getProperty("syzygy.localFoundation")
if (!localFoundation.isNullOrBlank()) {
    logger.lifecycle("Using the local Foundation at $localFoundation")
    includeBuild(localFoundation) {
        dependencySubstitution {
            substitute(module("com.github.Syzygy-Hub:syzygy-foundation-android")).using(project(":"))
        }
    }
}

// Off by default: the same for Core, with SYZYGY_LOCAL_CORE or syzygy.localCore. The value is the
// path to the Core folder. Core has its own Foundation switch, so turn that on too.
val localCore: String? =
    System.getenv("SYZYGY_LOCAL_CORE")
        ?: java.util.Properties()
            .apply { file("local.properties").takeIf { it.isFile }?.reader()?.use { load(it) } }
            .getProperty("syzygy.localCore")
if (!localCore.isNullOrBlank()) {
    logger.lifecycle("Using the local Core at $localCore")
    includeBuild(localCore) {
        dependencySubstitution {
            // The single-repository coordinate brings both artifacts, as lifecycle-android depends on Core.
            substitute(module("com.github.Syzygy-Hub:syzygy-core-android")).using(project(":lifecycle-android"))
            val group = "com.github.Syzygy-Hub.syzygy-core-android"
            substitute(module("$group:syzygy-core-android")).using(project(":"))
            substitute(module("$group:lifecycle-android")).using(project(":lifecycle-android"))
        }
    }
}

// Off by default: the same for Services, with SYZYGY_LOCAL_SERVICES or syzygy.localServices. The value
// is the path to the Services folder. Services has its own Foundation switch, so turn that on too.
val localServices: String? =
    System.getenv("SYZYGY_LOCAL_SERVICES")
        ?: java.util.Properties()
            .apply { file("local.properties").takeIf { it.isFile }?.reader()?.use { load(it) } }
            .getProperty("syzygy.localServices")
if (!localServices.isNullOrBlank()) {
    logger.lifecycle("Using the local Services at $localServices")
    includeBuild(localServices) {
        dependencySubstitution {
            substitute(module("com.github.Syzygy-Hub:syzygy-services-android")).using(project(":"))
        }
    }
}

// Off by default: the same for UI, with SYZYGY_LOCAL_UI or syzygy.localUi. The value is the path to
// the UI folder. UI has its own Foundation switch, so turn that on too.
val localUi: String? =
    System.getenv("SYZYGY_LOCAL_UI")
        ?: java.util.Properties()
            .apply { file("local.properties").takeIf { it.isFile }?.reader()?.use { load(it) } }
            .getProperty("syzygy.localUi")
if (!localUi.isNullOrBlank()) {
    logger.lifecycle("Using the local UI at $localUi")
    includeBuild(localUi) {
        dependencySubstitution {
            substitute(module("com.github.Syzygy-Hub:syzygy-ui-android")).using(project(":app"))
        }
    }
}

// Off by default: the same for AI, with SYZYGY_LOCAL_AI or syzygy.localAi. The value is the path to
// the AI folder. AI has its own Foundation switch, so turn that on too.
val localAi: String? =
    System.getenv("SYZYGY_LOCAL_AI")
        ?: java.util.Properties()
            .apply { file("local.properties").takeIf { it.isFile }?.reader()?.use { load(it) } }
            .getProperty("syzygy.localAi")
if (!localAi.isNullOrBlank()) {
    logger.lifecycle("Using the local AI at $localAi")
    includeBuild(localAi) {
        dependencySubstitution {
            substitute(module("com.github.Syzygy-Hub:syzygy-ai-android")).using(project(":"))
        }
    }
}
