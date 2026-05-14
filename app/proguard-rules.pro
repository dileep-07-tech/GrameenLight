# Add project specific ProGuard rules here.
# By default, the flags in this file are appended to flags specified
# in the Android SDK default proguard file.
# You can edit the include path and order by changing the proguardFiles
# directive in build.gradle.

# Keep Room entities
-keep class com.grameenlight.data.local.entity.** { *; }
