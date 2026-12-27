package com.example.finalproject.ui.screens.auth

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.ui.graphics.graphicsLayer
import kotlinx.coroutines.delay
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.ui.res.painterResource
import com.example.finalproject.R
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PointOfSale
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.finalproject.ui.components.AmbientBackground
import com.example.finalproject.ui.components.GlassCard
import com.example.finalproject.ui.components.ScenicVariant
import com.example.finalproject.ui.components.UixiqbalScenicHeader
import com.example.finalproject.ui.theme.AmberGold
import com.example.finalproject.ui.theme.CoralRose
import com.example.finalproject.ui.theme.FrostedBorderBottom
import com.example.finalproject.ui.theme.FrostedBorderTop
import com.example.finalproject.ui.theme.FrostedGlassFill
import com.example.finalproject.ui.theme.SageMint
import com.example.finalproject.ui.theme.SkyAzure
import com.example.finalproject.ui.theme.SoftLavender
import com.example.finalproject.ui.theme.SunsetCoral
import com.example.finalproject.ui.theme.SunsetPeach
import com.example.finalproject.ui.theme.TextMuted
import com.example.finalproject.ui.theme.TextPrimary
import com.example.finalproject.ui.theme.TextSecondary
import com.example.finalproject.ui.theme.TwilightNavy
import com.example.finalproject.ui.theme.TwilightSurface

