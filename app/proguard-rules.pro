# Add project specific ProGuard rules here.
# You can control the set of applied configuration files using the
# proguardFiles setting in build.gradle.
#
# For more details, see
#   http://developer.android.com/guide/developing/tools/proguard.html

# If your project uses WebView with JS, uncomment the following
# and specify the fully qualified class name to the JavaScript interface
# class:
#-keepclassmembers class fqcn.of.javascript.interface.for.webview {
#   public *;
#}

# Uncomment this to preserve the line number information for
# debugging stack traces.
#-keepattributes SourceFile,LineNumberTable

# If you keep the line number information, uncomment this to
# hide the original source file name.
#-renamesourcefileattribute SourceFile

# Retrofit: HTTP 애노테이션/파라미터 애노테이션 보존
-keepattributes Signature, InnerClasses, EnclosingMethod, RuntimeVisibleAnnotations, RuntimeVisibleParameterAnnotations
-keep,allowobfuscation interface * { @retrofit2.http.* <methods>; }
-dontwarn retrofit2.**
-dontwarn okio.**
-dontwarn okhttp3.**

# kotlinx.serialization: @Serializable 클래스/생성된 serializer 보존
-keep @kotlinx.serialization.Serializable class * { *; }
-keepclassmembers class **$$serializer { *; }
-dontwarn kotlinx.serialization.**

# Dagger/Hilt AssistedInject: 생성자 보존 (Worker 등)
-keepclasseswithmembers class * {
    @dagger.assisted.AssistedInject <init>(...);
}

# WorkManager: 기본적으로 룰 포함되지만 경고 억제
-dontwarn androidx.work.**