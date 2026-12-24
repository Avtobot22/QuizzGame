import com.quizzgame.buildlogic.app.DebugNetworkMode
import com.quizzgame.buildlogic.app.DebugSessionScenario

plugins {
    alias(libs.plugins.quizz.android.tv.application)
    alias(libs.plugins.quizz.android.hilt)
    alias(libs.plugins.kotlin.serialization)
}

val verificationHost = providers.gradleProperty("quizz.auth.deviceVerificationHost").orElse("").get()
check(verificationHost.isEmpty() || verificationHost.matches(Regex("[a-z0-9-]+([.][a-z0-9-]+)+")))
val debugNetworkMode = providers.gradleProperty("quizz.tv.debugNetworkMode").orElse(DebugNetworkMode.MOCK.name).get()

val roomJoinHost = providers.gradleProperty("quizz.rooms.joinHost").orElse("disabled.invalid").get()
check(roomJoinHost.matches(Regex("[a-z0-9-]+([.][a-z0-9-]+)+")))

android {
    namespace = "com.quizzgame.tv"
    buildTypes.named("debug") {
        val paymentOutcome = providers.gradleProperty("quizz.commerce.mockOutcome").orElse("PURCHASED").get()
        check(paymentOutcome in setOf("PURCHASED", "PENDING", "CANCELLED"))
        buildConfigField("String", "MOCK_PAYMENT_OUTCOME", "\"$paymentOutcome\"")
        val port = providers.gradleProperty("quizz.rooms.debugPort").orElse("0").get().toInt()
        check(port in 0..65535)
        buildConfigField("int", "ROOM_MOCK_PORT", port.toString())
    }
    defaultConfig {
        buildConfigField("String", "ROOM_JOIN_HOST", "\"$roomJoinHost\"")
        applicationId = "com.quizzgame.tv"
        buildConfigField("String", "DEVICE_VERIFICATION_HOST", "\"$verificationHost\"")
    }
    buildTypes.named("debug") {
        if (debugNetworkMode == DebugNetworkMode.MOCK.name) {
            buildConfigField("String", "DEVICE_VERIFICATION_HOST", "\"auth.mock.invalid\"")
        }
    }
}

quizzNetwork {
    clientPlatform.set("android-tv")
    userAgent.set("QuizzGame-TV/0.1")
}

quizzDebug {
    networkMode.set(DebugNetworkMode.MOCK)
    sessionScenario.set(DebugSessionScenario.STORED)
    failNetworkOnce.set(false)
}

dependencies {
    implementation(projects.core.designsystem.tv)
    implementation(projects.feature.dashboard.tv)
    implementation(projects.feature.account.tv)
    implementation(projects.feature.feed.tv)
    implementation(projects.feature.quizEntry.tv)
    implementation(projects.app.foundation)
    implementation(projects.feature.commerce.offer.tv)
    implementation(projects.feature.commerce.paymentStatus.tv)
    implementation(projects.feature.library.tv)
    implementation(projects.feature.gameMode.tv)
    implementation(projects.shared.commerce)
    implementation(projects.core.payment.googlePlay)
    implementation(projects.feature.room.tv)
    implementation(projects.feature.game.tv)
    implementation(projects.core.navigation)
    implementation(projects.core.featureFlags)
    implementation(projects.feature.splash.tv)
    implementation(projects.feature.auth.tv)
    implementation(projects.shared.auth)
    implementation(projects.core.network)
    implementation(projects.core.session)
    implementation(projects.core.error.uiTv)
    implementation(libs.bundles.navigation3)
    implementation(libs.kotlinx.serialization.core)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.hilt.lifecycle.viewmodel.compose)

    debugImplementation(projects.app.debugSupport)
    androidTestImplementation(projects.feature.authProvider.tv)

    testImplementation(libs.bundles.unit.test)
    testDebugImplementation(libs.junit)
}
