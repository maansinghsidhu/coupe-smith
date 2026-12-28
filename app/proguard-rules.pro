# Kotlinx Serialization
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt
-keepclassmembers class kotlinx.serialization.json.** { *** Companion; }
-keepclasseswithmembers class kotlinx.serialization.json.** { kotlinx.serialization.KSerializer serializer(...); }
-keep,includedescriptorclasses class com.northfield.coupesmith.**$$serializer { *; }
-keepclassmembers class com.northfield.coupesmith.** { *** Companion; }
-keepclasseswithmembers class com.northfield.coupesmith.** { kotlinx.serialization.KSerializer serializer(...); }

# Room
-keep class * extends androidx.room.RoomDatabase { <init>(); }
-keep class * extends androidx.room.RoomDatabase$Callback { *; }
-keepclassmembers class com.northfield.coupesmith.data.local.** { <init>(...); }

# Play Billing v8
-keep class com.android.billingclient.api.** { *; }

# Firebase AI Logic & Firestore
-keepattributes Signature
-keepclassmembers class com.northfield.coupesmith.data.sync.** { *; }
-keepclassmembers class com.northfield.coupesmith.data.ai.** { *; }

# ViewModel constructors
-keepclassmembers class * extends androidx.lifecycle.ViewModel {
    <init>(...);
}
-keepclassmembers class * extends androidx.lifecycle.AndroidViewModel {
    <init>(...);
}
