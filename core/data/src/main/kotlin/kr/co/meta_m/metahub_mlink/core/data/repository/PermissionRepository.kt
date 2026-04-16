package kr.co.meta_m.metahub_mlink.core.data.repository

interface PermissionRepository {
    suspend fun setFirstExecutionState()
}