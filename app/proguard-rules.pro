# Keep model classes used for serialization
-keep class com.speedcalc.ai.models.** { *; }
-keep class com.speedcalc.ai.database.** { *; }

# MPAndroidChart
-keep class com.github.mikephil.charting.** { *; }

# OkHttp
-dontwarn okhttp3.**
-dontwarn okio.**

# Gson
-keep class com.google.gson.** { *; }
-keepattributes Signature
-keepattributes *Annotation*
