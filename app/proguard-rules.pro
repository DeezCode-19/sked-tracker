# Keep Room database, entities, DAOs, and projection data classes
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class *
-keep class com.upnext.app.data.** { *; }

# Keep Android AppWidgetProviders and BroadcastReceivers referenced from AndroidManifest.xml
-keep class com.upnext.app.widgets.** { *; }
-keep class com.upnext.app.notifications.** { *; }

-dontwarn com.google.mlkit.**
-dontwarn com.google.android.gms.**
