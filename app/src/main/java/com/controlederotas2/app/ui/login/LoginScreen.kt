package com.controlederotas2.app.ui.login

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.MarkEmailRead
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.PersonAdd
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.controlederotas2.app.BuildConfig
import com.controlederotas2.app.auth.AuthFormState
import com.controlederotas2.app.auth.AuthMode
import com.controlederotas2.app.ui.theme.Asphalt600
import com.controlederotas2.app.ui.theme.Asphalt700
import com.controlederotas2.app.ui.theme.Asphalt800
import com.controlederotas2.app.ui.theme.Asphalt900
import com.controlederotas2.app.ui.theme.Asphalt950
import com.controlederotas2.app.ui.theme.Barlow
import com.controlederotas2.app.ui.theme.BarlowCondensed
import com.controlederotas2.app.ui.theme.Card
import com.controlederotas2.app.ui.theme.Ink
import com.controlederotas2.app.ui.theme.Lane
import com.controlederotas2.app.ui.theme.Line
import com.controlederotas2.app.ui.theme.LoginError
import com.controlederotas2.app.ui.theme.LoginErrorBorder
import com.controlederotas2.app.ui.theme.LoginErrorContainer
import com.controlederotas2.app.ui.theme.LoginErrorText
import com.controlederotas2.app.ui.theme.LoginFooter
import com.controlederotas2.app.ui.theme.LoginIcon
import com.controlederotas2.app.ui.theme.LoginLabel
import com.controlederotas2.app.ui.theme.LoginPlaceholder
import com.controlederotas2.app.ui.theme.LoginSubtitle
import com.controlederotas2.app.ui.theme.Muted
import com.controlederotas2.app.ui.theme.Paper
import com.controlederotas2.app.ui.theme.RoadYellow
import com.controlederotas2.app.ui.theme.RoadYellowDeep
import kotlin.random.Random

@Composable
fun LoginScreen(
    state: AuthFormState,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onPasswordConfirmationChange: (String) -> Unit,
    onRememberAccessChange: (Boolean) -> Unit,
    onSubmit: () -> Unit,
    onToggleMode: () -> Unit,
    modifier: Modifier = Modifier
) {
    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(Asphalt950)
            .imePadding()
    ) {
        val heroHeight = minOf(356.dp, maxHeight * 0.44f)

        LoginHero(
            modifier = Modifier
                .fillMaxWidth()
                .height(heroHeight)
        )

        LoginPanel(
            state = state,
            onEmailChange = onEmailChange,
            onPasswordChange = onPasswordChange,
            onPasswordConfirmationChange = onPasswordConfirmationChange,
            onRememberAccessChange = onRememberAccessChange,
            onSubmit = onSubmit,
            onToggleMode = onToggleMode,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(maxHeight - heroHeight)
        )
    }
}

@Composable
private fun LoginHero(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.drawBehind {
            drawRect(
                brush = Brush.linearGradient(
                    colors = listOf(Color(0xFF222931), Color(0xFF161B21), Color(0xFF101419)),
                    start = Offset(size.width * 0.25f, 0f),
                    end = Offset(size.width * 0.75f, size.height)
                )
            )
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(RoadYellow.copy(alpha = 0.17f), Color.Transparent),
                    center = Offset(size.width * 0.86f, size.height * 0.04f),
                    radius = size.width * 1.2f
                )
            )
        }
    ) {
        RoadCanvas(modifier = Modifier.matchParentSize())
        GrainCanvas(modifier = Modifier.matchParentSize())
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(80.dp)
                .background(
                    Brush.verticalGradient(
                        listOf(Color.Transparent, Color(0xFF101419).copy(alpha = 0.72f))
                    )
                )
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            Row(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(start = 24.dp, top = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                BrandMark(modifier = Modifier.size(44.dp))
                Spacer(modifier = Modifier.width(11.dp))
                Text(
                    text = "CONTROLE DE ROTAS",
                    fontFamily = BarlowCondensed,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 21.sp,
                    lineHeight = 21.sp,
                    letterSpacing = 0.8.sp,
                    color = Lane
                )
            }

            Column(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(start = 24.dp, top = 96.dp)
                    .widthIn(max = 330.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .width(18.dp)
                            .height(3.dp)
                            .background(RoadYellow, RoundedCornerShape(99.dp))
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "SEU PAINEL DE ESTRADA",
                        fontFamily = Barlow,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.5.sp,
                        lineHeight = 13.sp,
                        letterSpacing = 2.sp,
                        color = RoadYellow
                    )
                }
                Spacer(modifier = Modifier.height(9.dp))
                Text(
                    text = "SUA ROTA.",
                    fontFamily = BarlowCondensed,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 43.sp,
                    lineHeight = 42.sp,
                    letterSpacing = 0.3.sp,
                    color = Color.White
                )
                Text(
                    text = "SEU FATURAMENTO.",
                    fontFamily = BarlowCondensed,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 43.sp,
                    lineHeight = 42.sp,
                    letterSpacing = 0.3.sp,
                    color = Color.White
                )
                Text(
                    text = "SEM SURPRESAS.",
                    fontFamily = BarlowCondensed,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 43.sp,
                    lineHeight = 42.sp,
                    letterSpacing = 0.3.sp,
                    color = RoadYellow
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Viagens, recibos e faturamento RodaCoop em um só lugar.",
                    fontFamily = Barlow,
                    fontWeight = FontWeight.Medium,
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                    color = LoginSubtitle,
                    modifier = Modifier.widthIn(max = 255.dp)
                )
            }
        }
    }
}

