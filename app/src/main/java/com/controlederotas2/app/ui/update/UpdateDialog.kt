package com.controlederotas2.app.ui.update

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.controlederotas2.app.ui.theme.Asphalt800
import com.controlederotas2.app.ui.theme.Barlow
import com.controlederotas2.app.ui.theme.BarlowCondensed
import com.controlederotas2.app.ui.theme.Lane
import com.controlederotas2.app.ui.theme.RoadYellow
import kotlin.math.roundToInt

@Composable
fun UpdateDialog(
    state: UpdateUiState,
    onUpdate: () -> Unit,
    onInstall: () -> Unit,
    onRetry: () -> Unit,
    onDismiss: () -> Unit
) {
    if (state is UpdateUiState.Idle) return
    val dismissible = state !is UpdateUiState.Downloading

    AlertDialog(
        onDismissRequest = { if (dismissible) onDismiss() },
        containerColor = Asphalt800,
        titleContentColor = Lane,
        textContentColor = Color(0xFFB3BBC3),
        title = {
            Text(
                text = when (state) {
                    is UpdateUiState.Available -> "Atualização disponível"
                    is UpdateUiState.Downloading -> "Baixando atualização"
                    is UpdateUiState.Ready -> if (state.permissionNeeded) "Permissão necessária" else "Atualização pronta"
                    is UpdateUiState.UpToDate -> "App atualizado"
                    is UpdateUiState.Error -> "Falha na atualização"
                    UpdateUiState.Idle -> ""
                },
                fontFamily = BarlowCondensed,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 21.sp,
                letterSpacing = 0.3.sp
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                when (state) {
                    is UpdateUiState.Available -> {
                        Text(
                            text = "Versão ${state.info.version} disponível. Baixar e instalar agora?",
                            fontFamily = Barlow,
                            fontSize = 13.sp,
                            lineHeight = 18.sp
                        )
                        if (state.info.notes.isNotBlank()) {
                            Text(
                                text = state.info.notes,
                                fontFamily = Barlow,
                                fontSize = 12.sp,
                                lineHeight = 16.sp,
                                color = Color(0xFF8F99A3)
                            )
                        }
                    }
                    is UpdateUiState.Downloading -> {
                        Text(
                            text = "Versão ${state.info.version}: ${(state.progress * 100).roundToInt()}%",
                            fontFamily = Barlow,
                            fontSize = 13.sp
                        )
                        LinearProgressIndicator(
                            progress = { state.progress.coerceIn(0f, 1f) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp)),
                            color = RoadYellow,
                            trackColor = Color(0xFF283039)
                        )
                    }
                    is UpdateUiState.Ready -> {
                        Text(
                            text = if (state.permissionNeeded) {
                                "Ative \"Instalar apps desconhecidos\" para o Controle de Rotas e toque em Instalar novamente."
                            } else {
                                "Versão ${state.info.version} baixada. Toque em Instalar para concluir."
                            },
                            fontFamily = Barlow,
                            fontSize = 13.sp,
                            lineHeight = 18.sp
                        )
                    }
                    is UpdateUiState.UpToDate -> {
                        Text(
                            text = "Você já está na versão mais recente (${state.currentVersion}).",
                            fontFamily = Barlow,
                            fontSize = 13.sp,
                            lineHeight = 18.sp
                        )
                    }
                    is UpdateUiState.Error -> {
                        Text(
                            text = state.message,
                            fontFamily = Barlow,
                            fontSize = 13.sp,
                            lineHeight = 18.sp,
                            color = Color(0xFFF0A8A1)
                        )
                    }
                    UpdateUiState.Idle -> Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(Color.Transparent))
                }
            }
        },
        confirmButton = {
            when (state) {
                is UpdateUiState.Available -> TextButton(onClick = onUpdate) {
                    DialogButtonText("ATUALIZAR", RoadYellow)
                }
                is UpdateUiState.Ready -> TextButton(onClick = onInstall) {
                    DialogButtonText("INSTALAR", RoadYellow)
                }
                is UpdateUiState.Error -> TextButton(onClick = onRetry) {
                    DialogButtonText("TENTAR NOVAMENTE", RoadYellow)
                }
                else -> Unit
            }
        },
        dismissButton = {
            if (dismissible) {
                TextButton(onClick = onDismiss) {
                    DialogButtonText(
                        when (state) {
                            is UpdateUiState.Available -> "DEPOIS"
                            else -> "FECHAR"
                        },
                        Color(0xFFC2CAD3)
                    )
                }
            }
        }
    )
}

@Composable
private fun DialogButtonText(text: String, color: Color) {
    Row {
        Text(
            text = text,
            fontFamily = BarlowCondensed,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            letterSpacing = 0.8.sp,
            color = color
        )
    }
}
