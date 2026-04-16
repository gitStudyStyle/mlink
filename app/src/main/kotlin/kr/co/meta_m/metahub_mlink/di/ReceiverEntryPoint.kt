package kr.co.meta_m.metahub_mlink.di

import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kr.co.meta_m.metahub_mlink.core.data.repository.CallProcessRepository

@EntryPoint
@InstallIn(SingletonComponent::class)
interface ReceiverEntryPoint {
    fun callProcessRepository(): CallProcessRepository
}