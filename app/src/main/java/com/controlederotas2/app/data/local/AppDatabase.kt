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
import androidx.room.Transaction
import androidx.room.RoomDatabase
import androidx.room.Update
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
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

@Entity(tableName = "billing_records")
data class BillingEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val date: String,
    val kilometers: Double,
    val stops: Int,
    val total: Double,
    val domFeriado: Double?,
    val incentive: Double?,
    val routeNumber: String?,
    val portalHandle: Long? = null,
    val situacao: String? = null,
    val quinzena: String? = null,
    val operacao: String? = null,
    val tipoViagem: String? = null,
    val apuradoEm: String? = null
)

@Dao
interface TripDao {
    @Query("SELECT * FROM trips ORDER BY date DESC, id DESC")
    fun observeTrips(): Flow<List<TripEntity>>

    @Insert
    suspend fun insertTrip(trip: TripEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTrip(trip: TripEntity): Long

    @Update
    suspend fun updateTrip(trip: TripEntity): Int

    @Query("DELETE FROM trips WHERE id = :id")
    suspend fun deleteTrip(id: Long): Int

    @Query("SELECT * FROM trips WHERE remoteId = :remoteId LIMIT 1")
    suspend fun findTripByRemoteId(remoteId: Long): TripEntity?

    @Query("SELECT * FROM drafts WHERE id = 1")
    fun observeDraft(): Flow<DraftEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveDraft(draft: DraftEntity)

    @Query("DELETE FROM drafts WHERE id = 1")
    suspend fun clearDraft()

    @Query("SELECT * FROM billing_records ORDER BY date DESC, id DESC")
    fun observeBilling(): Flow<List<BillingEntity>>

    @Query("SELECT * FROM billing_records")
    suspend fun getBillingSnapshot(): List<BillingEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertBilling(records: List<BillingEntity>)

    @Query("DELETE FROM billing_records WHERE id IN (:ids)")
    suspend fun deleteBillingByIds(ids: List<Long>)

    @Transaction
    suspend fun applyBillingPlan(
        upserts: List<BillingEntity>,
        deleteIds: List<Long>
    ) {
        if (upserts.isNotEmpty()) {
            upsertBilling(upserts)
        }
        if (deleteIds.isNotEmpty()) {
            deleteBillingByIds(deleteIds)
        }
    }
}

@Database(
    entities = [TripEntity::class, DraftEntity::class, BillingEntity::class],
    version = 3,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun tripDao(): TripDao

    companion object {
        @Volatile
        private var instance: AppDatabase? = null

        private val migration1To2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `billing_records` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `date` TEXT NOT NULL,
                        `kilometers` REAL NOT NULL,
                        `stops` INTEGER NOT NULL,
                        `total` REAL NOT NULL,
                        `domFeriado` REAL,
                        `incentive` REAL,
                        `routeNumber` TEXT
                    )
                    """.trimIndent()
                )
            }
        }

        private val migration2To3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE billing_records ADD COLUMN portalHandle INTEGER")
                db.execSQL("ALTER TABLE billing_records ADD COLUMN situacao TEXT")
                db.execSQL("ALTER TABLE billing_records ADD COLUMN quinzena TEXT")
                db.execSQL("ALTER TABLE billing_records ADD COLUMN operacao TEXT")
                db.execSQL("ALTER TABLE billing_records ADD COLUMN tipoViagem TEXT")
                db.execSQL("ALTER TABLE billing_records ADD COLUMN apuradoEm TEXT")
            }
        }

        fun getInstance(context: Context): AppDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "controle-de-rotas.db"
                )
                    .addMigrations(migration1To2, migration2To3)
                    .build()
                    .also { instance = it }
            }
    }
}