@Composable
private fun RoadCanvas(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val scaleX = size.width / 412f
        val scaleY = size.height / 372f
        withTransform({
            scale(scaleX, scaleY, pivot = Offset.Zero)
        }) {
            val road = Path().apply {
                moveTo(30f, 392f)
                cubicTo(170f, 342f, 262f, 251f, 393f, 158f)
            }
            drawPath(
                path = road,
                color = Color(0xFF39434E).copy(alpha = 0.55f),
                style = Stroke(width = 108f, cap = StrokeCap.Round)
            )
            drawPath(
                path = road,
                color = Color(0xFF1D242C),
                style = Stroke(width = 99f, cap = StrokeCap.Round)
            )
            drawPath(
                path = road,
                color = RoadYellow.copy(alpha = 0.92f),
                style = Stroke(
                    width = 4.5f,
                    cap = StrokeCap.Round,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(15f, 17f))
                )
            )
            drawPath(
                path = road,
                color = Lane.copy(alpha = 0.36f),
                style = Stroke(
                    width = 1.3f,
                    cap = StrokeCap.Round,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(1f, 11f))
                )
            )
            drawCircle(color = Ink, radius = 10f, center = Offset(393f, 158f))
            drawCircle(
                color = RoadYellow,
                radius = 10f,
                center = Offset(393f, 158f),
                style = Stroke(width = 3f)
            )
            drawCircle(color = RoadYellow, radius = 3.5f, center = Offset(393f, 158f))
        }
    }
}

@Composable
private fun GrainCanvas(modifier: Modifier = Modifier) {
    val specks = remember {
        val random = Random(7)
        List(340) {
            Triple(random.nextFloat(), random.nextFloat(), 0.018f + random.nextFloat() * 0.055f)
        }
    }
    Canvas(modifier = modifier) {
        specks.forEach { (x, y, alpha) ->
            drawCircle(
                color = Color.White.copy(alpha = alpha),
                radius = 0.7f,
                center = Offset(x * size.width, y * size.height)
            )
        }
    }
}

@Composable
private fun BrandMark(modifier: Modifier = Modifier) {
    Canvas(
        modifier = modifier
            .clip(RoundedCornerShape(13.dp))
            .background(Asphalt800)
    ) {
        val scale = size.width / 44f
        withTransform({
            scale(scale, scale, pivot = Offset.Zero)
        }) {
            drawRoundRect(
                color = Color(0xFF1E252D),
                cornerRadius = CornerRadius(13f, 13f)
            )
            val mark = Path().apply {
                moveTo(10.5f, 35.5f)
                cubicTo(10.5f, 25.5f, 34f, 27.5f, 34f, 17.5f)
                cubicTo(34f, 11f, 23f, 9.8f, 12.5f, 13.6f)
            }
            drawPath(
                path = mark,
                color = RoadYellow,
                style = Stroke(width = 8f, cap = StrokeCap.Round)
            )
            drawPath(
                path = mark,
                color = Color(0xFF1E252D),
                style = Stroke(
                    width = 1.8f,
                    cap = StrokeCap.Round,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(2f, 5f))
                )
            )
            drawCircle(color = Lane, radius = 3f, center = Offset(12.5f, 13.6f))
        }
    }
}

