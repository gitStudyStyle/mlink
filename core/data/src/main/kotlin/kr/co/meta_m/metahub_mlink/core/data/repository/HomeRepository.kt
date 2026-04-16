package kr.co.meta_m.metahub_mlink.core.data.repository

import kotlinx.coroutines.flow.Flow

interface HomeRepository {
    fun getCompanyName(): Flow<String>
}