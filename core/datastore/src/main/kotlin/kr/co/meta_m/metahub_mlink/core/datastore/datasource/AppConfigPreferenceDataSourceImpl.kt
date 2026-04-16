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

internal class AppConfigPreferenceDataSourceImpl @Inject constructor(
    private val preferenceDataStore: DataStore<Preferences>,
    private val cryptoManager: CryptoManager
) : AppConfigPreferenceDataSource {
    override suspend fun saveRecordFilePath(filePath: String) {
        preferenceDataStore.edit { preferences ->
            preferences[RECORD_FILE_PATH] = cryptoManager.encrypt(filePath)
        }
    }

    override fun getRecordFilePath(): Flow<String> =
        preferenceDataStore.data.map { preferences ->
            runCatching {
                preferences[RECORD_FILE_PATH]?.let { cryptoManager.decrypt(it) } ?: DEFAULT_RECORD_FILE_PATH
            }.getOrElse {
                Timber.e(it)
                DEFAULT_RECORD_FILE_PATH
            }
        }

    override suspend fun saveAutoFileSendDelay(delay: Long) {
        preferenceDataStore.edit { preferences ->
            preferences[AUTO_FILE_SEND_DELAY] = cryptoManager.encrypt(delay.toString())
        }
    }

    override fun getAutoFileSendDelay(): Flow<Long> =
        preferenceDataStore.data.map { preferences ->
            runCatching {
                preferences[AUTO_FILE_SEND_DELAY]?.let { cryptoManager.decrypt(it).toLongOrNull() }
                    ?: DEFAULT_FILE_SEND_DELAY
            }.getOrElse {
                Timber.e(it)
                DEFAULT_FILE_SEND_DELAY
            }
        }

    override suspend fun saveAutoFileSendEnable(enable: Boolean) {
        preferenceDataStore.edit { preferences ->
            preferences[AUTO_FILE_SEND_ENABLE] = cryptoManager.encrypt(enable.toString())
        }
    }

    override fun getAutoFileSendEnable(): Flow<Boolean> =
        preferenceDataStore.data.map { preferences ->
            runCatching {
                preferences[AUTO_FILE_SEND_ENABLE]?.let { cryptoManager.decrypt(it).toBooleanStrictOrNull() } ?: false
            }.getOrElse {
                Timber.e(it)
                true
            }
        }

    override suspend fun savePopUpEnable(enable: Boolean) {
        preferenceDataStore.edit { preferences ->
            preferences[POP_UP_ENABLE] = cryptoManager.encrypt(enable.toString())
        }
    }

    override fun getPopUpEnable(): Flow<Boolean> =
        preferenceDataStore.data.map { preferences ->
            runCatching {
                preferences[POP_UP_ENABLE]?.let { cryptoManager.decrypt(it).toBooleanStrictOrNull() } ?: false
            }.getOrElse {
                Timber.e(it)
                true
            }
        }

    override suspend fun saveCompanyName(companyName: String) {
        preferenceDataStore.edit { preferences ->
            preferences[COMPANY_NAME] = cryptoManager.encrypt(companyName)
        }
    }

    override fun getCompanyName(): Flow<String> =
        preferenceDataStore.data.map { preferences ->
            runCatching {
                preferences[COMPANY_NAME]?.let { cryptoManager.decrypt(it) } ?: ""
            }.getOrElse {
                Timber.e(it)
                ""
            }
        }

    override suspend fun saveFirstExecutionState(state: Boolean) {
        preferenceDataStore.edit { preferences ->
            preferences[FIRST_EXECUTION_STATE] = cryptoManager.encrypt(state.toString())
        }
    }

    override fun getFirstExecutionState(): Flow<Boolean> =
        preferenceDataStore.data.map { preferences ->
            runCatching {
                preferences[FIRST_EXECUTION_STATE]?.let { cryptoManager.decrypt(it).toBooleanStrictOrNull() } ?: true
            }.getOrElse {
                Timber.e(it)
                false
            }
        }

    override suspend fun saveFCMToken(token: String) {
        preferenceDataStore.edit { preferences ->
            preferences[FCM_TOKEN] = cryptoManager.encrypt(token)
        }
    }

    override fun getFCMToken(): Flow<String> =
        preferenceDataStore.data.map { preferences ->
            runCatching {
                preferences[FCM_TOKEN]?.let { cryptoManager.decrypt(it) } ?: ""
            }.getOrElse {
                Timber.e(it)
                ""
            }
        }

    companion object {
        private val RECORD_FILE_PATH = stringPreferencesKey("record_file_path")
        private val AUTO_FILE_SEND_DELAY = stringPreferencesKey("auto_file_send_delay")
        private val AUTO_FILE_SEND_ENABLE = stringPreferencesKey("auto_file_send_enable")
        private val POP_UP_ENABLE = stringPreferencesKey("pop_up_enable")
        private val COMPANY_NAME = stringPreferencesKey("company_name")
        private val FIRST_EXECUTION_STATE = stringPreferencesKey("first_execution_state")
        private val FCM_TOKEN = stringPreferencesKey("fcm_token")

        private const val DEFAULT_RECORD_FILE_PATH = "/Recordings/Call"
        private const val DEFAULT_FILE_SEND_DELAY = 1000L
    }
}