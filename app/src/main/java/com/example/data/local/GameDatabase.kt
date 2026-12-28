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
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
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
    val signLevel: Int = 1,
    val musicEnabled: Boolean = true,
    val sfxEnabled: Boolean = true,
    val musicVolume: Float = 0.35f,
    val sfxVolume: Float = 0.80f,
    val reduceAnimations: Boolean = false,
    val activeEventId: String = "event_chocolate",
    val selectedThemeId: String = "theme_morning"
)

@Entity(tableName = "unlocked_items")
data class UnlockedItemEntity(
    @PrimaryKey val itemId: String,
    val category: String
)

@Entity(tableName = "challenge_progress")
data class ChallengeProgressEntity(
    @PrimaryKey val challengeId: String,
    val periodKey: String,
    val progress: Int,
    val claimed: Boolean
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

    @Query("SELECT * FROM challenge_progress")
    fun observeChallenges(): Flow<List<ChallengeProgressEntity>>

    @Query("SELECT * FROM challenge_progress WHERE challengeId = :id")
    suspend fun getChallengeOnce(id: String): ChallengeProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertChallenge(entity: ChallengeProgressEntity)
}

@Database(
    entities = [
        BakeryProgressEntity::class,
        UnlockedItemEntity::class,
        ChallengeProgressEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class DoceFornoDatabase : RoomDatabase() {
    abstract fun bakeryDao(): BakeryDao

    companion object {
        @Volatile
        private var instance: DoceFornoDatabase? = null

        // Safe migration preserving all v1 coins, level, upgrades, and unlocked items
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE bakery_progress ADD COLUMN musicEnabled INTEGER NOT NULL DEFAULT 1")
                db.execSQL("ALTER TABLE bakery_progress ADD COLUMN sfxEnabled INTEGER NOT NULL DEFAULT 1")
                db.execSQL("ALTER TABLE bakery_progress ADD COLUMN musicVolume REAL NOT NULL DEFAULT 0.35")
                db.execSQL("ALTER TABLE bakery_progress ADD COLUMN sfxVolume REAL NOT NULL DEFAULT 0.80")
                db.execSQL("ALTER TABLE bakery_progress ADD COLUMN reduceAnimations INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE bakery_progress ADD COLUMN activeEventId TEXT NOT NULL DEFAULT 'event_chocolate'")
                db.execSQL("ALTER TABLE bakery_progress ADD COLUMN selectedThemeId TEXT NOT NULL DEFAULT 'theme_morning'")
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS challenge_progress (
                        challengeId TEXT NOT NULL PRIMARY KEY,
                        periodKey TEXT NOT NULL,
                        progress INTEGER NOT NULL,
                        claimed INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        fun getInstance(context: Context): DoceFornoDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    DoceFornoDatabase::class.java,
                    "doce_forno.db"
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                    .also { instance = it }
            }
        }
    }
}
