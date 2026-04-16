package kr.co.meta_m.metahub_mlink.feature.login

import android.content.Context
import androidx.compose.ui.text.toUpperCase
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kr.co.meta_m.metahub_mlink.core.common.Constants.STATE_FLOW_STOP_TIMEOUT
import kr.co.meta_m.metahub_mlink.core.common.result.onFailure
import kr.co.meta_m.metahub_mlink.core.common.result.onSuccess
import kr.co.meta_m.metahub_mlink.core.common.util.FileLogger
import kr.co.meta_m.metahub_mlink.core.data.repository.LoginRepository
import java.util.Locale
import javax.inject.Inject

@HiltViewModel
internal class LoginViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val loginRepository: LoginRepository
) : ViewModel() {
    private val _isLoading = MutableStateFlow(false)
    val isLoading = _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow("")
    val errorMessage = _errorMessage.asStateFlow()

    private val _loginSuccess = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val loginSuccess = _loginSuccess.asSharedFlow()

    val companyName: StateFlow<String> =
        loginRepository
            .getCompanyName()
            .distinctUntilChanged()
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STATE_FLOW_STOP_TIMEOUT),
                initialValue = ""
            )

    val isSaveIdEnabled: StateFlow<Boolean> =
        loginRepository
            .getLoginIdSaveEnable()
            .distinctUntilChanged()
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STATE_FLOW_STOP_TIMEOUT),
                initialValue = false
            )

    val savedLoginId: StateFlow<String> =
        loginRepository
            .getLoginId()
            .distinctUntilChanged()
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STATE_FLOW_STOP_TIMEOUT),
                initialValue = ""
            )

    fun login(
        id: String,
        password: String,
        isSaveId: Boolean
    ) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = ""

            // id에서 프로젝트 코드 파싱 (형식: "id@projCd")
            var (actualId, projCd) = parseIdAndProjectCode(id)
            projCd = projCd.uppercase(Locale.ROOT)

            // 프로젝트 코드가 있으면 저장
            if (projCd.isNotEmpty()) {
                loginRepository.saveProjCd(projCd)
            }

            loginRepository
                .fetchLogin(actualId, password, projCd)
                .also {
                    _isLoading.value = false
                }                .onSuccess {
                    loginRepository.saveLoginId(id) // 전체 id 저장 (프로젝트 코드 포함)
                    loginRepository.saveLoginIdSaveEnable(isSaveId)
                    loginRepository.saveLoginResultJson(it)
                    loginRepository.saveMobileLoginYn("Y", shouldCallApi = false) // 로그인 시에는 API 호출하지 않음
                    
                    // 로그인 성공 시 모든 로그 파일 삭제
                    FileLogger.clearAllLogs(context)
                    
                    _loginSuccess.emit(Unit)
                }.onFailure { errorMessage, code ->
                    _errorMessage.value = errorMessage
                }
        }
    }

    private fun parseIdAndProjectCode(id: String): Pair<String, String> {
        val parts = id.split("@", limit = 2)
        return if (parts.size == 2) {
            Pair(parts[0], parts[1])
        } else {
            Pair(id, "")
        }
    }

    fun clearError() {
        _errorMessage.value = ""
    }
}