package kr.co.meta_m.metahub_mlink.feature.splash

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.first
import kr.co.meta_m.metahub_mlink.core.common.Constants.STATE_FLOW_STOP_TIMEOUT
import kr.co.meta_m.metahub_mlink.core.data.repository.LoginRepository
import kr.co.meta_m.metahub_mlink.core.data.repository.SplashRepository
import timber.log.Timber
import javax.inject.Inject

@HiltViewModel
internal class SplashViewModel @Inject constructor(
    private val splashRepository: SplashRepository,
    private val loginRepository: LoginRepository
) : ViewModel() {
    val firstExecutionState: StateFlow<Boolean?> =
        splashRepository
            .getFirstExecutionState()
            .distinctUntilChanged()
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STATE_FLOW_STOP_TIMEOUT),
                initialValue = null
            )

    val companyName: StateFlow<String> =
        splashRepository
            .getCompanyName()
            .distinctUntilChanged()
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STATE_FLOW_STOP_TIMEOUT),
                initialValue = ""
            )

    val fcmToken: StateFlow<String> =
        splashRepository
            .getFCMToken()
            .distinctUntilChanged()
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STATE_FLOW_STOP_TIMEOUT),
                initialValue = ""
            )

    suspend fun saveFCMToken(token: String) {
        viewModelScope.launch {
            splashRepository.saveFCMToken(token)
        }
    }

    /**
     * 앱 재시작 시 mobileLoginYn이 "Y"로 남아있으면 서버에 "N"으로 업데이트.
     * 시스템 프로세스 킬 등으로 정상 로그아웃이 수행되지 못한 경우를 보정한다.
     */
    suspend fun ensureLoggedOutOnServer() {
        try {
            val loginYn = loginRepository.getMobileLoginYn().first()
            if (loginYn == "Y") {
                loginRepository.saveMobileLoginYn("N", shouldCallApi = true)
                Timber.d("mobileLoginYn forced to 'N' - app restarted without proper logout")
            }
        } catch (e: Exception) {
            Timber.e(e, "Failed to ensure logged out on server")
        }
    }
}