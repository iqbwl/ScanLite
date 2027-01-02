# ScanLite R8 / ProGuard Rules
-keepattributes *Annotation*

# Room Database
-keep class * extends androidx.room.RoomDatabase
-keep class com.iqbwl.scanlite.data.local.** { *; }
-dontwarn androidx.room.paging.**

# ML Kit Barcode Scanning
-keep class com.google.mlkit.vision.barcode.** { *; }
