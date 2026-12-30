package com.controlederotas2.app.ui.roda_coop

import android.content.Context
import android.content.Intent
import androidx.compose.animation.core.alpha
import androidx.compose.foundation.Button
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.text.BaseTextFieldValue
import androidx.compose.foundation.text.TextField
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.requestFocus
import androidx.compose.ui.focus.focusRequester
import androidx.compose.input.key.Key
import androidx.compose.input.key.KeyEvent
import androidx.compose.input.key.KeyBoardType
import androidx.compose.layout.Column
import androidx.compose.layout.Row
import androidx.compose.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.text.input.Key
import androidx.compose.ui.text.input.KeyboardActions
import androidx.compose.ui.text.input.KeyboardShortcut
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.editorInfo
import androidx.compose.ui.text.input.imeAction
import androidx.compose.ui.text.input.imeOptions
import androidx.compose.ui.text.input.key
import androidx.compose.ui.text.input.keyEvent
import androidx.compose.ui.text.input.textInputModifiers
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.text.confirme
import com.controlederotas2.app.R
import com.controlederotas2.app.data.BillingRecord
import com.controlederotas2.app.data.LocalTrip
import com.controlederotas2.app.domain.formatCurrency
import com.controlederotas2.app.ui.theme.Asphalt950
import com.controlederotas2.app.ui.theme.Asphalt800
import com.controlederotas2.app.ui.theme.Barlow
import com.controlederotas2.app.ui.theme.BarlowCondensed
import com.controlederotas2.app.ui.theme.Card
import com.controlederotas2.app.ui.theme.Ink
import com.controlederotas2.app.ui.theme.Lane
import com.controlederotas2.app.ui.theme.Muted
import com.controlederotas2.app.ui.theme.RoadYellow
import com.controlederotas2.app.ui.theme.StatusBarColor
import com.controlederotas2.app.util.SharedPrefs
import com.controlederotas2.app.util.clearTextField
import com.controlederotas2.app.util.showErrorToast

@Composable
fun RodaCoopLoginScreen(
    onLoginSuccess: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var email by remember { mutableStateOf("") }
    var senha by remember { mutableStateOf("") }
    var loginError by remember { mutableStateOf<String?>(null) }
    var isLoading by remember { mutableStateOf(false) }

    // Verificar se já está logado (ler do SharedPrefs)
    val lembreteConectado by remember { mutableStateOf(SharedPrefs.getBoolean(context, "rodaoop_lembrete", false)) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp, vertical = 32.dp)
            .background(Asphalt950)
    ) {
        Spacer(modifier = Modifier.height(24.dp))

        // Título
        Text(
            text = "Login RodaCoop",
            fontFamily = BarlowCondensed,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 24.sp,
            letterSpacing = 0.5.sp,
            textAlign = TextAlign.Center,
            color = Lane
        )

        Text(
            text = "Acesse seu painel do RodaCoop",
            fontFamily = Barlow,
            fontWeight = FontWeight.Regular,
            fontSize = 14.sp,
            textAlign = TextAlign.Center,
            color = Muted
        )

        Spacer(modifier = Modifier.height(32.dp))

        // Formulário de login
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp),
            verticalArrangement = androidx.compose.foundation.Arrangement.spacedBy(20.dp)
        ) {
            // Campo Email
            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text(text = "E-mail", fontFamily = Barlow, fontSize = 12.sp, color = Lane) },
                placeholder = { Text(text = "seu@email.com", fontFamily = Barlow, fontSize = 12.sp, color = Muted) },
                keyboardType = KeyboardType.Email,
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                keyboardActions = KeyboardActions.copy
            )

            // Campo Senha
            OutlinedTextField(
                value = senha,
                onValueChange = { senha = it },
                label = { Text(text = "Senha", fontFamily = Barlow, fontSize = 12.sp, color = Lane) },
                placeholder = { Text(text = "Sua senha do RodaCoop", fontFamily = Barlow, fontSize = 12.sp, color = Muted) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                isPassword = true,
                keyboardActions = KeyboardActions.done,
                keyboardOptions = KeyboardOptions(unenclose = true)
            )

            // Botão Login
            if (isLoading) {
                androidx.compose.material3.CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.CenterRight),
                    progressTintColor = RoadYellow
                )
            } else {
                Button(
                    onClick = async {
                        isLoading = true
                        loginError = null
                        try {
                            // TODO: Chamar API de login do RodaCoop
                            // Por enquanto, simular login bem-sucedido após 2s
                            awaitDelay(2000)
                            SharedPrefs.setBoolean(context, "rodaoop_lembrete", lembreteConectado)
                            onLoginSuccess()
                        } catch (e: Exception) {
                            loginError = "Email ou senha inválidos. Tente novamente."
                            showErrorToast(context, loginError)
                        }
                        isLoading = false
                    }
                ) {
                    Text(
                        text = "ENTRAR NO RODA COOP",
                        fontFamily = BarlowCondensed,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        textAlign = TextAlign.Center,
                        color = Asphalt950
                    )
                }
            }
        }

        // Mensagem de erro
        loginError?.let { error ->
            showErrorToast(context, error)
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Link "Não tem conta?"
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp),
            horizontalArrangement = androidx.compose.foundation.Arrangement.SpaceBetween
        ) {
            Text(
                text = "Não tem uma conta no RodaCoop?",
                fontFamily = Barlow,
                fontSize = 11.sp,
                color = Muted
            )
            Button(
                onClick = onClose,
                modifier = Modifier.wrapContentSize,
                content = {
                    androidx.compose.material3.Text(
                        text = "Cadastro",
                        fontFamily = BarlowCondensed,
                        fontSize = 11.sp,
                        color = RoadYellow
                    )
                }
        )
    }
}