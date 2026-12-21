# Preserve WorkManager CoroutineWorker subclasses instantiated via reflection
-keep class com.nationaldaytracker.app.notifications.DailyReminderWorker { *; }
-keep class * extends androidx.work.ListenableWorker {
    public <init>(android.content.Context, androidx.work.WorkerParameters);
}

# Preserve annotations
-keepattributes *Annotation*
