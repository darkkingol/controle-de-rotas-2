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
import androidx.compose.foundation.layout.navigationBarsPadding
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
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import com.controlederotas2.app.data.BillingRecord
import com.controlederotas2.app.data.LocalTrip
import com.controlederotas2.app.data.remote.PortalTrip
import com.controlederotas2.app.domain.TripComparison
import com.controlederotas2.app.domain.canApproveInPortal
import com.controlederotas2.app.domain.compareTripsByDate
import com.controlederotas2.app.domain.formatCurrency
import com.controlederotas2.app.domain.formatInteger
import com.controlederotas2.app.domain.formatSignedCurrency
import com.controlederotas2.app.domain.historyYears
import com.controlederotas2.app.domain.isWorkDay
import com.controlederotas2.app.ui.theme.Asphalt700
import com.controlederotas2.app.ui.theme.Asphalt800
import com.controlederotas2.app.ui.theme.Asphalt950
import com.controlederotas2.app.ui.theme.Barlow
import com.controlederotas2.app.ui.theme.BarlowCondensed
import com.controlederotas2.app.ui.theme.Lane
import com.controlederotas2.app.ui.theme.Muted
import com.controlederotas2.app.ui.theme.RoadYellow
import com.controlederotas2.app.util.RodaCoopCredentialStore
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt

private val ComparisonMuted = Color(0xFF8F99A3)
private val ComparisonGreen = Color(0xFF3FBF7F)
private val ComparisonRed = Color(0xFFE05D5D)
private val DarkSurface = Color(0xFF13171C)
private val CardSurface = Color(0xFF1B2128)
private val SubtleSurface = Color(0xFF2A3138)
private val SubtleBorder = Color(0xFF3A444F)
private val PendingBackground = Color(0xFF3A2E0E)
private val PendingBorder = Color(0xFF6B5414)
private val ApprovedBackground = Color(0xFF123323)
private val ApprovedBorder = Color(0xFF1F6042)
private val ApprovedText = Color(0xFF7FD6A4)
private val WarningBackground = Color(0xFF3A1717)
private val WarningBorder = Color(0xFF7A2B2B)
private val WarningText = Color(0xFFFFB4B4)
private val ErrorText = Color(0xFFE58A82)

private val cardDateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy")

