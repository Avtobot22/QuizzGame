plugins {
    alias(libs.plugins.quizz.android.infrastructure.library)
    alias(libs.plugins.quizz.android.hilt)
    alias(libs.plugins.kotlin.serialization)
}

android { namespace = "com.quizzgame.shared.commerce" }

dependencies {
    api(projects.core.payment.api)
    api(projects.shared.catalog)
    api(projects.core.error.foundation)
    implementation(projects.core.session)
    implementation(projects.shared.library)
    implementation(projects.core.network)
    implementation(libs.kotlinx.serialization.json)
    testImplementation(libs.bundles.unit.test)
    testImplementation(libs.okhttp.mockwebserver)
}
