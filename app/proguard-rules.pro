# YieldHawk ProGuard & R8 Full-Mode Rules

# Keep Kotlinx Serialization models & serializers
-keepattributes *Annotation*,InnerClasses,Signature
-keep class com.northfield.yieldhawk.domain.model.** { *; }
-keep class com.northfield.yieldhawk.data.export.** { *; }
-keepclassmembers class com.northfield.yieldhawk.**$$serializer { *; }
-keepclassmembers class com.northfield.yieldhawk.** {
    *** Companion;
}

# Room Database & Entities (prevent constructor stripping in R8 full mode)
-keep class * extends androidx.room.RoomDatabase { <init>(); }
-keep @androidx.room.Entity class * { *; }
-keep @androidx.room.Dao class * { *; }
-keepclassmembers class * extends androidx.room.RoomDatabase {
    void <init>(...);
}

# Google Play Billing Library v8
-keep class com.android.billingclient.api.** { *; }
-dontwarn com.android.billingclient.api.**

# Firebase AI Logic, Auth & Firestore
-keepattributes Exceptions,InnerClasses,Signature,Deprecated,SourceFile,LineNumberTable,EnclosingMethod
-keep class com.google.firebase.ai.** { *; }
-keep class com.google.firebase.auth.** { *; }
-keep class com.google.firebase.firestore.** { *; }
-dontwarn com.google.firebase.**

# Credential Manager & Google ID
-keep class androidx.credentials.** { *; }
-keep class com.google.android.libraries.identity.googleid.** { *; }

# Jetpack Glance Widgets
-keep class com.northfield.yieldhawk.widget.** { *; }
-keep class androidx.glance.** { *; }

# AndroidViewModel constructors
-keepclassmembers class * extends androidx.lifecycle.AndroidViewModel {
    <init>(android.app.Application, ...);
}
