package vn.edu.vlsc.lab9

import android.util.Log
import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Trạng thái quét OCR.
 * Thread confinement: mọi cập nhật đi qua main thread (callback của ML Kit chạy trên main thread).
 * Độ phức tạp mỗi khung: O(n) so sánh chuỗi, n là số ký tự (thường vài trăm đến vài nghìn).
 */
class OcrViewModel : ViewModel() {

    companion object {
        private const val TAG = "OcrViewModel"
    }

    private val repository = OcrRepository()

    private val _recognizedText = MutableStateFlow("")
    val recognizedText: StateFlow<String> = _recognizedText.asStateFlow()

    private val _isPaused = MutableStateFlow(false)
    val isPaused: StateFlow<Boolean> = _isPaused.asStateFlow()

    private val _errorEvents = MutableSharedFlow<Int>(extraBufferCapacity = 1)
    val errorEvents: SharedFlow<Int> = _errorEvents.asSharedFlow()

    /** Tạo Analyzer gắn với ViewModel. Activity không nhìn thấy repository. */
    fun createAnalyzer(): OcrAnalyzer = OcrAnalyzer(
        repository = repository,
        shouldProcess = { !_isPaused.value },
        onText = ::onTextRecognized,
        onError = ::onRecognitionError
    )

    fun togglePause() {
        _isPaused.value = !_isPaused.value
    }

    private fun onTextRecognized(text: String) {
        if (_isPaused.value) return
        if (text != _recognizedText.value) {
            _recognizedText.value = text
        }
    }

    private fun onRecognitionError(error: Exception) {
        Log.e(TAG, "ML Kit nhận diện thất bại", error)
        _errorEvents.tryEmit(R.string.error_ocr)
    }

    override fun onCleared() {
        repository.close()
        super.onCleared()
    }
}
