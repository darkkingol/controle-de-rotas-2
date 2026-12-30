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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.controlederotas2.app.R
import com.controlederotas2.app.ui.roda_coop.RodaCoopLoginScreen
import com.controlederotas2.app.ui.theme.Barlow
import com.controlederotas2.app.ui.theme.BarlowCondensed
import com.controlederotas2.app.ui.theme.RoadYellow

@Composable
fun SettingsScreen(
    versionName: String,
    onOpenDrawer: () -> Unit,
    onCheckUpdate: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var rodaoopLogin by remember { mutableStateOf(false) }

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
                // Nova opção: Login RodaCoop
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (rodaoopLogin) Color(0xFF1E252D) else Color(0xFF1B2128))
                        .border(1.dp, if (rodaoopLogin) RoadYellow else Color(0xFF283039), RoundedCornerShape(16.dp))
                        .clickable { rodaoopLogin = !rodaoopLogin }
                        .padding(horizontal = 18.dp, vertical = 16.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = if (rodaoopLogin) "Desconectar RodaCoop" else "Login RodaCoop",
                            fontFamily = Barlow,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            color = RoadYellow
                        )
                        androidx.compose.material3.Icon(
                            imageVector = if (rodaoopLogin) Icons.Rounded.Remove else Icons.Rounded.Login,
                            contentDescription = null,
                            tint = RoadYellow,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
                // Fim da nova opção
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