plugins {
    alias(libs.plugins.quizz.android.tv.library)
    alias(libs.plugins.quizz.android.hilt)
    alias(libs.plugins.kotlin.serialization)
}

android { namespace = "com.quizzgame.feature.game.tv" }

dependencies {
    api(projects.shared.game)
    implementation(projects.shared.quizEntry)
    implementation(projects.core.designsystem.tv)
    implementation(projects.core.error.uiTv)
    implementation(projects.core.media.android)
    implementation(projects.core.ui)
    implementation(projects.core.navigation)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.hilt.lifecycle.viewmodel.compose)
    implementation(libs.androidx.compose.ui.tooling.preview)
    debugImplementation(libs.androidx.compose.ui.tooling)
}
