package com.quizzgame.shared.commerce.di

import com.quizzgame.shared.commerce.data.CommerceLibraryRepository
import com.quizzgame.shared.commerce.data.CommerceRepositoryImpl
import com.quizzgame.shared.commerce.domain.repository.CommerceRepository
import com.quizzgame.shared.library.domain.repository.LibraryRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
internal interface CommerceModule {
    @Binds
    fun repository(implementation: CommerceRepositoryImpl): CommerceRepository

    @Binds
    fun library(implementation: CommerceLibraryRepository): LibraryRepository
}
