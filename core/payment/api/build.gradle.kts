plugins {
    alias(libs.plugins.quizz.android.infrastructure.library)
}

android { namespace = "com.quizzgame.core.payment.api" }

dependencies {
    api(libs.kotlinx.coroutines.core)
}