@Composable
fun AuthScreen(
    onLoginSuccess: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: AuthViewModel = viewModel(factory = AuthViewModel.provideFactory(LocalContext.current))
) {
    val uiState by viewModel.uiState.collectAsState()
    val focusManager = LocalFocusManager.current
    val scrollState = rememberScrollState()

    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Masuk, 1 = Daftar Baru
    val isLoginMode = selectedTab == 0

    // Login Form State
    var loginEmail by remember { mutableStateOf("") }
    var loginPassword by remember { mutableStateOf("") }
    var isLoginPasswordVisible by remember { mutableStateOf(false) }

    // Register Form State
    var regFullName by remember { mutableStateOf("") }
    var regUsername by remember { mutableStateOf("") }
    var regEmail by remember { mutableStateOf("") }
    var regPassword by remember { mutableStateOf("") }
    var isRegPasswordVisible by remember { mutableStateOf(false) }
    var regRole by remember { mutableStateOf("KASIR") }

    LaunchedEffect(uiState.isLoggedIn) {
        if (uiState.isLoggedIn) {
            onLoginSuccess()
        }
    }

    var isHeaderEntered by remember { mutableStateOf(false) }
    var isFormEntered by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay(120)
        isHeaderEntered = true
        delay(120)
        isFormEntered = true
    }
    val headerAlpha by animateFloatAsState(
        targetValue = if (isHeaderEntered) 1f else 0f,
        animationSpec = tween(420, easing = FastOutSlowInEasing),
        label = "authHeaderAlpha"
    )
    val headerOffsetY by animateDpAsState(
        targetValue = if (isHeaderEntered) 0.dp else 18.dp,
        animationSpec = tween(420, easing = FastOutSlowInEasing),
        label = "authHeaderOffsetY"
    )
    val formAlpha by animateFloatAsState(
        targetValue = if (isFormEntered) 1f else 0f,
        animationSpec = tween(460, easing = FastOutSlowInEasing),
        label = "authFormAlpha"
    )
    val formOffsetY by animateDpAsState(
        targetValue = if (isFormEntered) 0.dp else 26.dp,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "authFormOffsetY"
    )

    val isLoading = uiState.isLoading
    val headerHeight by animateDpAsState(
        targetValue = if (isLoginMode) 245.dp else 165.dp,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "scenicHeaderHeight"
    )

    AmbientBackground(
        modifier = modifier
            .fillMaxSize()
            .background(TwilightNavy)
    ) {
        // Subtle bottom-corner ambient glow so the lower canvas feels warm and alive
        Box(
            modifier = Modifier
                .size(260.dp)
                .align(Alignment.BottomStart)
                .offset(x = (-70).dp, y = 70.dp)
                .blur(75.dp)
                .background(
                    brush = Brush.radialGradient(
                        listOf(SkyAzure.copy(alpha = 0.14f), Color.Transparent)
                    ),
                    shape = CircleShape
                )
        )
        Box(
            modifier = Modifier
                .size(240.dp)
                .align(Alignment.BottomEnd)
                .offset(x = 65.dp, y = 75.dp)
                .blur(75.dp)
                .background(
                    brush = Brush.radialGradient(
                        listOf(SunsetCoral.copy(alpha = 0.14f), Color.Transparent)
                    ),
                    shape = CircleShape
                )
        )

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
                .imePadding()
        ) {
            val viewportHeight = maxHeight

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(scrollState)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = viewportHeight),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        // ================= 1. ADAPTIVE SCENIC SUNSET HEADER =================
                        Box(modifier = Modifier.fillMaxWidth()) {
                            UixiqbalScenicHeader(
                                variant = ScenicVariant.SUNSET,
                                height = headerHeight
                            )

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .statusBarsPadding()
                                    .padding(horizontal = 20.dp)
                                    .graphicsLayer {
                                        alpha = headerAlpha
                                        translationY = headerOffsetY.toPx()
                                    }
                            ) {
                                Spacer(modifier = Modifier.height(if (isLoginMode) 18.dp else 8.dp))

                                AnimatedVisibility(
                                    visible = isLoginMode,
                                    enter = fadeIn(tween(220)),
                                    exit = fadeOut(tween(150))
                                ) {
                                    Column {
                                        Box(
                                            modifier = Modifier
                                                .clip(CircleShape)
                                                .background(FrostedGlassFill)
                                                .border(1.dp, FrostedBorderTop, CircleShape)
                                                .padding(horizontal = 14.dp, vertical = 7.dp)
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(7.dp)
                                            ) {
                                                Image(
                                                    painter = painterResource(id = R.drawable.weariq_logo_mark),
                                                    contentDescription = null,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                                Text(
                                                    text = "FASHION POS",
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = TextPrimary,
                                                    letterSpacing = 1.2.sp
                                                )
                                            }
                                        }
                                        Spacer(modifier = Modifier.height(14.dp))
                                    }
                                }

                                Text(
                                    text = "WearIQ POS",
                                    fontSize = if (isLoginMode) 32.sp else 26.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary,
                                    letterSpacing = (-0.6).sp
                                )

                                Spacer(modifier = Modifier.height(4.dp))

                                Text(
                                    text = if (isLoginMode) {
                                        "Kelola kasir & stok butik lebih cerdas."
                                    } else {
                                        "Buat akun staf atau owner toko baru."
                                    },
                                    fontSize = 13.sp,
                                    color = TextSecondary,
                                    lineHeight = 19.sp
                                )
                            }
                        }

                        // ================= 2. FORM CONTAINER =================
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp)
                                .graphicsLayer {
                                    alpha = formAlpha
                                    translationY = formOffsetY.toPx()
                                },
                            verticalArrangement = Arrangement.spacedBy(18.dp)
                        ) {
                            // Sliding Segmented Pill
                            SlidingSegmentedPill(
                                selectedTab = selectedTab,
                                enabled = !isLoading,
                                onSelectTab = { newTab ->
                                    selectedTab = newTab
                                    viewModel.clearError()
                                }
                            )

                            // Error Banner
                            AnimatedVisibility(
                                visible = uiState.errorMessage != null,
                                enter = fadeIn(),
                                exit = fadeOut()
                            ) {
                                uiState.errorMessage?.let { errorText ->
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(16.dp))
                                            .background(CoralRose.copy(alpha = 0.16f))
                                            .border(1.dp, CoralRose.copy(alpha = 0.55f), RoundedCornerShape(16.dp))
                                            .padding(16.dp)
                                    ) {
                                        Text(
                                            text = errorText,
                                            color = TextPrimary,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Medium,
                                            lineHeight = 19.sp
                                        )
                                    }
                                }
                            }

                            // Frosted Glass Form Card with AnimatedContent
                            GlassCard(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .animateContentSize(
                                        animationSpec = spring(
                                            dampingRatio = Spring.DampingRatioNoBouncy,
                                            stiffness = Spring.StiffnessMediumLow
                                        )
                                    ),
                                shape = RoundedCornerShape(22.dp),
                                containerColor = TwilightSurface.copy(alpha = 0.72f)
                            ) {
                                AnimatedContent(
                                    targetState = selectedTab,
                                    transitionSpec = {
                                        val direction = if (targetState > initialState) 1 else -1
                                        (fadeIn(tween(240)) + slideInHorizontally(tween(260)) { it / 6 * direction })
                                            .togetherWith(fadeOut(tween(180)) + slideOutHorizontally(tween(220)) { -it / 6 * direction })
                                    },
                                    label = "authFormContent"
                                ) { tab ->
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(20.dp)
                                    ) {
                                        if (tab == 0) {
                                            GlassOutlinedTextField(
                                                value = loginEmail,
                                                onValueChange = { loginEmail = it },
                                                label = "Email atau Username",
                                                placeholder = "owner@weariq.com",
                                                leadingIcon = Icons.Rounded.Email,
                                                enabled = !isLoading,
                                                keyboardOptions = KeyboardOptions(
                                                    keyboardType = KeyboardType.Email,
                                                    imeAction = ImeAction.Next
                                                ),
                                                keyboardActions = KeyboardActions(
                                                    onNext = { focusManager.moveFocus(FocusDirection.Down) }
                                                )
                                            )

                                            Spacer(modifier = Modifier.height(14.dp))

                                            GlassOutlinedTextField(
                                                value = loginPassword,
                                                onValueChange = { loginPassword = it },
                                                label = "Kata Sandi",
                                                placeholder = "Masukkan kata sandi",
                                                leadingIcon = Icons.Rounded.Lock,
                                                enabled = !isLoading,
                                                trailingIcon = {
                                                    IconButton(
                                                        onClick = { isLoginPasswordVisible = !isLoginPasswordVisible },
                                                        enabled = !isLoading
                                                    ) {
                                                        Icon(
                                                            imageVector = if (isLoginPasswordVisible) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff,
                                                            contentDescription = if (isLoginPasswordVisible) "Sembunyikan kata sandi" else "Tampilkan kata sandi",
                                                            tint = TextSecondary
                                                        )
                                                    }
                                                },
                                                visualTransformation = if (isLoginPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                                                keyboardOptions = KeyboardOptions(
                                                    keyboardType = KeyboardType.Password,
                                                    imeAction = ImeAction.Done
                                                ),
                                                keyboardActions = KeyboardActions(
                                                    onDone = {
                                                        focusManager.clearFocus()
                                                        if (loginEmail.isNotBlank() && loginPassword.isNotBlank()) {
                                                            viewModel.login(loginEmail.trim(), loginPassword)
                                                        }
                                                    }
                                                )
                                            )

                                            Spacer(modifier = Modifier.height(22.dp))

                                            val isLoginReady = !isLoading && loginEmail.isNotBlank() && loginPassword.isNotBlank()
                                            AuthCtaButton(
                                                text = "Masuk ke Sistem",
                                                loadingText = "Menghubungkan...",
                                                isLoading = isLoading,
                                                enabled = isLoginReady,
                                                onClick = {
                                                    focusManager.clearFocus()
                                                    viewModel.login(loginEmail.trim(), loginPassword)
                                                }
                                            )
                                        } else {
                                            GlassOutlinedTextField(
                                                value = regFullName,
                                                onValueChange = { regFullName = it },
                                                label = "Nama Lengkap",
                                                placeholder = "Ahmad Dani",
                                                leadingIcon = Icons.Rounded.Person,
                                                enabled = !isLoading,
                                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                                                keyboardActions = KeyboardActions(
                                                    onNext = { focusManager.moveFocus(FocusDirection.Down) }
                                                )
                                            )

                                            Spacer(modifier = Modifier.height(14.dp))

                                            GlassOutlinedTextField(
                                                value = regUsername,
                                                onValueChange = { regUsername = it },
                                                label = "Username",
                                                placeholder = "ahmad_pos",
                                                leadingIcon = Icons.Rounded.Badge,
                                                enabled = !isLoading,
                                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                                                keyboardActions = KeyboardActions(
                                                    onNext = { focusManager.moveFocus(FocusDirection.Down) }
                                                )
                                            )

                                            Spacer(modifier = Modifier.height(14.dp))

                                            GlassOutlinedTextField(
                                                value = regEmail,
                                                onValueChange = { regEmail = it },
                                                label = "Email",
                                                placeholder = "ahmad@weariq.com",
                                                leadingIcon = Icons.Rounded.Email,
                                                enabled = !isLoading,
                                                keyboardOptions = KeyboardOptions(
                                                    keyboardType = KeyboardType.Email,
                                                    imeAction = ImeAction.Next
                                                ),
                                                keyboardActions = KeyboardActions(
                                                    onNext = { focusManager.moveFocus(FocusDirection.Down) }
                                                )
                                            )

                                            Spacer(modifier = Modifier.height(14.dp))

                                            GlassOutlinedTextField(
                                                value = regPassword,
                                                onValueChange = { regPassword = it },
                                                label = "Kata Sandi",
                                                placeholder = "Minimal 6 karakter",
                                                leadingIcon = Icons.Rounded.Lock,
                                                enabled = !isLoading,
                                                trailingIcon = {
                                                    IconButton(
                                                        onClick = { isRegPasswordVisible = !isRegPasswordVisible },
                                                        enabled = !isLoading
                                                    ) {
                                                        Icon(
                                                            imageVector = if (isRegPasswordVisible) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff,
                                                            contentDescription = if (isRegPasswordVisible) "Sembunyikan kata sandi" else "Tampilkan kata sandi",
                                                            tint = TextSecondary
                                                        )
                                                    }
                                                },
                                                visualTransformation = if (isRegPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                                                keyboardOptions = KeyboardOptions(
                                                    keyboardType = KeyboardType.Password,
                                                    imeAction = ImeAction.Done
                                                ),
                                                keyboardActions = KeyboardActions(
                                                    onDone = { focusManager.clearFocus() }
                                                )
                                            )

                                            AnimatedVisibility(
                                                visible = regPassword.isNotEmpty(),
                                                enter = fadeIn(),
                                                exit = fadeOut()
                                            ) {
                                                PasswordStrengthIndicator(
                                                    password = regPassword,
                                                    modifier = Modifier.padding(top = 10.dp)
                                                )
                                            }

                                            Spacer(modifier = Modifier.height(18.dp))

                                            Text(
                                                text = "Pilih Peran Akun",
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = TextSecondary
                                            )

                                            Spacer(modifier = Modifier.height(10.dp))

                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(IntrinsicSize.Min)
                                                    .alpha(if (isLoading) 0.5f else 1f),
                                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                                            ) {
                                                RoleSelectionCard(
                                                    title = "Kasir",
                                                    subtitle = "Akses kasir POS & cetak struk",
                                                    icon = Icons.Rounded.PointOfSale,
                                                    isSelected = regRole == "KASIR",
                                                    enabled = !isLoading,
                                                    accentColor = SkyAzure,
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .fillMaxHeight(),
                                                    onClick = { regRole = "KASIR" }
                                                )
                                                RoleSelectionCard(
                                                    title = "Owner",
                                                    subtitle = "Akses omzet & AI analytics",
                                                    icon = Icons.Rounded.AdminPanelSettings,
                                                    isSelected = regRole == "OWNER",
                                                    enabled = !isLoading,
                                                    accentColor = SunsetCoral,
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .fillMaxHeight(),
                                                    onClick = { regRole = "OWNER" }
                                                )
                                            }

                                            Spacer(modifier = Modifier.height(22.dp))

                                            val isRegReady = !isLoading &&
                                                regFullName.isNotBlank() &&
                                                regUsername.isNotBlank() &&
                                                regEmail.isNotBlank() &&
                                                regPassword.isNotBlank()
                                            AuthCtaButton(
                                                text = "Daftarkan Akun",
                                                loadingText = "Mendaftarkan...",
                                                isLoading = isLoading,
                                                enabled = isRegReady,
                                                onClick = {
                                                    focusManager.clearFocus()
                                                    viewModel.register(
                                                        fullName = regFullName.trim(),
                                                        username = regUsername.trim(),
                                                        email = regEmail.trim(),
                                                        password = regPassword,
                                                        role = regRole
                                                    )
                                                }
                                            )
                                        }
                                    }
                                }
                            }

                            // ================= 3. KARTU FITUR & PROMPT BAWAH MODE MASUK =================
                            AnimatedVisibility(
                                visible = isLoginMode,
                                enter = fadeIn(tween(260)),
                                exit = fadeOut(tween(160))
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Spacer(modifier = Modifier.height(2.dp))

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        LoginFeatureChipCard(
                                            icon = Icons.Rounded.PointOfSale,
                                            title = "POS Cepat",
                                            accentColor = SunsetPeach,
                                            modifier = Modifier.weight(1f)
                                        )
                                        LoginFeatureChipCard(
                                            icon = Icons.Rounded.Inventory2,
                                            title = "Stok Varian",
                                            accentColor = SkyAzure,
                                            modifier = Modifier.weight(1f)
                                        )
                                        LoginFeatureChipCard(
                                            icon = Icons.Rounded.AutoAwesome,
                                            title = "WearIQ AI",
                                            accentColor = SoftLavender,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(18.dp))

                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center,
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(50))
                                            .clickable(enabled = !isLoading) {
                                                selectedTab = 1
                                                viewModel.clearError()
                                            }
                                            .padding(horizontal = 12.dp, vertical = 6.dp)
                                    ) {
                                        Text(
                                            text = "Belum punya akun toko? ",
                                            fontSize = 13.sp,
                                            color = TextSecondary
                                        )
                                        Text(
                                            text = "Daftar Sekarang",
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = SunsetPeach
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // ================= 4. FOOTER MINIMAL DI DASAR LAYAR =================
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 18.dp, bottom = 18.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "WearIQ POS • v1.0",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = TextMuted,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SlidingSegmentedPill(
    selectedTab: Int,
    enabled: Boolean,
    onSelectTab: (Int) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
            .clip(CircleShape)
            .background(FrostedGlassFill)
            .border(1.dp, FrostedBorderTop, CircleShape)
            .padding(4.dp)
            .alpha(if (enabled) 1f else 0.5f)
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val tabWidth = maxWidth / 2
            val indicatorOffset by animateDpAsState(
                targetValue = if (selectedTab == 0) 0.dp else tabWidth,
                animationSpec = spring(
                    dampingRatio = 0.78f,
                    stiffness = Spring.StiffnessMediumLow
                ),
                label = "segmentedPillOffset"
            )

            Box(
                modifier = Modifier
                    .offset(x = indicatorOffset)
                    .width(tabWidth)
                    .fillMaxHeight()
                    .clip(CircleShape)
                    .background(Brush.horizontalGradient(listOf(SunsetCoral, SunsetPeach)))
            )

            Row(modifier = Modifier.fillMaxSize()) {
                listOf("Masuk", "Daftar Baru").forEachIndexed { index, label ->
                    val isSelected = selectedTab == index
                    val textColor by animateColorAsState(
                        targetValue = if (isSelected) TextPrimary else TextSecondary,
                        animationSpec = tween(180),
                        label = "tabTextColor"
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(CircleShape)
                            .clickable(
                                enabled = enabled,
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                onClick = { onSelectTab(index) }
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            fontSize = 13.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = textColor
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun GlassOutlinedTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String,
    leadingIcon: ImageVector,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    trailingIcon: @Composable (() -> Unit)? = null,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default
) {
    var isFocused by remember { mutableStateOf(false) }

    val borderColor by animateColorAsState(
        targetValue = if (isFocused) SunsetPeach else FrostedBorderBottom,
        animationSpec = tween(200),
        label = "fieldBorderColor"
    )
    val containerColor by animateColorAsState(
        targetValue = if (isFocused) Color(0x28FFFFFF) else Color(0x14FFFFFF),
        animationSpec = tween(200),
        label = "fieldContainerColor"
    )
    val iconTint by animateColorAsState(
        targetValue = if (isFocused) SunsetPeach else TextSecondary,
        animationSpec = tween(200),
        label = "fieldIconTint"
    )
    val iconScale by animateFloatAsState(
        targetValue = if (isFocused) 1.12f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "fieldIconScale"
    )

    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        placeholder = { Text(placeholder) },
        enabled = enabled,
        leadingIcon = {
            Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier
                    .size(20.dp)
                    .scale(iconScale)
            )
        },
        trailingIcon = trailingIcon,
        singleLine = true,
        visualTransformation = visualTransformation,
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        shape = RoundedCornerShape(16.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = containerColor,
            unfocusedContainerColor = containerColor,
            disabledContainerColor = Color(0x0AFFFFFF),
            focusedBorderColor = borderColor,
            unfocusedBorderColor = borderColor,
            disabledBorderColor = FrostedBorderBottom.copy(alpha = 0.05f),
            focusedLabelColor = SunsetPeach,
            unfocusedLabelColor = TextSecondary,
            disabledLabelColor = TextMuted,
            focusedTextColor = TextPrimary,
            unfocusedTextColor = TextPrimary,
            disabledTextColor = TextMuted,
            focusedPlaceholderColor = TextMuted,
            unfocusedPlaceholderColor = TextMuted,
            cursorColor = SunsetCoral
        ),
        modifier = modifier
            .fillMaxWidth()
            .onFocusChanged { isFocused = it.isFocused }
            .alpha(if (enabled) 1f else 0.5f)
    )
}

@Composable
private fun PasswordStrengthIndicator(
    password: String,
    modifier: Modifier = Modifier
) {
    val hasLetter = password.any { it.isLetter() }
    val hasDigit = password.any { it.isDigit() }
    val (targetProgress, targetColor, strengthLabel) = when {
        password.length < 6 -> Triple(0.33f, CoralRose, "Lemah")
        password.length >= 8 && hasLetter && hasDigit -> Triple(1.0f, SageMint, "Kuat")
        else -> Triple(0.66f, AmberGold, "Cukup")
    }

    val animatedProgress by animateFloatAsState(
        targetValue = targetProgress,
        animationSpec = tween(280, easing = FastOutSlowInEasing),
        label = "strengthProgress"
    )
    val animatedColor by animateColorAsState(
        targetValue = targetColor,
        animationSpec = tween(280),
        label = "strengthColor"
    )

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .height(4.dp)
                .clip(CircleShape)
                .background(Color(0x1FFFFFFF))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(animatedProgress)
                    .fillMaxHeight()
                    .clip(CircleShape)
                    .background(animatedColor)
            )
        }

        Text(
            text = strengthLabel,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            color = animatedColor
        )
    }
}

@Composable
private fun RoleSelectionCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    isSelected: Boolean,
    enabled: Boolean,
    accentColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(16.dp)
    val cardScale by animateFloatAsState(
        targetValue = if (isSelected) 1.02f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "roleCardScale"
    )
    val borderColor by animateColorAsState(
        targetValue = if (isSelected) accentColor else FrostedBorderBottom,
        animationSpec = tween(220),
        label = "roleBorderColor"
    )
    val bgColor by animateColorAsState(
        targetValue = if (isSelected) accentColor.copy(alpha = 0.18f) else FrostedGlassFill.copy(alpha = 0.08f),
        animationSpec = tween(220),
        label = "roleBgColor"
    )

    Box(
        modifier = modifier
            .scale(cardScale)
            .clip(shape)
            .background(bgColor)
            .border(
                width = if (isSelected) 1.5.dp else 1.dp,
                color = borderColor,
                shape = shape
            )
            .clickable(enabled = enabled, onClick = onClick)
            .padding(16.dp)
    ) {
        AnimatedVisibility(
            visible = isSelected,
            enter = fadeIn(tween(180)) + scaleIn(initialScale = 0.7f),
            exit = fadeOut(tween(150)) + scaleOut(targetScale = 0.7f),
            modifier = Modifier.align(Alignment.TopEnd)
        ) {
            Icon(
                imageVector = Icons.Rounded.CheckCircle,
                contentDescription = "Terpilih",
                tint = accentColor,
                modifier = Modifier.size(18.dp)
            )
        }

        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(
                        if (isSelected) accentColor.copy(alpha = 0.24f) else FrostedGlassFill
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (isSelected) accentColor else TextSecondary,
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = title,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )

            Spacer(modifier = Modifier.height(3.dp))

            Text(
                text = subtitle,
                fontSize = 11.sp,
                color = TextSecondary,
                lineHeight = 15.sp
            )
        }
    }
}

