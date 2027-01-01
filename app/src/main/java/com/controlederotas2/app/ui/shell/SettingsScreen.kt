package com.controlederotas2.app.ui.shell

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.controlederotas2.app.ui.roda_coop.RodaCoopLoginScreen
import com.controlederotas2.app.ui.theme.Barlow
import com.controlederotas2.app.ui.theme.BarlowCondensed
import com.controlederotas2.app.ui.theme.RoadYellow
import com.controlederotas2.app.util.RodaCoopCredentialStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun SettingsScreen(
    versionName: String,
    onOpenDrawer: () -> Unit,
    onCheckUpdate: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var showRodaCoopLogin by remember { mutableStateOf(false) }
    // Recalcula ao voltar da tela de credenciais; decrypt/keystore fora da main.
    var hasRodaCoopCredentials by remember { mutableStateOf<Boolean?>(null) }
    LaunchedEffect(showRodaCoopLogin) {
        hasRodaCoopCredentials = if (showRodaCoopLogin) {
            null
        } else {
            withContext(Dispatchers.IO) {
                RodaCoopCredentialStore.hasCredentials(context)
            }
        }
    }

    if (showRodaCoopLogin) {
        RodaCoopLoginScreen(
            onClose = { showRodaCoopLogin = false },
            modifier = Modifier.fillMaxSize()
        )
        return
    }

    Column(
        modifier = modifier
            .background(Color(0xFF0C0F12))
            .statusBarsPadding()
            .padding(bottom = 64.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(58.dp)
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF1B2128))
                    .border(1.dp, Color(0xFF283039), RoundedCornerShape(12.dp))
                    .clickable { onOpenDrawer() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Menu,
                    contentDescription = "Abrir menu",
                    tint = Color(0xFFF7F5EF),
                    modifier = Modifier.size(20.dp)
                )
            }
            Column {
                Text(
                    text = "CONTROLE DE ROTAS",
                    fontFamily = Barlow,
                    fontWeight = FontWeight.Bold,
                    fontSize = 8.sp,
                    letterSpacing = 1.7.sp,
                    color = RoadYellow
                )
                Text(
                    text = "Ajustes",
                    fontFamily = BarlowCondensed,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 25.sp,
                    color = Color(0xFFF7F5EF)
                )
            }
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xFF1B2128))
                    .border(1.dp, Color(0xFF283039), RoundedCornerShape(16.dp))
                    .padding(horizontal = 18.dp, vertical = 16.dp)
            ) {
                Text(
                    text = "VERSÃO DO APP",
                    fontFamily = Barlow,
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.sp,
                    letterSpacing = 1.6.sp,
                    color = RoadYellow
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = versionName,
                    fontFamily = BarlowCondensed,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 26.sp,
                    color = Color(0xFFF7F5EF)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "O app verifica atualizações automáticas uma vez por dia ao abrir.",
                    fontFamily = Barlow,
                    fontSize = 13.sp,
                    color = Color(0xFFB3BBC3)
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xFF1B2128))
                    .border(1.dp, Color(0xFF283039), RoundedCornerShape(16.dp))
                    .clickable { showRodaCoopLogin = true }
                    .padding(horizontal = 18.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = when (hasRodaCoopCredentials) {
                            true -> "Credenciais RodaCoop salvas"
                            false -> "Sem credenciais RodaCoop"
                            null -> "Verificando credenciais RodaCoop..."
                        },
                        fontFamily = Barlow,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        color = RoadYellow
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Toque para gerenciar",
                        fontFamily = Barlow,
                        fontSize = 11.sp,
                        color = Color(0xFFB3BBC3)
                    )
                }
                Icon(
                    imageVector = Icons.Rounded.Person,
                    contentDescription = null,
                    tint = RoadYellow,
                    modifier = Modifier.size(16.dp)
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(RoadYellow)
                    .clickable { onCheckUpdate() }
                    .padding(horizontal = 18.dp, vertical = 15.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "VERIFICAR ATUALIZAÇÃO",
                    fontFamily = BarlowCondensed,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    letterSpacing = 0.8.sp,
                    color = Color(0xFF14181C)
                )
            }
        }
    }
}
