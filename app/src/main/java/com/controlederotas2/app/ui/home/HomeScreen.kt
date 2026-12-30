package com.controlederotas2.app.ui.home

import androidx.compose.foundation.Canvas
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
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.LocalGasStation
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.RadioButtonChecked
import androidx.compose.material.icons.rounded.Route
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.TrendingDown
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.controlederotas2.app.R
import com.controlederotas2.app.data.BillingRecord
import com.controlederotas2.app.data.LocalTrip
import com.controlederotas2.app.domain.ComparisonState
import com.controlederotas2.app.domain.HomeDashboard
import com.controlederotas2.app.domain.HomePeriod
import com.controlederotas2.app.domain.computeHome
import com.controlederotas2.app.domain.formatCompactCurrency
import com.controlederotas2.app.domain.formatCurrency
import com.controlederotas2.app.domain.formatInteger
import com.controlederotas2.app.domain.formatKilometers
import com.controlederotas2.app.ui.theme.Asphalt700
import com.controlederotas2.app.ui.theme.Asphalt800
import com.controlederotas2.app.ui.theme.Asphalt950
import com.controlederotas2.app.ui.theme.Barlow
import com.controlederotas2.app.ui.theme.BarlowCondensed
import com.controlederotas2.app.ui.theme.Card
import com.controlederotas2.app.ui.theme.Ink
import com.controlederotas2.app.ui.theme.Lane
import com.controlederotas2.app.ui.theme.Line
import com.controlederotas2.app.ui.theme.Muted
import com.controlederotas2.app.ui.theme.RoadYellow
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.log10
import kotlin.math.pow

private val HomeMuted = Color(0xFF8F99A3)
private val HomeMutedDark = Color(0xFF7F8992)
private val HomeRed = Color(0xFFC9302C)
private val HomeRedSoft = Color(0xFFA52E25)
private val HomeGreen = Color(0xFF1F8F55)
private val HomeBlue = Color(0xFF3F97D1)
private val HomeYellowDeep = Color(0xFF9A6B00)
private val HomeChipNeutralBg = Color(0xFFE7EAEE)
private val HomeChipNeutralText = Color(0xFF414A52)

private val monthNamesFull = listOf(
    "Janeiro", "Fevereiro", "Março", "Abril", "Maio", "Junho",
    "Julho", "Agosto", "Setembro", "Outubro", "Novembro", "Dezembro"
)

private fun formatMonth(month: YearMonth): String =
    "${monthNamesFull[month.monthValue - 1]} ${month.year}"

private fun formatDayMonth(date: java.time.LocalDate): String =
    date.format(DateTimeFormatter.ofPattern("dd/MM", Locale("pt", "BR")))