@Composable
fun ComparisonScreen(
    onOpenDrawer: () -> Unit,
    trips: List<LocalTrip>,
    billing: List<BillingRecord>,
    uiState: ComparisonUiState,
    onSync: () -> Unit,
    onApprove: (PortalTrip) -> Unit,
    onClearMessage: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var hasCredentials by remember { mutableStateOf<Boolean?>(null) }
    LaunchedEffect(Unit) {
        val saved = withContext(Dispatchers.IO) {
            RodaCoopCredentialStore.hasCredentials(context)
        }
        hasCredentials = saved
        if (saved) onSync()
    }

    val years = remember(trips, billing) { historyYears(trips, billing) }
    var selectedYear by rememberSaveable { mutableStateOf(LocalDate.now().year) }
    val yearIndex = years.indexOf(selectedYear).let { if (it >= 0) it else 0 }
    val newerYear = years.getOrNull(yearIndex - 1)
    val olderYear = years.getOrNull(yearIndex + 1)

    val portalTrips = remember(billing) { billing.map { it.toPortalTrip() } }
    val cards = remember(trips, portalTrips, selectedYear) {
        compareTripsByDate(trips, portalTrips, selectedYear)
    }
    val citiesByDate = remember(trips) {
        trips.filter { it.isWorkDay() }
            .groupBy({ it.date }, { it.city.trim() })
            .mapValues { (_, cities) -> cities.filter { it.isNotBlank() }.distinct().joinToString(" / ") }
    }

    var pendingApproval by remember { mutableStateOf<PortalTrip?>(null) }
    var approvalDispatched by remember { mutableStateOf(false) }

    LaunchedEffect(uiState.approvingHandle, uiState.message) {
        if (approvalDispatched && uiState.approvingHandle == null && uiState.message != null) {
            pendingApproval = null
            approvalDispatched = false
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
                        .size(48.dp)
                        .clickable { onOpenDrawer() },
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Asphalt800)
                            .border(1.dp, Asphalt700, RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Menu,
                            contentDescription = "Abrir menu",
                            tint = Lane,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                Text(
                    text = "COMPARAÇÃO",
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
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    YearChevron(
                        icon = Icons.Rounded.ChevronLeft,
                        contentDescription = "Ano mais recente",
                        enabled = newerYear != null,
                        onClick = { newerYear?.let { selectedYear = it } }
                    )
                    Text(
                        text = selectedYear.toString(),
                        fontFamily = BarlowCondensed,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 20.sp,
                        letterSpacing = 0.6.sp,
                        color = Lane,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f)
                    )
                    YearChevron(
                        icon = Icons.Rounded.ChevronRight,
                        contentDescription = "Ano mais antigo",
                        enabled = olderYear != null,
                        onClick = { olderYear?.let { selectedYear = it } }
                    )
                }

                SyncRow(
                    syncing = uiState.syncing,
                    busy = uiState.isBusy,
                    onSync = onSync
                )

                uiState.message?.let { message ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = message,
                            fontFamily = Barlow,
                            fontSize = 12.sp,
                            color = if (uiState.isError) ErrorText else ComparisonGreen,
                            modifier = Modifier.weight(1f)
                        )
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onClearMessage() },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Fechar mensagem",
                                tint = ComparisonMuted,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                if (hasCredentials == false) {
                    Text(
                        text = "Salve usuário e senha do RodaCoop em Ajustes para sincronizar.",
                        fontFamily = Barlow,
                        fontSize = 12.sp,
                        color = RoadYellow,
                        modifier = Modifier.padding(top = 10.dp)
                    )
                }

                val hasAnyLocal = cards.any { it.hasLocal }
                val hasAnyPortal = cards.any { it.hasPortal }
                val localTotal = cards.sumOf { it.localGross }
                val portalTotal = cards.sumOf { it.portalGross ?: 0.0 }
                val totalDiff = if (hasAnyLocal && hasAnyPortal) portalTotal - localTotal else null

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 10.dp, bottom = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SummaryPill(
                        label = "Local",
                        value = if (hasAnyLocal) formatCurrency(localTotal) else "—",
                        valueColor = Lane,
                        modifier = Modifier.weight(1f)
                    )
                    SummaryPill(
                        label = "RodaCoop",
                        value = if (hasAnyPortal) formatCurrency(portalTotal) else "—",
                        valueColor = RoadYellow,
                        modifier = Modifier.weight(1f)
                    )
                    SummaryPill(
                        label = "Diferença",
                        value = totalDiff?.let { formatSignedCurrency(it) } ?: "—",
                        valueColor = diffColor(totalDiff),
                        modifier = Modifier.weight(1f)
                    )
                }

                if (!hasAnyPortal) {
                    Text(
                        text = "Nenhum dado RodaCoop sincronizado.",
                        fontFamily = Barlow,
                        fontSize = 12.sp,
                        color = ComparisonMuted,
                        modifier = Modifier.padding(bottom = 10.dp)
                    )
                }

                if (cards.isEmpty()) {
                    Text(
                        text = "Nenhuma viagem neste ano.",
                        fontFamily = Barlow,
                        fontSize = 13.sp,
                        color = ComparisonMuted,
                        modifier = Modifier.padding(vertical = 12.dp)
                    )
                } else {
                    cards.forEach { card ->
                        ComparisonTripCard(
                            card = card,
                            cities = citiesByDate[card.date].orEmpty(),
                            busy = uiState.isBusy,
                            approvingHandle = uiState.approvingHandle,
                            onRequestApprove = { trip ->
                                pendingApproval = trip
                                approvalDispatched = false
                            }
                        )
                    }
                }
            }
        }
    }

    pendingApproval?.let { trip ->
        ApprovalConfirmDialog(
            trip = trip,
            busy = uiState.isBusy,
            approving = uiState.approvingHandle == trip.portalHandle,
            onCancel = {
                if (!approvalDispatched && !uiState.isBusy) pendingApproval = null
            },
            onConfirm = {
                if (!approvalDispatched) {
                    approvalDispatched = true
                    onApprove(trip)
                }
            }
        )
    }
}

