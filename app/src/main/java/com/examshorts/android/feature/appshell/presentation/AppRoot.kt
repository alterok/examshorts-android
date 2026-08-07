package com.examshorts.android.feature.appshell.presentation

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.window.DialogProperties
import androidx.hilt.navigation.compose.hiltViewModel
import com.examshorts.android.feature.remoteconfig.domain.model.AlertType
import com.examshorts.android.core.model.isEmpty
import com.examshorts.android.core.ui.components.states.LoadingState
import com.examshorts.android.feature.filter.presentation.FilterViewModel
import com.examshorts.android.feature.remoteconfig.presentation.RemoteConfigUiEvent
import com.examshorts.android.feature.remoteconfig.presentation.RemoteConfigEffect
import com.examshorts.android.feature.remoteconfig.presentation.RemoteConfigViewModel
import androidx.core.net.toUri

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun AppRoot(
    remoteConfigViewModel: RemoteConfigViewModel = hiltViewModel(),
    filterViewModel: FilterViewModel = hiltViewModel()
) {
    val snackbarHostState = remember { SnackbarHostState() }

    val state by remoteConfigViewModel.uiState.collectAsState()
    var showUpdateDialog by remember { mutableStateOf(false) }

    val filterState by filterViewModel.uiState.collectAsState()

    val hasAnySelection = !filterState.selectedFilters.isEmpty()

    LaunchedEffect(Unit) {
        remoteConfigViewModel.onEvent(RemoteConfigUiEvent.Fetch(2))
    }

    LaunchedEffect(Unit) {
        remoteConfigViewModel.effects.collect { effect ->
            when (effect) {

                is RemoteConfigEffect.ShowError -> {
//                    snackbarHostState.showSnackbar(effect.message)
                }

                is RemoteConfigEffect.ShowDialog -> {}
                is RemoteConfigEffect.ShowUpdateDialog -> {
                    showUpdateDialog = true
                }
            }
        }
    }

    Box {
        if (filterState.catalog.categories.isNotEmpty()) {
            AppNavigation(
                hasSelection = hasAnySelection
            )
        }else{
            LoadingState()
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier.align(Alignment.BottomCenter)
        )

        state.data?.let { config ->
            val updateDialog = config.appUpdateConfig.updateDialog
            val dismissable = updateDialog.type != AlertType.ALERT

            if (showUpdateDialog) {
                val context = LocalContext.current

                Box(
                    Modifier
                        .fillMaxSize()
                        .background(colorScheme.scrim),
                    contentAlignment = Alignment.Center
                ) {
                    AlertDialog(
                        onDismissRequest = {
                            if (!(config.appUpdateConfig.forceUpdate)) {
                                showUpdateDialog = false
                            }
                        },
                        properties = DialogProperties(
                            dismissOnBackPress = dismissable,
                            dismissOnClickOutside = dismissable
                        ),
                        confirmButton = {
                            Button(onClick = {
                                openAction(context, updateDialog.actionPayload)
                            }) {
                                Text(updateDialog.callToAction ?: "Update")
                            }
                        },
                        title = { Text(updateDialog.title) },
                        text = { Text(updateDialog.message) },
                        dismissButton = {
                            if (updateDialog.type != AlertType.ALERT)
                                Button(onClick = { showUpdateDialog = false }) {
                                    Text("Dismiss")
                                }
                        }
                    )
                }
            }

        }
    }
}

fun openAction(context: Context, payload: String?) {
    if (payload.isNullOrBlank()) return

    try {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(payload))
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
    } catch (e: Exception) {
        e.printStackTrace()
    }
}

fun openPlayStore(context: Context) {
    val packageName = context.packageName

    try {
        context.startActivity(
            Intent(
                Intent.ACTION_VIEW,
                "market://details?id=$packageName".toUri()
            )
        )
    } catch (e: Exception) {
        context.startActivity(
            Intent(
                Intent.ACTION_VIEW,
                "https://play.google.com/store/apps/details?id=$packageName".toUri()
            )
        )
    }
}