@Composable
fun HomeScreen(
    onOpenDrawer: () -> Unit,
    trips: List<LocalTrip>,
    billing: List<BillingRecord>,
    modifier: Modifier = Modifier
) {
    var selectedMonth by remember { mutableStateOf(YearMonth.now()) }
    var selectedPeriod by remember { mutableStateOf(HomePeriod.TOTAL) }
    var periodMenuExpanded by remember { mutableStateOf(false) }
    var bonusExpanded by remember { mutableStateOf(false) }

    val data = remember(trips, billing, selectedMonth, selectedPeriod) {
        computeHome(trips, billing, selectedMonth, selectedPeriod)
    }

    val monthOptions = remember(selectedMonth) {
        (0..11).map { selectedMonth.minusMonths(it.toLong()) }
    }

    Column(
        modifier = modifier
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
            .padding(bottom = 86.dp)
    ) {
        HomeTopBar(onOpenDrawer = onOpenDrawer)

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(2.dp))

            // Period selector
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(34.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Box {
                    Row(
                        modifier = Modifier
                            .height(34.dp)
                            .clip(RoundedCornerShape(11.dp))
                            .background(Asphalt800)
                            .border(1.dp, Asphalt700, RoundedCornerShape(11.dp))
                            .clickable { periodMenuExpanded = true }
                            .padding(start = 10.dp, end = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CalendarMonth,
                            contentDescription = null,
                            tint = RoadYellow,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = formatMonth(selectedMonth),
                            fontFamily = Barlow,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp,
                            color = Lane
                        )
                        Icon(
                            imageVector = Icons.Rounded.ExpandMore,
                            contentDescription = "Escolher mês",
                            tint = Color(0xFF9AA3AC),
                            modifier = Modifier.size(14.dp)
                        )
                    }
                    DropdownMenu(
                        expanded = periodMenuExpanded,
                        onDismissRequest = { periodMenuExpanded = false },
                        containerColor = Asphalt800
                    ) {
                        monthOptions.forEach { month ->
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = formatMonth(month),
                                        fontFamily = Barlow,
                                        fontWeight = if (month == selectedMonth) FontWeight.Bold else FontWeight.Normal,
                                        fontSize = 13.sp,
                                        color = if (month == selectedMonth) RoadYellow else Lane
                                    )
                                },
                                onClick = {
                                    selectedMonth = month
                                    periodMenuExpanded = false
                                }
                            )
                        }
                    }
                }
                Text(
                    text = when (selectedPeriod) {
                        HomePeriod.TOTAL -> "Período: mês atual"
                        HomePeriod.FIRST_FORTNIGHT -> "Período: 1ª quinzena"
                        HomePeriod.SECOND_FORTNIGHT -> "Período: 2ª quinzena"
                    },
                    fontFamily = Barlow,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 10.sp,
                    color = HomeMuted
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Segmented period
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(34.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Asphalt800)
                    .border(1.dp, Asphalt700, RoundedCornerShape(12.dp))
                    .padding(3.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                HomePeriod.entries.forEach { period ->
                    val active = period == selectedPeriod
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(26.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(
                                if (active) {
                                    Brush.verticalGradient(listOf(Color(0xFFFFD24A), RoadYellow))
                                } else {
                                    Brush.verticalGradient(listOf(Color.Transparent, Color.Transparent))
                                }
                            )
                            .clickable { selectedPeriod = period },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = period.label,
                            fontFamily = Barlow,
                            fontWeight = if (active) FontWeight.Bold else FontWeight.SemiBold,
                            fontSize = 11.sp,
                            color = if (active) Ink else Color(0xFFA8B0B8)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            ProfitCard(data)

            Spacer(modifier = Modifier.height(8.dp))

            BillingCards(data)

            Spacer(modifier = Modifier.height(8.dp))

            BonusStrip(
                data = data,
                expanded = bonusExpanded,
                onToggle = { bonusExpanded = !bonusExpanded }
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Rendimento header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(22.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "RENDIMENTO LÍQUIDO",
                    fontFamily = BarlowCondensed,
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp,
                    letterSpacing = 0.9.sp,
                    color = Lane
                )
                val trend = data.netTrendPercent
                if (trend != null) {
                    Row(
                        modifier = Modifier
                            .height(21.dp)
                            .clip(RoundedCornerShape(7.dp))
                            .background(Color(0xFF2E9B5F).copy(alpha = 0.18f))
                            .border(1.dp, Color(0xFF7DE0A4).copy(alpha = 0.25f), RoundedCornerShape(7.dp))
                            .padding(horizontal = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.TrendingUp,
                            contentDescription = null,
                            tint = Color(0xFF8BE3AD),
                            modifier = Modifier.size(11.dp)
                        )
                        Text(
                            text = "${if (trend >= 0) "+" else "−"}${"%.1f".format(Locale("pt", "BR"), abs(trend))}% vs. mês anterior",
                            fontFamily = Barlow,
                            fontWeight = FontWeight.Bold,
                            fontSize = 9.sp,
                            color = Color(0xFF8BE3AD)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            ChartCard(data)

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(20.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "VIAGENS E GANHOS",
                    fontFamily = BarlowCondensed,
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp,
                    letterSpacing = 0.9.sp,
                    color = Lane
                )
                Text(
                    text = "4 INDICADORES • VS. RODACOOP",
                    fontFamily = Barlow,
                    fontWeight = FontWeight.Bold,
                    fontSize = 9.sp,
                    letterSpacing = 0.9.sp,
                    color = HomeMutedDark
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            MetricsGrid(data)
        }
    }
}

@Composable
private fun HomeTopBar(onOpenDrawer: () -> Unit) {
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
                text = "DASHBOARD DE VIAGENS",
                fontFamily = Barlow,
                fontWeight = FontWeight.Bold,
                fontSize = 8.sp,
                lineHeight = 10.sp,
                letterSpacing = 1.7.sp,
                color = RoadYellow
            )
            Text(
                text = "INÍCIO",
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
private fun ProfitCard(data: HomeDashboard) {
    val shape = RoundedCornerShape(19.dp)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(88.dp)
            .shadow(10.dp, shape, ambientColor = Color(0xFFE6AC08), spotColor = Color(0xFFE6AC08))
            .clip(shape)
            .background(
                Brush.linearGradient(
                    listOf(Color(0xFFFFD75A), RoadYellow, Color(0xFFF2B70F))
                )
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val path = Path().apply {
                moveTo(size.width * 0.04f, size.height * 1.02f)
                cubicTo(
                    size.width * 0.23f, size.height * 0.76f,
                    size.width * 0.45f, size.height * 0.71f,
                    size.width * 0.58f, size.height * 0.52f
                )
                cubicTo(
                    size.width * 0.69f, size.height * 0.36f,
                    size.width * 0.66f, size.height * 0.14f,
                    size.width * 0.97f, size.height * 0.03f
                )
            }
            drawPath(
                path = path,
                color = Ink.copy(alpha = 0.16f),
                style = Stroke(width = 24.dp.toPx(), cap = StrokeCap.Round)
            )
            drawPath(
                path = path,
                color = Color(0xFFFFD75A).copy(alpha = 0.9f),
                style = Stroke(
                    width = 2.2.dp.toPx(),
                    cap = StrokeCap.Round,
                    pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(
                        floatArrayOf(7.dp.toPx(), 8.dp.toPx())
                    )
                )
            )
        }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 9.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "LUCRO LÍQUIDO",
                    fontFamily = Barlow,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 9.sp,
                    letterSpacing = 1.7.sp,
                    color = Ink.copy(alpha = 0.7f)
                )
                Row(
                    modifier = Modifier
                        .height(20.dp)
                        .clip(RoundedCornerShape(7.dp))
                        .background(Ink.copy(alpha = 0.12f))
                        .padding(horizontal = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "MÊS ATUAL",
                        fontFamily = Barlow,
                        fontWeight = FontWeight.Bold,
                        fontSize = 8.sp,
                        letterSpacing = 0.6.sp,
                        color = Ink.copy(alpha = 0.78f)
                    )
                }
            }
            Text(
                text = formatCurrency(data.net),
                fontFamily = BarlowCondensed,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 32.sp,
                lineHeight = 32.sp,
                letterSpacing = 0.2.sp,
                color = Ink
            )
            Text(
                text = "Faturamento bruto ${formatCurrency(data.gross)}  •  Gastos ${formatCurrency(data.expenses)}",
                fontFamily = Barlow,
                fontWeight = FontWeight.SemiBold,
                fontSize = 10.sp,
                color = Ink.copy(alpha = 0.72f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun BillingCards(data: HomeDashboard) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Faturamento bruto + RodaCoop
        Box(
            modifier = Modifier
                .weight(1.22f)
                .height(92.dp)
                .clip(RoundedCornerShape(15.dp))
                .background(Card)
        ) {
            Box(
                modifier = Modifier
                    .padding(top = 12.dp, bottom = 12.dp)
                    .width(3.dp)
                    .clip(RoundedCornerShape(topEnd = 3.dp, bottomEnd = 3.dp))
                    .background(RoadYellow)
            )
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(start = 14.dp, end = 10.dp, top = 8.dp, bottom = 8.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.TrendingUp,
                        contentDescription = null,
                        tint = HomeYellowDeep,
                        modifier = Modifier.size(12.dp)
                    )
                    Text(
                        text = "FATURAMENTO BRUTO",
                        fontFamily = Barlow,
                        fontWeight = FontWeight.Bold,
                        fontSize = 8.5.sp,
                        lineHeight = 10.sp,
                        letterSpacing = 1.sp,
                        color = Muted
                    )
                }
                Text(
                    text = formatCurrency(data.gross),
                    fontFamily = BarlowCondensed,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 22.sp,
                    lineHeight = 23.sp,
                    color = Ink,
                    maxLines = 1
                )
                val billingGross = data.billingGross
                if (billingGross == null) {
                    Text(
                        text = "RodaCoop sem dados",
                        fontFamily = Barlow,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 9.sp,
                        lineHeight = 10.sp,
                        color = Muted,
                        maxLines = 1
                    )
                    Spacer(modifier = Modifier.height(5.dp))
                    DiffBadge(
                        text = "SEM FATURAMENTO RODACOOP",
                        backgroundColor = HomeChipNeutralBg,
                        textColor = HomeChipNeutralText
                    )
                } else {
                    Row(
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "RodaCoop",
                            fontFamily = Barlow,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 9.sp,
                            lineHeight = 10.sp,
                            color = Muted
                        )
                        Text(
                            text = formatCurrency(billingGross),
                            fontFamily = Barlow,
                            fontWeight = FontWeight.Bold,
                            fontSize = 9.sp,
                            lineHeight = 10.sp,
                            color = Ink
                        )
                    }
                    Spacer(modifier = Modifier.height(5.dp))
                    val comparison = data.billingDifference
                    val shortage = data.shortage ?: 0.0
                    when (comparison?.state) {
                        ComparisonState.ComparisonStatus.LESS -> DiffBadge(
                            text = "FALTA RECEBER ${formatCurrency(shortage)}",
                            backgroundColor = HomeRed,
                            textColor = Color.White
                        )
                        ComparisonState.ComparisonStatus.MORE -> DiffBadge(
                            text = "RECEBIDO A MAIS ${formatCurrency(abs(shortage))}",
                            backgroundColor = HomeGreen,
                            textColor = Color.White
                        )
                        else -> DiffBadge(
                            text = "BATEU",
                            backgroundColor = HomeChipNeutralBg,
                            textColor = HomeChipNeutralText
                        )
                    }
                }
            }
        }

        // Despesas totais
        Box(
            modifier = Modifier
                .weight(1f)
                .height(92.dp)
                .clip(RoundedCornerShape(15.dp))
                .background(Card)
        ) {
            Box(
                modifier = Modifier
                    .padding(top = 12.dp, bottom = 12.dp)
                    .width(3.dp)
                    .clip(RoundedCornerShape(topEnd = 3.dp, bottomEnd = 3.dp))
                    .background(Color(0xFFD35044))
            )
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(start = 14.dp, end = 10.dp, top = 8.dp, bottom = 8.dp),
                verticalArrangement = Arrangement.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.TrendingDown,
                        contentDescription = null,
                        tint = Color(0xFFC44338),
                        modifier = Modifier.size(12.dp)
                    )
                    Text(
                        text = "DESPESAS TOTAIS",
                        fontFamily = Barlow,
                        fontWeight = FontWeight.Bold,
                        fontSize = 8.5.sp,
                        letterSpacing = 1.sp,
                        color = Muted
                    )
                }
                Text(
                    text = formatCurrency(data.expenses),
                    fontFamily = BarlowCondensed,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 22.sp,
                    lineHeight = 23.sp,
                    color = HomeRedSoft,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun DiffBadge(text: String, backgroundColor: Color, textColor: Color) {
    Box(
        modifier = Modifier
            .height(20.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(backgroundColor)
            .padding(horizontal = 7.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            fontFamily = Barlow,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 8.5.sp,
            lineHeight = 10.sp,
            letterSpacing = 0.3.sp,
            color = textColor,
            maxLines = 1
        )
    }
}

@Composable
private fun BonusStrip(
    data: HomeDashboard,
    expanded: Boolean,
    onToggle: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(11.dp))
            .background(Asphalt800)
            .border(1.dp, Asphalt700, RoundedCornerShape(11.dp))
            .clickable { onToggle() }
            .padding(horizontal = 10.dp, vertical = 7.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(22.dp)
                    .clip(RoundedCornerShape(7.dp))
                    .background(RoadYellow.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.WbSunny,
                    contentDescription = null,
                    tint = RoadYellow,
                    modifier = Modifier.size(13.dp)
                )
            }
            Text(
                text = "Adicional domingo/feriado",
                fontFamily = Barlow,
                fontWeight = FontWeight.SemiBold,
                fontSize = 10.sp,
                color = Color(0xFFD7DCE1),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = formatCurrency(data.additionalBonus),
                fontFamily = BarlowCondensed,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 15.sp,
                color = RoadYellow,
                maxLines = 1
            )
            val billingAdditional = data.billingAdditional
            if (billingAdditional != null) {
                Text(
                    text = "RodaCoop ${formatCurrency(billingAdditional)}",
                    fontFamily = Barlow,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 8.sp,
                    color = HomeMuted,
                    maxLines = 1
                )
                val comparison = data.additionalDifference
                val chipText = chipText(comparison, ChipUnit.CURRENCY)
                if (chipText != null && comparison != null) {
                    val colors = chipColors(comparison.state)
                    Box(
                        modifier = Modifier
                            .height(19.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(colors.first)
                            .padding(horizontal = 6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = chipText,
                            fontFamily = Barlow,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 8.5.sp,
                            color = colors.second,
                            maxLines = 1
                        )
                    }
                }
            }
            Icon(
                imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                contentDescription = if (expanded) "Recolher" else "Expandir",
                tint = HomeMuted,
                modifier = Modifier.size(14.dp)
            )
        }
        if (expanded) {
            Spacer(modifier = Modifier.height(6.dp))
            if (data.sundayDates.isNotEmpty()) {
                Text(
                    text = "Domingos: ${data.sundayDates.joinToString { formatDayMonth(it) }} • ${formatCurrency(data.sundayBonus)}",
                    fontFamily = Barlow,
                    fontSize = 9.sp,
                    color = Color(0xFFB3BBC3)
                )
            }
            if (data.holidayDates.isNotEmpty()) {
                Text(
                    text = "Feriados: ${data.holidayDates.joinToString { formatDayMonth(it) }} • ${formatCurrency(data.holidayBonus)}",
                    fontFamily = Barlow,
                    fontSize = 9.sp,
                    color = Color(0xFFB3BBC3)
                )
            }
            if (data.sundayDates.isEmpty() && data.holidayDates.isEmpty()) {
                Text(
                    text = "Nenhum domingo ou feriado trabalhado no período.",
                    fontFamily = Barlow,
                    fontSize = 9.sp,
                    color = Color(0xFFB3BBC3)
                )
            }
        }
    }
}

@Composable
private fun ChartCard(data: HomeDashboard) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .height(146.dp)
            .clip(RoundedCornerShape(17.dp))
            .background(Card)
            .padding(start = 12.dp, end = 12.dp, top = 9.dp, bottom = 5.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "Líquido x Gastos",
                    fontFamily = Barlow,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = Ink
                )
                Text(
                    text = " • últimos 7 meses",
                    fontFamily = Barlow,
                    fontWeight = FontWeight.Medium,
                    fontSize = 10.sp,
                    color = Muted
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                LegendItem(color = Color(0xFFF2B70F), label = "Líquido")
                LegendItem(color = HomeBlue, label = "Gastos")
            }
        }
        Spacer(modifier = Modifier.height(3.dp))
        NetExpenseChart(
            data = data,
            modifier = Modifier
                .fillMaxWidth()
                .height(108.dp)
        )
    }
}

@Composable
private fun LegendItem(color: Color, label: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(7.dp)
                .clip(RoundedCornerShape(50))
                .background(color)
        )
        Text(
            text = label,
            fontFamily = Barlow,
            fontWeight = FontWeight.SemiBold,
            fontSize = 9.sp,
            color = Muted
        )
    }
}

