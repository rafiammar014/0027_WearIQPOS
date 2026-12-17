package com.example.finalproject.ui.screens.users.components

import android.util.Patterns
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.finalproject.data.model.User
import com.example.finalproject.ui.components.GlassIconButton
import com.example.finalproject.ui.components.ShimmerCtaButton
import com.example.finalproject.ui.components.UixiqbalFilterChip
import com.example.finalproject.ui.theme.CoralRose
import com.example.finalproject.ui.theme.DeepRedContainer
import com.example.finalproject.ui.theme.FrostedBorderBottom
import com.example.finalproject.ui.theme.FrostedBorderTop
import com.example.finalproject.ui.theme.FrostedGlassFill
import com.example.finalproject.ui.theme.SageMint
import com.example.finalproject.ui.theme.SkyAzure
import com.example.finalproject.ui.theme.SunsetCoral
import com.example.finalproject.ui.theme.TextPrimary
import com.example.finalproject.ui.theme.TextSecondary
import com.example.finalproject.ui.theme.TwilightSurface

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserFormSheet(
    user: User?,
    isSaving: Boolean,
    serverError: String?,
    onClearServerError: () -> Unit,
    onDismiss: () -> Unit,
    onSubmit: (
        fullName: String,
        username: String,
        email: String,
        password: String,
        role: String,
        active: Boolean
    ) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scrollState = rememberScrollState()
    val isEdit = user != null

    var fullName by remember(user?.id) { mutableStateOf(user?.displayName ?: "") }
    var username by remember(user?.id) { mutableStateOf(user?.username ?: "") }
    var email by remember(user?.id) { mutableStateOf(user?.email ?: "") }
    var password by remember(user?.id) { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var role by remember(user?.id) { mutableStateOf(user?.role?.uppercase()?.takeIf { it in listOf("OWNER", "KASIR") } ?: "KASIR") }
    var active by remember(user?.id) { mutableStateOf(user?.isActive ?: true) }

    var fullNameError by remember { mutableStateOf<String?>(null) }
    var usernameError by remember { mutableStateOf<String?>(null) }
    var emailError by remember { mutableStateOf<String?>(null) }
    var passwordError by remember { mutableStateOf<String?>(null) }

    val textFieldColors = OutlinedTextFieldDefaults.colors(
        focusedTextColor = TextPrimary,
        unfocusedTextColor = TextPrimary,
        focusedBorderColor = SkyAzure,
        unfocusedBorderColor = FrostedBorderBottom,
        focusedContainerColor = FrostedGlassFill,
        unfocusedContainerColor = FrostedGlassFill,
        errorBorderColor = CoralRose,
        cursorColor = SunsetCoral,
        focusedLabelColor = TextPrimary,
        unfocusedLabelColor = TextSecondary
    )

    ModalBottomSheet(
        onDismissRequest = { if (!isSaving) onDismiss() },
        sheetState = sheetState,
        containerColor = TwilightSurface,
        contentColor = TextPrimary,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        contentWindowInsets = { WindowInsets(0) },
        dragHandle = {
            Box(
                modifier = Modifier
                    .statusBarsPadding()
                    .padding(top = 12.dp, bottom = 8.dp)
                    .size(width = 44.dp, height = 4.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(FrostedBorderTop)
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(scrollState)
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // ================= HEADER =================
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(SunsetCoral.copy(alpha = 0.16f))
                            .border(1.dp, SunsetCoral.copy(alpha = 0.35f), RoundedCornerShape(14.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PersonAdd,
                            contentDescription = null,
                            tint = SunsetCoral,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isEdit) "Edit Data Staf" else "Tambah Staf Baru",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Text(
                            text = if (isEdit) "Perbarui profil, peran, atau status akun" else "Buat akun kasir atau owner butik",
                            fontSize = 12.sp,
                            color = TextSecondary
                        )
                    }
                }

                GlassIconButton(
                    icon = Icons.Rounded.Close,
                    contentDescription = "Tutup Form",
                    onClick = { if (!isSaving) onDismiss() },
                    size = 38.dp
                )
            }

            // ================= SERVER ERROR BANNER =================
            if (!serverError.isNullOrBlank()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(DeepRedContainer.copy(alpha = 0.80f))
                        .border(1.dp, CoralRose.copy(alpha = 0.65f), RoundedCornerShape(16.dp))
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    Text(
                        text = serverError,
                        color = TextPrimary,
                        fontSize = 12.sp,
                        lineHeight = 17.sp
                    )
                }
            }

            // ================= NAMA LENGKAP =================
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                OutlinedTextField(
                    value = fullName,
                    onValueChange = {
                        fullName = it
                        fullNameError = null
                        onClearServerError()
                    },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Nama Lengkap") },
                    leadingIcon = {
                        Icon(Icons.Rounded.Badge, contentDescription = null, tint = TextSecondary)
                    },
                    isError = fullNameError != null,
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = textFieldColors
                )
                fullNameError?.let {
                    Text(text = it, color = CoralRose, fontSize = 11.sp)
                }
            }

            // ================= USERNAME =================
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                OutlinedTextField(
                    value = username,
                    onValueChange = {
                        username = it.replace(" ", "")
                        usernameError = null
                        onClearServerError()
                    },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Username") },
                    leadingIcon = {
                        Icon(Icons.Rounded.Person, contentDescription = null, tint = TextSecondary)
                    },
                    isError = usernameError != null,
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = textFieldColors
                )
                usernameError?.let {
                    Text(text = it, color = CoralRose, fontSize = 11.sp)
                }
            }

            // ================= EMAIL =================
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                OutlinedTextField(
                    value = email,
                    onValueChange = {
                        email = it
                        emailError = null
                        onClearServerError()
                    },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Email") },
                    leadingIcon = {
                        Icon(Icons.Rounded.Email, contentDescription = null, tint = TextSecondary)
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    isError = emailError != null,
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = textFieldColors
                )
                emailError?.let {
                    Text(text = it, color = CoralRose, fontSize = 11.sp)
                }
            }

            // ================= PASSWORD =================
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                OutlinedTextField(
                    value = password,
                    onValueChange = {
                        password = it
                        passwordError = null
                        onClearServerError()
                    },
                    modifier = Modifier.fillMaxWidth(),
                    label = {
                        Text(if (isEdit) "Password Baru (Kosongkan jika tetap)" else "Password")
                    },
                    leadingIcon = {
                        Icon(Icons.Rounded.Lock, contentDescription = null, tint = TextSecondary)
                    },
                    trailingIcon = {
                        IconButton(onClick = { passwordVisible = !passwordVisible }) {
                            Icon(
                                imageVector = if (passwordVisible) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff,
                                contentDescription = if (passwordVisible) "Sembunyikan password" else "Tampilkan password",
                                tint = TextSecondary
                            )
                        }
                    },
                    visualTransformation = if (passwordVisible) {
                        VisualTransformation.None
                    } else {
                        PasswordVisualTransformation()
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    isError = passwordError != null,
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = textFieldColors
                )
                passwordError?.let {
                    Text(text = it, color = CoralRose, fontSize = 11.sp)
                }
            }

            // ================= PILIHAN PERAN =================
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Peran Akun",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextSecondary
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    listOf("KASIR" to "Kasir (POS)", "OWNER" to "Owner (Penuh)").forEach { (code, label) ->
                        UixiqbalFilterChip(
                            label = label,
                            selected = role == code,
                            onClick = {
                                if (!isSaving) {
                                    role = code
                                    onClearServerError()
                                }
                            },
                            accentColor = SunsetCoral,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // ================= STATUS AKTIF (MODE EDIT) =================
            if (isEdit) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(FrostedGlassFill)
                        .border(1.dp, FrostedBorderBottom, RoundedCornerShape(16.dp))
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Status Akun",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TextPrimary
                        )
                        Text(
                            text = if (active) "Aktif dan dapat masuk ke aplikasi" else "Nonaktif (akses masuk diblokir)",
                            fontSize = 11.sp,
                            color = if (active) SageMint else CoralRose
                        )
                    }
                    Switch(
                        checked = active,
                        onCheckedChange = {
                            active = it
                            onClearServerError()
                        },
                        enabled = !isSaving,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = TextPrimary,
                            checkedTrackColor = SageMint,
                            uncheckedThumbColor = TextSecondary,
                            uncheckedTrackColor = FrostedGlassFill
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // ================= TOMBOL AKSI =================
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(
                    onClick = onDismiss,
                    enabled = !isSaving,
                    modifier = Modifier
                        .weight(0.8f)
                        .height(50.dp)
                ) {
                    Text(
                        text = "Batal",
                        color = TextSecondary,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                ShimmerCtaButton(
                    text = if (isEdit) "Simpan Perubahan" else "Simpan Staf",
                    isLoading = isSaving,
                    loadingText = "Menyimpan...",
                    enabled = !isSaving,
                    height = 50.dp,
                    onClick = {
                        val trimmedName = fullName.trim()
                        val trimmedUsername = username.trim()
                        val trimmedEmail = email.trim()
                        val trimmedPassword = password

                        var valid = true

                        if (trimmedName.isEmpty()) {
                            fullNameError = "Nama lengkap wajib diisi."
                            valid = false
                        }
                        if (trimmedUsername.length < 3 || trimmedUsername.any { it.isWhitespace() }) {
                            usernameError = "Username minimal 3 karakter tanpa spasi."
                            valid = false
                        }
                        if (trimmedEmail.isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(trimmedEmail).matches()) {
                            emailError = "Format email tidak valid."
                            valid = false
                        }
                        if (!isEdit && trimmedPassword.length < 6) {
                            passwordError = "Password wajib minimal 6 karakter."
                            valid = false
                        } else if (isEdit && trimmedPassword.isNotEmpty() && trimmedPassword.length < 6) {
                            passwordError = "Password baru minimal 6 karakter."
                            valid = false
                        }

                        if (valid) {
                            onSubmit(
                                trimmedName,
                                trimmedUsername,
                                trimmedEmail,
                                trimmedPassword,
                                role,
                                active
                            )
                        }
                    },
                    modifier = Modifier.weight(1.4f)
                )
            }
        }
    }
}
