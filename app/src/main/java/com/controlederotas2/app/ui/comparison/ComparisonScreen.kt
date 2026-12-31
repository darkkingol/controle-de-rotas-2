package com.controlederotas2.app.ui.comparison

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
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.controlederotas2.app.data.BillingRecord
import com.controlederotas2.app.data.LocalTrip
import com.controlederotas2.app.domain.computeYearHistory
import com.controlederotas2.app.domain.formatCurrency
import com.controlederotas2.app.domain.formatInteger
import com.controlederotas2.app.domain.formatKilometers
import com.controlederotas2.app.domain.formatSignedCurrency
import com.controlederotas2.app.domain.holidayBonusAmount
import com.controlederotas2.app.domain.isWorkDay
import com.controlederotas2.app.ui.theme.Asphalt700
import com.controlederotas2.app.ui.theme.Asphalt800
import com.controlederotas2.app.ui.theme.Asphalt950
import com.controlederotas2.app.ui.theme.Barlow
import com.controlederotas2.app.ui.theme.BarlowCondensed
import com.controlederotas2.app.ui.theme.Lane
import com.controlederotas2.app.ui.theme.Muted
import com.controlederotas2.app.ui.theme.RoadYellow
import java.time.DayOfWeek
import java.time.YearMonth

private val ComparisonMuted = Color(0xFF8F99A3)
private val ComparisonGreen = Color(0xFF1F8F55)
private val ComparisonRed = Color(0xFFC9302C)

@Composable
fun ComparisonScreen(
    onOpenDrawer: () -> Unit,
    trips: List<LocalTrip>,
    billing: List<BillingRecord>,
    modifier: Modifier = Modifier
) {
    val year = YearMonth.now().year
    val yearHistory = remember(trips, billing, year) {
        computeYearHistory(trips, billing, year)
    }
    // Fonte unica real do ano: BillingRecord via computeYearHistory (sem fallback global).
    val billingGross = yearHistory.billingGross

    val yearTrips = remember(trips, year) {
        trips.filter { it.isWorkDay() && it.date.year == year }
    }
    val localKm = yearHistory.totalKilometers.toDouble()
    val billingKm = remember(billing, year) {
        billing.filter { it.date.year == year }.takeIf { it.isNotEmpty() }
            ?.sumOf { it.kilometers }
    }
    val localStops = yearHistory.totalStops.toDouble()
    val billingStops = remember(billing, year) {
        billing.filter { it.date.year == year }.takeIf { it.isNotEmpty() }
            ?.sumOf { it.stops }?.toDouble()
    }
    val localHolidaySundayCount = remember(yearTrips) {
        yearTrips.map { it.date }.distinct().count { date ->
            date.dayOfWeek == DayOfWeek.SUNDAY ||
                yearTrips.any { it.date == date && it.holidayBonusAmount() > 0.0 }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Asphalt950)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 90.dp)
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
                        .background(Asphalt800)
                        .border(1.dp, Asphalt700, RoundedCornerShape(12.dp))
                        .clickable { onOpenDrawer() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Menu,
                        contentDescription = "Abrir menu",
                        tint = Lane,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Text(
                    text = "COMPARAÇÃO DE DADOS",
                    fontFamily = BarlowCondensed,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 22.sp,
                    color = RoadYellow
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                Text(
                    text = year.toString(),
                    fontFamily = Barlow,
                    fontSize = 12.sp,
                    color = Muted,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                ComparisonCard {
                    ComparisonDataRow(
                        title = "Km",
                        localValue = formatKilometers(localKm),
                        rodaCoopValue = billingKm?.let { formatKilometers(it) } ?: "—",
                        difference = billingKm?.let { it - localKm }
                    )
                    ComparisonDataRow(
                        title = "Paradas",
                        localValue = formatInteger(localStops.toInt()),
                        rodaCoopValue = billingStops?.let { formatInteger(it.toInt()) } ?: "—",
                        difference = billingStops?.let { it - localStops }
                    )
                    ComparisonDataRow(
                        title = "Valor",
                        localValue = formatCurrency(yearHistory.gross),
                        rodaCoopValue = billingGross?.let { formatCurrency(it) }
                            ?: "Sem faturamento RodaCoop",
                        difference = billingGross?.let { it - yearHistory.gross },
                        differenceIsCurrency = true
                    )
                    ComparisonDataRow(
                        title = "Feriados/Dom",
                        localValue = localHolidaySundayCount.toString(),
                        rodaCoopValue = "—",
                        difference = null
                    )
                }

                billingGross?.let { gross ->
                    val diff = gross - yearHistory.gross
                    Text(
                        text = "Diferença RodaCoop − local: " + formatSignedCurrency(diff),
                        fontFamily = Barlow,
                        fontSize = 13.sp,
                        color = when {
                            diff > 0.005 -> ComparisonGreen
                            diff < -0.005 -> ComparisonRed
                            else -> ComparisonMuted
                        },
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun ComparisonCard(content: @Composable () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 16.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Asphalt800)
            .border(1.dp, Asphalt700, RoundedCornerShape(16.dp))
            .padding(horizontal = 20.dp, vertical = 12.dp)
    ) {
        content()
    }
}

@Composable
private fun ComparisonDataRow(
    title: String,
    localValue: String,
    rodaCoopValue: String,
    difference: Double?,
    differenceIsCurrency: Boolean = false
) {
    // Duas linhas: titulo/local em cima; RodaCoop (peso 1, ellipsis) + diferenca embaixo.
    // Valor longo nunca espreme nem sobrepoe os demais em tela estreita.
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = title,
                fontFamily = Barlow,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = Lane,
                modifier = Modifier.weight(1f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = localValue,
                fontFamily = BarlowCondensed,
                fontSize = 15.sp,
                color = Lane,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "RodaCoop: $rodaCoopValue",
                fontFamily = BarlowCondensed,
                fontSize = 14.sp,
                color = ComparisonGreen,
                modifier = Modifier.weight(1f),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.width(8.dp))
            val diffText: String
            val diffColor: Color
            when {
                difference == null -> {
                    diffText = "—"
                    diffColor = ComparisonMuted
                }
                difference > 0.005 -> {
                    diffText = if (differenceIsCurrency) {
                        formatSignedCurrency(difference)
                    } else {
                        "+" + "%,.2f".format(java.util.Locale("pt", "BR"), difference)
                    }
                    diffColor = ComparisonGreen
                }
                difference < -0.005 -> {
                    diffText = if (differenceIsCurrency) {
                        formatSignedCurrency(difference)
                    } else {
                        "−" + "%,.2f".format(java.util.Locale("pt", "BR"), kotlin.math.abs(difference))
                    }
                    diffColor = ComparisonRed
                }
                else -> {
                    diffText = "—"
                    diffColor = ComparisonMuted
                }
            }
            Text(
                text = diffText,
                fontFamily = BarlowCondensed,
                fontSize = 13.sp,
                color = diffColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
