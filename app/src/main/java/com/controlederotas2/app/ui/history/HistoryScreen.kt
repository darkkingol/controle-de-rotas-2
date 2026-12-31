package com.controlederotas2.app.ui.history

import android.content.Context
import android.content.Intent
import android.widget.Toast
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
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import com.controlederotas2.app.data.BillingRecord
import com.controlederotas2.app.data.LocalTrip
import com.controlederotas2.app.domain.HistoryMonthSummary
import com.controlederotas2.app.domain.buildMonthExcel
import com.controlederotas2.app.domain.buildYearExcel
import com.controlederotas2.app.domain.computeYearHistory
import com.controlederotas2.app.domain.formatCurrency
import com.controlederotas2.app.domain.formatSignedCurrency
import com.controlederotas2.app.domain.historyYears
import com.controlederotas2.app.domain.monthDisplayName
import com.controlederotas2.app.ui.theme.Asphalt700
import com.controlederotas2.app.ui.theme.Asphalt800
import com.controlederotas2.app.ui.theme.Asphalt950
import com.controlederotas2.app.ui.theme.Barlow
import com.controlederotas2.app.ui.theme.BarlowCondensed
import com.controlederotas2.app.ui.theme.Lane
import com.controlederotas2.app.ui.theme.Muted
import com.controlederotas2.app.ui.theme.RoadYellow
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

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
    var selectedYear by rememberSaveable { mutableStateOf(years.firstOrNull() ?: 2026) }
    if (selectedYear !in years && years.isNotEmpty()) {
        selectedYear = years.first()
    }

    val yearHistory = remember(trips, billing, selectedYear) {
        computeYearHistory(trips, billing, selectedYear)
    }
    // Fonte unica (tela e exportacao): billing real do ano via computeYearHistory.
    val effectiveBillingGross = yearHistory.billingGross
    val billingDifference = yearHistory.billingDifference

    val scope = rememberCoroutineScope()
    var exportMessage by remember { mutableStateOf<String?>(null) }
    var exportIsError by remember { mutableStateOf(false) }

    fun shareExcel(name: String, buildBytes: () -> ByteArray) {
        scope.launch {
            exportMessage = null
            try {
                val uri = withContext(Dispatchers.IO) {
                    val dir = File(context.cacheDir, "shared").apply { mkdirs() }
                    val file = File(dir, name)
                    file.writeBytes(buildBytes())
                    FileProvider.getUriForFile(
                        context,
                        "${context.packageName}.fileprovider",
                        file
                    )
                }
                val intent = Intent(Intent.ACTION_SEND).apply {
                    type = "application/vnd.ms-excel"
                    putExtra(Intent.EXTRA_STREAM, uri)
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                context.startActivity(
                    Intent.createChooser(intent, "Exportar Excel")
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                )
                exportIsError = false
                exportMessage = "Arquivo de exportação gerado."
            } catch (e: Exception) {
                exportIsError = true
                exportMessage = "Falha ao exportar Excel. Tente novamente."
                Toast.makeText(context, exportMessage, Toast.LENGTH_SHORT).show()
            }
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
                    text = "Histórico",
                    fontFamily = BarlowCondensed,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 24.sp,
                    color = Lane
                )
            }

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
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clickable {
                                val index = years.indexOf(selectedYear)
                                if (index in 0 until years.lastIndex) selectedYear = years[index + 1]
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ChevronLeft,
                            contentDescription = "Ano anterior",
                            tint = if (years.indexOf(selectedYear) < years.lastIndex) Lane else Muted,
                            modifier = Modifier.size(32.dp)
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
                            .size(48.dp)
                            .clickable {
                                val index = years.indexOf(selectedYear)
                                if (index > 0) selectedYear = years[index - 1]
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ChevronRight,
                            contentDescription = "Ano seguinte",
                            tint = if (years.indexOf(selectedYear) > 0) Lane else Muted,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .clip(RoundedCornerShape(11.dp))
                        .background(Asphalt800)
                        .border(1.dp, Asphalt700, RoundedCornerShape(11.dp))
                        .clickable {
                            shareExcel("historico-$selectedYear.xls") { buildYearExcel(yearHistory) }
                        }
                        .padding(horizontal = 12.dp),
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
                    Icon(
                        imageVector = Icons.Rounded.Download,
                        contentDescription = "Exportar ano",
                        tint = RoadYellow,
                        modifier = Modifier.size(16.dp)
                    )
                }

                exportMessage?.let { text ->
                    Text(
                        text = text,
                        fontFamily = Barlow,
                        fontSize = 12.sp,
                        color = if (exportIsError) RoadYellow else Lane,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Asphalt800)
                        .border(1.dp, Asphalt700, RoundedCornerShape(16.dp))
                        .padding(horizontal = 18.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    HistoryLine("Bruto", formatCurrency(yearHistory.gross))
                    HistoryLine("Despesas", formatCurrency(yearHistory.expenses))
                    HistoryLine("Líquido", formatCurrency(yearHistory.net))
                    HistoryLine("Viagens", yearHistory.tripCount.toString())
                    HistoryLine("Km", yearHistory.totalKilometers.toString())
                    HistoryLine("Paradas", yearHistory.totalStops.toString())
                    HistoryLine(
                        "RodaCoop",
                        effectiveBillingGross?.let { formatCurrency(it) } ?: "—"
                    )
                    billingDifference?.let {
                        HistoryLine("Diferença", formatSignedCurrency(it.difference))
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 14.dp, bottom = 6.dp)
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
                        color = Muted
                    )
                }

                if (yearHistory.months.isEmpty()) {
                    Text(
                        text = "Nenhuma viagem neste ano.",
                        fontFamily = Barlow,
                        fontSize = 13.sp,
                        color = Muted,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                } else {
                    yearHistory.months.forEach { summary ->
                        MonthRow(
                            summary = summary,
                            onClick = { onOpenMonth(summary.month.year, summary.month.monthValue) },
                            onExport = {
                                shareExcel("historico-${summary.month}.xls") {
                                    buildMonthExcel(summary, trips)
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HistoryLine(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, fontFamily = Barlow, fontSize = 13.sp, color = Muted)
        Text(
            text = value,
            fontFamily = BarlowCondensed,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            color = Lane
        )
    }
}

@Composable
private fun MonthRow(
    summary: HistoryMonthSummary,
    onClick: () -> Unit,
    onExport: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(Asphalt800)
            .border(1.dp, Asphalt700, RoundedCornerShape(12.dp))
            .clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "${monthDisplayName(summary.month.monthValue)} ${summary.month.year}",
                fontFamily = BarlowCondensed,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = Lane
            )
            Text(
                text = "${summary.tripCount} viagens · ${summary.totalKilometers} km · " +
                    formatCurrency(summary.net),
                fontFamily = Barlow,
                fontSize = 11.sp,
                color = Muted
            )
            summary.billingGross?.let { billingGross ->
                Text(
                    text = "RodaCoop ${formatCurrency(billingGross)}",
                    fontFamily = Barlow,
                    fontSize = 11.sp,
                    color = RoadYellow
                )
            }
        }
        Box(
            modifier = Modifier
                .size(48.dp)
                .clickable { onExport() },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.Download,
                contentDescription = "Exportar mês",
                tint = RoadYellow,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}
