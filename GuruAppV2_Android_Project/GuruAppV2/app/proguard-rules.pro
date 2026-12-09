# Keep Room entities and Gson backup models
-keep class com.guruapp.os.data.local.entities.** { *; }
-keep class com.guruapp.os.data.backup.** { *; }
-keep class com.guruapp.os.data.remote.** { *; }
-keepattributes Signature
-keepattributes *Annotation*
-dontwarn com.google.gson.**
