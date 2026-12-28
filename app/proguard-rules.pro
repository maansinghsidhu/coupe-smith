# Kotlinx Serialization
-keepattributes *Annotation*, InnerClasses, EnclosingMethod, Signature
-dontnote kotlinx.serialization.AnnotationsKt
-keepclassmembers class kotlinx.serialization.json.** { *** Companion; }
-keepclasseswithmembers class kotlinx.serialization.json.** { kotlinx.serialization.KSerializer serializer(...); }
-keep,includedescriptorclasses class com.northfield.coupesmith.**$$serializer { *; }
-keepclassmembers class com.northfield.coupesmith.** { *** Companion; }
-keepclasseswithmembers class com.northfield.coupesmith.** { kotlinx.serialization.KSerializer serializer(...); }
-keep class com.northfield.coupesmith.domain.model.** { *; }
-keep class com.northfield.coupesmith.domain.export.SharedSpecPayload { *; }
-keep class com.northfield.coupesmith.data.ai.** { *; }

# Room
-keep class * extends androidx.room.RoomDatabase { <init>(); }
-keep class * extends androidx.room.RoomDatabase$Callback { *; }
-keep class com.northfield.coupesmith.data.local.** { *; }

# Play Billing v8
-keep class com.android.billingclient.api.** { *; }

# Firebase AI Logic & Firestore
-keep class com.northfield.coupesmith.data.sync.** { *; }

# ViewModel constructors
-keepclassmembers class * extends androidx.lifecycle.ViewModel {
    <init>(...);
}
-keepclassmembers class * extends androidx.lifecycle.AndroidViewModel {
    <init>(...);
}
