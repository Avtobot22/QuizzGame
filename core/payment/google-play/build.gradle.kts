plugins {
    alias(libs.plugins.quizz.android.infrastructure.library)
    alias(libs.plugins.quizz.android.hilt)
}

android { namespace = "com.quizzgame.core.payment.googleplay" }

dependencies {
    api(projects.core.payment.api)
    implementation(libs.play.billing)
}
