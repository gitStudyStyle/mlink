package kr.co.meta_m.metahub_mlink.core.network.interceptor

interface ProjCdProvider {
    suspend fun getProjCd(): String
}

