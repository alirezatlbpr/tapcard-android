# Keep kotlinx.serialization generated serializers if release minify is ever enabled.
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.**
-keepclassmembers class com.tapcard.app.data.** {
    *** Companion;
}
-keepclasseswithmembers class com.tapcard.app.data.** {
    kotlinx.serialization.KSerializer serializer(...);
}
