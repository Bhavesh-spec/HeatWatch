package com.bhavesh.heatwatch.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                val state by viewModel.state.collectAsStateWithLifecycle()
                Dashboard(state, viewModel::refresh)
            }
        }
    }
}

@androidx.compose.runtime.Composable
fun Dashboard(state: UiState, onRefresh: () -> Unit) {
    Surface(Modifier.fillMaxSize()) {
        Column(Modifier.safeDrawingPadding().padding(16.dp)) {
            Text("HeatWatch · Ahmedabad", style = MaterialTheme.typography.headlineSmall)
            Text("${state.readings.count { it.isHot }} hours at 35 °C or above")
            Button(onClick = onRefresh, enabled = !state.loading) { Text("Refresh") }
            if (state.loading) LinearProgressIndicator(Modifier.fillMaxWidth())
            state.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            if (state.readings.isEmpty() && !state.loading) Text("No data yet. Connect and refresh.")
            LazyColumn {
                items(state.readings, key = { it.time }) { r ->
                    ListItem(
                        headlineContent = { Text("${r.celsius} °C" + if (r.isHot) "  • HOT" else "") },
                        supportingContent = { Text(r.time.replace('T', ' ')) }
                    )
                }
            }
        }
    }
}
