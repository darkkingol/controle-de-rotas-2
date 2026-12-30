package com.controlederotas2.app.data.local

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
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "trips")
data class TripEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val remoteId: Long? = null,
    val date: String,
    val city: String,
    val kilometers: Int,
    val stops: Int,
    val gasolineCost: Double,
    val otherCost: Double,
    val holidayBonus: Double?,
    val printOne: String?,
    val printTwo: String?,
    val printThree: String?
)

@Entity(tableName = "drafts")
data class DraftEntity(
    @PrimaryKey val id: Int = 1,
    val date: String,
    val city: String,
    val kilometers: String,
    val stops: String,
    val gasoline: String,
    val otherCost: String,
    val holidayBonus: String,
    val printOne: String?,
    val printTwo: String?,
    val printThree: String?
)

@Dao
interface TripDao {
    @Query("SELECT * FROM trips ORDER BY date DESC, id DESC")
    fun observeTrips(): Flow<List<TripEntity>>

    @Insert
    suspend fun insertTrip(trip: TripEntity): Long

    @Update
    suspend fun updateTrip(trip: TripEntity): Int

    @Query("DELETE FROM trips WHERE id = :id")
    suspend fun deleteTrip(id: Long): Int

    @Query("SELECT * FROM drafts WHERE id = 1")
    fun observeDraft(): Flow<DraftEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveDraft(draft: DraftEntity)

    @Query("DELETE FROM drafts WHERE id = 1")
    suspend fun clearDraft()
}

@Database(entities = [TripEntity::class, DraftEntity::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun tripDao(): TripDao

    companion object {
        @Volatile
        private var instance: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "controle-de-rotas.db"
                ).build().also { instance = it }
            }
    }
}
