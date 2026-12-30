package com.controlederotas2.app.ui.trips

import android.app.DatePickerDialog
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AttachFile
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.RadioButtonChecked
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.controlederotas2.app.R
import com.controlederotas2.app.data.LocalTrip
import com.controlederotas2.app.data.TripAttachments
import com.controlederotas2.app.data.TripDraft
import com.controlederotas2.app.domain.DEFAULT_HOLIDAY_BONUS
import com.controlederotas2.app.domain.TripFormInput
import com.controlederotas2.app.domain.TripFormResult
import com.controlederotas2.app.domain.expectedTripPay
import com.controlederotas2.app.domain.formatCurrency
import com.controlederotas2.app.domain.formatInteger
import com.controlederotas2.app.domain.formatKilometers
import com.controlederotas2.app.domain.formatMoneyInput
import com.controlederotas2.app.domain.formatTripDate
import com.controlederotas2.app.domain.holidayBonusAmount
import com.controlederotas2.app.domain.holidayDates
import com.controlederotas2.app.domain.isWorkDay
import com.controlederotas2.app.domain.parseTripDate
import com.controlederotas2.app.domain.validateNotWorkedDay
import com.controlederotas2.app.domain.validateTripForm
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
import com.controlederotas2.app.ui.theme.RoadYellowDeep
import kotlinx.coroutines.launch
import java.time.LocalDate

private val TripsMuted = Color(0xFF8F99A3)
private val TripsMutedDark = Color(0xFF7F8992)
private val TripsFieldBg = Color(0xFFF2EEE4)
private val TripsFieldLine = Color(0xFFDDD6C8)
private val TripsFieldFocus = Color(0xFFFFFDF6)
private val TripsLabel = Color(0xFF8A8275)
private val TripsPlaceholder = Color(0xFF9C968A)
private val TripsHelperAccent = Color(0xFF7A5A00)
private val TripsGreen = Color(0xFF1F8F55)
private val TripsGreenText = Color(0xFF17693D)
private val TripsGreenBg = Color(0xFFEEF7F1)
private val TripsGreenBorder = Color(0xFFB9E3C8)
private val TripsGreenSub = Color(0xFF4C7D61)
private val TripsEmptyProofBg = Color(0xFFFAF7EF)
private val TripsEmptyProofBorder = Color(0xFFCFC7B7)
private val TripsEmptyProofText = Color(0xFF7A7468)
private val TripsChipBg = Color(0xFFF2EEE4)
private val TripsChipBorder = Color(0xFFE0D9CA)
private val TripsChipText = Color(0xFF4D565F)
private val TripsChipGreenBg = Color(0xFFEEF7F1)
private val TripsChipGreenBorder = Color(0xFFC4E6D0)
private val TripsChipGreenText = Color(0xFF1E6B45)
private val TripsValueGold = Color(0xFF7A5A00)
private val TripsRed = Color(0xFFC9302C)
private val TripsRedSoftText = Color(0xFFF0A8A1)
private val TripsRedBorder = Color(0x47E58A82)
private val TripsRedBg = Color(0x1AC9302C)
private val TripsSuccessText = Color(0xFF8BE3AD)
private val TripsSuccessBg = Color(0x1F2E9B5F)
private val TripsSuccessBorder = Color(0x407DE0A4)
private val TripsErrorText = Color(0xFFF0A8A1)
private val TripsErrorBg = Color(0x26C9302C)
private val TripsErrorBorder = Color(0x55E58A82)
private val TripsDivider = Color(0xFFE2DBCF)