@Composable
private fun AuthCtaButton(
    text: String,
    loadingText: String,
    isLoading: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(50)
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val pressScale by animateFloatAsState(
        targetValue = if (isPressed && enabled) 0.96f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "ctaPressScale"
    )

    val infiniteTransition = rememberInfiniteTransition(label = "ctaShimmer")
    val shimmerFraction by infiniteTransition.animateFloat(
        initialValue = -0.5f,
        targetValue = 1.5f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ctaShimmerOffset"
    )
    val arrowShift by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 4f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1100, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "ctaArrowShift"
    )

    val activeBrush = Brush.horizontalGradient(listOf(SunsetCoral, SunsetPeach))

    Button(
        onClick = onClick,
        enabled = enabled,
        interactionSource = interactionSource,
        shape = shape,
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.Transparent,
            disabledContainerColor = Color.Transparent,
            contentColor = TextPrimary,
            disabledContentColor = TextMuted
        ),
        contentPadding = PaddingValues(0.dp),
        modifier = modifier
            .fillMaxWidth()
            .scale(pressScale)
            .defaultMinSize(minHeight = 52.dp)
            .then(
                if (enabled) {
                    Modifier.shadow(
                        elevation = 14.dp,
                        shape = shape,
                        ambientColor = SunsetCoral.copy(alpha = 0.45f),
                        spotColor = SunsetCoral.copy(alpha = 0.55f)
                    )
                } else {
                    Modifier
                }
            )
            .clip(shape)
            .then(
                if (enabled) {
                    Modifier.background(activeBrush)
                } else {
                    Modifier
                        .background(Color(0x14FFFFFF))
                        .border(1.dp, Color(0x22FFFFFF), shape)
                }
            )
    ) {
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            if (enabled && !isLoading) {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.linearGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    Color.White.copy(alpha = 0.16f),
                                    Color.Transparent
                                ),
                                start = Offset(shimmerFraction * 450f - 140f, 0f),
                                end = Offset(shimmerFraction * 450f + 140f, 120f)
                            )
                        )
                )
            }

            Row(
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = TextPrimary,
                        strokeWidth = 2.5.dp
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = loadingText,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                } else {
                    Text(
                        text = text,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = if (enabled) TextPrimary else TextMuted
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        modifier = Modifier
                            .size(18.dp)
                            .offset(x = if (enabled) arrowShift.dp else 0.dp),
                        tint = if (enabled) TextPrimary else TextMuted
                    )
                }
            }
        }
    }
}

@Composable
private fun LoginFeatureChipCard(
    icon: ImageVector,
    title: String,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(16.dp)
    Box(
        modifier = modifier
            .clip(shape)
            .background(Color(0x12FFFFFF))
            .border(1.dp, Color(0x20FFFFFF), shape)
            .padding(horizontal = 10.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(accentColor.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(17.dp)
                )
            }
            Text(
                text = title,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = TextSecondary,
                maxLines = 1
            )
        }
    }
}
