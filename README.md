# ScanLite

A lightweight, free, ad-free, and offline Android QR code & barcode scanner built with Kotlin and Jetpack Compose.

## Features

- **Instant Camera Scanner**: Opens directly into a full-screen CameraX preview with a centered scan guide overlay and animated scan line.
- **Flashlight & Gallery Scan**: Toggle the device flashlight (torch) directly from the scanner or decode QR codes/barcodes from existing images using Android Photo Picker.
- **Interactive Result Bottom Sheet**: Displays detected content, barcode format badge, and timestamp with one-tap **Copy Text** and **Open Link** (shown automatically for valid web URLs).
- **Create QR Code**: Generate QR codes offline for **Text / URL**, **Wi-Fi**, and **Email** with live preview, high-resolution **Save PNG**, and **Share QR**.
- **Local Scan History (Room)**: Automatically stores scan records on-device with search filtering, detail view, quick copy, per-item delete with **Undo**, and clear-all confirmation.
- **CSV Export & Share**: Export scan history as RFC-4180 UTF-8 CSV (with BOM for Excel/Google Sheets), either saved directly to device storage or shared via `FileProvider`.
- **In-App Language Switcher**: Switch instantly between **English** and **Bahasa Indonesia** without restarting the camera.
- **Quick Settings Tile Shortcut**: Pin ScanLite to the Android Quick Settings toolbar (`TileService`) for one-tap launching from anywhere.

## Installation

1. Open the [**GitHub Releases**](https://github.com/iqbwl/ScanLite/releases/latest) page.
2. Under **Assets**, download **`ScanLite-vX.Y.Z-arm64-v8a.apk`** (recommended for most modern Android phones) or **`ScanLite-vX.Y.Z-armeabi-v7a.apk`** (for older 32-bit devices).
3. Open the downloaded APK on your Android device (**Android 7.0 / API 24** or higher) and allow installing from unknown sources if prompted.

## Tech Stack

- **Language**: Kotlin 2.1
- **UI**: Jetpack Compose (Material 3) & Navigation Compose
- **Camera**: AndroidX CameraX (`camera-core`, `camera-camera2`, `camera-lifecycle`, `camera-view`)
- **Barcode Detection**: Google ML Kit Barcode Scanning (on-device)
- **QR Code Generation**: ZXing Core (on-device)
- **Local Storage**: Room Database + KSP
- **Concurrency**: Kotlin Coroutines & StateFlow

## Building from Source

**Requirements**: Android Studio Ladybug (2024.2+) or **JDK 17** with Android SDK 35.

```bash
git clone https://github.com/iqbwl/ScanLite.git
cd ScanLite

./gradlew test
./gradlew assembleRelease
```

The generated APKs will be located in `app/build/outputs/apk/release/`.

## Privacy

ScanLite works **completely offline**. Camera frames and gallery images are processed strictly on-device via ML Kit, scan history is stored locally in your device's Room database, and the app collects zero analytics, tracking, or telemetry.

## License

This project is licensed under the [MIT License](LICENSE) — Copyright (c) 2027 Iqbal Birrul Walidain.
