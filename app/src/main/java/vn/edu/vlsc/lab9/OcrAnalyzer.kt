package vn.edu.vlsc.lab9

import android.os.SystemClock
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import com.google.mlkit.vision.common.InputImage

/**
 * Chuyển ImageProxy -> InputImage -> TextRecognizer.
 *
 * Invariant: imageProxy.close() phải được gọi đúng một lần cho mỗi khung hình,
 * kể cả khi bỏ qua khung, khi thành công và khi thất bại.
 *
 * Chi phí mỗi khung (YUV_420_888, 1920x1080):
 * - Bộ nhớ khung: 1920 * 1080 * 1.5 = 3 110 400 byte (~2.97 MiB).
 * - Thời gian: O(W * H) cho chuyển đổi định dạng, do ML Kit thực hiện.
 * - Throttle 1000 ms: O(1) so sánh SystemClock.elapsedRealtime() mỗi khung.
 *
 * Analyzer không giữ tham chiếu Activity, chỉ giữ lambda trả về ViewModel.
 */
@OptIn(ExperimentalGetImage::class)
class OcrAnalyzer(
    private val repository: OcrRepository,
    private val shouldProcess: () -> Boolean,
    private val isSingleScanPending: () -> Boolean = { false },
    private val onText: (String) -> Unit,
    private val onError: (Exception) -> Unit,
    private val throttleIntervalMs: Long = 1000L
) : ImageAnalysis.Analyzer {

    private var lastAnalyzedTimeMs = 0L

    override fun analyze(imageProxy: ImageProxy) {
        // Tạm dừng: bỏ khung ngay để tiết kiệm CPU và pin.
        if (!shouldProcess()) {
            imageProxy.close()
            return
        }

        val now = SystemClock.elapsedRealtime()
        if (!isSingleScanPending() && now - lastAnalyzedTimeMs < throttleIntervalMs) {
            imageProxy.close()
            return
        }

        val mediaImage = imageProxy.image
        if (mediaImage == null) {
            imageProxy.close()
            return
        }

        lastAnalyzedTimeMs = now

        val inputImage = InputImage.fromMediaImage(
            mediaImage,
            imageProxy.imageInfo.rotationDegrees
        )

        repository.process(inputImage)
            .addOnSuccessListener { visionText -> onText(visionText.text) }
            .addOnFailureListener { error -> onError(error) }
            .addOnCompleteListener { imageProxy.close() }
    }
}
