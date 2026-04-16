package kr.co.meta_m.metahub_mlink.core.datastore.datasource

import kotlinx.coroutines.flow.Flow

interface LoginPreferenceDataSource {
    suspend fun saveLoginId(id: String)

    fun getLoginId(): Flow<String>

    suspend fun saveLoginIdSaveEnable(enable: Boolean)

    fun getLoginIdSaveEnable(): Flow<Boolean>

    suspend fun saveLoginResultJson(json: String)

    fun getLoginResultJson(): Flow<String>

    suspend fun saveProjCd(projCd: String)

    fun getProjCd(): Flow<String>

    suspend fun saveMobileLoginYn(value: String)

    fun getMobileLoginYn(): Flow<String>
}