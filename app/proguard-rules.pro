# Room & Kotlin Coroutines
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class *
-dontwarn androidx.room.paging.**

# Keep BroadcastReceivers and WorkManager workers
-keep public class * extends android.content.BroadcastReceiver
-keep public class * extends androidx.work.CoroutineWorker
