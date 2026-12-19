# Preserve kotlinx.serialization models & generated serializers for local offline JSON state
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt

-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}

-keep,includedescriptorclasses class com.freetime.app.veri.**$$serializer { *; }
-keepclassmembers class com.freetime.app.veri.** {
    *** Companion;
}
-keepclasseswithmembers class com.freetime.app.veri.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep enum com.freetime.app.veri.** { *; }
