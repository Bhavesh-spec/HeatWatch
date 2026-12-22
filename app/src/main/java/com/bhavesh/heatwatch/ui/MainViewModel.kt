package com.bhavesh.heatwatch.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bhavesh.heatwatch.domain.Reading
import com.bhavesh.heatwatch.domain.ReadingRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class UiState(
    val readings: List<Reading> = emptyList(),
    val loading: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class MainViewModel @Inject constructor(private val repo: ReadingRepository) : ViewModel() {
    private val status = MutableStateFlow(UiState())

    val state = combine(repo.readings, status) { readings, s -> s.copy(readings = readings) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UiState(loading = true))

    init { refresh() }

    fun refresh() {
        viewModelScope.launch {
            status.value = UiState(loading = true)
            val result = repo.refresh()
            status.value = UiState(
                error = if (result.isFailure) "Couldn't refresh. Showing saved data." else null
            )
        }
    }
}
