# AniStream ProGuard rules
-keepattributes *Annotation*, Signature, InnerClasses, EnclosingMethod
-keepclassmembers class in.anistreamhindi.app.data.model.** { *; }
-dontwarn okhttp3.**
-dontwarn okio.**
