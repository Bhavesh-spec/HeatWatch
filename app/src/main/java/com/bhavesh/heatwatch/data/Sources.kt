package com.bhavesh.heatwatch.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow
import retrofit2.http.GET

data class ForecastDto(val hourly: HourlyDto)
data class HourlyDto(val time: List<String>, val temperature_2m: List<Double?>)

interface WeatherApi {
    @GET("v1/forecast?latitude=23.02&longitude=72.57&hourly=temperature_2m&forecast_days=2&timezone=auto")
    suspend fun forecast(): ForecastDto
}

@Entity(tableName = "readings")
data class ReadingEntity(@PrimaryKey val time: String, val celsius: Double)

@Dao
interface ReadingDao {
    @Query("SELECT * FROM readings ORDER BY time")
    fun observe(): Flow<List<ReadingEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(items: List<ReadingEntity>)

    @Query("DELETE FROM readings")
    suspend fun clear()

    @Transaction
    suspend fun replace(items: List<ReadingEntity>) {
        clear()
        insert(items)
    }
}

@Database(entities = [ReadingEntity::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun readingDao(): ReadingDao
}
