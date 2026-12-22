package com.bhavesh.heatwatch.data

import com.bhavesh.heatwatch.domain.Reading
import com.bhavesh.heatwatch.domain.ReadingRepository
import javax.inject.Inject
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.flow.map

class OfflineFirstRepository @Inject constructor(
    private val api: WeatherApi,
    private val dao: ReadingDao
) : ReadingRepository {
    // Room is the single source of truth: the UI never reads the network directly.
    override val readings = dao.observe().map { list -> list.map { Reading(it.time, it.celsius) } }

    override suspend fun refresh(): Result<Unit> = try {
        val h = api.forecast().hourly
        val items = h.time.zip(h.temperature_2m).mapNotNull { (time, temp) ->
            temp?.let { ReadingEntity(time, it) }
        }
        dao.replace(items)
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e) // cached rows stay untouched
    }
}
