# VLSC Smart OCR Scanner — Lab 9 (Buổi 12)

Ứng dụng Android Native (Kotlin) sử dụng **On-device AI — Google ML Kit Text Recognition v2 (bundled 16.0.1)** kết hợp **CameraX ImageAnalysis (1.6.2)** để nhận diện văn bản (OCR) theo thời gian thực ngay trên thiết bị, hoàn toàn offline.

- **Sinh viên:** Võ Bảo Lân
- **MSSV:** 2500116096
- **Lớp:** CNTT K25 – VLSC
- **Package:** `vn.edu.vlsc.lab9`

## Tính năng chính
- Xin quyền `CAMERA` đúng chuẩn runtime permission (`ActivityResultContracts.RequestPermission`).
- Quét và trích xuất văn bản thời gian thực qua đường ống `CameraX ImageAnalysis → InputImage → TextRecognizer → StateFlow → UI`.
- Chống nhảy chữ bằng cơ chế chốt văn bản ổn định sau 3 khung liên tiếp (`STABLE_FRAMES_REQUIRED = 3`), **Throttle 1000 ms** và độ phân giải phân tích 1920×1080 (`STRATEGY_KEEP_ONLY_LATEST`).
- Nút **Quét 1 lần** (`requestSingleScan()`): chụp và phân tích đúng 1 khung hình rồi tự tạm dừng để dễ đọc và sao chép.
- Nút **Tạm dừng quét / Tiếp tục quét** (bỏ khung ngay khi tạm dừng để tiết kiệm CPU/pin) và nút **Sao chép văn bản** vào Clipboard.
- Quản lý vòng đời an toàn: luôn đóng `ImageProxy` trong `addOnCompleteListener`, giải phóng `clearAnalyzer()` → `unbindAll()` → `cameraExecutor.shutdown()` trong `onDestroy()` và `recognizer.close()` trong `onCleared()`.

## Cấu trúc mã nguồn
```text
app/src/main/
├── AndroidManifest.xml
├── java/vn/edu/vlsc/lab9/
│   ├── MainActivity.kt
│   ├── OcrViewModel.kt
│   ├── OcrAnalyzer.kt
│   └── OcrRepository.kt
└── res/
    ├── layout/activity_main.xml
    └── values/
        ├── strings.xml
        └── themes.xml
gradle/libs.versions.toml
app/build.gradle.kts
```

## Yêu cầu môi trường
- Android Studio (Gradle 9.6.0, Android Gradle Plugin `9.5.3`, `compileSdk = 37`, `minSdk = 24`).
- Thiết bị thật Android có camera (khuyến nghị) hoặc Emulator hỗ trợ Camera Virtual Scene.
- Không cần kết nối Internet khi suy luận (mô hình ML Kit Text Recognition bundled `16.0.1` đóng gói sẵn trong APK).

## Các bước chạy thử
1. Clone repository:
   ```bash
   git clone https://github.com/vobaolan/Lab9_MLKit_OCR_2500116096.git
   ```
2. Mở dự án trong **Android Studio** → **Sync Project with Gradle Files** → **Build → Make Project**.
3. Chạy ứng dụng (`Shift + F10`), cấp quyền Camera và đưa thẻ sinh viên / hóa đơn / văn bản in vào khung hình.

## Ảnh chụp màn hình
![Quét trực tiếp](screenshots/scan_live.png)

![Quét 1 lần](screenshots/scan_one_shot.png)

## Giới hạn đã biết
- Mô hình Latin bundled (`16.0.1`) không được huấn luyện riêng cho dấu chồng tiếng Việt: các ký tự như `ệ`, `ữ`, `đ`, `ổ`, `ơ`, `ư` có thể bị nhận nhầm, và đường kẻ bảng trên hóa đơn đôi khi bị đọc thành ký tự.
- Độ chính xác giảm khi chữ viết tay xấu, chữ quá nhỏ, ảnh bị rung mờ hoặc thiếu sáng.
