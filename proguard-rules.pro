# Aggressive R8 configuration for the unsigned release build.
# The AOSP compatibility rules live in proguard.flags and are applied as well.

# Full optimisation and aggressive obfuscation/repackaging.
-optimizationpasses 5
-allowaccessmodification
-overloadaggressively
-mergeinterfacesaggressively
-repackageclasses 'a'

# Hidden/platform-only APIs referenced by AOSP libraries. They exist on the
# Android 16 runtime but are intentionally absent from the public SDK stubs.
-dontwarn android.compat.annotation.UnsupportedAppUsage
-dontwarn android.provider.DeviceConfig$OnPropertiesChangedListener
-dontwarn android.util.StatsEvent
-dontwarn android.util.StatsEvent$Builder
-dontwarn dalvik.system.CloseGuard

# Protobuf (lite and nano) messages access their fields reflectively by name
# (e.g. LauncherAtom$WorkspaceContainer.pageIndex_). Without these keeps R8
# strips the unused-looking fields and the launcher crashes on first launch
# event. Keep class and member names for every generated message type.
-keep class * extends com.google.protobuf.GeneratedMessageLite { *; }
-keep class * extends com.google.protobuf.nano.MessageNano { *; }
-keep class com.android.launcher3.logger.** { *; }
-keep class com.android.launcher3.tracing.** { *; }
-keep class com.android.launcher3.userevent.nano.** { *; }
-keep class com.android.launcher3.model.nano.** { *; }
-dontwarn com.google.protobuf.**

# Keep the metadata R8/reflection-based frameworks need at runtime.
-keepattributes Signature,InnerClasses,EnclosingMethod,AnnotationDefault
-keepattributes *Annotation*
-keepattributes SourceFile,LineNumberTable

# Standard Android keeps.
-keepclasseswithmembernames class * {
    native <methods>;
}
-keepclassmembers enum * {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}
-keep class * extends android.app.Service { *; }
-keep class * extends android.content.BroadcastReceiver { *; }
-keep class * extends android.content.ContentProvider { *; }
-keep class * extends android.app.Activity { *; }

# Launcher3 reflection/customization entry points.
-keep class com.android.launcher3.Flags { *; }
-keep class com.android.launcher3.LauncherAppComponent { *; }
-keep class com.android.launcher3.dagger.** { *; }
-keep class ** implements com.android.launcher3.util.ResourceBasedOverride {
    public <init>(...);
}
-keep class com.android.launcher3.widget.custom.** { *; }
-keep class com.android.launcher3.compose.** { *; }

# Strip verbose logging in release for a smaller APK.
-assumenosideeffects class android.util.Log {
    public static int v(...);
    public static int d(...);
    public static int i(...);
}
-assumenosideeffects class kotlin.jvm.internal.Intrinsics {
    public static void checkExpressionValueIsNotNull(...);
    public static void checkNotNullExpressionValue(...);
    public static void checkParameterIsNotNull(...);
    public static void checkReturnedValueIsNotNull(...);
    public static void checkFieldIsNotNull(...);
    public static void checkNotNull(...);
    public static void checkNotNullParameter(...);
}
