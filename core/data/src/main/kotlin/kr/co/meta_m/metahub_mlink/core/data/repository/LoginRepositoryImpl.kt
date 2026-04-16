package kr.co.meta_m.metahub_mlink.core.data.repository

import android.annotation.SuppressLint
import android.content.Context
import android.telephony.TelephonyManager
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.serialization.json.Json
import kr.co.meta_m.metahub_mlink.core.common.result.Result
import kr.co.meta_m.metahub_mlink.core.common.result.toResultModel
import kr.co.meta_m.metahub_mlink.core.data.util.commitNonCancellable
import kr.co.meta_m.metahub_mlink.core.datastore.datasource.AppConfigPreferenceDataSource
import kr.co.meta_m.metahub_mlink.core.datastore.datasource.LoginPreferenceDataSource
import kr.co.meta_m.metahub_mlink.core.model.login.LoginResult
import kr.co.meta_m.metahub_mlink.core.network.datasource.LoginNetworkDataSource
import kr.co.meta_m.metahub_mlink.core.network.model.response.toDomain
import timber.log.Timber
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject

internal class LoginRepositoryImpl @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val loginNetworkDataSource: LoginNetworkDataSource,
    private val loginPreferenceDataSource: LoginPreferenceDataSource,
    private val appConfigPreferenceDataSource: AppConfigPreferenceDataSource
) : LoginRepository {
    override suspend fun saveLoginId(id: String) =
        commitNonCancellable {
            loginPreferenceDataSource.saveLoginId(id)
        }

    override fun getLoginId(): Flow<String> = loginPreferenceDataSource.getLoginId()

    override suspend fun saveLoginIdSaveEnable(enable: Boolean) =
        commitNonCancellable {
            loginPreferenceDataSource.saveLoginIdSaveEnable(enable)
        }

    override fun getLoginIdSaveEnable(): Flow<Boolean> = loginPreferenceDataSource.getLoginIdSaveEnable()

    override fun getCompanyName(): Flow<String> = appConfigPreferenceDataSource.getCompanyName()

    override suspend fun fetchLogin(
        id: String,
        password: String,
        projCd: String
    ): Result<LoginResult> {
        val fcmToken = appConfigPreferenceDataSource.getFCMToken().first()
        val actualProjCd = projCd.ifEmpty { getProjCd().first() }
        val hpNo = getMyPhoneNumber()
        val result =
            loginNetworkDataSource
                .login(id, password, fcmToken, actualProjCd, hpNo)
                .toResultModel { it.data.toDomain() }
        return result
    }

    @SuppressLint("MissingPermission", "HardwareIds")
    private fun getMyPhoneNumber(): String =
        runCatching {
            val telephonyManager =
                context.getSystemService(Context.TELEPHONY_SERVICE) as TelephonyManager
            val digits = telephonyManager.line1Number.orEmpty().filter { it.isDigit() }
            if (digits.startsWith("82") && digits.length > 2) {
                val national = digits.drop(2)
                if (national.startsWith("0")) national else "0$national"
            } else {
                digits
            }
        }.getOrDefault("")

    override suspend fun saveLoginResultJson(result: LoginResult) =
        commitNonCancellable {
            val json =
                runCatching {
                    Json.encodeToString(result)
                }.getOrElse {
                    Timber.e(it, "encode LoginResult failed")
                    ""
                }
            loginPreferenceDataSource.saveLoginResultJson(json)
        }

    override suspend fun saveProjCd(projCd: String) =
        commitNonCancellable {
            loginPreferenceDataSource.saveProjCd(projCd)
        }

    override fun getProjCd(): Flow<String> = loginPreferenceDataSource.getProjCd()

    override suspend fun saveMobileLoginYn(loginYn: String, shouldCallApi: Boolean) {
        commitNonCancellable {
            loginPreferenceDataSource.saveMobileLoginYn(loginYn)
        }
        
        // API 호출하여 서버에 상태 업데이트 (로그인 시에는 호출하지 않음)
        if (shouldCallApi) {
            try {
                val projCd = getProjCd().first()
                val userCd = getLoginId().first().split("@", limit = 2).first()
                
                if (projCd.isNotEmpty() && userCd.isNotEmpty()) {
                    loginNetworkDataSource.updateLoginState(projCd, userCd, loginYn)
                }
            } catch (e: Exception) {
                Timber.e(e, "Failed to update login state via API")
            }
        }
    }

    override fun getMobileLoginYn(): Flow<String> = loginPreferenceDataSource.getMobileLoginYn()

    override suspend fun saveFCMToken(token: String) =
        commitNonCancellable {
            appConfigPreferenceDataSource.saveFCMToken(token)
        }

    override suspend fun updateToken(
        projCd: String,
        userCd: String,
        fcmToken: String
    ): Result<Unit> {
        val time = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())
        val result = loginNetworkDataSource.updateToken(projCd, userCd, fcmToken, time)
        return result.toResultModel { Unit }
    }
}