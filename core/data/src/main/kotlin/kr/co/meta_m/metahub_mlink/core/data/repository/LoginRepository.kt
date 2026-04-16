package kr.co.meta_m.metahub_mlink.core.data.repository

import kotlinx.coroutines.flow.Flow
import kr.co.meta_m.metahub_mlink.core.common.result.Result
import kr.co.meta_m.metahub_mlink.core.model.login.LoginResult

interface LoginRepository {
    suspend fun saveLoginId(id: String)

    fun getLoginId(): Flow<String>

    suspend fun saveLoginIdSaveEnable(enable: Boolean)

    fun getLoginIdSaveEnable(): Flow<Boolean>

    fun getCompanyName(): Flow<String>

    suspend fun fetchLogin(
        id: String,
        password: String,
        projCd: String
    ): Result<LoginResult>

    suspend fun saveLoginResultJson(result: LoginResult)

    suspend fun saveProjCd(projCd: String)

    fun getProjCd(): Flow<String>

    suspend fun saveMobileLoginYn(value: String, shouldCallApi: Boolean = true)

    fun getMobileLoginYn(): Flow<String>

    suspend fun saveFCMToken(token: String)

    suspend fun updateToken(
        projCd: String,
        userCd: String,
        fcmToken: String
    ): Result<Unit>
}