@Composable
private fun NetExpenseChart(data: HomeDashboard, modifier: Modifier = Modifier) {
    val textMeasurer = rememberTextMeasurer()
    val points = data.chart
    val labelStyle = TextStyle(
        fontFamily = Barlow,
        fontWeight = FontWeight.SemiBold,
        fontSize = 8.5.sp,
        color = Color(0xFF7C8288)
    )
    val monthStyle = TextStyle(
        fontFamily = Barlow,
        fontWeight = FontWeight.SemiBold,
        fontSize = 8.5.sp,
        color = Color(0xFF7C8288)
    )
    val lastMonthStyle = TextStyle(
        fontFamily = Barlow,
        fontWeight = FontWeight.Bold,
        fontSize = 8.5.sp,
        color = Ink
    )

    Canvas(modifier = modifier) {
        if (points.isEmpty()) return@Canvas
        val axisWidth = 42.dp.toPx()
        val topPad = 8.dp.toPx()
        val bottomPad = 18.dp.toPx()
        val chartLeft = axisWidth
        val chartRight = size.width - 2.dp.toPx()
        val chartTop = topPad
        val chartBottom = size.height - bottomPad
        val chartHeight = chartBottom - chartTop
        val chartWidth = chartRight - chartLeft

        val maxValue = points.maxOfOrNull { maxOf(it.net, it.expenses) } ?: 0.0
        val raw = (maxValue.coerceAtLeast(1.0)) * 1.1
        val magnitude = 10.0.pow(floor(log10(raw)))
        val step = when {
            raw / magnitude > 5.0 -> magnitude * 2
            raw / magnitude > 2.0 -> magnitude
            else -> magnitude / 2
        }
        val niceMax = (ceil(raw / step) * step).coerceAtLeast(step)

        val gridColor = Color(0xFFE3DED2)
        val gridYs = listOf(chartTop, (chartTop + chartBottom) / 2f, chartBottom)
        val gridValues = listOf(niceMax, niceMax / 2.0, 0.0)
        gridYs.forEachIndexed { index, y ->
            drawLine(
                color = gridColor,
                start = Offset(chartLeft, y),
                end = Offset(chartRight, y),
                strokeWidth = 1.dp.toPx()
            )
            val text = formatCompactCurrency(gridValues[index])
            val measured = textMeasurer.measure(text, labelStyle)
            drawText(
                textLayoutResult = measured,
                topLeft = Offset(0f, y - measured.size.height / 2f)
            )
        }

        val groupWidth = chartWidth / points.size
        val barWidth = minOf(groupWidth * 0.24f, 13.dp.toPx())
        val barGap = 2.5.dp.toPx()
        val corner = CornerRadius(3.5.dp.toPx(), 3.5.dp.toPx())

        val netCenters = mutableListOf<Offset>()
        points.forEachIndexed { index, point ->
            val centerX = chartLeft + groupWidth * index + groupWidth / 2f
            val netHeight = (point.net / niceMax).toFloat().coerceIn(0f, 1f) * chartHeight
            val expenseHeight = (point.expenses / niceMax).toFloat().coerceIn(0f, 1f) * chartHeight

            val netTop = chartBottom - netHeight
            val expenseTop = chartBottom - expenseHeight

            drawRoundRect(
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFFFFD24A), Color(0xFFF2B70F)),
                    startY = netTop,
                    endY = chartBottom
                ),
                topLeft = Offset(centerX - barWidth - barGap / 2f, netTop),
                size = Size(barWidth, netHeight),
                cornerRadius = corner
            )
            drawRoundRect(
                color = HomeBlue,
                topLeft = Offset(centerX + barGap / 2f, expenseTop),
                size = Size(barWidth, expenseHeight),
                cornerRadius = corner
            )
            netCenters += Offset(centerX, netTop)

            val isLast = index == points.lastIndex
            val measured = textMeasurer.measure(
                point.label,
                if (isLast) lastMonthStyle else monthStyle
            )
            drawText(
                textLayoutResult = measured,
                topLeft = Offset(
                    centerX - measured.size.width / 2f,
                    chartBottom + 8.dp.toPx()
                )
            )
        }

        val linePath = Path().apply {
            netCenters.forEachIndexed { index, point ->
                if (index == 0) moveTo(point.x, point.y) else lineTo(point.x, point.y)
            }
        }
        drawPath(
            path = linePath,
            color = HomeYellowDeep,
            style = Stroke(width = 2.2.dp.toPx(), cap = StrokeCap.Round)
        )
        netCenters.forEachIndexed { index, point ->
            drawCircle(
                color = Card,
                radius = (if (index == netCenters.lastIndex) 3.4.dp else 3.dp).toPx(),
                center = point,
                style = Stroke(width = 1.8.dp.toPx())
            )
            drawCircle(
                color = HomeYellowDeep,
                radius = (if (index == netCenters.lastIndex) 3.4.dp else 3.dp).toPx(),
                center = point,
                style = Stroke(width = 2.dp.toPx())
            )
        }
    }
}

