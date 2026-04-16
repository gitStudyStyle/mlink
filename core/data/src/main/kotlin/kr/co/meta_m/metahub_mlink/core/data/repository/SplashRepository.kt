package kr.co.meta_m.metahub_mlink.core.data.repository

import kotlinx.coroutines.flow.Flow

interface SplashRepository {
    fun getFirstExecutionState(): Flow<Boolean>

    fun getCompanyName(): Flow<String>

    fun getFCMToken(): Flow<String>

    suspend fun saveFCMToken(token: String)
}