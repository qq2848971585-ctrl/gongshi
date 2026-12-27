-keep class cn.hgz.gongshi.glassnav.GlassNav { *; }
-keepclassmembers class * {
    @android.webkit.JavascriptInterface <methods>;
}
-dontwarn org.jetbrains.annotations.**
