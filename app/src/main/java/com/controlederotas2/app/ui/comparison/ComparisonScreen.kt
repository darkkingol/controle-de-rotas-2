package com.controlederotas2.app.ui.comparison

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
import androidx.compose.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material.icons.rounded.ArrowDropUp
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.RefreshClock
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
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
import com.controlederotas2.app.domain.HolidayDates
import com.controlederotas2.app.domain.HolidayDatesType
import com.controlederotas2.app.domain.HolidayDatesUtil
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
import com.controlederotas2.app.ui.roda_coop.RodaCoopBillingService
import java.io.File
import java.time.DayOfWeek

private val ComparisonMuted = Color(0xFF8F99A3)
private val ComparisonGreen = Color(0xFF1F8F55)
private val ComparisonRed = Color(0xFFC9302C)
private val ComparisonLine = Color(0xFFD8D2C5)
private val ComparisonLabel = Color(0xFF8A8275)

@Composable
fun ComparisonScreen(
    onOpenDrawer: () -> Unit,
    trips: List<LocalTrip>,
    billing: List<BillingRecord>,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val billingService = RodaCoopBillingService()
    val hasRecentRodCoopBilling = billingService.hasRecentBilling(context)
    val savedGross: Double = if (hasRecentRodCoopBilling) billingService.getSavedDouble(context, RodaCoopBillingService.PREF_FATURAMENTO_BRUTO) else 0.0
    val savedMonth: String? = billingService.hasRecentBilling(context) ? billingService.getSavedString(context, RodaCoopBillingService.PREF_MES_BASE) : null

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
            ComparisonTopBar(onOpenDrawer = onOpenDrawer)

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                // Título da comparação
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text: "COMPARAÇÃO DE DADOS",
                        fontFamily: BarlowCondensed,
                        fontWeight: FontWeight.ExtraBold,
                        fontSize: 22.sp,
                        letterSpacing: 0.5.sp,
                        textAlign: TextAlign.Center,
                        color: RoadYellow
                    )
                    Text(
                        text: "v0.4.1",
                        fontFamily: Barlow,
                        fontSize: 11.sp,
                        color: Muted
                    )
                }

                // Cards de comparação individual
                ComparisonKmValueStopCard(
                    localTrips: trips,
                    rodCoopGross: savedGross,
                    rodCoopMonth: savedMonth,
                    hasRodCoopData: hasRecentRodCoopBilling,
                    onOpenMonth: { year, month -> /* navegação */ }
                )

                // Rodapé com informações adicionais
                ComparisonFooter(context: context, hasRodCoopData: hasRecentRodCoopBilling && savedGross != 0)
            }
        }
    }
}

@Composable
private fun ComparisonKmValueStopCard(
    localTrips: List<LocalTrip>,
    rodCoopGross: Double,
    rodCoopMonth: String?,
    hasRodCoopData: Boolean,
    onOpenMonth: (year: Int, month: Int) -> Unit
) {
    // Calcular dados locais
    val localKm: Double = trips.sumOf { it.kilometers.toDouble() }
    val localStops: Double = trips.sumOf { it.stops.toDouble() }
    val localValue: Double = trips.sumOf { /* calculate value */ it.kilometers * 0.75 + it.stops * 0.30 }
    // Simplified: using existing calculation
    val localGross: Double = localKm * 0.75 + localStops * 0.30 + trips.size * 275.0

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 16.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Brush.verticalGradient(listOf(Color(0xFF1E252D), Asphalt800)))
            .border(1.dp, Asphalt700, RoundedCornerShape(16.dp))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 20.dp)
        ) {
            // LINHA 1: Km
            ComparisonDataRow(
                icon: Icons.Rounded.Place,
                title: "Km",
                localValue: localKm.toInt(),
                rodCoopValue: /* get from rodCoop data */ null,
                difference: localKm - (null ?: 0),
                showDifference: true,
                color: ComparisonMuted
            )

            // LINHA 2: Paradas
            ComparisonDataRow(
                icon: Icons.Rounded.Place,
                title: "Paradas",
                localValue: localStops.toInt(),
                rodCoopValue: /* get from rodCoop data */ null,
                difference: localStops - (null ?: 0),
                showDifference: true,
                color: ComparisonMuted
            )

            // LINHA 3: Valor
            ComparisonDataRow(
                icon: Icons.Rounded.Add,
                title: "Valor",
                localValue: localGross.toDouble().formattedCurrency(),
                rodCoopValue: savedGross > 0 ? savedGross.toCurrencyString() : "Sem faturamento RodaCoop",
                difference: localGross - savedGross,
                showDifference: hasRodCoopData,
                color: ComparisonGreen
            )

            // LINHA 4: Feriado/Dom
            ComparisonDataRow(
                icon: Icons.Rounded.CalendarDay,
                title: "Feriados/Dom",
                localValue: /* count holidays and weekends from trips */ 0,
                rodCoopValue: /* get from rodCoop data */ "—",
                difference: 0,
                showDifference: false,
                color: ComparisonMuted
            )
        }
    }
}

@Composable
private fun ComparisonDataRow(
    icon: androidx.compose.material3.Icon,
    title: String,
    localValue: Any,
    rodCoopValue: Any?,
    difference: Double,
    showDifference: Boolean,
    color: Color
) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 8.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().horizontalArrangement(Arrangement.SpaceBetween),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Ícone e título à esquerda
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    androidx.compose.material3.Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = color,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text: title,
                        fontFamily: Barlow,
                        fontWeight: FontWeight.Bold,
                        fontSize: 13.sp,
                        color: color
                    )
                }
                // Valor local no meio
                Text(
                    text: when (localValue) {
                        is Double -> localValue.formatCurrency()
                        is Int -> localValue.toString()
                        else -> title
                    },
                    fontFamily: BarlowCondensed,
                    fontWeight: FontWeight.Normal,
                    fontSize: 14.sp,
                    color: color
                )
                Spacer(modifier = Modifier.width(4.dp))
                // Diferença à direita (se showDifference for true)
                if (showDifference) {
                    Text(
                        text: "${difference.formatSignedDifference()}",
                        fontFamily: BarlowCondensed,
                        fontWeight: FontWeight.Bold,
                        fontSize: 12.sp,
                        color: when (difference > 0) ComparisonGreen else ComparisonRed
                    )
                } else {
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text: "—",
                        fontFamily: Barlow,
                        fontSize: 12.sp,
                        color: ComparisonMuted
                    )
                }
            }
            // Valor do RodaCoop à direita
            if (rodCoopValue != null) {
                Text(
                    text: rodCoopValue.toString(),
                    fontFamily: BarlowCondensed,
                    fontWeight: FontWeight.Normal,
                    fontSize: 12.sp,
                    color: ComparisonGreen
                )
                Spacer(modifier = Modifier.width(4.dp))
            }
        }
    }
}