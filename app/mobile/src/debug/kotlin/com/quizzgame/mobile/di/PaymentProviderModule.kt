package com.quizzgame.mobile.di

import com.quizzgame.core.payment.PaymentGateway
import com.quizzgame.core.payment.googleplay.GooglePlayGateway
import com.quizzgame.debug.payment.DebugPaymentGateway
import com.quizzgame.debug.payment.DebugPaymentOutcome
import com.quizzgame.mobile.BuildConfig
import dagger.Lazy
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal object PaymentProviderModule {
    @Provides
    @Singleton
    fun gateway(googlePlay: Lazy<GooglePlayGateway>): PaymentGateway = if (BuildConfig.NETWORK_MODE == "MOCK") {
        DebugPaymentGateway(DebugPaymentOutcome.valueOf(BuildConfig.MOCK_PAYMENT_OUTCOME))
    } else {
        googlePlay.get()
    }
}