@Composable
private fun MetricsGrid(data: HomeDashboard) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            MetricCard(
                label = "Abastecimento e despesas",
                icon = Icons.Rounded.LocalGasStation,
                iconTint = HomeYellowDeep,
                iconBackground = Color(0xFFFFF3D0),
                value = formatCurrency(data.expenses),
                details = listOf(
                    "Gasolina ${formatCurrency(data.gasolineCost)}",
                    "Extras ${formatCurrency(data.otherCost)}"
                ),
                compareLabel = null,
                compareChip = null,
                modifier = Modifier.weight(1f)
            )
            MetricCard(
                label = "Quilometragem e ganho por KM",
                icon = Icons.Rounded.Speed,
                iconTint = Color(0xFF2674A8),
                iconBackground = Color(0xFFE3F1FB),
                value = formatKilometers(data.totalKilometers.toDouble()),
                details = listOf("Ganho por KM ${formatCurrency(data.kilometerEarnings)}"),
                compareLabel = data.billingKilometers?.let { "RodaCoop ${formatKilometers(it)}" },
                compareChip = chipText(data.kilometerDifference, ChipUnit.KM),
                compareState = data.kilometerDifference?.state,
                modifier = Modifier.weight(1f)
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            MetricCard(
                label = "Viagens e ganhos fixos",
                icon = Icons.Rounded.Route,
                iconTint = Color(0xFF8A5F00),
                iconBackground = Color(0xFFFFF0BF),
                value = "${formatInteger(data.tripCount)} ${if (data.tripCount == 1) "viagem" else "viagens"}",
                details = listOf("Ganho fixo ${formatCurrency(data.baseEarnings)}"),
                compareLabel = data.billingTrips?.let { "RodaCoop ${formatInteger(it)} ${if (it == 1) "viagem" else "viagens"}" },
                compareChip = chipText(data.tripDifference, ChipUnit.TRIPS),
                compareState = data.tripDifference?.state,
                modifier = Modifier.weight(1f)
            )
            MetricCard(
                label = "Paradas e ganho por parada",
                icon = Icons.Rounded.RadioButtonChecked,
                iconTint = Color(0xFF1E7A4A),
                iconBackground = Color(0xFFE7F5EC),
                value = "${formatInteger(data.totalStops)} ${if (data.totalStops == 1) "parada" else "paradas"}",
                details = listOf("R$ 0,30 cada • ${formatCurrency(data.stopEarnings)}"),
                compareLabel = data.billingStops?.let { "RodaCoop ${formatInteger(it)} paradas" },
                compareChip = chipText(data.stopDifference, ChipUnit.STOPS),
                compareState = data.stopDifference?.state,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

private enum class ChipUnit { CURRENCY, KM, TRIPS, STOPS }

private fun chipText(comparison: ComparisonState?, unit: ChipUnit): String? {
    if (comparison == null) return null
    if (comparison.state == ComparisonState.ComparisonStatus.EQUAL) return "Bateu"
    val sign = if (comparison.difference > 0) "+" else "−"
    val value = abs(comparison.difference)
    return when (unit) {
        ChipUnit.CURRENCY -> "$sign${formatCurrency(value)}"
        ChipUnit.KM -> "$sign${formatKilometers(value)}"
        ChipUnit.TRIPS -> "$sign${formatInteger(value.toInt())} ${if (value.toInt() == 1) "viagem" else "viagens"}"
        ChipUnit.STOPS -> "$sign${formatInteger(value.toInt())} ${if (value.toInt() == 1) "parada" else "paradas"}"
    }
}

private fun chipColors(state: ComparisonState.ComparisonStatus): Pair<Color, Color> = when (state) {
    ComparisonState.ComparisonStatus.MORE -> HomeGreen to Color.White
    ComparisonState.ComparisonStatus.LESS -> HomeRed to Color.White
    ComparisonState.ComparisonStatus.EQUAL -> HomeChipNeutralBg to HomeChipNeutralText
}

@Composable
private fun MetricCard(
    label: String,
    icon: ImageVector,
    iconTint: Color,
    iconBackground: Color,
    value: String,
    details: List<String>,
    compareLabel: String?,
    compareChip: String?,
    compareState: ComparisonState.ComparisonStatus? = null,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .height(95.dp)
            .clip(RoundedCornerShape(15.dp))
            .background(Card)
            .padding(horizontal = 10.dp, vertical = 8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = label.uppercase(),
                fontFamily = Barlow,
                fontWeight = FontWeight.Bold,
                fontSize = 8.sp,
                lineHeight = 10.sp,
                letterSpacing = 0.55.sp,
                color = Muted,
                modifier = Modifier.weight(1f)
            )
            Box(
                modifier = Modifier
                    .size(21.dp)
                    .clip(RoundedCornerShape(7.dp))
                    .background(iconBackground),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(13.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = value,
            fontFamily = BarlowCondensed,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 19.sp,
            lineHeight = 20.sp,
            color = Ink,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        details.forEach { detail ->
            Text(
                text = detail,
                fontFamily = Barlow,
                fontWeight = FontWeight.Medium,
                fontSize = 8.5.sp,
                lineHeight = 11.sp,
                color = Muted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Spacer(modifier = Modifier.weight(1f))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(Color(0xFFDDD6C8).copy(alpha = 0.8f))
        )
        Spacer(modifier = Modifier.height(4.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = compareLabel ?: "Sem comparação RodaCoop",
                fontFamily = Barlow,
                fontWeight = FontWeight.SemiBold,
                fontSize = 8.sp,
                color = if (compareLabel != null) Muted else Color(0xFF9A9F9F),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            if (compareChip != null) {
                val state = compareState ?: ComparisonState.ComparisonStatus.EQUAL
                val colors = chipColors(state)
                Spacer(modifier = Modifier.width(4.dp))
                Box(
                    modifier = Modifier
                        .height(17.dp)
                        .clip(RoundedCornerShape(5.dp))
                        .background(colors.first)
                        .padding(horizontal = 5.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = compareChip,
                        fontFamily = Barlow,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 8.sp,
                        color = colors.second,
                        maxLines = 1
                    )
                }
            }
        }
    }
}
