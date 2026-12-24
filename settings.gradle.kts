import org.gradle.authentication.http.BasicAuthentication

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

val useLocalSdks = providers.gradleProperty("useLocalSdks").orNull == "true"
val githubPackagesUsername = providers.gradleProperty("githubPackagesUsername")
val githubPackagesPassword = providers.gradleProperty("githubPackagesPassword")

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
        if (!useLocalSdks) {
            maven {
                name = "featureFlagsPackages"
                url = uri("https://maven.pkg.github.com/avtobot22/feature-flags")
                content { includeGroup("io.github.avtobot22.featureflags") }
                credentials {
                    username = githubPackagesUsername.orNull
                    password = githubPackagesPassword.orNull
                }
                authentication { create<BasicAuthentication>("basic") }
            }
            maven {
                name = "androidMockPackages"
                url = uri("https://maven.pkg.github.com/avtobot22/android-mock-server")
                content { includeGroup("io.github.avtobot22.androidmock") }
                credentials {
                    username = githubPackagesUsername.orNull
                    password = githubPackagesPassword.orNull
                }
                authentication { create<BasicAuthentication>("basic") }
            }
        }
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
include(":shared:game")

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
include(":feature:game:tv")
include(":feature:game:mobile")

if (useLocalSdks) {
    val mockSdkDirectory = file("external/android-mock-server")
    val flagsSdkDirectory = file("external/feature-flags")
    check(listOf(mockSdkDirectory, flagsSdkDirectory).all { it.resolve("settings.gradle.kts").isFile }) {
        "Local SDK mode requires both SDK checkouts. Run: git submodule update --init --recursive"
    }

    includeBuild(mockSdkDirectory) {
        dependencySubstitution {
            substitute(module("io.github.avtobot22.androidmock:mock-core")).using(project(":mock-core"))
            substitute(module("io.github.avtobot22.androidmock:mock-okhttp-server"))
                .using(project(":mock-okhttp-server"))
        }
    }
    includeBuild(flagsSdkDirectory) {
        dependencySubstitution {
            substitute(module("io.github.avtobot22.featureflags:feature-flags-core"))
                .using(project(":feature-flags-core"))
            substitute(module("io.github.avtobot22.featureflags:feature-flags-json"))
                .using(project(":feature-flags-json"))
            substitute(module("io.github.avtobot22.featureflags:feature-flags-android"))
                .using(project(":feature-flags-android"))
            substitute(module("io.github.avtobot22.featureflags:feature-flags-retrofit"))
                .using(project(":feature-flags-retrofit"))
        }
    }
}
