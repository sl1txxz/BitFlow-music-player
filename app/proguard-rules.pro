# BitFlow ProGuard rules
-keepattributes *Annotation*

# jaudiotagger (used by TagWriter adapted from Retro Music Player)
-keep class org.jaudiotagger.** { *; }
-dontwarn org.jaudiotagger.**
-dontwarn java.awt.**
-dontwarn javax.imageio.**
