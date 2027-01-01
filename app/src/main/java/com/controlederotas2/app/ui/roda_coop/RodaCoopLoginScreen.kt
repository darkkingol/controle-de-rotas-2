package com.controlederotas2.app.ui.roda_coop

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.controlederotas2.app.ui.theme.Asphalt950
import com.controlederotas2.app.ui.theme.Barlow
import com.controlederotas2.app.ui.theme.BarlowCondensed
import com.controlederotas2.app.ui.theme.Lane
import com.controlederotas2.app.ui.theme.Muted
import com.controlederotas2.app.ui.theme.RoadYellow
import com.controlederotas2.app.util.RodaCoopCredentialStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun RodaCoopLoginScreen(
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    // Estado em memoria apenas: senha nunca vai para savedState.
    var username by remember { mutableStateOf("") }
    var senha by remember { mutableStateOf("") }
    var hasSaved by remember { mutableStateOf(false) }
    var credentialsLoaded by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }
    var isError by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        // Decrypt/keystore fora da main; avaliado DEPOIS do decrypt: se estava
        // corrompido, o decrypt ja limpou o cofre e LIMPAR fica desabilitado.
        val loaded = withContext(Dispatchers.IO) {
            val savedUser = (RodaCoopCredentialStore.getUsername(context) ?: "").trim()
            val savedPassword = RodaCoopCredentialStore.getPassword(context) ?: ""
            val stored = RodaCoopCredentialStore.hasStoredEntries(context)
            Triple(savedUser, savedPassword, stored)
        }
        username = loaded.first
        senha = loaded.second
        hasSaved = loaded.third
        credentialsLoaded = true
    }

    fun showFeedback(text: String, error: Boolean) {
        message = text
        isError = error
        Toast.makeText(context, text, Toast.LENGTH_SHORT).show()
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Asphalt950)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 32.dp)
    ) {
        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Credenciais RodaCoop",
            fontFamily = BarlowCondensed,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 24.sp,
            letterSpacing = 0.5.sp,
            textAlign = TextAlign.Center,
            color = Lane
        )

        Text(
            text = "A integração com o portal RodaCoop ainda não foi implementada. " +
                "Salvar aqui guarda usuário e senha apenas neste aparelho.",
            fontFamily = Barlow,
            fontWeight = FontWeight.Normal,
            fontSize = 14.sp,
            textAlign = TextAlign.Center,
            color = Muted
        )

        Spacer(modifier = Modifier.height(32.dp))

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            OutlinedTextField(
                value = username,
                onValueChange = { username = it },
                label = {
                    Text(text = "Usuário / e-mail", fontFamily = Barlow, fontSize = 12.sp, color = Lane)
                },
                placeholder = {
                    Text(text = "seu@email.com", fontFamily = Barlow, fontSize = 12.sp, color = Muted)
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                singleLine = true,
                enabled = credentialsLoaded,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = senha,
                onValueChange = { senha = it },
                label = { Text(text = "Senha", fontFamily = Barlow, fontSize = 12.sp, color = Lane) },
                placeholder = {
                    Text(text = "Sua senha do RodaCoop", fontFamily = Barlow, fontSize = 12.sp, color = Muted)
                },
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                keyboardActions = KeyboardActions(onDone = { }),
                singleLine = true,
                enabled = credentialsLoaded,
                modifier = Modifier.fillMaxWidth()
            )

            message?.let { text ->
                Text(
                    text = text,
                    fontFamily = Barlow,
                    fontSize = 13.sp,
                    color = if (isError) RoadYellow else Lane
                )
            }

            Button(
                onClick = {
                    if (username.isBlank() || senha.isBlank()) {
                        showFeedback(
                            "Informe usuário/e-mail e senha.",
                            error = true
                        )
                    } else {
                        val userToSave = username.trim()
                        val passwordToSave = senha
                        scope.launch {
                            val saved = withContext(Dispatchers.IO) {
                                RodaCoopCredentialStore.save(context, userToSave, passwordToSave)
                            }
                            if (saved) {
                                username = userToSave
                                hasSaved = true
                                showFeedback(
                                    "Credenciais salvas com segurança no aparelho",
                                    error = false
                                )
                            } else {
                                showFeedback(
                                    "Não foi possível salvar as credenciais neste aparelho.",
                                    error = true
                                )
                            }
                        }
                    }
                },
                enabled = credentialsLoaded,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "SALVAR CREDENCIAIS",
                    fontFamily = BarlowCondensed,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center,
                    color = Asphalt950
                )
            }

            OutlinedButton(
                onClick = {
                    scope.launch {
                        withContext(Dispatchers.IO) {
                            RodaCoopCredentialStore.clear(context)
                        }
                        hasSaved = false
                        username = ""
                        senha = ""
                        showFeedback("Credenciais removidas deste aparelho.", error = false)
                    }
                },
                enabled = credentialsLoaded && hasSaved,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "LIMPAR CREDENCIAIS",
                    fontFamily = BarlowCondensed,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center,
                    color = RoadYellow
                )
            }

            Text(
                text = "Fechar",
                fontFamily = Barlow,
                fontSize = 13.sp,
                color = RoadYellow,
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .clickable { onClose() }
                    .padding(8.dp)
            )
        }
    }
}
