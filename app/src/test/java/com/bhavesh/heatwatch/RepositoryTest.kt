package com.bhavesh.heatwatch

import com.bhavesh.heatwatch.data.*
import java.io.IOException
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Test

private class FakeDao : ReadingDao {
    val rows = MutableStateFlow(emptyList<ReadingEntity>())
    override fun observe() = rows
    override suspend fun insert(items: List<ReadingEntity>) { rows.value = rows.value + items }
    override suspend fun clear() { rows.value = emptyList() }
}

class RepositoryTest {
    @Test fun `success saves readings and skips nulls`() = runTest {
        val api = object : WeatherApi {
            override suspend fun forecast() =
                ForecastDto(HourlyDto(listOf("t1", "t2"), listOf(36.0, null)))
        }
        val repo = OfflineFirstRepository(api, FakeDao())
        assertTrue(repo.refresh().isSuccess)
        val readings = repo.readings.first()
        assertEquals(1, readings.size)
        assertTrue(readings[0].isHot)
    }

    @Test fun `network failure keeps cache`() = runTest {
        val api = object : WeatherApi {
            override suspend fun forecast(): ForecastDto = throw IOException()
        }
        val dao = FakeDao().apply { insert(listOf(ReadingEntity("old", 20.0))) }
        val repo = OfflineFirstRepository(api, dao)
        assertTrue(repo.refresh().isFailure)
        assertEquals("old", repo.readings.first().single().time)
    }
}
