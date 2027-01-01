# ScanLite ProGuard Rules
-keepattributes *Annotation*

# Room
-keep class * extends androidx.room.RoomDatabase
-dontwarn androidx.room.paging.**

# ML Kit Barcode Scanning
-keep class com.google.mlkit.vision.barcode.** { *; }
