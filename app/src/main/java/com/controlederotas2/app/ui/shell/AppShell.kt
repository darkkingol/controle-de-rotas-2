package com.controlederotas2.app.ui.shell

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.material3.DrawerValue
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource
import com.controlederotas2.app.R
import com.controlederotas2.app.data.BillingRecord
import com.controlederotas2.app.data.LocalTrip
import com.controlederotas2.app.data.TripDraft
import com.controlederotas2.app.data.remote.PortalTrip
import com.controlederotas2.app.ui.comparison.ComparisonScreen
import com.controlederotas2.app.ui.comparison.ComparisonUiState
import com.controlederotas2.app.ui.history.HistoryScreen
import com.controlederotas2.app.ui.home.HomeScreen
import com.controlederotas2.app.ui.theme.Barlow
import com.controlederotas2.app.ui.trips.DraftUiState
import com.controlederotas2.app.ui.trips.TripsScreen
import com.controlederotas2.app.ui.theme.BarlowCondensed
import kotlinx.coroutines.launch

@Composable
fun AppShell(
    onSignOut: () -> Unit,
    trips: List<LocalTrip>,
    billing: List<BillingRecord>,
    draftState: DraftUiState,
    onAddTrip: (LocalTrip) -> Unit,
    onUpdateTrip: (LocalTrip) -> Unit,
    onDeleteTrip: (LocalTrip) -> Unit,
    onSaveDraft: (TripDraft) -> Unit,
    onClearDraft: () -> Unit,
    versionName: String,
    onCheckUpdate: () -> Unit,
    comparisonUiState: ComparisonUiState,
    onSyncComparison: () -> Unit,
    onApproveComparison: (PortalTrip) -> Unit,
    onClearComparisonMessage: () -> Unit,
    modifier: Modifier = Modifier
) {
    var sectionName by rememberSaveable { mutableStateOf(AppSection.INICIO.name) }
    var tripsFilterMonth by rememberSaveable { mutableStateOf<String?>(null) }
    val section = AppSection.entries.firstOrNull { it.name == sectionName } ?: AppSection.INICIO
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    fun openDrawer() {
        scope.launch { drawerState.open() }
    }

    BackHandler(enabled = section != AppSection.INICIO) {
        sectionName = AppSection.INICIO.name
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(
                modifier = Modifier.width(304.dp),
                drawerContainerColor = Color(0xFF13171C),
                drawerContentColor = Color(0xFFF7F5EF)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 18.dp, vertical = 18.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Image(
                            painter = painterResource(R.drawable.ic_launcher),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(42.dp)
                                .clip(RoundedCornerShape(13.dp))
                        )
                        Column {
                            Text(
                                text = "CONTROLE DE ROTAS",
                                fontFamily = BarlowCondensed,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 20.sp,
                                letterSpacing = 0.6.sp,
                                color = Color(0xFFF7F5EF)
                            )
                            Text(
                                text = "Seu painel de estrada",
                                fontFamily = Barlow,
                                fontSize = 11.sp,
                                color = Color(0xFF8F99A3)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(18.dp))
                    AppSection.entries.forEach { item ->
                        val selected = item == section
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    if (selected) Color(0xFFFFC72C) else Color.Transparent
                                )
                                .clickable {
                                    sectionName = item.name
                                    scope.launch { drawerState.close() }
                                }
                                .padding(horizontal = 14.dp, vertical = 13.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = item.icon,
                                contentDescription = null,
                                tint = if (selected) Color(0xFF14181C) else Color(0xFFC2CAD3),
                                modifier = Modifier.size(21.dp)
                            )
                            Text(
                                text = item.label,
                                fontFamily = Barlow,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                                fontSize = 15.sp,
                                color = if (selected) Color(0xFF14181C) else Color(0xFFDDE3EA)
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                    }
                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 12.dp),
                        color = Color(0xFF283039)
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable {
                                scope.launch { drawerState.close() }
                                onSignOut()
                            }
                            .padding(horizontal = 14.dp, vertical = 13.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Logout,
                            contentDescription = null,
                            tint = Color(0xFFE58A82),
                            modifier = Modifier.size(21.dp)
                        )
                        Text(
                            text = "Sair",
                            fontFamily = Barlow,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 15.sp,
                            color = Color(0xFFE58A82)
                        )
                    }
                }
            }
        }
    ) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(Color(0xFF0C0F12))
        ) {
            when (section) {
                AppSection.INICIO -> HomeScreen(
                    onOpenDrawer = ::openDrawer,
                    trips = trips,
                    billing = billing,
                    modifier = Modifier.fillMaxSize()
                )
                AppSection.VIAGENS -> TripsScreen(
                    onOpenDrawer = ::openDrawer,
                    trips = trips,
                    draftState = draftState,
                    onAddTrip = onAddTrip,
                    onUpdateTrip = onUpdateTrip,
                    onDeleteTrip = onDeleteTrip,
                    onSaveDraft = onSaveDraft,
                    onClearDraft = onClearDraft,
                    filterMonth = tripsFilterMonth?.let { runCatching { java.time.YearMonth.parse(it) }.getOrNull() },
                    onClearMonthFilter = { tripsFilterMonth = null },
                    modifier = Modifier.fillMaxSize()
                )
                AppSection.HISTORICO -> HistoryScreen(
                    onOpenDrawer = ::openDrawer,
                    trips = trips,
                    billing = billing,
                    onOpenMonth = { year, month ->
                        tripsFilterMonth = "%04d-%02d".format(year, month)
                        sectionName = AppSection.VIAGENS.name
                    },
                    modifier = Modifier.fillMaxSize()
                )
                AppSection.COMPARAR -> ComparisonScreen(
                    onOpenDrawer = ::openDrawer,
                    trips = trips,
                    billing = billing,
                    uiState = comparisonUiState,
                    onSync = onSyncComparison,
                    onApprove = onApproveComparison,
                    onClearMessage = onClearComparisonMessage,
                    modifier = Modifier.fillMaxSize()
                )
                AppSection.AJUSTES -> SettingsScreen(
                    versionName = versionName,
                    onOpenDrawer = ::openDrawer,
                    onCheckUpdate = onCheckUpdate,
                    modifier = Modifier.fillMaxSize()
                )
                else -> SectionPlaceholder(
                    section = section,
                    onOpenDrawer = ::openDrawer,
                    modifier = Modifier.fillMaxSize()
                )
            }
            AppBottomBar(
                selected = section,
                onSelect = { sectionName = it.name },
                modifier = Modifier.align(Alignment.BottomCenter)
            )
        }
    }
}

