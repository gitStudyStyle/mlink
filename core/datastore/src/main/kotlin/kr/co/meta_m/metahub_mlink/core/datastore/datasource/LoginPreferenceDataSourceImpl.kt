package kr.co.meta_m.metahub_mlink.core.datastore.datasource

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kr.co.meta_m.metahub_mlink.core.datastore.crypto.CryptoManager
import timber.log.Timber
import javax.inject.Inject

internal class LoginPreferenceDataSourceImpl @Inject constructor(
    private val preferenceDataStore: DataStore<Preferences>,
    private val cryptoManager: CryptoManager
) : LoginPreferenceDataSource {
    override suspend fun saveLoginId(id: String) {
        preferenceDataStore.edit { preferences ->
            preferences[LOGIN_ID] = cryptoManager.encrypt(id)
        }
    }

    override fun getLoginId(): Flow<String> =
        preferenceDataStore.data.map { preferences ->
            runCatching {
                preferences[LOGIN_ID]?.let { cryptoManager.decrypt(it) } ?: ""
            }.getOrElse {
                Timber.e(it)
                ""
            }
        }

    override suspend fun saveLoginIdSaveEnable(enable: Boolean) {
        preferenceDataStore.edit { preferences ->
            preferences[LOGIN_ID_SAVE_ENABLE] = cryptoManager.encrypt(enable.toString())
        }
    }

    override fun getLoginIdSaveEnable(): Flow<Boolean> =
        preferenceDataStore.data.map { preferences ->
            runCatching {
                preferences[LOGIN_ID_SAVE_ENABLE]?.let { cryptoManager.decrypt(it).toBooleanStrictOrNull() } ?: false
            }.getOrElse {
                Timber.e(it)
                false
            }
        }

    override suspend fun saveLoginResultJson(json: String) {
        preferenceDataStore.edit { preferences ->
            preferences[LOGIN_RESULT_JSON] = cryptoManager.encrypt(json)
        }
    }

    override fun getLoginResultJson(): Flow<String> =
        preferenceDataStore.data.map { preferences ->
            runCatching {
                preferences[LOGIN_RESULT_JSON]?.let { cryptoManager.decrypt(it) } ?: ""
            }.getOrElse {
                Timber.e(it)
                ""
            }
        }

    override suspend fun saveProjCd(projCd: String) {
        preferenceDataStore.edit { preferences ->
            preferences[PROJ_CD] = cryptoManager.encrypt(projCd)
        }
    }

    override fun getProjCd(): Flow<String> =
        preferenceDataStore.data.map { preferences ->
            runCatching {
                preferences[PROJ_CD]?.let { cryptoManager.decrypt(it) } ?: ""
            }.getOrElse {
                Timber.e(it)
                ""
            }
        }

    override suspend fun saveMobileLoginYn(value: String) {
        preferenceDataStore.edit { preferences ->
            preferences[MOBILE_LOGIN_YN] = cryptoManager.encrypt(value)
        }
    }

    override fun getMobileLoginYn(): Flow<String> =
        preferenceDataStore.data.map { preferences ->
            runCatching {
                preferences[MOBILE_LOGIN_YN]?.let { cryptoManager.decrypt(it) } ?: ""
            }.getOrElse {
                Timber.e(it)
                ""
            }
        }

    companion object {
        private val LOGIN_ID = stringPreferencesKey("login_id")
        private val LOGIN_ID_SAVE_ENABLE = stringPreferencesKey("login_id_save_enable")
        private val LOGIN_RESULT_JSON = stringPreferencesKey("login_result_json")
        private val PROJ_CD = stringPreferencesKey("proj_cd")
        private val MOBILE_LOGIN_YN = stringPreferencesKey("mobile_login_yn")
    }
}