package com.example.finalproject.ui.screens.users.components

import android.util.Patterns
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import com.example.finalproject.ui.theme.CrimsonRed
import com.example.finalproject.ui.theme.DarkNavySurface
import com.example.finalproject.ui.theme.DeepRedContainer
import com.example.finalproject.ui.theme.ErrorBrightRed
import com.example.finalproject.ui.theme.SoftCream
import com.example.finalproject.ui.theme.SuccessEmerald
import com.example.finalproject.ui.theme.WarmCream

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
        focusedTextColor = WarmCream,
        unfocusedTextColor = WarmCream,
        focusedBorderColor = CrimsonRed,
        unfocusedBorderColor = WarmCream.copy(alpha = 0.22f),
        errorBorderColor = ErrorBrightRed,
        cursorColor = CrimsonRed,
        focusedLabelColor = WarmCream,
        unfocusedLabelColor = SoftCream.copy(alpha = 0.75f)
    )

    ModalBottomSheet(
        onDismissRequest = { if (!isSaving) onDismiss() },
        sheetState = sheetState,
        containerColor = DarkNavySurface,
        contentColor = WarmCream,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(scrollState)
                .imePadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // ================= HEADER =================
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(CrimsonRed.copy(alpha = 0.16f))
                            .border(1.dp, CrimsonRed.copy(alpha = 0.35f), RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PersonAdd,
                            contentDescription = null,
                            tint = CrimsonRed,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Column {
                        Text(
                            text = if (isEdit) "Edit Data Staf" else "Tambah Staf Baru",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = WarmCream
                        )
                        Text(
                            text = if (isEdit) "Perbarui profil, peran, atau status akun" else "Buat akun kasir atau owner butik",
                            fontSize = 12.sp,
                            color = SoftCream.copy(alpha = 0.75f)
                        )
                    }
                }

                IconButton(
                    onClick = onDismiss,
                    enabled = !isSaving,
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(WarmCream.copy(alpha = 0.08f))
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Tutup Form",
                        tint = WarmCream,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            // ================= SERVER ERROR BANNER =================
            if (!serverError.isNullOrBlank()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(DeepRedContainer.copy(alpha = 0.80f))
                        .border(1.dp, ErrorBrightRed.copy(alpha = 0.65f), RoundedCornerShape(12.dp))
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    Text(
                        text = serverError,
                        color = WarmCream,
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
                        Icon(Icons.Rounded.Badge, contentDescription = null, tint = SoftCream.copy(alpha = 0.75f))
                    },
                    isError = fullNameError != null,
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = textFieldColors
                )
                fullNameError?.let {
                    Text(text = it, color = ErrorBrightRed, fontSize = 11.sp)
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
                        Icon(Icons.Rounded.Person, contentDescription = null, tint = SoftCream.copy(alpha = 0.75f))
                    },
                    isError = usernameError != null,
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = textFieldColors
                )
                usernameError?.let {
                    Text(text = it, color = ErrorBrightRed, fontSize = 11.sp)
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
                        Icon(Icons.Rounded.Email, contentDescription = null, tint = SoftCream.copy(alpha = 0.75f))
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    isError = emailError != null,
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = textFieldColors
                )
                emailError?.let {
                    Text(text = it, color = ErrorBrightRed, fontSize = 11.sp)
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
                        Icon(Icons.Rounded.Lock, contentDescription = null, tint = SoftCream.copy(alpha = 0.75f))
                    },
                    trailingIcon = {
                        IconButton(onClick = { passwordVisible = !passwordVisible }) {
                            Icon(
                                imageVector = if (passwordVisible) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff,
                                contentDescription = if (passwordVisible) "Sembunyikan password" else "Tampilkan password",
                                tint = SoftCream.copy(alpha = 0.80f)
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
                    shape = RoundedCornerShape(14.dp),
                    colors = textFieldColors
                )
                passwordError?.let {
                    Text(text = it, color = ErrorBrightRed, fontSize = 11.sp)
                }
            }

            // ================= PILIHAN PERAN =================
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Peran Akun",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = SoftCream
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    listOf("KASIR" to "Kasir (POS)", "OWNER" to "Owner (Penuh)").forEach { (code, label) ->
                        val selected = role == code
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    if (selected) CrimsonRed else WarmCream.copy(alpha = 0.06f)
                                )
                                .border(
                                    1.dp,
                                    if (selected) CrimsonRed else WarmCream.copy(alpha = 0.16f),
                                    RoundedCornerShape(12.dp)
                                )
                                .clickable(enabled = !isSaving) {
                                    role = code
                                    onClearServerError()
                                }
                                .padding(vertical = 11.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (selected) WarmCream else SoftCream
                            )
                        }
                    }
                }
            }

            // ================= STATUS AKTIF (MODE EDIT) =================
            if (isEdit) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(WarmCream.copy(alpha = 0.05f))
                        .border(1.dp, WarmCream.copy(alpha = 0.12f), RoundedCornerShape(14.dp))
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "Status Akun",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = WarmCream
                        )
                        Text(
                            text = if (active) "Aktif dan dapat masuk ke aplikasi" else "Nonaktif (akses masuk diblokir)",
                            fontSize = 11.sp,
                            color = if (active) SuccessEmerald else ErrorBrightRed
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
                            checkedThumbColor = WarmCream,
                            checkedTrackColor = SuccessEmerald,
                            uncheckedThumbColor = SoftCream,
                            uncheckedTrackColor = WarmCream.copy(alpha = 0.18f)
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            // ================= TOMBOL AKSI =================
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(
                    onClick = onDismiss,
                    enabled = !isSaving,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Text(
                        text = "Batal",
                        color = SoftCream,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Button(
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
                    enabled = !isSaving,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CrimsonRed,
                        contentColor = WarmCream,
                        disabledContainerColor = DeepRedContainer,
                        disabledContentColor = WarmCream.copy(alpha = 0.8f)
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1.4f)
                        .height(48.dp)
                ) {
                    if (isSaving) {
                        CircularProgressIndicator(
                            color = WarmCream,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Menyimpan...", fontWeight = FontWeight.Bold)
                    } else {
                        Text(
                            text = if (isEdit) "Simpan Perubahan" else "Simpan Staf",
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}
