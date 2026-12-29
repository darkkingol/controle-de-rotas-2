package com.controlederotas2.app

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.controlederotas2.app.auth.LoginViewModel
import com.controlederotas2.app.auth.SupabaseAuthRepository
import com.controlederotas2.app.ui.HomePlaceholder
import com.controlederotas2.app.ui.login.LoginScreen
import com.controlederotas2.app.ui.login.SessionLoadingScreen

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

    when (authentication) {
        null -> SessionLoadingScreen()
        true -> HomePlaceholder(onSignOut = viewModel::signOut)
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