private fun BillingRecord.toPortalTrip(): PortalTrip = PortalTrip(
    date = date,
    routeNumber = routeNumber.orEmpty(),
    portalHandle = portalHandle ?: 0L,
    situacao = situacao.orEmpty(),
    kilometers = kilometers,
    stops = stops,
    total = total,
    domFeriado = domFeriado,
    incentive = incentive,
    quinzena = quinzena,
    operacao = operacao,
    tipoViagem = tipoViagem,
    apuradoEm = apuradoEm
)

@Composable
private fun YearChevron(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    enabled: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(enabled = enabled) { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = if (enabled) Lane else Color(0xFF5F6770),
            modifier = Modifier.size(26.dp)
        )
    }
}

@Composable
private fun SyncRow(
    syncing: Boolean,
    busy: Boolean,
    onSync: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Start
    ) {
        Row(
            modifier = Modifier
                .height(48.dp)
                .clip(RoundedCornerShape(11.dp))
                .background(Asphalt800)
                .border(1.dp, Asphalt700, RoundedCornerShape(11.dp))
                .clickable(enabled = !busy) { onSync() }
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (syncing) {
                CircularProgressIndicator(
                    modifier = Modifier.size(16.dp),
                    strokeWidth = 2.dp,
                    color = RoadYellow
                )
            } else {
                Icon(
                    imageVector = Icons.Rounded.Refresh,
                    contentDescription = null,
                    tint = RoadYellow,
                    modifier = Modifier.size(16.dp)
                )
            }
            Text(
                text = if (syncing) "Atualizando..." else "ATUALIZAR RODACOOP",
                fontFamily = Barlow,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 11.sp,
                letterSpacing = 0.8.sp,
                color = if (busy) ComparisonMuted else RoadYellow
            )
        }
    }
}

@Composable
private fun SummaryPill(
    label: String,
    value: String,
    valueColor: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(DarkSurface)
            .border(1.dp, Asphalt700, RoundedCornerShape(12.dp))
            .padding(horizontal = 10.dp, vertical = 9.dp)
    ) {
        Text(
            text = label.uppercase(Locale("pt", "BR")),
            fontFamily = Barlow,
            fontWeight = FontWeight.Bold,
            fontSize = 9.sp,
            letterSpacing = 0.7.sp,
            color = ComparisonMuted,
            maxLines = 1
        )
        Text(
            text = value,
            fontFamily = BarlowCondensed,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 15.sp,
            color = valueColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(top = 2.dp)
        )
    }
}

