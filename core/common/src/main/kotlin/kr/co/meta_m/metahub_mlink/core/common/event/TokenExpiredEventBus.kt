package kr.co.meta_m.metahub_mlink.core.common.event

import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow

/**
 * 토큰 만료 이벤트를 전역으로 전달하기 위한 이벤트 버스
 */
object TokenExpiredEventBus {
    private val _tokenExpiredEvent = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val tokenExpiredEvent: SharedFlow<Unit> = _tokenExpiredEvent.asSharedFlow()

    fun emitTokenExpired() {
        _tokenExpiredEvent.tryEmit(Unit)
    }
}
