package vn.edu.vlsc.lab9

import com.google.android.gms.tasks.Task
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.Text
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.TextRecognizer
import com.google.mlkit.vision.text.latin.TextRecognizerOptions

/**
 * Bọc TextRecognizer của ML Kit.
 * Mô hình bundled nằm trong APK, chạy hoàn toàn offline.
 * Độ phức tạp: process() là O(1) về phía app; phần suy luận do ML Kit thực hiện.
 * Chi phí RAM: một instance TextRecognizer giữ mô hình trong bộ nhớ khi đang hoạt động.
 */
class OcrRepository {
    private val recognizer: TextRecognizer =
        TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)

    fun process(image: InputImage): Task<Text> = recognizer.process(image)

    fun close() {
        recognizer.close()
    }
}