@Composable
fun TripsScreen(
    onOpenDrawer: () -> Unit,
    trips: List<LocalTrip>,
    draftState: DraftUiState,
    onAddTrip: (LocalTrip) -> Unit,
    onUpdateTrip: (LocalTrip) -> Unit,
    onDeleteTrip: (LocalTrip) -> Unit,
    onSaveDraft: (TripDraft) -> Unit,
    onClearDraft: () -> Unit,
    filterMonth: java.time.YearMonth? = null,
    onClearMonthFilter: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val scope = rememberCoroutineScope()
    val scrollState = rememberScrollState()
    var listOffset by remember { mutableStateOf(0) }
    var scrolledForFilter by rememberSaveable { mutableStateOf<String?>(null) }

    LaunchedEffect(filterMonth, listOffset) {
        val key = filterMonth?.toString()
        if (key != null && listOffset > 0 && scrolledForFilter != key) {
            scrolledForFilter = key
            scrollState.animateScrollTo((listOffset - 60).coerceAtLeast(0))
        }
        if (key == null) {
            scrolledForFilter = null
        }
    }

    var selectedEpochDay by rememberSaveable { mutableLongStateOf(LocalDate.now().toEpochDay()) }
    val selectedDate = remember(selectedEpochDay) { LocalDate.ofEpochDay(selectedEpochDay) }
    var cityText by rememberSaveable { mutableStateOf("") }
    var kilometersText by rememberSaveable { mutableStateOf("") }
    var stopsText by rememberSaveable { mutableStateOf("") }
    var gasolineText by rememberSaveable { mutableStateOf("") }
    var otherCostText by rememberSaveable { mutableStateOf("") }
    var holidayBonusText by rememberSaveable {
        mutableStateOf(
            if (selectedDate in holidayDates(selectedDate.year)) {
                formatMoneyInput(DEFAULT_HOLIDAY_BONUS)
            } else {
                ""
            }
        )
    }
    var printOne by rememberSaveable { mutableStateOf<String?>(null) }
    var printTwo by rememberSaveable { mutableStateOf<String?>(null) }
    var printThree by rememberSaveable { mutableStateOf<String?>(null) }

    var editingTripId by rememberSaveable { mutableStateOf<Long?>(null) }
    var expandedTripId by rememberSaveable { mutableStateOf<Long?>(null) }
    var tripPendingDelete by remember { mutableStateOf<LocalTrip?>(null) }
    var showAllTrips by rememberSaveable { mutableStateOf(false) }
    var draftInitialized by rememberSaveable { mutableStateOf(false) }
    var formError by remember { mutableStateOf<String?>(null) }
    var formMessage by remember { mutableStateOf<String?>(null) }

    val editingTrip = trips.firstOrNull { it.id == editingTripId && it.id != 0L }
    val isEditing = editingTripId != null

    fun resetForm(keepDate: Boolean) {
        val targetDate = if (keepDate) selectedDate else LocalDate.now()
        if (!keepDate) selectedEpochDay = targetDate.toEpochDay()
        cityText = ""
        kilometersText = ""
        stopsText = ""
        gasolineText = ""
        otherCostText = ""
        holidayBonusText = if (targetDate in holidayDates(targetDate.year)) {
            formatMoneyInput(DEFAULT_HOLIDAY_BONUS)
        } else {
            ""
        }
        printOne = null
        printTwo = null
        printThree = null
        formError = null
    }

    fun loadTripIntoForm(trip: LocalTrip) {
        selectedEpochDay = trip.date.toEpochDay()
        cityText = trip.city
        kilometersText = trip.kilometers.toString()
        stopsText = trip.stops.toString()
        gasolineText = formatMoneyInput(trip.gasolineCost)
        otherCostText = formatMoneyInput(trip.otherCost)
        holidayBonusText = formatMoneyInput(trip.holidayBonusAmount())
        printOne = trip.printOne
        printTwo = trip.printTwo
        printThree = trip.printThree
        editingTripId = trip.id
        expandedTripId = null
        formError = null
        formMessage = null
        focusManager.clearFocus()
    }

    fun openDatePicker() {
        focusManager.clearFocus()
        val initial = selectedDate
        val dialog = DatePickerDialog(
            context,
            { _, year, month, day ->
                val picked = LocalDate.of(year, month + 1, day)
                selectedEpochDay = picked.toEpochDay()
                holidayBonusText = if (picked in holidayDates(picked.year)) {
                    formatMoneyInput(DEFAULT_HOLIDAY_BONUS)
                } else {
                    ""
                }
                formError = null
                formMessage = null
            },
            initial.year,
            initial.monthValue - 1,
            initial.dayOfMonth
        )
        dialog.datePicker.maxDate = System.currentTimeMillis()
        dialog.show()
    }

    val imageLauncherOne = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            runCatching { TripAttachments.import(context, uri, "paradas") }
                .onSuccess { printOne = it; formError = null }
                .onFailure { formError = "Não foi possível anexar a imagem selecionada." }
        }
    }
    val imageLauncherTwo = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            runCatching { TripAttachments.import(context, uri, "rota") }
                .onSuccess { printTwo = it; formError = null }
                .onFailure { formError = "Não foi possível anexar a imagem selecionada." }
        }
    }
    val imageLauncherThree = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            runCatching { TripAttachments.import(context, uri, "extra") }
                .onSuccess { printThree = it; formError = null }
                .onFailure { formError = "Não foi possível anexar a imagem selecionada." }
        }
    }

    LaunchedEffect(draftState.loaded, draftState.draft) {
        if (!draftInitialized && draftState.loaded) {
            draftInitialized = true
            draftState.draft?.let { draft ->
                parseTripDate(draft.date)?.let { selectedEpochDay = it.toEpochDay() }
                cityText = draft.city
                kilometersText = draft.kilometers
                stopsText = draft.stops
                gasolineText = draft.gasoline
                otherCostText = draft.otherCost
                holidayBonusText = draft.holidayBonus
                printOne = draft.printOne
                printTwo = draft.printTwo
                printThree = draft.printThree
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
                .imePadding()
                .verticalScroll(scrollState)
                .padding(bottom = 86.dp)
        ) {
            TripsTopBar(onOpenDrawer = onOpenDrawer)

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                Spacer(modifier = Modifier.height(2.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp),
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isEditing) "Editar viagem" else "Registro da viagem",
                            fontFamily = BarlowCondensed,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            lineHeight = 21.sp,
                            letterSpacing = 0.4.sp,
                            color = Lane
                        )
                        Text(
                            text = if (isEditing) {
                                "Atualize os dados da rota. Anexar fotos é opcional."
                            } else {
                                "Preencha os detalhes da rota. Anexar fotos é opcional."
                            },
                            fontFamily = Barlow,
                            fontWeight = FontWeight.Medium,
                            fontSize = 10.5.sp,
                            lineHeight = 13.sp,
                            color = Color(0xFF9AA4AD)
                        )
                    }
                    Row(
                        modifier = Modifier
                            .height(22.dp)
                            .clip(RoundedCornerShape(7.dp))
                            .background(RoadYellow.copy(alpha = 0.14f))
                            .border(1.dp, RoadYellow.copy(alpha = 0.25f), RoundedCornerShape(7.dp))
                            .padding(horizontal = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = if (isEditing) Icons.Rounded.Edit else Icons.Rounded.Add,
                            contentDescription = null,
                            tint = RoadYellow,
                            modifier = Modifier.size(10.dp)
                        )
                        Text(
                            text = if (isEditing) "EDITANDO" else "NOVA",
                            fontFamily = Barlow,
                            fontWeight = FontWeight.Bold,
                            fontSize = 9.sp,
                            lineHeight = 10.sp,
                            letterSpacing = 0.5.sp,
                            color = RoadYellow
                        )
                    }
                }

                FormCard(title = "Detalhes da viagem", icon = Icons.Rounded.CalendarMonth) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TripField(
                            label = "Data da viagem",
                            value = formatTripDate(selectedDate),
                            onValueChange = {},
                            onClick = { openDatePicker() },
                            icon = Icons.Rounded.CalendarMonth,
                            modifier = Modifier.weight(1.45f)
                        )
                        TripField(
                            label = "Cidade / local da rota",
                            value = cityText,
                            onValueChange = {
                                cityText = it
                                formError = null
                                formMessage = null
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                FormCard(title = "Distância e paradas", icon = Icons.Rounded.Speed) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TripField(
                            label = "Quilômetros",
                            value = kilometersText,
                            onValueChange = {
                                kilometersText = it.filter(Char::isDigit)
                                formError = null
                                formMessage = null
                            },
                            suffix = "KM",
                            keyboardType = KeyboardType.Number,
                            modifier = Modifier.weight(1f)
                        )
                        TripField(
                            label = "Total de paradas",
                            value = stopsText,
                            onValueChange = {
                                stopsText = it.filter(Char::isDigit)
                                formError = null
                                formMessage = null
                            },
                            suffix = "PAR",
                            keyboardType = KeyboardType.Number,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                FormCard(title = "Despesas e adicionais", icon = Icons.Rounded.AttachFile) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TripField(
                            label = "Abastecimento",
                            value = gasolineText,
                            onValueChange = {
                                gasolineText = sanitizeDecimal(it)
                                formError = null
                                formMessage = null
                            },
                            suffix = "R$",
                            keyboardType = KeyboardType.Decimal,
                            modifier = Modifier.weight(1f)
                        )
                        TripField(
                            label = "Gastos extras",
                            value = otherCostText,
                            onValueChange = {
                                otherCostText = sanitizeDecimal(it)
                                formError = null
                                formMessage = null
                            },
                            suffix = "R$",
                            keyboardType = KeyboardType.Decimal,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    TripField(
                        label = "Adicional de feriado",
                        value = holidayBonusText,
                        onValueChange = {
                            holidayBonusText = sanitizeDecimal(it)
                            formError = null
                            formMessage = null
                        },
                        suffix = "R$",
                        keyboardType = KeyboardType.Decimal,
                        imeAction = ImeAction.Done,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(5.dp))
                    Text(
                        text = "Feriados reconhecidos começam em R$ 40,00; o valor pode ser ajustado.",
                        fontFamily = Barlow,
                        fontWeight = FontWeight.Medium,
                        fontSize = 8.5.sp,
                        lineHeight = 11.sp,
                        color = TripsLabel,
                        modifier = Modifier.padding(start = 2.dp)
                    )
                }

                FormCard(
                    title = "Comprovantes",
                    icon = Icons.Rounded.AttachFile,
                    trailing = {
                        Box(
                            modifier = Modifier
                                .height(16.dp)
                                .clip(RoundedCornerShape(5.dp))
                                .background(Color(0xFFE7EAEE))
                                .padding(horizontal = 6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "OPCIONAL",
                                fontFamily = Barlow,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 7.5.sp,
                                lineHeight = 9.sp,
                                letterSpacing = 0.7.sp,
                                color = TripsChipText
                            )
                        }
                    }
                ) {
                    Text(
                        text = "Adicione os prints da viagem se quiser. Nenhuma foto é obrigatória.",
                        fontFamily = Barlow,
                        fontWeight = FontWeight.Medium,
                        fontSize = 8.5.sp,
                        lineHeight = 11.sp,
                        color = TripsLabel,
                        modifier = Modifier.padding(bottom = 6.dp)
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ProofButton(
                            label = "Paradas",
                            emptyHint = "adicionar",
                            file = printOne,
                            onPick = { imageLauncherOne.launch(arrayOf("image/*")) },
                            onClear = { printOne = null },
                            modifier = Modifier.weight(1f)
                        )
                        ProofButton(
                            label = "Rota",
                            emptyHint = "adicionar",
                            file = printTwo,
                            onPick = { imageLauncherTwo.launch(arrayOf("image/*")) },
                            onClear = { printTwo = null },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    ProofButton(
                        label = "Anexo extra",
                        emptyHint = "opcional",
                        file = printThree,
                        onPick = { imageLauncherThree.launch(arrayOf("image/*")) },
                        onClear = { printThree = null },
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                formError?.let { message ->
                    StatusBanner(message = message, success = false)
                    Spacer(modifier = Modifier.height(6.dp))
                }
                formMessage?.let { message ->
                    StatusBanner(message = message, success = true)
                    Spacer(modifier = Modifier.height(6.dp))
                }

                PrimaryTripButton(
                    text = if (isEditing) "SALVAR ALTERAÇÕES" else "FINALIZAR VIAGEM",
                    icon = Icons.Rounded.Check,
                    onClick = {
                        if (isEditing && editingTrip == null) {
                            formError = "Carregando viagem para edição. Tente novamente."
                            formMessage = null
                        } else {
                            val input = TripFormInput(
                                date = selectedDate,
                                city = cityText,
                                kilometers = kilometersText,
                                stops = stopsText,
                                gasolineCost = gasolineText,
                                otherCost = otherCostText,
                                holidayBonus = holidayBonusText
                            )
                            when (val result = validateTripForm(
                                input = input,
                                printOne = printOne,
                                printTwo = printTwo,
                                printThree = printThree,
                                editing = editingTrip
                            )) {
                                is TripFormResult.Invalid -> {
                                    formError = result.message
                                    formMessage = null
                                }
                                is TripFormResult.Valid -> {
                                    val previous = editingTrip
                                    val savedMessage = if (previous != null) {
                                        onUpdateTrip(result.trip)
                                        if (previous.printOne != result.trip.printOne) {
                                            TripAttachments.delete(context, previous.printOne)
                                        }
                                        if (previous.printTwo != result.trip.printTwo) {
                                            TripAttachments.delete(context, previous.printTwo)
                                        }
                                        if (previous.printThree != result.trip.printThree) {
                                            TripAttachments.delete(context, previous.printThree)
                                        }
                                        editingTripId = null
                                        "Viagem atualizada."
                                    } else {
                                        onAddTrip(result.trip)
                                        "Viagem registrada."
                                    }
                                    onClearDraft()
                                    resetForm(keepDate = true)
                                    expandedTripId = null
                                    formMessage = savedMessage
                                    focusManager.clearFocus()
                                    scope.launch { scrollState.animateScrollTo(0) }
                                }
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    DarkActionButton(
                        text = "SALVAR RASCUNHO",
                        icon = Icons.Rounded.Save,
                        onClick = {
                            onSaveDraft(
                                TripDraft(
                                    date = formatTripDate(selectedDate),
                                    city = cityText,
                                    kilometers = kilometersText,
                                    stops = stopsText,
                                    gasoline = gasolineText,
                                    otherCost = otherCostText,
                                    holidayBonus = holidayBonusText,
                                    printOne = printOne,
                                    printTwo = printTwo,
                                    printThree = printThree
                                )
                            )
                            formError = null
                            formMessage = "Rascunho salvo. Você pode continuar mais tarde."
                        },
                        modifier = Modifier.weight(1f)
                    )
                    if (isEditing) {
                        DarkActionButton(
                            text = "CANCELAR EDIÇÃO",
                            icon = Icons.Rounded.Close,
                            onClick = {
                                editingTripId = null
                                resetForm(keepDate = true)
                                formMessage = null
                                focusManager.clearFocus()
                            },
                            fontSize = 11.5.sp,
                            letterSpacing = 0.4.sp,
                            modifier = Modifier.weight(1f)
                        )
                    } else {
                        DarkActionButton(
                            text = "NÃO TRABALHEI",
                            icon = Icons.Rounded.Block,
                            onClick = {
                                when (val result = validateNotWorkedDay(selectedDate)) {
                                    is TripFormResult.Invalid -> {
                                        formError = result.message
                                        formMessage = null
                                    }
                                    is TripFormResult.Valid -> {
                                        val duplicate = trips.any {
                                            it.date == result.trip.date && !it.isWorkDay()
                                        }
                                        if (duplicate) {
                                            formError = "Este dia já está registrado como Não trabalhei."
                                            formMessage = null
                                        } else {
                                            onAddTrip(result.trip)
                                            onClearDraft()
                                            editingTripId = null
                                            expandedTripId = null
                                            resetForm(keepDate = true)
                                            formMessage = "Dia registrado como não trabalhado."
                                            focusManager.clearFocus()
                                        }
                                    }
                                }
                            },
                            tint = TripsRedSoftText,
                            background = TripsRedBg,
                            border = TripsRedBorder,
                            fontSize = 11.5.sp,
                            letterSpacing = 0.4.sp,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .onGloballyPositioned { listOffset = it.positionInParent().y.toInt() }
                        .height(22.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (filterMonth != null) {
                            "VIAGENS DE ${com.controlederotas2.app.domain.monthDisplayName(filterMonth.monthValue).uppercase()}"
                        } else {
                            "VIAGENS CADASTRADAS"
                        },
                        fontFamily = BarlowCondensed,
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp,
                        letterSpacing = 0.9.sp,
                        color = Lane
                    )
                    if (filterMonth != null) {
                        Text(
                            text = "LIMPAR FILTRO ›",
                            fontFamily = Barlow,
                            fontWeight = FontWeight.Bold,
                            fontSize = 9.5.sp,
                            letterSpacing = 0.4.sp,
                            color = RoadYellow,
                            modifier = Modifier.clickable { onClearMonthFilter() }
                        )
                    } else if (trips.size > 3) {
                        Text(
                            text = if (showAllTrips) "VER MENOS ›" else "VER TODAS (${trips.size}) ›",
                            fontFamily = Barlow,
                            fontWeight = FontWeight.Bold,
                            fontSize = 9.5.sp,
                            letterSpacing = 0.4.sp,
                            color = RoadYellow,
                            modifier = Modifier.clickable { showAllTrips = !showAllTrips }
                        )
                    } else if (trips.isNotEmpty()) {
                        Text(
                            text = "${trips.size} ${if (trips.size == 1) "VIAGEM" else "VIAGENS"}",
                            fontFamily = Barlow,
                            fontWeight = FontWeight.Bold,
                            fontSize = 9.5.sp,
                            letterSpacing = 0.4.sp,
                            color = TripsMutedDark
                        )
                    }
                }

                Spacer(modifier = Modifier.height(2.dp))

                val scopedTrips = if (filterMonth == null) {
                    trips
                } else {
                    trips.filter { java.time.YearMonth.from(it.date) == filterMonth }
                }
                val visibleTrips = if (filterMonth != null || showAllTrips) scopedTrips else scopedTrips.take(3)
                if (visibleTrips.isEmpty()) {
                    EmptyTripsCard()
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        visibleTrips.forEach { trip ->
                            TripCard(
                                trip = trip,
                                expanded = expandedTripId == trip.id,
                                onToggle = {
                                    expandedTripId = if (expandedTripId == trip.id) null else trip.id
                                },
                                onEdit = { loadTripIntoForm(trip) },
                                onDelete = { tripPendingDelete = trip }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
            }
        }
    }

    tripPendingDelete?.let { trip ->
        AlertDialog(
            onDismissRequest = { tripPendingDelete = null },
            containerColor = Asphalt800,
            titleContentColor = Lane,
            textContentColor = Color(0xFFB3BBC3),
            title = {
                Text(
                    text = if (trip.isWorkDay()) "Excluir viagem?" else "Excluir dia não trabalhado?",
                    fontFamily = BarlowCondensed,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 21.sp,
                    letterSpacing = 0.3.sp
                )
            },
            text = {
                Text(
                    text = "Data ${formatTripDate(trip.date)}. Esta ação não pode ser desfeita.",
                    fontFamily = Barlow,
                    fontSize = 13.sp,
                    lineHeight = 18.sp
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        TripAttachments.deleteAll(context, trip)
                        onDeleteTrip(trip)
                        if (expandedTripId == trip.id) expandedTripId = null
                        if (editingTripId == trip.id) {
                            editingTripId = null
                            resetForm(keepDate = true)
                            formMessage = null
                        }
                        tripPendingDelete = null
                    }
                ) {
                    Text(
                        text = "EXCLUIR",
                        fontFamily = BarlowCondensed,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        letterSpacing = 0.8.sp,
                        color = Color(0xFFE58A82)
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { tripPendingDelete = null }) {
                    Text(
                        text = "CANCELAR",
                        fontFamily = BarlowCondensed,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        letterSpacing = 0.8.sp,
                        color = Color(0xFFC2CAD3)
                    )
                }
            }
        )
    }
}

private fun sanitizeDecimal(value: String): String {
    val filtered = value.filter { it.isDigit() || it == ',' || it == '.' }
    var separatorSeen = false
    return buildString {
        filtered.forEach { char ->
            if (char == ',' || char == '.') {
                if (!separatorSeen) {
                    separatorSeen = true
                    append(char)
                }
            } else {
                append(char)
            }
        }
    }
}

@Composable
private fun TripsTopBar(onOpenDrawer: () -> Unit) {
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
                text = "REGISTRO DE ROTAS",
                fontFamily = Barlow,
                fontWeight = FontWeight.Bold,
                fontSize = 8.sp,
                lineHeight = 10.sp,
                letterSpacing = 1.7.sp,
                color = RoadYellow
            )
            Text(
                text = "VIAGENS",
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
private fun FormCard(
    title: String,
    icon: ImageVector,
    trailing: @Composable (() -> Unit)? = null,
    content: @Composable () -> Unit
) {
    val shape = RoundedCornerShape(15.dp)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 7.dp)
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
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 14.dp, end = 11.dp, top = 9.dp, bottom = 10.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = TripsValueGold,
                    modifier = Modifier.size(12.dp)
                )
                Text(
                    text = title.uppercase(),
                    fontFamily = Barlow,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 8.5.sp,
                    lineHeight = 10.sp,
                    letterSpacing = 1.15.sp,
                    color = Muted
                )
                if (trailing != null) {
                    Spacer(modifier = Modifier.weight(1f))
                    trailing()
                }
            }
            content()
        }
    }
}

@Composable
private fun TripField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    suffix: String? = null,
    icon: ImageVector? = null,
    onClick: (() -> Unit)? = null,
    keyboardType: KeyboardType = KeyboardType.Text,
    imeAction: ImeAction = ImeAction.Next
) {
    var focused by remember { mutableStateOf(false) }
    val focusRequester = remember { FocusRequester() }
    val interactionSource = remember { MutableInteractionSource() }
    val shape = RoundedCornerShape(10.dp)
    val borderColor = if (focused) RoadYellowDeep else TripsFieldLine
    val borderWidth = if (focused) 1.5.dp else 1.dp
    val background = if (focused) TripsFieldFocus else TripsFieldBg
    val valueColor = if (value.isEmpty() && placeholder != null) TripsPlaceholder else Ink

    Box(
        modifier = modifier
            .height(44.dp)
            .clip(shape)
            .background(background)
            .border(borderWidth, borderColor, shape)
            .clickable(
                interactionSource = interactionSource,
                indication = null
            ) {
                if (onClick != null) {
                    onClick()
                } else {
                    focusRequester.requestFocus()
                }
            }
            .padding(horizontal = 10.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    end = when {
                        suffix != null -> 26.dp
                        icon != null -> 20.dp
                        else -> 0.dp
                    }
                )
        ) {
            Text(
                text = label.uppercase(),
                fontFamily = Barlow,
                fontWeight = FontWeight.Bold,
                fontSize = 7.5.sp,
                lineHeight = 9.sp,
                letterSpacing = 0.8.sp,
                color = TripsLabel,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            if (onClick != null) {
                Text(
                    text = value.ifBlank { placeholder.orEmpty() },
                    fontFamily = Barlow,
                    fontWeight = if (value.isBlank()) FontWeight.Medium else FontWeight.SemiBold,
                    fontSize = 13.5.sp,
                    lineHeight = 16.sp,
                    color = valueColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            } else {
                BasicTextField(
                    value = value,
                    onValueChange = onValueChange,
                    singleLine = true,
                    textStyle = TextStyle(
                        fontFamily = Barlow,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.5.sp,
                        lineHeight = 16.sp,
                        color = Ink
                    ),
                    cursorBrush = SolidColor(RoadYellowDeep),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = keyboardType,
                        imeAction = imeAction
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .focusRequester(focusRequester)
                        .onFocusChanged { focused = it.isFocused },
                    decorationBox = { innerTextField ->
                        Box(contentAlignment = Alignment.CenterStart) {
                            if (value.isEmpty() && placeholder != null) {
                                Text(
                                    text = placeholder,
                                    fontFamily = Barlow,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 13.5.sp,
                                    lineHeight = 16.sp,
                                    color = TripsPlaceholder
                                )
                            }
                            innerTextField()
                        }
                    }
                )
            }
        }
        if (suffix != null) {
            Text(
                text = suffix,
                fontFamily = Barlow,
                fontWeight = FontWeight.Bold,
                fontSize = 10.sp,
                lineHeight = 12.sp,
                color = TripsLabel,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(bottom = 8.dp)
            )
        }
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = RoadYellowDeep,
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .size(15.dp)
            )
        }
    }
}

@Composable
private fun ProofButton(
    label: String,
    emptyHint: String,
    file: String?,
    onPick: () -> Unit,
    onClear: () -> Unit,
    modifier: Modifier = Modifier
) {
    val attached = file != null
    val shape = RoundedCornerShape(10.dp)
    Row(
        modifier = modifier
            .height(42.dp)
            .clip(shape)
            .background(if (attached) TripsGreenBg else TripsEmptyProofBg)
            .border(1.dp, if (attached) TripsGreenBorder else TripsEmptyProofBorder, shape)
            .clickable { onPick() }
            .padding(start = 9.dp, end = if (attached) 5.dp else 9.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        Box(
            modifier = Modifier
                .size(20.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(if (attached) TripsGreen else TripsEmptyProofBorder.copy(alpha = 0.55f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (attached) Icons.Rounded.Check else Icons.Rounded.Add,
                contentDescription = null,
                tint = if (attached) Color.White else TripsEmptyProofText,
                modifier = Modifier.size(12.dp)
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                fontFamily = Barlow,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                lineHeight = 13.sp,
                color = if (attached) TripsGreenText else TripsEmptyProofText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = if (attached) "print anexado" else emptyHint,
                fontFamily = Barlow,
                fontWeight = FontWeight.SemiBold,
                fontSize = 8.sp,
                lineHeight = 10.sp,
                letterSpacing = 0.2.sp,
                color = if (attached) TripsGreenSub else TripsEmptyProofText.copy(alpha = 0.85f),
                maxLines = 1
            )
        }
        if (attached) {
            Box(
                modifier = Modifier
                    .size(22.dp)
                    .clip(CircleShape)
                    .clickable { onClear() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Remover $label",
                    tint = TripsGreenText,
                    modifier = Modifier.size(13.dp)
                )
            }
        }
    }
}

@Composable
private fun StatusBanner(
    message: String,
    success: Boolean
) {
    val shape = RoundedCornerShape(10.dp)
    val background = if (success) TripsSuccessBg else TripsErrorBg
    val border = if (success) TripsSuccessBorder else TripsErrorBorder
    val textColor = if (success) TripsSuccessText else TripsErrorText
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(background)
            .border(1.dp, border, shape)
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        Icon(
            imageVector = if (success) Icons.Rounded.Check else Icons.Rounded.Block,
            contentDescription = null,
            tint = textColor,
            modifier = Modifier.size(13.dp)
        )
        Text(
            text = message,
            fontFamily = Barlow,
            fontWeight = FontWeight.SemiBold,
            fontSize = 10.5.sp,
            lineHeight = 13.sp,
            color = textColor
        )
    }
}

@Composable
private fun PrimaryTripButton(
    text: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(14.dp)
    Row(
        modifier = modifier
            .height(48.dp)
            .shadow(10.dp, shape, ambientColor = RoadYellowDeep, spotColor = RoadYellowDeep)
            .clip(shape)
            .background(Brush.verticalGradient(listOf(Color(0xFFFFD24A), RoadYellow)))
            .clickable { onClick() }
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = Ink,
            modifier = Modifier.size(17.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = text,
            fontFamily = BarlowCondensed,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 17.sp,
            lineHeight = 20.sp,
            letterSpacing = 1.2.sp,
            color = Ink
        )
    }
}

@Composable
private fun DarkActionButton(
    text: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tint: Color = Color(0xFFD7DCE1),
    background: Color = Asphalt800,
    border: Color = Asphalt700,
    fontSize: androidx.compose.ui.unit.TextUnit = 12.5.sp,
    letterSpacing: androidx.compose.ui.unit.TextUnit = 0.8.sp
) {
    val shape = RoundedCornerShape(11.dp)
    Row(
        modifier = modifier
            .height(38.dp)
            .clip(shape)
            .background(background)
            .border(1.dp, border, shape)
            .clickable { onClick() }
            .padding(horizontal = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(13.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = text,
            fontFamily = BarlowCondensed,
            fontWeight = FontWeight.Bold,
            fontSize = fontSize,
            lineHeight = 15.sp,
            letterSpacing = letterSpacing,
            color = tint,
            maxLines = 1
        )
    }
}

@Composable
private fun EmptyTripsCard() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(72.dp)
            .clip(RoundedCornerShape(15.dp))
            .background(Card)
            .padding(horizontal = 14.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Column {
            Text(
                text = "NENHUMA VIAGEM AINDA",
                fontFamily = Barlow,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 9.sp,
                lineHeight = 11.sp,
                letterSpacing = 1.sp,
                color = Muted
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "Preencha o registro acima para começar.",
                fontFamily = Barlow,
                fontWeight = FontWeight.Medium,
                fontSize = 11.sp,
                lineHeight = 14.sp,
                color = TripsLabel
            )
        }
    }
}

@Composable
private fun TripCard(
    trip: LocalTrip,
    expanded: Boolean,
    onToggle: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val workDay = trip.isWorkDay()
    val attachmentCount = listOf(trip.printOne, trip.printTwo, trip.printThree).count { it != null }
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
            .padding(start = 13.dp, end = 11.dp, top = 10.dp, bottom = 10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = formatTripDate(trip.date),
                    fontFamily = BarlowCondensed,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 17.sp,
                    lineHeight = 19.sp,
                    color = Ink
                )
                Text(
                    text = if (workDay) {
                        val city = trip.city.ifBlank { "Rota" }
                        "$city • rota registrada"
                    } else {
                        "Não trabalhei • dia sem rota"
                    },
                    fontFamily = Barlow,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 10.5.sp,
                    lineHeight = 13.sp,
                    color = Muted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = if (workDay) "PREVISTO" else "SEM VIAGEM",
                    fontFamily = Barlow,
                    fontWeight = FontWeight.Bold,
                    fontSize = 7.5.sp,
                    lineHeight = 9.sp,
                    letterSpacing = 0.8.sp,
                    color = Muted
                )
                Text(
                    text = if (workDay) formatCurrency(expectedTripPay(trip)) else "—",
                    fontFamily = BarlowCondensed,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 18.sp,
                    lineHeight = 20.sp,
                    color = TripsValueGold
                )
            }
        }

        Spacer(modifier = Modifier.height(7.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (workDay) {
                TripChip(
                    icon = Icons.Rounded.Speed,
                    text = formatKilometers(trip.kilometers.toDouble())
                )
                TripChip(
                    icon = Icons.Rounded.RadioButtonChecked,
                    text = "${formatInteger(trip.stops)} ${if (trip.stops == 1) "parada" else "paradas"}"
                )
                if (attachmentCount > 0) {
                    Spacer(modifier = Modifier.weight(1f))
                    TripChip(
                        icon = Icons.Rounded.AttachFile,
                        text = "$attachmentCount ${if (attachmentCount == 1) "anexo" else "anexos"}",
                        green = true
                    )
                }
            } else {
                TripChip(
                    icon = Icons.Rounded.Block,
                    text = "Dia não trabalhado"
                )
            }
        }

        if (expanded) {
            Spacer(modifier = Modifier.height(8.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(TripsDivider)
            )
            Spacer(modifier = Modifier.height(8.dp))
            if (workDay) {
                Text(
                    text = "Abastecimento ${formatCurrency(trip.gasolineCost)} • " +
                        "Extras ${formatCurrency(trip.otherCost)} • " +
                        "Adicional ${formatCurrency(trip.holidayBonusAmount())}",
                    fontFamily = Barlow,
                    fontWeight = FontWeight.Medium,
                    fontSize = 9.5.sp,
                    lineHeight = 12.sp,
                    color = Muted
                )
                Spacer(modifier = Modifier.height(8.dp))
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (workDay) {
                    CardActionButton(
                        text = "EDITAR",
                        icon = Icons.Rounded.Edit,
                        tint = TripsValueGold,
                        background = TripsFieldBg,
                        border = TripsChipBorder,
                        onClick = onEdit,
                        modifier = Modifier.weight(1f)
                    )
                }
                CardActionButton(
                    text = "EXCLUIR",
                    icon = Icons.Rounded.DeleteOutline,
                    tint = TripsRed,
                    background = Color(0xFFFCEDEA),
                    border = Color(0xFFF1C9C2),
                    onClick = onDelete,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun TripChip(
    icon: ImageVector,
    text: String,
    green: Boolean = false
) {
    Row(
        modifier = Modifier
            .height(21.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(if (green) TripsChipGreenBg else TripsChipBg)
            .border(1.dp, if (green) TripsChipGreenBorder else TripsChipBorder, RoundedCornerShape(6.dp))
            .padding(horizontal = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (green) TripsGreen else TripsValueGold,
            modifier = Modifier.size(10.dp)
        )
        Text(
            text = text,
            fontFamily = Barlow,
            fontWeight = FontWeight.Bold,
            fontSize = 9.sp,
            lineHeight = 11.sp,
            color = if (green) TripsChipGreenText else TripsChipText,
            maxLines = 1
        )
    }
}

@Composable
private fun CardActionButton(
    text: String,
    icon: ImageVector,
    tint: Color,
    background: Color,
    border: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(10.dp)
    Row(
        modifier = modifier
            .height(34.dp)
            .clip(shape)
            .background(background)
            .border(1.dp, border, shape)
            .clickable { onClick() }
            .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(13.dp)
        )
        Spacer(modifier = Modifier.width(5.dp))
        Text(
            text = text,
            fontFamily = BarlowCondensed,
            fontWeight = FontWeight.Bold,
            fontSize = 12.5.sp,
            lineHeight = 15.sp,
            letterSpacing = 0.7.sp,
            color = tint
        )
    }
}
