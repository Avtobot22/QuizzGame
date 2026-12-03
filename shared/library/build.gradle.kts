plugins {
    alias(libs.plugins.quizz.android.infrastructure.library)
    alias(libs.plugins.quizz.android.hilt)
}

android { namespace = "com.quizzgame.shared.library" }

dependencies {
    api(projects.core.error.foundation)
    api(projects.shared.catalog)
    api(libs.kotlinx.coroutines.core)
}
