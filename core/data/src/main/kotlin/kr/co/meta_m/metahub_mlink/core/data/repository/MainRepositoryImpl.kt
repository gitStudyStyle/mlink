package kr.co.meta_m.metahub_mlink.core.data.repository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.json.Json
import kr.co.meta_m.metahub_mlink.core.datastore.datasource.LoginPreferenceDataSource
import kr.co.meta_m.metahub_mlink.core.model.login.LoginResult
import timber.log.Timber
import javax.inject.Inject

internal class MainRepositoryImpl @Inject constructor(
    private val loginPreferenceDataSource: LoginPreferenceDataSource
) : MainRepository {
    override fun getMenuData(): Flow<LoginResult?> =
        loginPreferenceDataSource.getLoginResultJson().map { json ->
            if (json.isBlank()) return@map null
            runCatching {
                Json.decodeFromString(LoginResult.serializer(), json)
            }.getOrElse {
                Timber.e(it, "decode LoginResult failed")
                null
            }
        }
}