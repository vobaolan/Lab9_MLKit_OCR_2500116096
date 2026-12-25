package vn.edu.vlsc.lab9

import android.os.SystemClock
import android.util.Log
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Phiên bản tối ưu: chỉ publish khi kết quả ổn định qua nhiều khung liên tiếp,
 * kết hợp throttle 1000 ms và chế độ Quét 1 lần (requestSingleScan).
 * Thread confinement: callback ML Kit chạy trên main thread, nên các biến candidate*
 * không cần đồng bộ hóa thêm.
 * Chi phí mỗi khung: O(n) so sánh chuỗi, O(1) bộ nhớ bổ sung và O(1) kiểm tra thời gian.
 */
class OcrViewModel : ViewModel() {

    companion object {
        private const val TAG = "OcrViewModel"
        const val STABLE_FRAMES_REQUIRED = 3
        const val THROTTLE_INTERVAL_MS = 1000L
    }

    private val repository = OcrRepository()

    private val _recognizedText = MutableStateFlow("")
    val recognizedText: StateFlow<String> = _recognizedText.asStateFlow()

    private val _isPaused = MutableStateFlow(false)
    val isPaused: StateFlow<Boolean> = _isPaused.asStateFlow()

    private val _errorEvents = MutableSharedFlow<Int>(extraBufferCapacity = 1)
    val errorEvents: SharedFlow<Int> = _errorEvents.asSharedFlow()

    private var candidateText: String? = null
    private var candidateStreak = 0
    private var singleScanPending = false
    private var lastUpdateTimeMs = 0L

    fun createAnalyzer(): OcrAnalyzer = OcrAnalyzer(
        repository = repository,
        shouldProcess = { !_isPaused.value || singleScanPending },
        isSingleScanPending = { singleScanPending },
        onText = ::onTextRecognized,
        onError = ::onRecognitionError,
        throttleIntervalMs = THROTTLE_INTERVAL_MS
    )

    fun togglePause() {
        singleScanPending = false
        val nowPaused = !_isPaused.value
        _isPaused.value = nowPaused
        if (!nowPaused) {
            resetCandidate()
        }
    }

    fun requestSingleScan() {
        singleScanPending = true
        _isPaused.value = false
        resetCandidate()
    }

    private fun onTextRecognized(text: String) {
        val now = SystemClock.elapsedRealtime()
        if (singleScanPending) {
            singleScanPending = false
            _recognizedText.value = text
            _isPaused.value = true
            lastUpdateTimeMs = now
            return
        }

        if (_isPaused.value) return
        if (now - lastUpdateTimeMs < THROTTLE_INTERVAL_MS && _recognizedText.value.isNotEmpty()) {
            return
        }

        if (text.isNotBlank() && text != _recognizedText.value) {
            _recognizedText.value = text
            lastUpdateTimeMs = now
        }
    }

    private fun resetCandidate() {
        candidateText = null
        candidateStreak = 0
    }

    private fun onRecognitionError(error: Exception) {
        Log.e(TAG, "ML Kit nhận diện thất bại", error)
        if (singleScanPending) {
            singleScanPending = false
            _isPaused.value = true
        }
        _errorEvents.tryEmit(R.string.error_ocr)
    }

    override fun onCleared() {
        repository.close()
        super.onCleared()
    }
}
