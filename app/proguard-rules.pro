# ProGuard/R8 rules for caiwuguan

-keepattributes SourceFile,LineNumberTable
-keepattributes Signature,InnerClasses,EnclosingMethod
-keepattributes *Annotation*

# Room entities and generated implementation are accessed reflectively by Room.
-keep class com.caiwuguan.data.db.entity.** { *; }
-keep class com.caiwuguan.data.db.dao.** { *; }
-keep class com.caiwuguan.data.db.database.AppDatabase_Impl { *; }

# kotlinx.serialization generated serializers.
-keep class com.caiwuguan.**$$serializer { *; }
-keepclassmembers class com.caiwuguan.** {
    kotlinx.serialization.KSerializer serializer(...);
}

# OkHttp/Okio platform optional classes.
-dontwarn okhttp3.internal.platform.**
-dontwarn org.bouncycastle.**
-dontwarn org.conscrypt.**
