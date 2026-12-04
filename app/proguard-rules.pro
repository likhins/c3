# ViewModels are created reflectively by lifecycle's factories.
-keep class * extends androidx.lifecycle.ViewModel { <init>(...); }
-keep class * extends androidx.lifecycle.AndroidViewModel { <init>(android.app.Application); }
# Room database implementations are looked up by name.
-keep class * extends androidx.room.RoomDatabase
-dontwarn androidx.room.paging.**