@Composable
private fun LoginPanel(
    state: AuthFormState,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onPasswordConfirmationChange: (String) -> Unit,
    onRememberAccessChange: (Boolean) -> Unit,
    onSubmit: () -> Unit,
    onToggleMode: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp)
    Box(
        modifier = modifier
            .clip(shape)
            .drawBehind {
                drawRect(color = Paper)
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(RoadYellow.copy(alpha = 0.15f), Color.Transparent),
                        center = Offset(size.width, 0f),
                        radius = size.width * 0.8f
                    )
                )
            }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(start = 24.dp, end = 24.dp, top = 29.dp, bottom = 24.dp)
            ) {
            Text(
                text = state.eyebrow.uppercase(),
                fontFamily = Barlow,
                fontWeight = FontWeight.Bold,
                fontSize = 10.5.sp,
                lineHeight = 14.sp,
                letterSpacing = 1.9.sp,
                color = Color(0xFF5A626B)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = state.heading.uppercase(),
                fontFamily = BarlowCondensed,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 32.sp,
                lineHeight = 32.sp,
                letterSpacing = 0.3.sp,
                color = Ink
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = state.subheading,
                fontFamily = Barlow,
                fontWeight = FontWeight.Normal,
                fontSize = 13.sp,
                lineHeight = 18.sp,
                color = Muted
            )

            if (state.mode == AuthMode.EMAIL_CONFIRMATION) {
                ConfirmationContent(
                    state = state,
                    onToggleMode = onToggleMode
                )
            } else {
                LoginForm(
                    state = state,
                    onEmailChange = onEmailChange,
                    onPasswordChange = onPasswordChange,
                    onPasswordConfirmationChange = onPasswordConfirmationChange,
                    onRememberAccessChange = onRememberAccessChange,
                    onSubmit = onSubmit,
                    onToggleMode = onToggleMode
                )
            }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp, bottom = 16.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Controle de Rotas",
                    fontFamily = Barlow,
                    fontWeight = FontWeight.Medium,
                    fontSize = 11.sp,
                    lineHeight = 14.sp,
                    letterSpacing = 0.2.sp,
                    color = LoginFooter
                )
                Spacer(modifier = Modifier.width(7.dp))
                Box(
                    modifier = Modifier
                        .size(3.dp)
                        .background(Color(0xFFA3A7AA), CircleShape)
                )
                Spacer(modifier = Modifier.width(7.dp))
                Text(
                    text = "v${BuildConfig.VERSION_NAME}",
                    fontFamily = Barlow,
                    fontWeight = FontWeight.Medium,
                    fontSize = 11.sp,
                    lineHeight = 14.sp,
                    letterSpacing = 0.2.sp,
                    color = LoginFooter
                )
            }
        }

        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 10.dp)
                .width(42.dp)
                .height(4.dp)
                .background(RoadYellow, RoundedCornerShape(99.dp))
        )
    }
}

