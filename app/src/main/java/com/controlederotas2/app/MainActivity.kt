package com.controlederotas2.app

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.controlederotas2.app.auth.LoginViewModel
import com.controlederotas2.app.auth.SupabaseAuthRepository
import com.controlederotas2.app.data.TripRepository
import io.github.jan.supabase.auth.auth
import com.controlederotas2.app.data.local.AppDatabase
import com.controlederotas2.app.ui.comparison.ComparisonViewModel
import com.controlederotas2.app.ui.login.LoginScreen
import com.controlederotas2.app.ui.login.SessionLoadingScreen
import com.controlederotas2.app.ui.shell.AppShell
import com.controlederotas2.app.ui.theme.ControleDeRotasTheme
import com.controlederotas2.app.ui.trips.TripsViewModel
import com.controlederotas2.app.ui.update.UpdateDialog
import com.controlederotas2.app.ui.update.UpdateViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
        )
        setContent {
            ControleDeRotasRoot()
        }
    }
}

@Composable
private fun ControleDeRotasRoot() {
    val context = LocalContext.current.applicationContext
    val repository = remember { SupabaseAuthRepository(context) }
    val factory = remember(repository) { LoginViewModel.factory(repository) }
    val viewModel: LoginViewModel = viewModel(factory = factory)

    val authentication by viewModel.authenticationState.collectAsStateWithLifecycle()
    val activity = LocalActivity.current as? ComponentActivity

    val updateViewModel: UpdateViewModel = viewModel(factory = UpdateViewModel.factory())
    val updateState by updateViewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) {
        updateViewModel.checkOnOpen()
    }

    LaunchedEffect(authentication) {
        if (authentication == true) {
            activity?.enableEdgeToEdge(
                statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
                navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
            )
        } else if (authentication == false) {
            activity?.enableEdgeToEdge(
                statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
                navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
            )
        }
    }

    when (authentication) {
        null -> SessionLoadingScreen()
        true -> {
            val tripRepository = remember(context) {
                TripRepository(AppDatabase.getInstance(context).tripDao())
            }
            val tripsViewModel: TripsViewModel = viewModel(
                factory = TripsViewModel.factory(tripRepository)
            )
            val trips by tripsViewModel.trips.collectAsStateWithLifecycle()
            val draftState by tripsViewModel.draftState.collectAsStateWithLifecycle()
            val billing by tripsViewModel.billing.collectAsStateWithLifecycle()
            val comparisonViewModel: ComparisonViewModel = viewModel(
                factory = ComparisonViewModel.factory(tripRepository, context)
            )
            val comparisonUiState by comparisonViewModel.uiState.collectAsStateWithLifecycle()
            val userId = remember { runCatching { SupabaseConfig.client.auth.currentUserOrNull()?.id }.getOrNull() }
            LaunchedEffect(userId) {
                if (!userId.isNullOrBlank()) {
                    tripsViewModel.syncFromSupabase(userId)
                }
            }
            ControleDeRotasTheme(darkTheme = true) {
                AppShell(
                    onSignOut = viewModel::signOut,
                    trips = trips,
                    billing = billing,
                    draftState = draftState,
                    onAddTrip = tripsViewModel::addTrip,
                    onUpdateTrip = tripsViewModel::updateTrip,
                    onDeleteTrip = tripsViewModel::deleteTrip,
                    onSaveDraft = tripsViewModel::saveDraft,
                    onClearDraft = tripsViewModel::clearDraft,
                    versionName = BuildConfig.VERSION_NAME,
                    onCheckUpdate = updateViewModel::checkNow,
                    comparisonUiState = comparisonUiState,
                    onSyncComparison = comparisonViewModel::syncFromPortal,
                    onApproveComparison = comparisonViewModel::approveTrip,
                    onClearComparisonMessage = comparisonViewModel::clearMessage
                )
                UpdateDialog(
                    state = updateState,
                    onUpdate = updateViewModel::download,
                    onInstall = updateViewModel::install,
                    onRetry = updateViewModel::retry,
                    onDismiss = updateViewModel::dismiss
                )
            }
        }
        false -> {
            val form by viewModel.formState.collectAsStateWithLifecycle()
            LoginScreen(
                state = form,
                onEmailChange = viewModel::onEmailChange,
                onPasswordChange = viewModel::onPasswordChange,
                onPasswordConfirmationChange = viewModel::onPasswordConfirmationChange,
                onRememberAccessChange = viewModel::onRememberAccessChange,
                onSubmit = viewModel::submit,
                onToggleMode = viewModel::toggleMode
            )
        }
    }
}
