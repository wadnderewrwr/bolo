package com.example.data.local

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

@Entity(tableName = "bakery_progress")
data class BakeryProgressEntity(
    @PrimaryKey val id: Int = 1,
    val coins: Int = 120,
    val xp: Int = 0,
    val level: Int = 1,
    val totalCakesDelivered: Int = 0,
    val currentStreak: Int = 0,
    val bestStreak: Int = 0,
    val ovenLevel: Int = 1,
    val mixerLevel: Int = 1,
    val displayLevel: Int = 1,
    val signLevel: Int = 1
)

@Entity(tableName = "unlocked_items")
data class UnlockedItemEntity(
    @PrimaryKey val itemId: String,
    val category: String
)

@Dao
interface BakeryDao {
    @Query("SELECT * FROM bakery_progress WHERE id = 1")
    fun observeProgress(): Flow<BakeryProgressEntity?>

    @Query("SELECT * FROM bakery_progress WHERE id = 1")
    suspend fun getProgressOnce(): BakeryProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProgress(entity: BakeryProgressEntity)

    @Query("SELECT itemId FROM unlocked_items")
    fun observeUnlockedIds(): Flow<List<String>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertUnlocked(items: List<UnlockedItemEntity>)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertUnlockedOne(item: UnlockedItemEntity)
}

@Database(
    entities = [BakeryProgressEntity::class, UnlockedItemEntity::class],
    version = 1,
    exportSchema = false
)
abstract class DoceFornoDatabase : RoomDatabase() {
    abstract fun bakeryDao(): BakeryDao

    companion object {
        @Volatile
        private var instance: DoceFornoDatabase? = null

        fun getInstance(context: Context): DoceFornoDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    DoceFornoDatabase::class.java,
                    "doce_forno.db"
                ).build().also { instance = it }
            }
        }
    }
}