@Composable
private fun AppBottomBar(
    selected: AppSection,
    onSelect: (AppSection) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(Color(0xFF0F1317))
            .border(width = 1.dp, color = Color(0xFF1F262E))
            .navigationBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(62.dp)
                .padding(horizontal = 24.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            bottomBarSections.forEach { item ->
                val active = item == selected
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onSelect(item) }
                        .padding(top = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .width(44.dp)
                            .height(28.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                if (active) {
                                    Brush.verticalGradient(
                                        listOf(Color(0xFFFFD24A), Color(0xFFFFC72C))
                                    )
                                } else {
                                    Brush.verticalGradient(listOf(Color.Transparent, Color.Transparent))
                                }
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = item.icon,
                            contentDescription = item.label,
                            tint = if (active) Color(0xFF14181C) else Color(0xFF8F99A3),
                            modifier = Modifier.size(19.dp)
                        )
                    }
                    Text(
                        text = item.label,
                        fontFamily = Barlow,
                        fontWeight = if (active) FontWeight.Bold else FontWeight.SemiBold,
                        fontSize = 10.sp,
                        color = if (active) Color(0xFFFFC72C) else Color(0xFF8F99A3)
                    )
                }
            }
        }
    }
}

@Composable
private fun SectionPlaceholder(
    section: AppSection,
    onOpenDrawer: () -> Unit,
    modifier: Modifier = Modifier
) {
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
                    color = Color(0xFFFFC72C)
                )
                Text(
                    text = section.label,
                    fontFamily = BarlowCondensed,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 25.sp,
                    color = Color(0xFFF7F5EF)
                )
            }
        }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "EM CONSTRUÇÃO",
                fontFamily = Barlow,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                letterSpacing = 1.8.sp,
                color = Color(0xFFFFC72C)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = section.label,
                fontFamily = BarlowCondensed,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 30.sp,
                color = Color(0xFFF7F5EF),
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Esta tela entra depois da aprovação do próximo mockup.",
                fontFamily = Barlow,
                fontSize = 14.sp,
                color = Color(0xFFB3BBC3),
                textAlign = TextAlign.Center
            )
        }
    }
}
