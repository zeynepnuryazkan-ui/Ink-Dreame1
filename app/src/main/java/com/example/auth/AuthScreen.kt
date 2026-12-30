package com.example.auth

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Login
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.local.LocalInkDreamsRepository
import com.example.data.model.LocalAccountSummary
import com.example.ui.theme.BrassGold
import com.example.ui.theme.EditorialSerif
import com.example.ui.theme.InkNavyDeep
import com.example.ui.theme.ParchmentLight
import com.example.ui.theme.Terracotta
import kotlinx.coroutines.launch

@Composable
fun AuthScreen(
    repository: LocalInkDreamsRepository,
    savedAccounts: List<LocalAccountSummary>,
    onAuthSuccess: () -> Unit
) {
    val scope = rememberCoroutineScope()
    var activeTab by remember(savedAccounts.isEmpty()) {
        mutableIntStateOf(if (savedAccounts.isEmpty()) 1 else 0)
    }
    var username by remember { mutableStateOf(savedAccounts.firstOrNull()?.username.orEmpty()) }
    var displayName by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_moda_auth_hero_1798635457269)
    } else null

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedTextColor = ParchmentLight,
        unfocusedTextColor = ParchmentLight,
        focusedBorderColor = BrassGold,
        unfocusedBorderColor = ParchmentLight.copy(alpha = 0.35f),
        focusedLabelColor = BrassGold,
        unfocusedLabelColor = ParchmentLight.copy(alpha = 0.72f),
        focusedLeadingIconColor = BrassGold,
        unfocusedLeadingIconColor = ParchmentLight.copy(alpha = 0.7f),
        focusedTrailingIconColor = ParchmentLight,
        unfocusedTrailingIconColor = ParchmentLight.copy(alpha = 0.7f),
        cursorColor = BrassGold
    )

    fun submitLogin() {
        errorMessage = null
        isLoading = true
        scope.launch {
            val res = repository.loginInGame(username, password)
            isLoading = false
            res.onSuccess { onAuthSuccess() }
                .onFailure { errorMessage = it.message ?: "Giriş yapılamadı." }
        }
    }

    fun submitRegister() {
        errorMessage = null
        isLoading = true
        scope.launch {
            val res = repository.registerInGame(
                username = username,
                displayName = displayName,
                password = password
            )
            isLoading = false
            res.onSuccess { onAuthSuccess() }
                .onFailure { errorMessage = it.message ?: "Hesap oluşturulamadı." }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(InkNavyDeep)
    ) {
        AsyncImage(
            model = R.drawable.img_moda_auth_hero_1798635457269,
            contentDescription = "Kadıköy Moda sahilinde gün batımı",
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colorStops = arrayOf(
                            0.0f to InkNavyDeep.copy(alpha = 0.42f),
                            0.35f to InkNavyDeep.copy(alpha = 0.48f),
                            0.65f to InkNavyDeep.copy(alpha = 0.88f),
                            1.0f to InkNavyDeep.copy(alpha = 0.97f)
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 18.dp)
                .widthIn(max = 480.dp)
                .align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(50),
                color = InkNavyDeep.copy(alpha = 0.65f),
                border = BorderStroke(1.dp, BrassGold.copy(alpha = 0.55f))
            ) {
                Text(
                    text = "İSTANBUL · KADIKÖY — MODA",
                    style = MaterialTheme.typography.labelMedium,
                    color = BrassGold,
                    letterSpacing = 1.6.sp,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "INK & DREAMS",
                    fontFamily = EditorialSerif,
                    fontWeight = FontWeight.Bold,
                    fontSize = 42.sp,
                    lineHeight = 46.sp,
                    letterSpacing = 1.2.sp,
                    color = ParchmentLight,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Mürekkebin, vapur sesinin ve hikâyelerin şehri.",
                    fontFamily = EditorialSerif,
                    fontStyle = FontStyle.Italic,
                    fontSize = 17.sp,
                    color = ParchmentLight.copy(alpha = 0.9f),
                    textAlign = TextAlign.Center
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                FeaturePill(Icons.Rounded.AutoStories, "Gerçekçi\nYayıncılık")
                FeaturePill(Icons.Rounded.Public, "4 Semt\nAçık Dünya")
                FeaturePill(Icons.Rounded.Favorite, "Arkadaşlık\n& Evlilik")
            }

            if (savedAccounts.isNotEmpty()) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Kayıtlı Yazar Profilleri",
                        style = MaterialTheme.typography.labelLarge,
                        color = BrassGold
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        savedAccounts.forEach { acc ->
                            Surface(
                                onClick = {
                                    errorMessage = null
                                    if (acc.isQuickGuest) {
                                        isLoading = true
                                        scope.launch {
                                            val res = repository.loginQuickSavedAccount(acc.userId)
                                            isLoading = false
                                            res.onSuccess { onAuthSuccess() }
                                                .onFailure { errorMessage = it.message }
                                        }
                                    } else {
                                        activeTab = 0
                                        username = acc.username
                                        password = ""
                                    }
                                },
                                shape = RoundedCornerShape(14.dp),
                                color = InkNavyDeep.copy(alpha = 0.85f),
                                border = BorderStroke(1.dp, BrassGold.copy(alpha = 0.45f)),
                                modifier = Modifier.widthIn(min = 148.dp, max = 210.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(
                                        text = acc.penName.ifBlank { acc.displayName },
                                        style = MaterialTheme.typography.titleSmall,
                                        color = ParchmentLight,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = if (acc.isQuickGuest) "Misafir · Tek dokunuşla gir" else "@${acc.username}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = BrassGold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (acc.hasProfile) {
                                        Text(
                                            text = "${acc.backgroundLabel} · ${acc.money} ₺",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = ParchmentLight.copy(alpha = 0.72f),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // In-game Login & Account Creation Card
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = InkNavyDeep.copy(alpha = 0.9f),
                border = BorderStroke(1.dp, BrassGold.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Mode Switcher
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color.Black.copy(alpha = 0.28f))
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        ModeTabButton(
                            label = "Oyuna Gir",
                            selected = activeTab == 0,
                            onClick = {
                                activeTab = 0
                                errorMessage = null
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("tab_login")
                        )
                        ModeTabButton(
                            label = "Yeni Hesap",
                            selected = activeTab == 1,
                            onClick = {
                                activeTab = 1
                                errorMessage = null
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("tab_register")
                        )
                    }

                    if (errorMessage != null) {
                        Surface(
                            color = Terracotta.copy(alpha = 0.92f),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = errorMessage ?: "",
                                color = ParchmentLight,
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                textAlign = TextAlign.Center
                            )
                        }
                    }

                    OutlinedTextField(
                        value = username,
                        onValueChange = { if (it.length <= 32) username = it },
                        label = { Text("Kullanıcı Adı") },
                        leadingIcon = { Icon(Icons.Rounded.Person, contentDescription = null) },
                        singleLine = true,
                        colors = fieldColors,
                        shape = RoundedCornerShape(14.dp),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag(if (activeTab == 0) "login_username_input" else "register_username_input")
                    )

                    if (activeTab == 1) {
                        OutlinedTextField(
                            value = displayName,
                            onValueChange = { if (it.length <= 40) displayName = it },
                            label = { Text("Yazar Adı (İsteğe bağlı)") },
                            leadingIcon = { Icon(Icons.Rounded.AutoStories, contentDescription = null) },
                            singleLine = true,
                            colors = fieldColors,
                            shape = RoundedCornerShape(14.dp),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("register_display_name_input")
                        )
                    }

                    OutlinedTextField(
                        value = password,
                        onValueChange = { if (it.length <= 40) password = it },
                        label = { Text(if (activeTab == 0) "Şifre" else "Şifre (en az 4 karakter)") },
                        leadingIcon = { Icon(Icons.Rounded.Lock, contentDescription = null) },
                        trailingIcon = {
                            IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                Icon(
                                    imageVector = if (passwordVisible) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                    contentDescription = if (passwordVisible) "Şifreyi gizle" else "Şifreyi göster"
                                )
                            }
                        },
                        visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        singleLine = true,
                        colors = fieldColors,
                        shape = RoundedCornerShape(14.dp),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Password,
                            imeAction = ImeAction.Done
                        ),
                        keyboardActions = KeyboardActions(
                            onDone = {
                                if (!isLoading) {
                                    if (activeTab == 0) submitLogin() else submitRegister()
                                }
                            }
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag(if (activeTab == 0) "login_password_input" else "register_password_input")
                    )

                    Button(
                        onClick = { if (activeTab == 0) submitLogin() else submitRegister() },
                        enabled = !isLoading,
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Terracotta,
                            contentColor = ParchmentLight
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag(if (activeTab == 0) "in_game_login_button" else "in_game_register_button")
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(22.dp),
                                color = ParchmentLight,
                                strokeWidth = 2.5.dp
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text("Kadıköy'e Bağlanılıyor...")
                        } else {
                            Icon(
                                imageVector = if (activeTab == 0) Icons.AutoMirrored.Rounded.Login else Icons.Rounded.PersonAdd,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (activeTab == 0) "Oyuna Giriş Yap" else "Hesap Oluştur ve Gir",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        HorizontalDivider(
                            modifier = Modifier.weight(1f),
                            color = ParchmentLight.copy(alpha = 0.2f)
                        )
                        Text(
                            text = "veya",
                            style = MaterialTheme.typography.labelSmall,
                            color = ParchmentLight.copy(alpha = 0.65f)
                        )
                        HorizontalDivider(
                            modifier = Modifier.weight(1f),
                            color = ParchmentLight.copy(alpha = 0.2f)
                        )
                    }

                    OutlinedButton(
                        onClick = {
                            errorMessage = null
                            isLoading = true
                            scope.launch {
                                val res = repository.quickStartGuest()
                                isLoading = false
                                res.onSuccess { onAuthSuccess() }
                                    .onFailure { errorMessage = it.message }
                            }
                        },
                        enabled = !isLoading,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, BrassGold.copy(alpha = 0.65f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = BrassGold),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("quick_guest_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Bolt,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Şifresiz Hızlı Başla",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            Text(
                text = "Tüm taslakların, teliflerin ve kayıtların doğrudan cihazında saklanır.",
                style = MaterialTheme.typography.labelMedium,
                color = ParchmentLight.copy(alpha = 0.72f),
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 10.dp)
            )
        }
    }
}

@Composable
private fun ModeTabButton(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(11.dp),
        color = if (selected) ParchmentLight else Color.Transparent,
        modifier = modifier.height(48.dp)
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
            Text(
                text = label,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = if (selected) InkNavyDeep else ParchmentLight.copy(alpha = 0.78f)
            )
        }
    }
}

@Composable
private fun FeaturePill(icon: ImageVector, label: String) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .background(InkNavyDeep.copy(alpha = 0.56f))
            .border(1.dp, BrassGold.copy(alpha = 0.35f), RoundedCornerShape(16.dp))
            .padding(horizontal = 14.dp, vertical = 10.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = BrassGold,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.height(5.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = ParchmentLight,
            textAlign = TextAlign.Center,
            lineHeight = 13.sp
        )
    }
}
