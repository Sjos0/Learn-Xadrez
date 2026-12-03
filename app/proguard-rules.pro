# Add project specific ProGuard rules here.
# By default, the flags in this file are appended to flags specified
# in ${sdk.dir}/tools/proguard/proguard-android-optimize.txt

# Strip verbose debug/info logging in release builds
-assumenosideeffects class android.util.Log {
    public static boolean isLoggable(java.lang.String, int);
    public static int v(...);
    public static int d(...);
    public static int i(...);
}

# Preserve JNI class and native method names for libstockfish.so
-keepclasseswithmembernames class * {
    native <methods>;
}
-keep class com.sjos.learnxadrez.data.engine.StockfishNativeBridge {
    *;
}
