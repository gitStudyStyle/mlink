package kr.co.meta_m.metahub_mlink.core.datastore.datasource

import kotlinx.coroutines.flow.Flow

interface AppConfigPreferenceDataSource {
    suspend fun saveRecordFilePath(filePath: String)

    fun getRecordFilePath(): Flow<String>

    suspend fun saveAutoFileSendDelay(delay: Long)

    fun getAutoFileSendDelay(): Flow<Long>

    suspend fun saveAutoFileSendEnable(enable: Boolean)

    fun getAutoFileSendEnable(): Flow<Boolean>

    suspend fun savePopUpEnable(enable: Boolean)

    fun getPopUpEnable(): Flow<Boolean>

    suspend fun saveCompanyName(companyName: String)

    fun getCompanyName(): Flow<String>

    suspend fun saveFirstExecutionState(state: Boolean)

    fun getFirstExecutionState(): Flow<Boolean>

    suspend fun saveFCMToken(token: String)

    fun getFCMToken(): Flow<String>
}