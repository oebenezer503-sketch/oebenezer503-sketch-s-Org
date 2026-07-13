package com.example.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "favorite_places")
data class FavoritePlace(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val label: String, // e.g. "Home", "Work", "School", "Gym"
    val stationName: String,
    val cityName: String,
    val iconEmoji: String = "📍"
)

@Entity(tableName = "trip_history")
data class TripHistory(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val fromStation: String,
    val toStation: String,
    val cityName: String,
    val transportType: String,
    val fareGhs: Double,
    val travelTimeMinutes: Int,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "transit_notifications")
data class TransitNotification(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val message: String,
    val timestamp: Long = System.currentTimeMillis(),
    val isRead: Boolean = false
)

@Dao
interface TransitDao {
    // Favorites
    @Query("SELECT * FROM favorite_places ORDER BY label ASC")
    fun getFavoritesFlow(): Flow<List<FavoritePlace>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFavorite(favorite: FavoritePlace)

    @Query("DELETE FROM favorite_places WHERE id = :id")
    suspend fun deleteFavoriteById(id: Int)

    // Trip History
    @Query("SELECT * FROM trip_history ORDER BY timestamp DESC")
    fun getTripHistoryFlow(): Flow<List<TripHistory>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTripHistory(history: TripHistory)

    @Query("DELETE FROM trip_history")
    suspend fun clearTripHistory()

    // Notifications
    @Query("SELECT * FROM transit_notifications ORDER BY timestamp DESC")
    fun getNotificationsFlow(): Flow<List<TransitNotification>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotification(notification: TransitNotification)

    @Query("UPDATE transit_notifications SET isRead = 1 WHERE id = :id")
    suspend fun markNotificationAsRead(id: Int)

    @Query("DELETE FROM transit_notifications")
    suspend fun clearNotifications()
}

@Database(entities = [FavoritePlace::class, TripHistory::class, TransitNotification::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun transitDao(): TransitDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "elite_drive_db"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}

class TransitRepository(private val transitDao: TransitDao) {
    val favoritePlaces: Flow<List<FavoritePlace>> = transitDao.getFavoritesFlow()
    val tripHistory: Flow<List<TripHistory>> = transitDao.getTripHistoryFlow()
    val notifications: Flow<List<TransitNotification>> = transitDao.getNotificationsFlow()

    suspend fun addFavorite(favorite: FavoritePlace) {
        transitDao.insertFavorite(favorite)
    }

    suspend fun removeFavorite(id: Int) {
        transitDao.deleteFavoriteById(id)
    }

    suspend fun addTripHistory(history: TripHistory) {
        transitDao.insertTripHistory(history)
    }

    suspend fun clearHistory() {
        transitDao.clearTripHistory()
    }

    suspend fun addNotification(notification: TransitNotification) {
        transitDao.insertNotification(notification)
    }

    suspend fun markNotificationRead(id: Int) {
        transitDao.markNotificationAsRead(id)
    }

    suspend fun clearAllNotifications() {
        transitDao.clearNotifications()
    }
}
