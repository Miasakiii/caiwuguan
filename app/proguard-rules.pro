# ProGuard rules for caiwuguan
-keepattributes *Annotation*
-keepattributes SourceFile,LineNumberTable
-keep class com.caiwuguan.** { *; }

# Lottie: keep animation JSON and composition classes
-keep class com.airbnb.lottie.** { *; }
-keepclassmembers class * {
    @com.airbnb.lottie.annotation.LottieComposition *;
}
-dontwarn com.airbnb.lottie.**
