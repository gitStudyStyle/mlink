package kr.co.meta_m.metahub_mlink.feature.recorder

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

@HiltViewModel
internal class RecorderViewModel @Inject constructor() : ViewModel() {
    val state: StateFlow<RecorderState> = RecorderStateBus.state

    val elapsedTime: StateFlow<Long> = RecorderStateBus.elapsedMillis
}