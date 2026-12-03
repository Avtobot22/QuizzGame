plugins {
    alias(libs.plugins.quizz.android.shared.library)
    alias(libs.plugins.quizz.android.hilt)
    alias(libs.plugins.kotlin.serialization)
}

android { namespace = "com.quizzgame.app.foundation" }

dependencies {
    api(projects.core.coroutines)
    api(projects.core.navigation)
    api(projects.core.network)
    api(projects.core.session)
    api(projects.core.error.foundation)
    api(libs.androidx.lifecycle.viewmodel)
    implementation(projects.shared.commerce)
    implementation(libs.kotlinx.serialization.core)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.bundles.navigation3)
    implementation(libs.androidx.activity.compose)

    testImplementation(libs.bundles.unit.test)
    testImplementation(libs.okhttp.mockwebserver)
    testImplementation(libs.kotlinx.serialization.json)
}
