package kr.co.meta_m.metahub_mlink.feature.recordings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kr.co.meta_m.metahub_mlink.core.data.repository.FileRepository
import kr.co.meta_m.metahub_mlink.core.data.repository.RecordingsRepository
import kr.co.meta_m.metahub_mlink.core.datastore.datasource.LoginPreferenceDataSource
import kr.co.meta_m.metahub_mlink.core.model.record.RecordingFile
import kr.co.meta_m.metahub_mlink.core.playercontroller.PlaybackUiState
import kr.co.meta_m.metahub_mlink.core.playercontroller.PlayerController
import javax.inject.Inject

@HiltViewModel
internal class RecordingsViewModel @Inject constructor(
    private val recordingsRepository: RecordingsRepository,
    private val fileRepository: FileRepository,
    private val playerController: PlayerController,
    private val loginPreferenceDataSource: LoginPreferenceDataSource
) : ViewModel() {
    private val _uiState = MutableStateFlow(RecordingsUiState())
    val uiState: StateFlow<RecordingsUiState> = _uiState.asStateFlow()

    val playback: StateFlow<PlaybackUiState> = playerController.state

    private val _uploading = MutableStateFlow(false)
    val uploading: StateFlow<Boolean> = _uploading.asStateFlow()

    sealed class Event {
        data object UploadSuccess : Event()

        data object UploadFailed : Event()
    }

    private val _events = MutableSharedFlow<Event>(extraBufferCapacity = 1)
    val events: SharedFlow<Event> = _events

    fun refresh() {
        viewModelScope.launch(Dispatchers.IO) {
            // API에서 녹취 목록 가져오기 (projCd, counsId는 Repository에서 자동으로 가져옴)
            val apiRecordings = recordingsRepository.fetchRecordingsFromApi(
                pageNo = 0,
                pageRow = 50
            )
            
            // TODO: 대면건 서버 개발 완료 후 주석 해제
            /*
            val face = recordingsRepository.queryFaceToFaceRecordings()
            
            // API 데이터와 로컬 데이터 병합 (중복 제거는 이름 기준)
            val allRecordings = (apiRecordings + face)
                .distinctBy { it.name }
                .sortedByDescending { it.dateAddedSec }
            
            val faceToFaceRecordings = face.sortedByDescending { it.dateAddedSec }
            */
            
            // 현재는 일반건만 사용
            val normalRecordings = apiRecordings.sortedByDescending { it.dateAddedSec }

            _uiState.value =
                RecordingsUiState(
                    all = normalRecordings, // 일반건만 표시
                    normal = normalRecordings,
                    faceToFace = emptyList() // TODO: 대면건 서버 개발 완료 후 주석 해제
                    // faceToFace = faceToFaceRecordings
                )
        }
    }

    fun select(item: RecordingFile) = playerController.select(item)

    fun togglePlayPause() = playerController.togglePlayPause()

    fun uploadFile(customerName: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val selected =
                playback.value.selected ?: run {
                    _events.tryEmit(Event.UploadFailed)
                    return@launch
                }

            playerController.onStop()
            _uploading.value = true

            val result = runCatching {
                // 현재는 일반건만 사용 (대면건 서버 개발 완료 전까지)
                // TODO: 대면건 서버 개발 완료 후 주석 해제
                /*
                // 일반건인지 확인 (normal 리스트에 있는지)
                val isNormal = uiState.value.normal.any { it.mediaId == selected.mediaId }
                
                if (isNormal) {
                */
                    // 일반건: projCd, uid, recFileNm, uploadPath 전달
                    val projCd = loginPreferenceDataSource.getProjCd().first()
                    val uid = selected.mediaId.toString() // mediaId를 uid로 사용
                    val recFileNm = selected.name
                    val uploadPath = selected.relativePath ?: ""
                    
                    fileRepository.uploadNormalFile(
                        projCd = projCd,
                        uid = uid,
                        recFileNm = recFileNm,
                        uploadPath = uploadPath
                    )
                /*
                } else {
                    // 대면건: 기존 방식
                    fileRepository.uploadFaceToFaceFile(selected)
                }
                */
            }.getOrDefault(false)

            _uploading.value = false
            _events.tryEmit(
                if (result) {
                    Event.UploadSuccess
                } else {
                    Event.UploadFailed
                }
            )
        }
    }

    fun onStop() = playerController.onStop()
}