@Composable
private fun LoginForm(
    state: AuthFormState,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onPasswordConfirmationChange: (String) -> Unit,
    onRememberAccessChange: (Boolean) -> Unit,
    onSubmit: () -> Unit,
    onToggleMode: () -> Unit
) {
    val focusManager = LocalFocusManager.current
    val keyboard = LocalSoftwareKeyboardController.current
    val passwordFocus = remember { FocusRequester() }
    val confirmationFocus = remember { FocusRequester() }
    var passwordVisible by remember { mutableStateOf(false) }
    var confirmationVisible by remember { mutableStateOf(false) }

    val finishSubmit: () -> Unit = {
        onSubmit()
        focusManager.clearFocus()
        keyboard?.hide()
        Unit
    }

    Spacer(modifier = Modifier.height(18.dp))

    FieldLabel(text = "E-mail")
    AuthTextField(
        value = state.email,
        onValueChange = onEmailChange,
        placeholder = "voce@email.com",
        leadingIcon = Icons.Outlined.Email,
        readOnly = state.busy,
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Email,
            imeAction = ImeAction.Next
        ),
        keyboardActions = KeyboardActions(onNext = { passwordFocus.requestFocus() })
    )

    Spacer(modifier = Modifier.height(13.dp))

    FieldLabel(text = "Senha")
    AuthTextField(
        value = state.password,
        onValueChange = onPasswordChange,
        placeholder = if (state.mode == AuthMode.SIGN_UP) "Mínimo de 6 caracteres" else "Digite sua senha",
        leadingIcon = Icons.Outlined.Lock,
        readOnly = state.busy,
        visualTransformation = if (passwordVisible) {
            VisualTransformation.None
        } else {
            PasswordVisualTransformation()
        },
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Password,
            imeAction = if (state.mode == AuthMode.SIGN_UP) ImeAction.Next else ImeAction.Done
        ),
        keyboardActions = KeyboardActions(
            onNext = { confirmationFocus.requestFocus() },
            onDone = { finishSubmit() }
        ),
        focusRequester = passwordFocus,
        trailingIcon = {
            PasswordVisibilityButton(
                visible = passwordVisible,
                onToggle = { passwordVisible = !passwordVisible }
            )
        }
    )

    if (state.mode == AuthMode.SIGN_UP) {
        Spacer(modifier = Modifier.height(13.dp))
        FieldLabel(text = "Confirmar senha")
        AuthTextField(
            value = state.passwordConfirmation,
            onValueChange = onPasswordConfirmationChange,
            placeholder = "Repita sua senha",
            leadingIcon = Icons.Outlined.Lock,
            readOnly = state.busy,
            isError = state.passwordsMismatch,
            visualTransformation = if (confirmationVisible) {
                VisualTransformation.None
            } else {
                PasswordVisualTransformation()
            },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Password,
                imeAction = ImeAction.Done
            ),
            keyboardActions = KeyboardActions(onDone = { finishSubmit() }),
            focusRequester = confirmationFocus,
            trailingIcon = {
                PasswordVisibilityButton(
                    visible = confirmationVisible,
                    onToggle = { confirmationVisible = !confirmationVisible }
                )
            }
        )
        if (state.passwordsMismatch) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "As senhas não coincidem.",
                fontFamily = Barlow,
                fontWeight = FontWeight.Medium,
                fontSize = 12.sp,
                lineHeight = 16.sp,
                color = LoginError
            )
        }
    } else {
        Spacer(modifier = Modifier.height(14.dp))
        RememberRow(
            checked = state.rememberAccess,
            enabled = !state.busy,
            onCheckedChange = onRememberAccessChange
        )
    }

    state.errorMessage?.let { message ->
        Spacer(modifier = Modifier.height(12.dp))
        ErrorBanner(message = message)
    }

    Spacer(modifier = Modifier.height(18.dp))

    PrimaryButton(
        label = state.primaryLabel,
        busyLabel = if (state.mode == AuthMode.SIGN_UP) "Criando conta..." else "Entrando...",
        busy = state.busy,
        enabled = state.canSubmit,
        onClick = finishSubmit
    )

    Spacer(modifier = Modifier.height(12.dp))

    SecondaryButton(
        label = state.secondaryLabel,
        icon = if (state.mode == AuthMode.SIGN_UP) Icons.Outlined.Person else Icons.Outlined.PersonAdd,
        enabled = !state.busy,
        onClick = onToggleMode
    )
}

@Composable
private fun ConfirmationContent(
    state: AuthFormState,
    onToggleMode: () -> Unit
) {
    Spacer(modifier = Modifier.height(20.dp))
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Card)
            .border(1.5.dp, Line, RoundedCornerShape(16.dp))
            .padding(18.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(13.dp))
                    .background(RoadYellow.copy(alpha = 0.22f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.MarkEmailRead,
                    contentDescription = null,
                    tint = RoadYellowDeep,
                    modifier = Modifier.size(23.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = "CONTA CRIADA",
                    fontFamily = Barlow,
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.sp,
                    lineHeight = 13.sp,
                    letterSpacing = 1.6.sp,
                    color = Muted
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = state.email.trim(),
                    fontFamily = Barlow,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp,
                    lineHeight = 20.sp,
                    color = Ink
                )
            }
        }
        Spacer(modifier = Modifier.height(14.dp))
        Text(
            text = state.confirmationMessage
                ?: "Conta criada. Confirme o e-mail recebido antes de fazer login.",
            fontFamily = Barlow,
            fontWeight = FontWeight.Normal,
            fontSize = 13.5.sp,
            lineHeight = 19.sp,
            color = Ink
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Depois de confirmar, volte e entre com seu e-mail e senha.",
            fontFamily = Barlow,
            fontWeight = FontWeight.Normal,
            fontSize = 12.5.sp,
            lineHeight = 18.sp,
            color = Muted
        )
    }

    state.errorMessage?.let { message ->
        Spacer(modifier = Modifier.height(12.dp))
        ErrorBanner(message = message)
    }

    Spacer(modifier = Modifier.height(20.dp))

    PrimaryButton(
        label = state.primaryLabel,
        busyLabel = null,
        busy = false,
        enabled = !state.busy,
        onClick = onToggleMode
    )
}

