package com.bhavesh.heatwatch.domain

import kotlinx.coroutines.flow.Flow

data class Reading(val time: String, val celsius: Double) {
    val isHot get() = celsius >= HOT_LIMIT
    companion object { const val HOT_LIMIT = 35.0 }
}

interface ReadingRepository {
    val readings: Flow<List<Reading>>
    suspend fun refresh(): Result<Unit>
}
