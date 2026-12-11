package com.quizzgame.shared.game.di

import com.quizzgame.shared.game.data.session.GameSessionCoordinator
import com.quizzgame.shared.game.domain.repository.GameRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
internal interface GameModule {
    @Binds
    fun repository(implementation: GameSessionCoordinator): GameRepository
}