@Composable
private fun FieldLabel(text: String) {
    Text(
        text = text.uppercase(),
        fontFamily = Barlow,
        fontWeight = FontWeight.Bold,
        fontSize = 10.5.sp,
        lineHeight = 14.sp,
        letterSpacing = 1.5.sp,
        color = LoginLabel,
        modifier = Modifier.padding(bottom = 6.dp)
    )
}

@Composable
private fun AuthTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    leadingIcon: ImageVector,
    modifier: Modifier = Modifier,
    readOnly: Boolean = false,
    isError: Boolean = false,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    focusRequester: FocusRequester? = null,
    trailingIcon: (@Composable () -> Unit)? = null
) {
    var focused by remember { mutableStateOf(false) }
    val borderColor = when {
        isError -> LoginError
        focused -> RoadYellowDeep
        else -> Line
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(Card)
            .border(1.5.dp, borderColor, RoundedCornerShape(14.dp))
            .padding(start = 15.dp, end = if (trailingIcon != null) 8.dp else 15.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = leadingIcon,
            contentDescription = null,
            tint = LoginIcon,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Box(
            modifier = Modifier.weight(1f),
            contentAlignment = Alignment.CenterStart
        ) {
            if (value.isEmpty()) {
                Text(
                    text = placeholder,
                    fontFamily = Barlow,
                    fontWeight = FontWeight.Medium,
                    fontSize = 15.sp,
                    lineHeight = 20.sp,
                    color = LoginPlaceholder,
                    maxLines = 1
                )
            }
            val fieldModifier = Modifier
                .fillMaxWidth()
                .onFocusChanged { focused = it.isFocused }
                .let { base ->
                    if (focusRequester != null) base.focusRequester(focusRequester) else base
                }
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                modifier = fieldModifier,
                readOnly = readOnly,
                singleLine = true,
                textStyle = TextStyle(
                    fontFamily = Barlow,
                    fontWeight = FontWeight.Medium,
                    fontSize = 15.sp,
                    lineHeight = 20.sp,
                    color = Ink
                ),
                cursorBrush = SolidColor(RoadYellowDeep),
                visualTransformation = visualTransformation,
                keyboardOptions = keyboardOptions,
                keyboardActions = keyboardActions
            )
        }
        if (trailingIcon != null) {
            Spacer(modifier = Modifier.width(4.dp))
            trailingIcon()
        }
    }
}

@Composable
private fun PasswordVisibilityButton(
    visible: Boolean,
    onToggle: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(34.dp)
            .clip(CircleShape)
            .clickable(role = Role.Button, onClick = onToggle),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = if (visible) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
            contentDescription = if (visible) "Ocultar senha" else "Mostrar senha",
            tint = LoginIcon,
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
private fun RememberRow(
    checked: Boolean,
    enabled: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .toggleable(
                value = checked,
                enabled = enabled,
                role = Role.Checkbox,
                onValueChange = onCheckedChange
            ),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(21.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(if (checked) RoadYellow else Card)
                .border(
                    width = 1.5.dp,
                    color = if (checked) Color(0xFFC79400) else Line,
                    shape = RoundedCornerShape(6.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            if (checked) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = null,
                    tint = Ink,
                    modifier = Modifier.size(14.dp)
                )
            }
        }
        Spacer(modifier = Modifier.width(9.dp))
        Text(
            text = "Continuar conectado",
            fontFamily = Barlow,
            fontWeight = FontWeight.Medium,
            fontSize = 13.sp,
            lineHeight = 18.sp,
            color = Color(0xFF323940),
            modifier = Modifier.weight(1f)
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Outlined.Lock,
                contentDescription = null,
                tint = Color(0xFF747B83),
                modifier = Modifier.size(12.dp)
            )
            Spacer(modifier = Modifier.width(5.dp))
            Text(
                text = "Acesso seguro",
                fontFamily = Barlow,
                fontWeight = FontWeight.SemiBold,
                fontSize = 11.sp,
                lineHeight = 14.sp,
                letterSpacing = 0.2.sp,
                color = Color(0xFF747B83)
            )
        }
    }
}

