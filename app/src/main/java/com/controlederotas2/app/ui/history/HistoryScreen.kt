package com.controlederotas2.app.ui.history

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.Image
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
import androidx.compose.ui.res.painterResource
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
    val years = remember(trips, billing) { historyYears(trips, billing) }
    val latestYear = years.firstOrNull() ?: 2026
    var selectedYear by rememberSaveable { mutableStateOf(latestYear) }
    val yearHistory = remember(trips, billing, selectedYear) {
        computeYearHistory(trips, billing, selectedYear)
    }
    val latestActiveMonth = remember(yearHistory) {
        yearHistory.months.firstOrNull()?.month?.monthValue
    }
    var expandedMonth by rememberSaveable(selectedYear) {
        mutableStateOf<Int?>(latestActiveMonth)
    }

    fun export(name: String, bytes: ByteArray) {
        runCatching { shareExcel(context, name, bytes) }
    }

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
                    Row(
                        modifier = Modifier
                            .height(34.dp)
                            .clip(RoundedCornerShape(11.dp))
                            .background(Asphalt800)
                            .border(1.dp, Asphalt700, RoundedCornerShape(11.dp))
                            .padding(horizontal = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val previousYear = years.firstOrNull { it < selectedYear }
                        val nextYear = years.lastOrNull { it > selectedYear }
                        Box(
                            modifier = Modifier
                                .size(26.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .clickable(enabled = previousYear != null) {
                                    previousYear?.let { selectedYear = it }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ChevronLeft,
                                contentDescription = "Ano anterior",
                                tint = if (previousYear != null) HistoryMuted else Color(0xFF3A434C),
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        Text(
                            text = selectedYear.toString(),
                            modifier = Modifier.width(52.dp),
                            textAlign = TextAlign.Center,
                            fontFamily = BarlowCondensed,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 18.sp,
                            letterSpacing = 0.6.sp,
                            color = Lane
                        )
                        Box(
                            modifier = Modifier
                                .size(26.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .clickable(enabled = nextYear != null) {
                                    nextYear?.let { selectedYear = it }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ChevronRight,
                                contentDescription = "Próximo ano",
                                tint = if (nextYear != null) HistoryMuted else Color(0xFF3A434C),
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                    Row(
                        modifier = Modifier
                            .height(34.dp)
                            .clip(RoundedCornerShape(11.dp))
                            .background(RoadYellow.copy(alpha = 0.12f))
                            .border(1.dp, RoadYellow.copy(alpha = 0.28f), RoundedCornerShape(11.dp))
                            .clickable(enabled = yearHistory.months.isNotEmpty()) {
                                export("historico-${selectedYear}.xls", buildYearExcel(yearHistory))
                            }
                            .padding(horizontal = 11.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Download,
                            contentDescription = null,
                            tint = RoadYellow,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = "EXPORTAR ANO",
                            fontFamily = BarlowCondensed,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.5.sp,
                            letterSpacing = 0.8.sp,
                            color = RoadYellow
                        )
                    }
                }

                YearSummaryCard(history = yearHistory)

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
                }

                if (yearHistory.months.isEmpty()) {
                    EmptyYearCard(selectedYear)
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                        yearHistory.months.forEach { month ->
                            val expanded = expandedMonth == month.month.monthValue
                            MonthCard(
                                summary = month,
                                expanded = expanded,
                                onToggle = {
                                    expandedMonth = if (expanded) null else month.month.monthValue
                                },
                                onExportMonth = {
                                    export(
                                        "historico-${month.month.monthValue.toString().padStart(2, '0')}-${month.month.year}.xls",
                                        buildMonthExcel(month, trips)
                                    )
                                },
                                onOpenTrips = {
                                    onOpenMonth(month.month.year, month.month.monthValue)
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
            }
        }
    }
}

@Composable
private fun HistoryTopBar(onOpenDrawer: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(54.dp)
            .padding(start = 16.dp, end = 18.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(11.dp)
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
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "CONTROLE DE ROTAS",
                fontFamily = Barlow,
                fontWeight = FontWeight.Bold,
                fontSize = 8.sp,
                lineHeight = 10.sp,
                letterSpacing = 1.7.sp,
                color = RoadYellow
            )
            Text(
                text = "HISTÓRICO",
                fontFamily = BarlowCondensed,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 25.sp,
                lineHeight = 26.sp,
                letterSpacing = 0.5.sp,
                color = Lane
            )
        }
        Image(
            painter = painterResource(R.drawable.ic_launcher),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(11.dp))
        )
    }
}

@Composable
private fun YearSummaryCard(history: YearHistory) {
    val shape = RoundedCornerShape(16.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 11.dp)
            .clip(shape)
            .background(Brush.verticalGradient(listOf(Color(0xFF1E252D), Asphalt800)))
            .border(1.dp, Asphalt700, shape)
            .drawBehind {
                val top = 13.dp.toPx()
                val height = (size.height - 26.dp.toPx()).coerceAtLeast(0f)
                drawRoundRect(
                    color = RoadYellow,
                    topLeft = Offset(0f, top),
                    size = Size(3.dp.toPx(), height),
                    cornerRadius = CornerRadius(3.dp.toPx())
                )
            }
            .padding(start = 15.dp, end = 13.dp, top = 11.dp, bottom = 11.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "RESUMO DO ANO",
                fontFamily = Barlow,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 8.5.sp,
                letterSpacing = 1.2.sp,
                color = RoadYellow
            )
            Text(
                text = "${history.year} • ${history.months.size} ${if (history.months.size == 1) "MÊS COM DADOS" else "MESES COM DADOS"}",
                fontFamily = Barlow,
                fontWeight = FontWeight.Bold,
                fontSize = 8.sp,
                letterSpacing = 0.6.sp,
                color = HistoryMuted
            )
        }
        Spacer(modifier = Modifier.height(3.dp))
        Row(verticalAlignment = Alignment.Bottom) {
            Text(
                text = formatCurrency(history.net),
                fontFamily = BarlowCondensed,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 32.sp,
                lineHeight = 34.sp,
                letterSpacing = 0.3.sp,
                color = Lane
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = "LÍQUIDO",
                fontFamily = Barlow,
                fontWeight = FontWeight.Bold,
                fontSize = 10.sp,
                letterSpacing = 0.8.sp,
                color = HistoryMuted,
                modifier = Modifier.padding(bottom = 4.dp)
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            SummaryStat(
                label = "BRUTO",
                value = formatCurrency(history.gross),
                modifier = Modifier.weight(1f)
            )
            SummaryStat(
                label = "DESPESAS",
                value = formatCurrency(history.expenses),
                valueColor = Color(0xFFF0A8A1),
                modifier = Modifier.weight(1f)
            )
            SummaryStat(
                label = "VIAGENS",
                value = history.tripCount.toString(),
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun SummaryStat(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    valueColor: Color = Lane
) {
    Column(
        modifier = modifier
            .drawBehind {
                drawRect(
                    color = Color(0xFF2B343E),
                    topLeft = Offset.Zero,
                    size = Size(size.width, 1.dp.toPx())
                )
            }
            .padding(top = 7.dp)
    ) {
        Text(
            text = label,
            fontFamily = Barlow,
            fontWeight = FontWeight.Bold,
            fontSize = 7.5.sp,
            letterSpacing = 0.8.sp,
            color = HistoryMuted
        )
        Text(
            text = value,
            fontFamily = BarlowCondensed,
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp,
            color = valueColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun EmptyYearCard(year: Int) {
    val shape = RoundedCornerShape(15.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(Card)
            .padding(horizontal = 16.dp, vertical = 22.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "SEM DADOS EM $year",
            fontFamily = BarlowCondensed,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 18.sp,
            letterSpacing = 0.5.sp,
            color = Ink
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Cadastre viagens para ver o fechamento mensal.",
            fontFamily = Barlow,
            fontWeight = FontWeight.SemiBold,
            fontSize = 11.sp,
            color = Muted,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun MonthCard(
    summary: HistoryMonthSummary,
    expanded: Boolean,
    onToggle: () -> Unit,
    onExportMonth: () -> Unit,
    onOpenTrips: () -> Unit
) {
    val shape = RoundedCornerShape(15.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(Card)
            .drawBehind {
                val top = 12.dp.toPx()
                val height = (size.height - 24.dp.toPx()).coerceAtLeast(0f)
                drawRoundRect(
                    color = RoadYellow,
                    topLeft = Offset(0f, top),
                    size = Size(3.dp.toPx(), height),
                    cornerRadius = CornerRadius(3.dp.toPx())
                )
            }
            .clickable { onToggle() }
            .padding(start = 14.dp, end = 12.dp, top = 10.dp, bottom = 10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = monthDisplayName(summary.month.monthValue).uppercase(),
                    fontFamily = BarlowCondensed,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 18.sp,
                    lineHeight = 19.sp,
                    letterSpacing = 0.4.sp,
                    color = Ink
                )
                Text(
                    text = "${summary.month.year} • ${summary.tripCount} ${if (summary.tripCount == 1) "viagem" else "viagens"} • ${formatKilometers(summary.totalKilometers.toDouble())}",
                    fontFamily = Barlow,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 9.5.sp,
                    color = Muted
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "LÍQUIDO",
                    fontFamily = Barlow,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 7.sp,
                    letterSpacing = 0.8.sp,
                    color = Muted
                )
                Text(
                    text = formatCurrency(summary.net),
                    fontFamily = BarlowCondensed,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 20.sp,
                    lineHeight = 21.sp,
                    color = Ink
                )
            }
        }

        if (!expanded) {
            Spacer(modifier = Modifier.height(5.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Bruto ${formatCurrency(summary.gross)} • Despesas ${formatCurrency(summary.expenses)}",
                    fontFamily = Barlow,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 9.5.sp,
                    color = Muted,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Icon(
                    imageVector = Icons.Rounded.ExpandMore,
                    contentDescription = "Expandir",
                    tint = HistoryLabel,
                    modifier = Modifier.size(16.dp)
                )
            }
            Spacer(modifier = Modifier.height(7.dp))
            MonthChips(summary = summary, showStops = false)
        } else {
            Spacer(modifier = Modifier.height(7.dp))
            MonthChips(summary = summary, showStops = true)

            Spacer(modifier = Modifier.height(9.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .drawBehind {
                        drawRect(
                            color = HistoryLine,
                            topLeft = Offset.Zero,
                            size = Size(size.width, 1.dp.toPx())
                        )
                    }
                    .padding(top = 8.dp)
            ) {
                Row(modifier = Modifier.fillMaxWidth()) {
                    DetailItem(
                        label = "Bruto",
                        value = formatCurrency(summary.gross),
                        modifier = Modifier.weight(1f)
                    )
                    DetailItem(
                        label = "Despesas",
                        value = formatCurrency(summary.expenses),
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(modifier = Modifier.height(7.dp))
                Row(modifier = Modifier.fillMaxWidth()) {
                    DetailItem(
                        label = "Gasolina",
                        value = formatCurrency(summary.gasolineCost),
                        modifier = Modifier.weight(1f)
                    )
                    DetailItem(
                        label = "Outros custos",
                        value = formatCurrency(summary.otherCost),
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(modifier = Modifier.height(7.dp))
                Row(modifier = Modifier.fillMaxWidth()) {
                    DetailItem(
                        label = "RodaCoop",
                        value = summary.billingGross?.let(::formatCurrency) ?: "—",
                        modifier = Modifier.weight(1f)
                    )
                    DetailItem(
                        label = "Diferença",
                        value = summary.billingDifference?.let { formatSignedCurrency(it.difference) } ?: "—",
                        valueColor = when (summary.billingDifference?.state) {
                            ComparisonState.ComparisonStatus.MORE -> Color(0xFF17693D)
                            ComparisonState.ComparisonStatus.LESS -> Color(0xFFA32621)
                            else -> Ink
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(modifier = Modifier.height(9.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    MonthActionButton(
                        text = "EXPORTAR MÊS",
                        icon = Icons.Rounded.Download,
                        primary = false,
                        onClick = onExportMonth,
                        modifier = Modifier.weight(1f)
                    )
                    MonthActionButton(
                        text = "VER VIAGENS",
                        icon = Icons.Rounded.Route,
                        primary = true,
                        onClick = onOpenTrips,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun MonthChips(summary: HistoryMonthSummary, showStops: Boolean) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        if (showStops) {
            HistoryChip(
                text = "${formatInteger(summary.totalStops)} paradas",
                icon = Icons.Rounded.Place,
                style = ChipStyle.NEUTRAL
            )
        }
        val billing = summary.billingGross
        val comparison = summary.billingDifference
        if (billing == null) {
            HistoryChip(
                text = "SEM FATURAMENTO RODACOOP",
                icon = Icons.Rounded.Remove,
                style = ChipStyle.NEUTRAL
            )
        } else {
            if (!showStops) {
                HistoryChip(
                    text = formatSignedCurrency(comparison?.difference ?: 0.0),
                    icon = when (comparison?.state) {
                        ComparisonState.ComparisonStatus.MORE -> Icons.Rounded.Add
                        ComparisonState.ComparisonStatus.LESS -> Icons.Rounded.Remove
                        else -> Icons.Rounded.Remove
                    },
                    style = when (comparison?.state) {
                        ComparisonState.ComparisonStatus.MORE -> ChipStyle.GREEN
                        ComparisonState.ComparisonStatus.LESS -> ChipStyle.RED
                        else -> ChipStyle.NEUTRAL
                    }
                )
            }
            HistoryChip(
                text = "RodaCoop ${formatCurrency(billing)}",
                icon = Icons.Rounded.Download,
                style = ChipStyle.NEUTRAL
            )
        }
    }
}

private enum class ChipStyle { NEUTRAL, GREEN, RED }

@Composable
private fun HistoryChip(
    text: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    style: ChipStyle
) {
    val background = when (style) {
        ChipStyle.GREEN -> HistoryGreen
        ChipStyle.RED -> HistoryRed
        ChipStyle.NEUTRAL -> Color(0xFFF2EEE4)
    }
    val borderColor = when (style) {
        ChipStyle.GREEN -> HistoryGreen
        ChipStyle.RED -> HistoryRed
        ChipStyle.NEUTRAL -> Color(0xFFE0D9CA)
    }
    val contentColor = when (style) {
        ChipStyle.NEUTRAL -> Color(0xFF4D565F)
        else -> Color.White
    }
    Row(
        modifier = Modifier
            .height(21.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(background)
            .border(1.dp, borderColor, RoundedCornerShape(6.dp))
            .padding(horizontal = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = contentColor,
            modifier = Modifier.size(10.dp)
        )
        Text(
            text = text,
            fontFamily = Barlow,
            fontWeight = FontWeight.Bold,
            fontSize = 9.sp,
            lineHeight = 11.sp,
            color = contentColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun DetailItem(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    valueColor: Color = Ink
) {
    Column(modifier = modifier) {
        Text(
            text = label.uppercase(),
            fontFamily = Barlow,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 7.5.sp,
            letterSpacing = 0.7.sp,
            color = HistoryLabel
        )
        Text(
            text = value,
            fontFamily = Barlow,
            fontWeight = FontWeight.Bold,
            fontSize = 12.5.sp,
            color = valueColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun MonthActionButton(
    text: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    primary: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(9.dp)
    Row(
        modifier = modifier
            .height(32.dp)
            .clip(shape)
            .background(
                if (primary) {
                    Brush.verticalGradient(listOf(Color(0xFFFFD24A), RoadYellow))
                } else {
                    Brush.verticalGradient(listOf(Color(0xFFF7F4EC), Color(0xFFF7F4EC)))
                }
            )
            .border(1.dp, if (primary) Color(0xFFE6AC08) else HistoryLine, shape)
            .clickable { onClick() }
            .padding(horizontal = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (primary) Ink else Color(0xFF3D454D),
            modifier = Modifier.size(12.dp)
        )
        Spacer(modifier = Modifier.width(5.dp))
        Text(
            text = text,
            fontFamily = BarlowCondensed,
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp,
            letterSpacing = 0.7.sp,
            color = if (primary) Ink else Color(0xFF3D454D),
            maxLines = 1
        )
    }
}

private fun shareExcel(context: Context, fileName: String, bytes: ByteArray) {
    val dir = File(context.cacheDir, "shared").apply { mkdirs() }
    val file = File(dir, fileName)
    file.writeBytes(bytes)
    val uri = FileProvider.getUriForFile(
        context,
        "${context.packageName}.fileprovider",
        file
    )
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "application/vnd.ms-excel"
        putExtra(Intent.EXTRA_STREAM, uri)
        putExtra(Intent.EXTRA_SUBJECT, "Histórico - Controle de Rotas")
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    val chooser = Intent.createChooser(intent, "Exportar histórico").apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    context.startActivity(chooser)
}
