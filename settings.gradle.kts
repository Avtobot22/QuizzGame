pluginManagement {
    repositories {
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx\\..*")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx\\..*")
            }
        }
        mavenCentral()
    }
}

rootProject.name = "QuizzGame"
enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")
include(":app:mobile")
include(":app:tv")
include(":app:foundation")
include(":app:debug-support")

include(":core:ui")
include(":core:media")
include(":core:media:android")
include(":core:coroutines")
include(":core:designsystem:mobile")
include(":core:designsystem:tv")
include(":core:network")
include(":core:payment:api")
include(":core:payment:google-play")
include(":core:presentation")
include(":core:feature-flags")
include(":core:session")
include(":core:navigation")
include(":core:error:foundation")
include(":core:error:ui-common")
include(":core:error:ui-mobile")
include(":core:error:ui-tv")

include(":shared:catalog")
include(":shared:commerce")
include(":shared:library")
include(":shared:feed")
include(":shared:quiz-entry")
include(":shared:splash")
include(":shared:auth")
include(":shared:account")
include(":shared:room")

include(":feature:splash:tv")
include(":feature:splash:mobile")
include(":feature:dashboard:tv")
include(":feature:account:tv")
include(":feature:auth:mobile")
include(":feature:auth:tv")
include(":feature:auth-provider:mobile")
include(":feature:auth-provider:tv")
include(":feature:feed:tv")
include(":feature:quiz-entry:tv")
include(":feature:commerce:offer:tv")
include(":feature:commerce:payment-status:tv")
include(":feature:library:tv")
include(":feature:game-mode:tv")
include(":feature:dashboard:mobile")
include(":feature:account:mobile")
include(":feature:play:mobile")
include(":feature:feed:mobile")
include(":feature:quiz-entry:mobile")
include(":feature:commerce:offer:mobile")
include(":feature:commerce:payment-status:mobile")
include(":feature:library:mobile")
include(":feature:game-mode:mobile")
include(":feature:room:tv")
include(":feature:room:mobile")

val mockSdkDirectory = file("external/android-mock-server")
check(mockSdkDirectory.resolve("settings.gradle.kts").isFile) {
    "Initialize the pinned mock SDK: git submodule update --init --recursive"
}
includeBuild(mockSdkDirectory) {
    dependencySubstitution {
        substitute(module("dev.androidmock:mock-core")).using(project(":mock-core"))
        substitute(module("dev.androidmock:mock-okhttp-server")).using(project(":mock-okhttp-server"))
    }
}

val flagsSdkDirectory = file("external/feature-flags")
check(flagsSdkDirectory.resolve("settings.gradle.kts").isFile) {
    "Initialize the pinned feature flags SDK: git submodule update --init --recursive"
}
includeBuild(flagsSdkDirectory) {
    dependencySubstitution {
        substitute(module("local.featureflags:core")).using(project(":feature-flags-core"))
        substitute(module("local.featureflags:json")).using(project(":feature-flags-json"))
        substitute(module("local.featureflags:android")).using(project(":feature-flags-android"))
        substitute(module("local.featureflags:retrofit")).using(project(":feature-flags-retrofit"))
    }
}
