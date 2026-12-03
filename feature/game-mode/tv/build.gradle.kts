plugins {
    alias(libs.plugins.quizz.android.tv.library)
    alias(libs.plugins.quizz.android.hilt)
    alias(libs.plugins.kotlin.serialization)
}

android { namespace = "com.quizzgame.feature.gamemode.tv" }

dependencies {
    api(projects.shared.commerce)
    api(projects.core.navigation)
    implementation(projects.core.designsystem.tv)
    implementation(projects.core.error.uiTv)
    implementation(projects.core.session)
    implementation(projects.core.presentation)
    implementation(projects.core.ui)
    implementation(projects.shared.quizEntry)
    implementation(projects.core.media)
    implementation(projects.shared.room)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.hilt.lifecycle.viewmodel.compose)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.kotlinx.serialization.core)
    debugImplementation(libs.androidx.compose.ui.tooling)
}
