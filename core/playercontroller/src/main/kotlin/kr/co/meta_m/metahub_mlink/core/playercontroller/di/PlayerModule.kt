package kr.co.meta_m.metahub_mlink.core.playercontroller.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kr.co.meta_m.metahub_mlink.core.playercontroller.PlayerController
import kr.co.meta_m.metahub_mlink.core.playercontroller.PlayerControllerImpl

@Module
@InstallIn(SingletonComponent::class)
internal interface PlayerModule {
    @Binds
    fun bindPlayerController(controller: PlayerControllerImpl): PlayerController
}