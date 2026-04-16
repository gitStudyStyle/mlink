package kr.co.meta_m.metahub_mlink.core.data.repository

import kotlinx.coroutines.flow.Flow
import kr.co.meta_m.metahub_mlink.core.model.login.LoginResult

interface MainRepository {
    fun getMenuData(): Flow<LoginResult?>
}