@Composable
private fun ErrorBanner(message: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(LoginErrorContainer)
            .border(1.dp, LoginErrorBorder, RoundedCornerShape(12.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.Top
    ) {
        Icon(
            imageVector = Icons.Outlined.ErrorOutline,
            contentDescription = null,
            tint = LoginError,
            modifier = Modifier
                .padding(top = 1.dp)
                .size(17.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = message,
            fontFamily = Barlow,
            fontWeight = FontWeight.Medium,
            fontSize = 12.5.sp,
            lineHeight = 17.sp,
            color = LoginErrorText
        )
    }
}

@Composable
private fun PrimaryButton(
    label: String,
    busyLabel: String?,
    busy: Boolean,
    enabled: Boolean,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(16.dp)
    val active = enabled && !busy
    val contentColor = if (active) Ink else Ink.copy(alpha = 0.55f)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .shadow(
                elevation = if (active) 9.dp else 0.dp,
                shape = shape,
                ambientColor = RoadYellowDeep.copy(alpha = 0.28f),
                spotColor = RoadYellowDeep.copy(alpha = 0.36f)
            )
            .clip(shape)
            .background(
                if (active) {
                    Brush.verticalGradient(listOf(Color(0xFFFFD24A), RoadYellow))
                } else {
                    Brush.verticalGradient(listOf(Color(0xFFE9D9A6), Color(0xFFE0CD91)))
                }
            )
            .clickable(enabled = active, role = Role.Button, onClick = onClick)
            .padding(start = 22.dp, end = 12.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (busy && busyLabel != null) busyLabel.uppercase() else label.uppercase(),
                fontFamily = BarlowCondensed,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 19.sp,
                lineHeight = 22.sp,
                letterSpacing = 1.4.sp,
                color = contentColor,
                maxLines = 1
            )
            Spacer(modifier = Modifier.weight(1f))
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (active) Ink else Ink.copy(alpha = 0.4f)),
                contentAlignment = Alignment.Center
            ) {
                if (busy) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(17.dp),
                        color = RoadYellow,
                        strokeWidth = 2.2.dp
                    )
                } else {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        tint = if (active) RoadYellow else RoadYellow.copy(alpha = 0.55f),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun SecondaryButton(
    label: String,
    icon: ImageVector,
    enabled: Boolean,
    onClick: () -> Unit
) {
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier
            .fillMaxWidth()
            .height(50.dp),
        shape = RoundedCornerShape(16.dp),
        border = androidx.compose.foundation.BorderStroke(
            width = 1.5.dp,
            color = if (enabled) Color(0xFF232A31) else Asphalt600.copy(alpha = 0.5f)
        ),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = Card.copy(alpha = 0.45f),
            contentColor = Ink,
            disabledContainerColor = Card.copy(alpha = 0.25f),
            disabledContentColor = Ink.copy(alpha = 0.4f)
        ),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 16.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(9.dp))
        Text(
            text = label.uppercase(),
            fontFamily = BarlowCondensed,
            fontWeight = FontWeight.Bold,
            fontSize = 17.sp,
            lineHeight = 20.sp,
            letterSpacing = 1.2.sp
        )
    }
}

@Composable
fun SessionLoadingScreen(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Asphalt950)
            .drawBehind {
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(RoadYellow.copy(alpha = 0.12f), Color.Transparent),
                        center = Offset(size.width * 0.85f, size.height * 0.08f),
                        radius = size.width * 0.9f
                    )
                )
            },
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            BrandMark(modifier = Modifier.size(66.dp))
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "CONTROLE DE ROTAS",
                fontFamily = BarlowCondensed,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 25.sp,
                lineHeight = 28.sp,
                letterSpacing = 1.4.sp,
                color = Lane
            )
            Spacer(modifier = Modifier.height(20.dp))
            CircularProgressIndicator(
                modifier = Modifier.size(26.dp),
                color = RoadYellow,
                strokeWidth = 2.5.dp
            )
        }
    }
}
