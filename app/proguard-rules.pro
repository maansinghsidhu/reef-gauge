# R8 / ProGuard keep rules for ReefGauge (io.appfactory.reefgauge)
-keepattributes *Annotation*, Signature, InnerClasses, EnclosingMethod
-dontwarn kotlin.annotations.jvm.**

# kotlinx.serialization
-keepattributes RuntimeVisibleAnnotations,AnnotationDefault
-dontwarn kotlinx.serialization.**
-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep,includedescriptorclasses class io.appfactory.reefgauge.**.**$$serializer { *; }
-keepclassmembers class io.appfactory.reefgauge.**.** {
    *** Companion;
}
-keepclasseswithmembers class io.appfactory.reefgauge.**.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-if @kotlinx.serialization.Serializable class **
-keepclassmembers class <1> {
    static <1>$Companion Companion;
}
-keep class io.appfactory.reefgauge.domain.model.** { *; }

# Room database, entities, DAOs, and generated implementations
-keep class * extends androidx.room.RoomDatabase
-keep class * extends androidx.room.RoomOpenHelper
-keep @androidx.room.Entity class * { *; }
-keep @androidx.room.Dao class * { *; }
-keep class io.appfactory.reefgauge.data.local.**_Impl { *; }
-keep class io.appfactory.reefgauge.data.local.**_Impl$* { *; }

# Glance Widgets & BroadcastReceivers
-keep class * extends androidx.glance.appwidget.GlanceAppWidgetReceiver { *; }
-keep class * extends androidx.glance.appwidget.GlanceAppWidget { *; }
-keep class io.appfactory.reefgauge.platform.TankHealthWidgetReceiver { *; }
-keep class io.appfactory.reefgauge.platform.TankHealthWidget { *; }
-keep class io.appfactory.reefgauge.platform.MaintenanceActionReceiver { *; }

# Coroutines & Play Firebase optional classes
-dontwarn kotlinx.coroutines.debug.**
-dontwarn com.google.firebase.**
-dontwarn com.google.android.gms.**
-dontwarn io.grpc.**
-dontwarn javax.annotation.**
