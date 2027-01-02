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
2. Download the latest `ScanLite-vX.Y.Z.apk` file under **Assets**.
3. Open the downloaded APK on your Android device (**Android 7.0 / API 24** or higher) and allow installing from unknown sources if prompted.

## Tech Stack

- **Language**: Kotlin 2.1
- **UI**: Jetpack Compose (Material 3) & Navigation Compose
- **Camera**: AndroidX CameraX (`camera-core`, `camera-camera2`, `camera-lifecycle`, `camera-view`)
- **Barcode Detection**: Google ML Kit Barcode Scanning (on-device)
- **QR Code Generation**: ZXing Core (on-device)
- **Local Storage**: Room Database + KSP
- **Concurrency**: Kotlin Coroutines & StateFlow
- **CI/CD**: GitHub Actions (automated unit tests, APK builds, and GitHub Releases)

## Building from Source

### Local Build

**Requirements**: Android Studio Ladybug (2024.2+) or **JDK 17** with Android SDK 35.

```bash
# Clone the repository
git clone https://github.com/iqbwl/ScanLite.git
cd ScanLite

# Run unit tests
./gradlew test

# Build debug APK
./gradlew assembleDebug
```

The generated APK will be located at `app/build/outputs/apk/debug/app-debug.apk`.

### Automated CI/CD (GitHub Actions)

Every push to `main`/`master` or manual `workflow_dispatch` runs unit tests, builds the debug APK, and uploads `ScanLite-debug-apk` as a workflow artifact. Pushing a version tag (`v*`) automatically publishes a GitHub Release with the attached `ScanLite-vX.Y.Z.apk`.

## Versioning

ScanLite follows [Semantic Versioning](https://semver.org/) (`MAJOR.MINOR.PATCH`):

- **MAJOR**: Breaking changes or major architectural/UI overhauls
- **MINOR**: Backward-compatible new features
- **PATCH**: Bug fixes and minor improvements

To publish a new release:
1. Update `versionCode` and `versionName` in `app/build.gradle.kts`.
2. Commit your changes to `main`.
3. Tag and push the release:
   ```bash
   git tag -a v1.0.0 -m "Release v1.0.0"
   git push origin v1.0.0
   ```

## Privacy

ScanLite works **completely offline**. Camera frames and gallery images are processed strictly on-device via ML Kit, scan history is stored locally in your device's Room database, and the app collects zero analytics, tracking, or telemetry.

## License

This project is licensed under the [MIT License](LICENSE) — Copyright (c) 2027 Iqbal Birrul Walidain.
