-keepattributes *Annotation*
-keepattributes Signature
-keepattributes InnerClasses,EnclosingMethod

# Retrofit
-dontwarn retrofit2.**
-keep class retrofit2.** { *; }

# OkHttp
-dontwarn okhttp3.**
-dontwarn okio.**

# Gson
-keep class com.google.gson.** { *; }
-keep class com.curissystem.curishmi.model.** { *; }

# Hilt
-keep class dagger.hilt.** { *; }

# Room
-keep class androidx.room.** { *; }

# iText7
-keep class com.itextpdf.** { *; }
-dontwarn com.itextpdf.**

# Sentry
-dontwarn io.sentry.**
-keep class io.sentry.** { *; }
