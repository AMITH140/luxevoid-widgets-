# Keep widget providers, update receivers, and the notification listener so R8
# cannot strip the components the launcher and system bind to.
-keep class * extends android.appwidget.AppWidgetProvider { *; }
-keep class * extends android.content.BroadcastReceiver { *; }
-keep class * extends android.service.notification.NotificationListenerService { *; }
-keep class * extends androidx.work.Worker { *; }
-keep class * extends androidx.work.CoroutineWorker { *; }
-keep class com.example.widget.** { *; }
-keep class com.example.service.** { *; }
-keep class com.example.LuxeWidgetsApp { *; }

-keepclassmembers class * extends android.appwidget.AppWidgetProvider {
    public <init>();
}

-dontwarn okhttp3.**
-dontwarn okio.**
