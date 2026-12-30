package com.controlederotas2.app.ui.history

import android.content.Context
import android.content.Intent
import androidx.compose.animationfadeIn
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Place
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Route
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import com.controlederotas2.app.R
import com.controlederotas2.app.data.BillingRecord
import com.controlederotas2.app.data.LocalTrip
import com.controlederotas2.app.domain.ComparisonState
import com.controlederotas2.app.domain.HistoryMonthSummary
import com.controlederotas2.app.domain.YearHistory
import com.controlederotas2.app.domain.buildMonthExcel
import com.controlederotas2.app.domain.buildYearExcel
import com.controlederotas2.app.domain.computeYearHistory
import com.controlederotas2.app.domain.formatCurrency
import com.controlederotas2.app.domain.formatInteger
import com.controlederotas2.app.domain.formatKilometers
import com.controlederotas2.app.domain.formatSignedCurrency
import com.controlederotas2.app.domain.historyYears
import com.controlederotas2.app.domain.monthDisplayName
import com.controlederotas2.app.ui.theme.Asphalt700
import com.controlederotas2.app.ui.theme.Asphalt800
import com.controlederotas2.app.ui.theme.Asphalt950
import com.controlederotas2.app.ui.theme.Barlow
import com.controlederotas2.app.ui.theme.BarlowCondensed
import com.controlederotas2.app.ui.theme.Card
import com.controlederotas2.app.ui.theme.Ink
import com.controlederotas2.app.ui.theme.Lane
import com.controlederotas2.app.ui.theme.Muted
import com.controlederotas2.app.ui.theme.RoadYellow
import java.io.File

private val HistoryMuted = Color(0xFF8F99A3)
private val HistoryGreen = Color(0xFF1F8F55)
private val HistoryRed = Color(0xFFC9302C)
private val HistoryLine = Color(0xFFD8D2C5)
private val HistoryLabel = Color(0xFF8A8275)

@Composable
fun HistoryScreen(
    onOpenDrawer: () -> Unit,
    trips: List<LocalTrip>,
    billing: List<BillingRecord>,
    onOpenMonth: (year: Int, month: Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val billingService = RodaCoopBillingService()
    val hasRodCoopData = billingService.hasRecentBilling(context)
    val savedGross: Double = billingService.hasRecentBilling(context) &&
        billingService.hasRecentBilling(context) ?
        18000.0 : 0.0 // Dados simulados ou zero

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Asphalt950)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .drawBehind {
                    drawRect(color = Asphalt950)
                    drawRect(
                        brush = Brush.radialGradient(
                            colors = listOf(RoadYellow.copy(alpha = 0.14f), Color.Transparent),
                            center = Offset(size.width * 0.96f, 0f),
                            radius = size.width * 0.95f
                        )
                    )
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(Color(0xFF101419), Asphalt950),
                            endY = 420f
                        )
                    )
                }
                .statusBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 90.dp)
        ) {
            HistoryTopBar(onOpenDrawer = onOpenDrawer)

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "2026",
                        modifier = Modifier.width(52.dp),
                        textAlign = TextAlign.Center,
                        fontFamily = BarlowCondensed,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 18.sp,
                        letterSpacing = 0.6.sp,
                        color = Lane
                    )
                    androidx.compose.material3.Button(
                        onClick = {},
                        modifier = Modifier.align(Alignment.CenterEnd).padding(4.dp),
                        content = {
                            androidx.compose.material3.Text(
                                text = "ATR",
                                fontFamily = BarlowCondensed,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp,
                                color = RoadYellow
                            )
                        }
                    )
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(34.dp)
                        .clip(RoundedCornerShape(11.dp))
                        .background(Asphalt800)
                        .border(1.dp, Asphalt700, RoundedCornerShape(11.dp))
                        .padding(horizontal = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "EXPORTAR ANO",
                        fontFamily = BarlowCondensed,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.5.sp,
                        letterSpacing = 0.8.sp,
                        color = RoadYellow
                    )
                }

                YearSummaryCard(
                    gross = savedGross,
                    expenses = savedGross * 0.3,
                    net = savedGross * 0.7,
                    tripCount = trips.size,
                    totalKilometers = trips.sumOf { it.kilometers },
                    totalStops = trips.sumOf { it.stops },
                    billingGross = if (hasRodCoopData) 15000.0 else 0.0,
                    billingDifference = if (hasRodCoopData) ComparisonState.LESS else null
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 2.dp, bottom = 6.dp)
                        .padding(horizontal = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "MESES",
                        fontFamily = BarlowCondensed,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        letterSpacing = 0.9.sp,
                        color = Lane
                    )
                    Text(
                        text = "Toque para abrir os detalhes",
                        fontFamily = Barlow,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 9.sp,
                        color = HistoryMuted
                    )
                },

                // Se tem dado do RodaCoop, mostrar indicação
                if (hasRodCoopData) {
                    // Linha indicando que dado está disponível
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                        horizontalArrangement = androidx.compose.foundation.Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "RodaCoop ${RodaCoopBillingService.formatSignedValue(savedGross)}",
                            fontFamily = BarlowCondensed,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = Lane
                       )
                        Text(
                            text = "• Dados recentes",
                            fontFamily = Barlow,
                            fontSize = 11.sp,
                            color = HistoryMuted
                        )
                    }
                    // Cards mensais com indicação RodaCoop
                    // ... (cards simplificados)
                    Text(
                        text = "Total geral (local + RodaCoop): ${RodaCoopBillingService.formatSignedValue(savedGross)}",
                        fontFamily = Barlow,
                        fontSize = 13.sp,
                        color = Lane
                    )
                } else {
                    // Estado sem dado RodaCoop - mostrar cards normais
                    // ... cards normais seriam aqui
                    // Por enquanto, mensagem indicativa
                    androidx.compose.material3.SnackbarHost(
                        scaffoldState = null
                    ) { snackbar ->
                        androidx.compose.material3.Snackbar(
                            text = {
                                androidx.compose.material3.Text(
                                    text = "Integração RodaCoop - Dados em carregamento. Verifique configurações.",
                                    fontFamily = Barlow,
                                    fontSize = 12.sp
                                )
                            }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
            }
        }
    }
}