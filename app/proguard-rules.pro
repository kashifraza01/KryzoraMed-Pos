# ========================= KryzoraMedPOS ProGuard Rules =========================

# ==================== Room Database ====================
# Keep all Room entities (data models)
-keep class com.pos.premium.data.model.** { *; }

# Keep all DAOs — Room generates implementations at compile time
-keep class com.pos.premium.data.db.** { *; }

# Room generated code
-keep class * extends androidx.room.RoomDatabase { *; }
-keep @androidx.room.Entity class * { *; }
-keep @androidx.room.Dao class * { *; }
-dontwarn androidx.room.paging.**

# ==================== Gson ====================
-keepattributes Signature
-keepattributes *Annotation*
-keep class com.google.gson.** { *; }
-keep class * implements com.google.gson.TypeAdapterFactory
-keep class * implements com.google.gson.JsonSerializer
-keep class * implements com.google.gson.JsonDeserializer
-dontwarn sun.misc.**

# ==================== javax.annotation (okio dependency) ====================
-dontwarn javax.annotation.Nullable
-dontwarn javax.annotation.**

# ==================== MPAndroidChart ====================
-keep class com.github.mikephil.charting.** { *; }
-dontwarn com.github.mikephil.charting.**

# ==================== Bluetooth Printer ====================
-keep class com.pos.premium.printer.** { *; }

# ==================== Lottie ====================
-dontwarn com.airbnb.lottie.**
-keep class com.airbnb.lottie.** { *; }

# ==================== AndroidX / Material ====================
-keep class com.google.android.material.** { *; }
-dontwarn com.google.android.material.**
-keep class androidx.** { *; }
-dontwarn androidx.**

# ==================== General ====================
# Keep Application class
-keep class com.pos.premium.POSApplication { *; }

# Keep utils (referenced by reflection or dynamic access)
-keep class com.pos.premium.utils.** { *; }

# Prevent stripping of lambda callbacks
-keepclassmembers class ** {
    void onSuccess(***);
    void onError(***);
    void onConnected(***);
    void onDisconnected();
    void onDeviceFound(***);
    void onDiscoveryStarted();
    void onDiscoveryFinished(***);
}

# Keep enums
-keepclassmembers enum * { *; }

# Keep Parcelable implementations
-keepclassmembers class * implements android.os.Parcelable {
    static ** CREATOR;
}

# Remove logging in release builds
-assumenosideeffects class android.util.Log {
    public static *** d(...);
    public static *** v(...);
    public static *** i(...);
}
