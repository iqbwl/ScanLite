# ScanLite

Lightweight Android QR & Barcode scanner built with Kotlin, Jetpack Compose, CameraX, ML Kit, and Room.

## Features

- Live camera scanner with guide overlay, flashlight toggle, and gallery image scanning
- Result bottom sheet with **Copy Text** and **Open Link** actions
- Local scan history (Room) with search, delete, and CSV export
- In-app language switcher (**English** / **Bahasa Indonesia**)
- Quick Settings panel shortcut tile (`TileService`)

## Build

Requires **JDK 17** and Android SDK 35 (`minSdk 24`).

```bash
./gradlew test
./gradlew assembleDebug
```
