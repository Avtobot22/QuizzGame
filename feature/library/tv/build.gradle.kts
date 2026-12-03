plugins {
    alias(libs.plugins.quizz.android.tv.library)
    alias(libs.plugins.quizz.android.hilt)
}

android { namespace = "com.quizzgame.feature.library.tv" }

dependencies {
    implementation(projects.shared.library)
    implementation(projects.core.navigation)
    implementation(projects.core.presentation)
    implementation(projects.core.designsystem.tv)
    implementation(projects.core.error.uiTv)
    implementation(projects.core.ui)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.hilt.lifecycle.viewmodel.compose)
    implementation(libs.androidx.compose.ui.tooling.preview)
    debugImplementation(libs.androidx.compose.ui.tooling)
    testImplementation(libs.bundles.unit.test)
}