@Composable
private fun ComparisonTripCard(
    card: TripComparison,
    cities: String,
    busy: Boolean,
    approvingHandle: Long?,
    onRequestApprove: (PortalTrip) -> Unit
) {
    val singleTrip = card.portalTrips.singleOrNull()
    val cityLabel = cities.ifBlank { "Sem viagem local" }
    val subtitle = when {
        singleTrip != null -> buildString {
            append("Rota ${singleTrip.routeNumber}")
            val detail = singleTrip.operacao ?: singleTrip.tipoViagem
            if (!detail.isNullOrBlank()) {
                append(" · ")
                append(detail)
            }
        }
        card.portalTrips.size > 1 -> "${card.portalTrips.size} rotas RodaCoop"
        card.localTripCount > 1 -> "${card.localTripCount} viagens registradas no app"
        else -> "Viagem registrada no app"
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 12.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(CardSurface)
            .border(1.dp, Asphalt700, RoundedCornerShape(16.dp))
            .padding(horizontal = 14.dp, vertical = 12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${card.date.format(cardDateFormatter)} · $cityLabel",
                    fontFamily = Barlow,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 16.sp,
                    color = Lane,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    fontFamily = Barlow,
                    fontSize = 11.sp,
                    color = ComparisonMuted,
                    modifier = Modifier.padding(top = 2.dp),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            when {
                singleTrip != null -> StatusBadge(singleTrip)
                card.portalTrips.isEmpty() -> TextBadge(
                    text = "SEM REGISTRO RODACOOP",
                    background = SubtleSurface,
                    border = SubtleBorder,
                    contentColor = Color(0xFFB3BBC3)
                )
                else -> TextBadge(
                    text = "${card.portalTrips.size} ROTAS",
                    background = SubtleSurface,
                    border = SubtleBorder,
                    contentColor = Color(0xFFB3BBC3)
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Spacer(modifier = Modifier.width(58.dp))
            Text(
                text = "Local",
                fontFamily = Barlow,
                fontWeight = FontWeight.Bold,
                fontSize = 9.sp,
                letterSpacing = 0.6.sp,
                color = ComparisonMuted,
                textAlign = TextAlign.End,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = "RodaCoop",
                fontFamily = Barlow,
                fontWeight = FontWeight.Bold,
                fontSize = 9.sp,
                letterSpacing = 0.6.sp,
                color = ComparisonMuted,
                textAlign = TextAlign.End,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = "Dif.",
                fontFamily = Barlow,
                fontWeight = FontWeight.Bold,
                fontSize = 9.sp,
                letterSpacing = 0.6.sp,
                color = ComparisonMuted,
                textAlign = TextAlign.End,
                modifier = Modifier.weight(1f)
            )
        }
        Spacer(modifier = Modifier.height(6.dp))

        ComparisonValuesRow(
            label = "Valor",
            local = if (card.hasLocal) formatCurrency(card.localGross) else "—",
            rodaCoop = card.portalGross?.let { formatCurrency(it) } ?: "—",
            difference = card.valueDiff?.let { formatSignedCurrency(it) } ?: "—",
            differenceColor = diffColor(card.valueDiff)
        )
        ComparisonValuesRow(
            label = "Km",
            local = if (card.hasLocal) formatInteger(card.localKm) else "—",
            rodaCoop = card.portalKm?.let { formatKm(it) } ?: "—",
            difference = card.kmDiff?.let { formatSignedKm(it) } ?: "—",
            differenceColor = diffColor(card.kmDiff)
        )
        val stopsDiff = card.stopsDiff
        ComparisonValuesRow(
            label = "Paradas",
            local = if (card.hasLocal) formatInteger(card.localStops) else "—",
            rodaCoop = card.portalStops?.let { formatInteger(it) } ?: "—",
            difference = stopsDiff?.let { formatSignedInteger(it) } ?: "—",
            differenceColor = when {
                stopsDiff == null -> ComparisonMuted
                stopsDiff > 0 -> ComparisonGreen
                stopsDiff < 0 -> ComparisonRed
                else -> ComparisonMuted
            }
        )

        CardDivider(
            modifier = Modifier.padding(top = 10.dp, bottom = 4.dp)
        )

        when {
            singleTrip != null -> {
                if (canApproveInPortal(singleTrip)) {
                    ApproveActionRow(
                        trip = singleTrip,
                        busy = busy,
                        approvingHandle = approvingHandle,
                        onRequestApprove = onRequestApprove
                    )
                } else {
                    StatusFooter(singleTrip)
                }
            }
            card.portalTrips.size > 1 -> {
                card.portalTrips.forEachIndexed { index, trip ->
                    if (index > 0) {
                        CardDivider(modifier = Modifier.padding(vertical = 4.dp))
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Rota ${trip.routeNumber}",
                                fontFamily = Barlow,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = Lane,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            val detail = trip.operacao ?: trip.tipoViagem
                            if (!detail.isNullOrBlank()) {
                                Text(
                                    text = detail,
                                    fontFamily = Barlow,
                                    fontSize = 10.sp,
                                    color = ComparisonMuted,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        StatusBadge(trip)
                    }
                    if (canApproveInPortal(trip)) {
                        ApproveActionRow(
                            trip = trip,
                            busy = busy,
                            approvingHandle = approvingHandle,
                            onRequestApprove = onRequestApprove
                        )
                    } else {
                        StatusFooter(trip)
                    }
                }
            }
            else -> {
                Text(
                    text = "Sem registro RodaCoop para esta data.",
                    fontFamily = Barlow,
                    fontSize = 11.sp,
                    color = ComparisonMuted,
                    modifier = Modifier.padding(top = 6.dp)
                )
            }
        }
    }
}

@Composable
private fun ComparisonValuesRow(
    label: String,
    local: String,
    rodaCoop: String,
    difference: String,
    differenceColor: Color
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            fontFamily = Barlow,
            fontSize = 11.sp,
            color = ComparisonMuted,
            modifier = Modifier.width(58.dp),
            maxLines = 1
        )
        Text(
            text = local,
            fontFamily = BarlowCondensed,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp,
            color = Lane,
            textAlign = TextAlign.End,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = rodaCoop,
            fontFamily = BarlowCondensed,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp,
            color = RoadYellow,
            textAlign = TextAlign.End,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = difference,
            fontFamily = BarlowCondensed,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 12.sp,
            color = differenceColor,
            textAlign = TextAlign.End,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun ApproveActionRow(
    trip: PortalTrip,
    busy: Boolean,
    approvingHandle: Long?,
    onRequestApprove: (PortalTrip) -> Unit
) {
    val approvingThis = approvingHandle == trip.portalHandle
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = "Aprovação no portal é irreversível.",
            fontFamily = Barlow,
            fontSize = 10.sp,
            color = ComparisonMuted,
            modifier = Modifier.weight(1f)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Row(
            modifier = Modifier
                .height(48.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(if (!busy) RoadYellow else SubtleSurface)
                .clickable(enabled = !busy) { onRequestApprove(trip) }
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (approvingThis) {
                CircularProgressIndicator(
                    modifier = Modifier.size(16.dp),
                    strokeWidth = 2.dp,
                    color = Asphalt950
                )
            }
            Text(
                text = if (approvingThis) "APROVANDO..." else "APROVAR NO PORTAL",
                fontFamily = Barlow,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 11.sp,
                letterSpacing = 0.6.sp,
                color = if (!busy) Color(0xFF14181C) else ComparisonMuted,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun StatusFooter(trip: PortalTrip) {
    val text = buildString {
        val apurado = trip.apuradoEm?.takeIf { it.isNotBlank() }
        if (apurado != null) {
            append("Apurado em ")
            append(apurado)
            append(" · ")
        }
        append(trip.situacao.ifBlank { "Sem situação" })
    }
    Text(
        text = text,
        fontFamily = Barlow,
        fontSize = 10.sp,
        color = ComparisonMuted,
        modifier = Modifier.padding(top = 6.dp),
        maxLines = 2,
        overflow = TextOverflow.Ellipsis
    )
}

@Composable
private fun StatusBadge(trip: PortalTrip) {
    val pending = canApproveInPortal(trip)
    TextBadge(
        text = trip.situacao.ifBlank { "—" }.uppercase(Locale("pt", "BR")),
        background = if (pending) PendingBackground else ApprovedBackground,
        border = if (pending) PendingBorder else ApprovedBorder,
        contentColor = if (pending) RoadYellow else ApprovedText
    )
}

@Composable
private fun TextBadge(
    text: String,
    background: Color,
    border: Color,
    contentColor: Color
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .background(background)
            .border(1.dp, border, RoundedCornerShape(999.dp))
            .padding(horizontal = 8.dp, vertical = 5.dp)
    ) {
        Text(
            text = text,
            fontFamily = Barlow,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 10.sp,
            letterSpacing = 0.4.sp,
            color = contentColor,
            maxLines = 1
        )
    }
}

@Composable
private fun CardDivider(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(Asphalt700)
    )
}

@Composable
private fun ApprovalConfirmDialog(
    trip: PortalTrip,
    busy: Boolean,
    approving: Boolean,
    onCancel: () -> Unit,
    onConfirm: () -> Unit
) {
    Dialog(
        onDismissRequest = { if (!busy) onCancel() },
        properties = DialogProperties(
            dismissOnBackPress = !busy,
            dismissOnClickOutside = !busy
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(CardSurface)
                .border(1.dp, Asphalt700, RoundedCornerShape(18.dp))
                .padding(18.dp)
        ) {
            Text(
                text = "Aprovar viagem no portal?",
                fontFamily = BarlowCondensed,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 19.sp,
                color = RoadYellow
            )
            Text(
                text = "Confira os dados antes de confirmar. A aprovação será enviada agora para a RodaCoop.",
                fontFamily = Barlow,
                fontSize = 12.sp,
                color = Color(0xFFD8DDE2),
                modifier = Modifier.padding(top = 8.dp)
            )
            Spacer(modifier = Modifier.height(12.dp))
            DialogKeyValue("Data", trip.date.format(cardDateFormatter))
            DialogKeyValue("Rota", trip.routeNumber)
            DialogKeyValue("Valor RodaCoop", formatCurrency(trip.total))
            DialogKeyValue("Situação", trip.situacao)

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp, bottom = 4.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(WarningBackground)
                    .border(1.dp, WarningBorder, RoundedCornerShape(10.dp))
                    .padding(10.dp)
            ) {
                Text(
                    text = "Atenção! Após aprovar o faturamento, não será mais possível alterar as informações no portal RodaCoop.",
                    fontFamily = Barlow,
                    fontSize = 11.sp,
                    color = WarningText
                )
            }

            if (approving) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        strokeWidth = 2.dp,
                        color = RoadYellow
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Aprovando no portal...",
                        fontFamily = Barlow,
                        fontSize = 12.sp,
                        color = RoadYellow
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(SubtleSurface)
                        .clickable(enabled = !busy) { onCancel() },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "CANCELAR",
                        fontFamily = Barlow,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 11.sp,
                        letterSpacing = 0.6.sp,
                        color = if (busy) ComparisonMuted else Lane
                    )
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (busy) SubtleSurface else RoadYellow)
                        .clickable(enabled = !busy) { onConfirm() },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "CONFIRMAR APROVAÇÃO",
                        fontFamily = Barlow,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 11.sp,
                        letterSpacing = 0.4.sp,
                        color = if (busy) ComparisonMuted else Color(0xFF14181C),
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

@Composable
private fun DialogKeyValue(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            fontFamily = Barlow,
            fontSize = 12.sp,
            color = Color(0xFFB3BBC3)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = value,
            fontFamily = Barlow,
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp,
            color = Lane,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

private fun diffColor(value: Double?): Color = when {
    value == null -> ComparisonMuted
    value > 0.005 -> ComparisonGreen
    value < -0.005 -> ComparisonRed
    else -> ComparisonMuted
}

private fun formatSignedInteger(value: Int): String = when {
    value > 0 -> "+${formatInteger(value)}"
    value < 0 -> "−${formatInteger(abs(value))}"
    else -> "0"
}

private fun formatSignedKm(value: Double): String =
    formatSignedInteger(value.roundToInt())

private fun formatKm(value: Double): String =
    formatInteger(value.roundToInt())
