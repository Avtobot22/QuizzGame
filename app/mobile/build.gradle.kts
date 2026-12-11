import com.quizzgame.buildlogic.app.DebugNetworkMode
import com.quizzgame.buildlogic.app.DebugSessionScenario

plugins {
    alias(libs.plugins.quizz.android.mobile.application)
    alias(libs.plugins.quizz.android.hilt)
    alias(libs.plugins.kotlin.serialization)
}

val roomJoinHost = providers.gradleProperty("quizz.rooms.joinHost").orElse("disabled.invalid").get()
check(roomJoinHost.matches(Regex("[a-z0-9-]+([.][a-z0-9-]+)+")))

android {
    namespace = "com.quizzgame.mobile"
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
        manifestPlaceholders["roomJoinHost"] = roomJoinHost
        applicationId = "com.quizzgame.mobile"
        manifestPlaceholders["yandexLinkHost"] =
            providers.gradleProperty("quizz.auth.yandexLinkHost").orElse("disabled.invalid").get()
    }
}

quizzNetwork {
    clientPlatform.set("android-mobile")
    userAgent.set("QuizzGame-Mobile/0.1")
}

quizzDebug {
    networkMode.set(DebugNetworkMode.MOCK)
    sessionScenario.set(DebugSessionScenario.STORED)
    failNetworkOnce.set(false)
}

dependencies {
    implementation(projects.app.foundation)
    implementation(projects.feature.commerce.offer.mobile)
    implementation(projects.feature.commerce.paymentStatus.mobile)
    implementation(projects.feature.library.mobile)
    implementation(projects.feature.gameMode.mobile)
    implementation(projects.shared.commerce)
    implementation(projects.core.payment.googlePlay)
    implementation(projects.feature.room.mobile)
    implementation(projects.feature.game.mobile)
    implementation(projects.core.navigation)
    implementation(projects.core.featureFlags)
    implementation(projects.feature.splash.mobile)
    implementation(projects.feature.auth.mobile)
    implementation(projects.feature.authProvider.mobile)
    implementation(projects.shared.catalog)
    implementation(projects.feature.dashboard.mobile)
    implementation(projects.feature.account.mobile)
    implementation(projects.feature.play.mobile)
    implementation(projects.feature.feed.mobile)
    implementation(projects.feature.quizEntry.mobile)
    implementation(projects.core.network)
    implementation(projects.core.session)
    implementation(projects.core.designsystem.mobile)
    implementation(projects.core.error.uiMobile)
    implementation(libs.bundles.navigation3)
    implementation(libs.kotlinx.serialization.core)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.hilt.lifecycle.viewmodel.compose)

    debugImplementation(projects.app.debugSupport)

    testImplementation(libs.bundles.unit.test)
    testDebugImplementation(libs.junit)
}
