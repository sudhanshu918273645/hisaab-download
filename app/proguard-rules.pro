# Hisaab — R8 / ProGuard rules (V1)
#
# Kotlinx serialization: keep generated serializers for backup models.
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.**
-keepclassmembers class kotlinx.serialization.json.** { *** Companion; }
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep,includedescriptorclasses class com.hisaab.app.**$$serializer { *; }
-keepclassmembers class com.hisaab.app.** {
    *** Companion;
}
-keepclasseswithmembers class com.hisaab.app.** {
    kotlinx.serialization.KSerializer serializer(...);
}

# Room
-keep class * extends androidx.room.RoomDatabase
-dontwarn androidx.room.paging.**

# Hilt / Dagger generate their own rules via the plugin.
