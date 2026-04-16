package kr.co.meta_m.metahub_mlink.feature.permission

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import kr.co.meta_m.metahub_mlink.core.data.repository.PermissionRepository
import javax.inject.Inject

@HiltViewModel
internal class PermissionViewModel @Inject constructor(
    private val permissionRepository: PermissionRepository
) : ViewModel() {
    fun setFirstExecutionState() {
        viewModelScope.launch {
            permissionRepository.setFirstExecutionState()
        }
    }
}