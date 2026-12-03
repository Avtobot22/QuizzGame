package com.quizzgame.mobile.di

import com.quizzgame.core.payment.PaymentGateway
import com.quizzgame.core.payment.googleplay.GooglePlayGateway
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
    fun gateway(googlePlay: Lazy<GooglePlayGateway>): PaymentGateway = googlePlay.get()
}
