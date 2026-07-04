package com.example.ui

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.*
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AuthScreen(viewModel: VillageViewModel) {
    val currentLang by viewModel.currentLanguage.collectAsStateWithLifecycle()
    
    // Tab State: true = Login, false = Register
    var isLoginMode by remember { mutableStateOf(true) }
    
    // Form States
    var fullName by remember { mutableStateOf("") }
    var phoneNumber by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var selectedRole by remember { mutableStateOf("Villager") } // "Admin" or "Villager"
    var adminSecretKey by remember { mutableStateOf("") }
    
    var passwordVisible by remember { mutableStateOf(false) }
    
    // Notification Banner States
    var bannerMessage by remember { mutableStateOf<String?>(null) }
    var isBannerSuccess by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BentoBg)
            .verticalScroll(rememberScrollState()),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp)
                .widthIn(max = 420.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header language selector
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                var showLangMenu by remember { mutableStateOf(false) }
                TextButton(
                    onClick = { showLangMenu = true },
                    colors = ButtonDefaults.textButtonColors(contentColor = BentoOliveDark),
                    modifier = Modifier.testTag("auth_lang_button")
                ) {
                    Icon(Icons.Default.Language, contentDescription = "Language", modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(currentLang.displayName, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
                DropdownMenu(
                    expanded = showLangMenu,
                    onDismissRequest = { showLangMenu = false }
                ) {
                    AppLanguage.values().forEach { lang ->
                        DropdownMenuItem(
                            text = { Text(lang.displayName) },
                            onClick = {
                                viewModel.selectLanguage(lang)
                                showLangMenu = false
                            },
                            leadingIcon = {
                                if (currentLang == lang) {
                                    Icon(Icons.Default.Check, contentDescription = "Selected")
                                }
                            }
                        )
                    }
                }
            }

            // App Brand Logo & Title
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.padding(bottom = 8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(CircleShape)
                        .background(BentoOliveLight),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Festival,
                        contentDescription = "App Logo",
                        tint = BentoOliveDark,
                        modifier = Modifier.size(38.dp)
                    )
                }
                Text(
                    text = Translation.getString("app_name", currentLang),
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    color = BentoText,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = Translation.getString("app_subtitle", currentLang),
                    fontSize = 12.sp,
                    color = BentoText.copy(alpha = 0.65f),
                    textAlign = TextAlign.Center
                )
            }

            // Auth Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(BorderStroke(1.dp, BentoBorder), RoundedCornerShape(28.dp))
                    .testTag("auth_card"),
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = BentoWhite),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Sliding tab header
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp)
                            .clip(RoundedCornerShape(24.dp))
                            .background(BentoCardBg)
                            .padding(4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(20.dp))
                                .background(if (isLoginMode) BentoOliveDark else Color.Transparent)
                                .clickable {
                                    isLoginMode = true
                                    bannerMessage = null
                                }
                                .testTag("tab_login"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = Translation.getString("login_btn", currentLang).split(" ").first(),
                                color = if (isLoginMode) Color.White else BentoOliveDark,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(20.dp))
                                .background(if (!isLoginMode) BentoOliveDark else Color.Transparent)
                                .clickable {
                                    isLoginMode = false
                                    bannerMessage = null
                                }
                                .testTag("tab_register"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = Translation.getString("register_btn", currentLang).split(" ").first(),
                                color = if (!isLoginMode) Color.White else BentoOliveDark,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }
                    }

                    // Alert Banner
                    AnimatedVisibility(
                        visible = bannerMessage != null,
                        enter = fadeIn() + expandVertically(),
                        exit = fadeOut() + shrinkVertically()
                    ) {
                        bannerMessage?.let { msg ->
                            val isError = !isBannerSuccess
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(if (isError) BentoAlertRedBg else BentoAlertGreenBg)
                                    .border(1.dp, if (isError) BentoAlertRed.copy(alpha = 0.3f) else BentoAlertGreen.copy(alpha = 0.3f), RoundedCornerShape(14.dp))
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = if (isError) Icons.Default.ErrorOutline else Icons.Default.CheckCircle,
                                    contentDescription = if (isError) "Error" else "Success",
                                    tint = if (isError) BentoAlertRed else BentoAlertGreen,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = Translation.getString(msg, currentLang),
                                    color = if (isError) BentoAlertRed else BentoAlertGreen,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }

                    // Inputs Column
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        // Full Name (Register only)
                        AnimatedVisibility(
                            visible = !isLoginMode,
                            enter = fadeIn() + expandVertically(),
                            exit = fadeOut() + shrinkVertically()
                        ) {
                            OutlinedTextField(
                                value = fullName,
                                onValueChange = { fullName = it },
                                label = { Text(Translation.getString("full_name_label", currentLang)) },
                                leadingIcon = { Icon(Icons.Default.Person, contentDescription = "Name", tint = BentoOliveDark) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("input_full_name"),
                                shape = RoundedCornerShape(16.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = BentoOliveDark,
                                    unfocusedBorderColor = BentoBorder
                                ),
                                singleLine = true
                            )
                        }

                        // Mobile Number (Both)
                        OutlinedTextField(
                            value = phoneNumber,
                            onValueChange = { phoneNumber = it },
                            label = { Text(Translation.getString("mobile_no_label", currentLang)) },
                            leadingIcon = { Icon(Icons.Default.Phone, contentDescription = "Mobile", tint = BentoOliveDark) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("input_mobile"),
                            shape = RoundedCornerShape(16.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = BentoOliveDark,
                                    unfocusedBorderColor = BentoBorder
                            ),
                            singleLine = true
                        )

                        // Password (Both)
                        OutlinedTextField(
                            value = password,
                            onValueChange = { password = it },
                            label = { Text(Translation.getString("password_label", currentLang)) },
                            leadingIcon = { Icon(Icons.Default.Lock, contentDescription = "Password", tint = BentoOliveDark) },
                            trailingIcon = {
                                IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                    Icon(
                                        imageVector = if (passwordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                        contentDescription = "Toggle password",
                                        tint = BentoOliveDark
                                    )
                                }
                            },
                            visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("input_password"),
                            shape = RoundedCornerShape(16.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = BentoOliveDark,
                                    unfocusedBorderColor = BentoBorder
                            ),
                            singleLine = true
                        )

                        // Role Selection Dropdown (Register only)
                        AnimatedVisibility(
                            visible = !isLoginMode,
                            enter = fadeIn() + expandVertically(),
                            exit = fadeOut() + shrinkVertically()
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    text = Translation.getString("select_role", currentLang),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = BentoText
                                )
                                
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(BentoCardBg)
                                        .padding(4.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(if (selectedRole == "Villager") BentoOliveDark else Color.Transparent)
                                            .clickable { selectedRole = "Villager" }
                                            .padding(vertical = 8.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "Villager / नागरिक",
                                            color = if (selectedRole == "Villager") Color.White else BentoOliveDark,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp
                                        )
                                    }
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(if (selectedRole == "Admin") BentoOliveDark else Color.Transparent)
                                            .clickable { selectedRole = "Admin" }
                                            .padding(vertical = 8.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "Admin / प्रशासक",
                                            color = if (selectedRole == "Admin") Color.White else BentoOliveDark,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp
                                        )
                                    }
                                }
                            }
                        }

                        // Admin Secret Key (Register Admin only)
                        AnimatedVisibility(
                            visible = !isLoginMode && selectedRole == "Admin",
                            enter = fadeIn() + expandVertically(),
                            exit = fadeOut() + shrinkVertically()
                        ) {
                            OutlinedTextField(
                                value = adminSecretKey,
                                onValueChange = { adminSecretKey = it },
                                label = { Text(Translation.getString("admin_key_label", currentLang)) },
                                leadingIcon = { Icon(Icons.Default.VpnKey, contentDescription = "Secret Key", tint = BentoOliveDark) },
                                supportingText = { Text("Use key 'GPADMIN' to register as Admin", fontSize = 11.sp) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("input_admin_key"),
                                shape = RoundedCornerShape(16.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = BentoOliveDark,
                                        unfocusedBorderColor = BentoBorder
                                ),
                                singleLine = true
                            )
                        }
                    }

                    // Submit Button
                    Button(
                        onClick = {
                            if (isLoginMode) {
                                if (phoneNumber.isBlank() || password.isBlank()) {
                                    bannerMessage = "fields_required"
                                    isBannerSuccess = false
                                } else {
                                    viewModel.loginUser(phoneNumber, password) { success, err ->
                                        if (success) {
                                            bannerMessage = null
                                        } else {
                                            bannerMessage = err
                                            isBannerSuccess = false
                                        }
                                    }
                                }
                            } else {
                                if (fullName.isBlank() || phoneNumber.isBlank() || password.isBlank()) {
                                    bannerMessage = "fields_required"
                                    isBannerSuccess = false
                                } else if (selectedRole == "Admin" && adminSecretKey != "GPADMIN") {
                                    bannerMessage = "admin_key_error"
                                    isBannerSuccess = false
                                } else {
                                    viewModel.registerUser(fullName, phoneNumber, password, selectedRole, adminSecretKey) { success, err ->
                                        if (success) {
                                            bannerMessage = "reg_success"
                                            isBannerSuccess = true
                                            // auto switch to login
                                            isLoginMode = true
                                            // clear inputs
                                            password = ""
                                        } else {
                                            bannerMessage = err ?: "wrong_credentials"
                                            isBannerSuccess = false
                                        }
                                    }
                                }
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("auth_submit_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = BentoOliveDark),
                        shape = RoundedCornerShape(24.dp)
                    ) {
                        Text(
                            text = if (isLoginMode) Translation.getString("login_btn", currentLang) else Translation.getString("register_btn", currentLang),
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }

                    // Small helper toggles
                    Text(
                        text = if (isLoginMode) Translation.getString("dont_have_acc", currentLang) else Translation.getString("already_have_acc", currentLang),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = BentoOliveDark,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                isLoginMode = !isLoginMode
                                bannerMessage = null
                            }
                            .testTag("auth_toggle_mode")
                    )
                }
            }
        }
    }
}
