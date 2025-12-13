####################################
# 基础配置
####################################
-optimizationpasses 5
-ignorewarnings
-verbose

# 允许混淆（非常重要）
-dontusemixedcaseclassnames
-dontskipnonpubliclibraryclasses

# 优化控制（避免激进优化导致问题）
-optimizations !code/simplification/arithmetic,!field/*,!class/merging/*

####################################
# 保留调试 & 注解信息（必要）
####################################
-keepattributes Signature, *Annotation*, InnerClasses, SourceFile, LineNumberTable
-renamesourcefileattribute SourceFile

####################################
# Android 组件（允许类名混淆）
####################################
-keepclassmembers class * extends android.app.Activity {
    <init>(...);
}
-keepclassmembers class * extends android.app.Service {
    <init>(...);
}
-keepclassmembers class * extends android.content.BroadcastReceiver {
    <init>(...);
}
-keepclassmembers class * extends android.content.ContentProvider {
    <init>(...);
}
-keepclassmembers class * extends android.app.Application {
    <init>(...);
}

####################################
# View 反射 & XML onClick
####################################
-keepclassmembers class * extends android.app.Activity {
    public void *(android.view.View);
}

-keep public class * extends android.view.View {
    public <init>(android.content.Context);
    public <init>(android.content.Context, android.util.AttributeSet);
    public <init>(android.content.Context, android.util.AttributeSet, int);
    public void set*(...);
}

####################################
# Parcelable / Enum
####################################
-keepclassmembers class * implements android.os.Parcelable {
    public static final android.os.Parcelable$Creator *;
}

-keepclassmembers enum * {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}

####################################
# R 文件
####################################
-keepclasseswithmembers class **.R$* {
    public static <fields>;
}

####################################
# WebView / JS Interface
####################################
-keepattributes JavascriptInterface
-keepclassmembers class * {
    @android.webkit.JavascriptInterface <methods>;
}

-keepclassmembers class * extends android.webkit.WebViewClient {
    public void *(android.webkit.WebView, java.lang.String, android.graphics.Bitmap);
    public void *(android.webkit.WebView, java.lang.String);
    public boolean *(android.webkit.WebView, java.lang.String);
}

####################################
# 日志移除（Release 生效）
####################################
-assumenosideeffects class android.util.Log {
    public static boolean isLoggable(java.lang.String, int);
    public static int d(...);
    public static int i(...);
    public static int v(...);
    public static int w(...);
}

####################################
# Mozilla Rhino（JS 引擎）
####################################
-keep class org.mozilla.javascript.** { *; }
-keep class org.mozilla.classfile.ClassFileWriter
-dontwarn org.mozilla.javascript.**

####################################
# ExoPlayer
####################################
-keep class com.google.android.exoplayer2.** { *; }

####################################
# LitePal
####################################
-keep class org.litepal.** { *; }
-keep class * extends org.litepal.crud.DataSupport { *; }
-keep class * extends org.litepal.crud.LitePalSupport { *; }

####################################
# IcePick
####################################
-dontwarn icepick.**
-keep class icepick.** { *; }
-keep class **$$Icepick { *; }
-keepclasseswithmembernames class * {
    @icepick.* <fields>;
}
-keepnames class * { @icepick.State *; }

####################################
# Glide
####################################
-keep public class * implements com.bumptech.glide.module.GlideModule
-keep class * extends com.bumptech.glide.module.AppGlideModule {
    <init>(...);
}
-keep public enum com.bumptech.glide.load.ImageHeaderParser$** {
    **[] $VALUES;
    public *;
}

####################################
# OkHttp / Okio
####################################
-dontwarn okhttp3.**
-dontwarn okio.**
-dontwarn javax.annotation.**
-keepnames class okhttp3.internal.publicsuffix.PublicSuffixDatabase

####################################
# Google Ads / AdMob
####################################
-keep class com.google.android.gms.ads.** { *; }
-dontwarn com.google.android.gms.ads.**

####################################
# IronSource
####################################
-keep class com.ironsource.** { *; }
-dontwarn com.ironsource.**

####################################
# InMobi
####################################
-keep class com.inmobi.** { *; }
-dontwarn com.inmobi.**

####################################
# Mintegral / MBridge
####################################
-keep class com.mbridge.** { *; }
-keep interface com.mbridge.** { *; }
-dontwarn com.mbridge.**
-keep class **.R$* { public static final int mbridge*; }

####################################
# Picasso
####################################
-keep class com.squareup.picasso.** { *; }
-dontwarn com.squareup.picasso.**
-dontwarn com.squareup.okhttp.**

####################################
# Moat / IAB
####################################
-keep class com.moat.** { *; }
-dontwarn com.moat.**
-keep class com.iab.** { *; }
-dontwarn com.iab.**

####################################
# AndroidX（必要保留）
####################################
-keep class androidx.core.content.FileProvider { *; }
-keep class androidx.fragment.app.Fragment { *; }
-keep class androidx.recyclerview.** { *; }
-keep class androidx.appcompat.widget.AppCompatImageView { *; }

####################################
# Native 方法
####################################
-keepclasseswithmembers,allowshrinking class * {
    native <methods>;
}

####################################
# 你自己的业务模型（防止被裁剪）
####################################
-keep class com.clean.securitymaster.securitylock.model.** { *; }

####################################
# 系统 Package（防止反射问题）
####################################
-keep class android.content.pm.** { *; }
