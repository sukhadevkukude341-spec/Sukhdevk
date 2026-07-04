package com.example

import android.app.Application
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import android.net.Uri
import android.provider.OpenableColumns
import android.content.ContentValues
import android.os.Environment
import android.provider.MediaStore
import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.data.*
import com.example.ui.theme.*
import com.example.ui.AuthScreen
import androidx.compose.animation.core.*
import androidx.compose.ui.draw.drawBehind
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Get repository instance
        val database = AppDatabase.getDatabase(this)
        val repository = VillageRepository(database.villageDao())

        setContent {
            MyApplicationTheme {
                // Instantiate our State ViewModel with the factory
                val villageViewModel: VillageViewModel = viewModel(
                    factory = VillageViewModelFactory(repository, application)
                )
                VillageAppMainScreen(viewModel = villageViewModel)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VillageAppMainScreen(viewModel: VillageViewModel) {
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    val currentLang by viewModel.currentLanguage.collectAsStateWithLifecycle()

    if (currentUser == null) {
        AuthScreen(viewModel = viewModel)
    } else {
        val currentRole by viewModel.currentRole.collectAsStateWithLifecycle()
        val activeDownload by viewModel.activeDownload.collectAsStateWithLifecycle()
        val context = LocalContext.current
        val activeTab = remember { mutableIntStateOf(0) } // 0: News, 1: Bills, 2: Gallery, 3: Chat

        // Dialog state controllers
        val showAddBillDialog = remember { mutableStateOf(false) }
        val showAddNewsDialog = remember { mutableStateOf(false) }
        val showAddGalleryDialog = remember { mutableStateOf(false) }
        val showCreateGroupDialog = remember { mutableStateOf(false) }
        val selectedImageForZoom = remember { mutableStateOf<VillageNewsOrEvent?>(null) }
        val billToPay = remember { mutableStateOf<GrampanchayatBill?>(null) }
        val showChangePasswordDialog = remember { mutableStateOf(false) }

        Scaffold(
            modifier = Modifier.fillMaxSize(),
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(end = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = "आमडी गाव",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = BentoOliveDark,
                                letterSpacing = 1.sp
                            )
                            Text(
                                text = Translation.getString("app_name", currentLang),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = BentoText,
                                letterSpacing = (-0.5).sp
                            )
                        }
                        
                        // Custom Bento avatar with dropdown profile/logout menu
                        val initials = if (currentUser != null) {
                            val parts = currentUser!!.fullName.split(" ")
                            if (parts.size >= 2) {
                                "${parts[0].firstOrNull() ?: ""}${parts[1].firstOrNull() ?: ""}".uppercase()
                            } else {
                                currentUser!!.fullName.take(2).uppercase()
                            }
                        } else {
                            if (currentRole == "Superadmin") "SA" else if (currentRole == "Admin") "AD" else "RP"
                        }
                        var showProfileMenu by remember { mutableStateOf(false) }
                        
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(BentoOliveLight)
                                .border(2.dp, Color.White, CircleShape)
                                .clickable { showProfileMenu = true }
                                .testTag("profile_avatar"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = initials,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = BentoOliveDark
                            )
                            
                            DropdownMenu(
                                expanded = showProfileMenu,
                                onDismissRequest = { showProfileMenu = false }
                            ) {
                                currentUser?.let { user ->
                                    DropdownMenuItem(
                                        text = {
                                            Column {
                                                Text(user.fullName, fontWeight = FontWeight.Bold)
                                                Text(user.phoneNumber, fontSize = 12.sp, color = BentoText.copy(alpha = 0.6f))
                                                Text("Role: ${user.role}", fontSize = 11.sp, fontWeight = FontWeight.Medium, color = BentoOliveDark)
                                            }
                                        },
                                        onClick = {},
                                        enabled = false
                                    )
                                    Divider()
                                }
                                DropdownMenuItem(
                                    text = { Text(Translation.getString("change_password", currentLang)) },
                                    onClick = {
                                        showProfileMenu = false
                                        showChangePasswordDialog.value = true
                                    },
                                    leadingIcon = {
                                        Icon(Icons.Default.Lock, contentDescription = "Change Password")
                                    },
                                    modifier = Modifier.testTag("change_password_menu_item")
                                )
                                DropdownMenuItem(
                                    text = { Text(Translation.getString("logout_btn", currentLang)) },
                                    onClick = {
                                        showProfileMenu = false
                                        viewModel.logoutUser()
                                    },
                                    leadingIcon = {
                                        Icon(Icons.Default.ExitToApp, contentDescription = "Log Out")
                                    },
                                    modifier = Modifier.testTag("logout_button")
                                )
                            }
                        }
                    }
                },
                actions = {
                    // Language Switcher Dropdown
                    var showLangMenu by remember { mutableStateOf(false) }
                    IconButton(
                        onClick = { showLangMenu = true },
                        modifier = Modifier.testTag("language_menu_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Language,
                            contentDescription = "Select Language",
                            tint = BentoOliveDark
                        )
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
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = BentoBg,
                    titleContentColor = BentoText
                )
            )
        },
        bottomBar = {
            // Adaptive Bottom Navigation matching Bento theme
            NavigationBar(
                modifier = Modifier
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .clip(RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp))
                    .border(BorderStroke(1.dp, BentoBorder.copy(alpha = 0.5f)), RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp)),
                containerColor = BentoCardBg,
                tonalElevation = 0.dp
            ) {
                NavigationBarItem(
                    selected = activeTab.intValue == 0,
                    onClick = { activeTab.intValue = 0 },
                    icon = { 
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (activeTab.intValue == 0) BentoOliveLight else Color.Transparent)
                                .padding(horizontal = 12.dp, vertical = 4.dp)
                        ) {
                            Icon(
                                imageVector = if (activeTab.intValue == 0) Icons.Filled.Campaign else Icons.Outlined.Campaign, 
                                contentDescription = "News",
                                tint = if (activeTab.intValue == 0) BentoOliveDark else BentoOliveDark.copy(alpha = 0.6f)
                            )
                        }
                    },
                    label = { 
                        Text(
                            text = Translation.getString("tab_news", currentLang), 
                            fontSize = 11.sp, 
                            fontWeight = FontWeight.Bold,
                            color = if (activeTab.intValue == 0) BentoOliveDark else BentoOliveDark.copy(alpha = 0.6f),
                            maxLines = 1
                        ) 
                    },
                    colors = NavigationBarItemDefaults.colors(
                        indicatorColor = Color.Transparent
                    ),
                    modifier = Modifier.testTag("tab_news_button")
                )
                NavigationBarItem(
                    selected = activeTab.intValue == 1,
                    onClick = { activeTab.intValue = 1 },
                    icon = { 
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (activeTab.intValue == 1) BentoOliveLight else Color.Transparent)
                                .padding(horizontal = 12.dp, vertical = 4.dp)
                        ) {
                            Icon(
                                imageVector = if (activeTab.intValue == 1) Icons.Filled.ReceiptLong else Icons.Outlined.ReceiptLong, 
                                contentDescription = "Bills",
                                tint = if (activeTab.intValue == 1) BentoOliveDark else BentoOliveDark.copy(alpha = 0.6f)
                            )
                        }
                    },
                    label = { 
                        Text(
                            text = Translation.getString("tab_bills", currentLang), 
                            fontSize = 11.sp, 
                            fontWeight = FontWeight.Bold,
                            color = if (activeTab.intValue == 1) BentoOliveDark else BentoOliveDark.copy(alpha = 0.6f),
                            maxLines = 1
                        ) 
                    },
                    colors = NavigationBarItemDefaults.colors(
                        indicatorColor = Color.Transparent
                    ),
                    modifier = Modifier.testTag("tab_bills_button")
                )
                NavigationBarItem(
                    selected = activeTab.intValue == 2,
                    onClick = { activeTab.intValue = 2 },
                    icon = { 
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (activeTab.intValue == 2) BentoOliveLight else Color.Transparent)
                                .padding(horizontal = 12.dp, vertical = 4.dp)
                        ) {
                            Icon(
                                imageVector = if (activeTab.intValue == 2) Icons.Filled.Collections else Icons.Outlined.Collections, 
                                contentDescription = "Gallery",
                                tint = if (activeTab.intValue == 2) BentoOliveDark else BentoOliveDark.copy(alpha = 0.6f)
                            )
                        }
                    },
                    label = { 
                        Text(
                            text = Translation.getString("tab_gallery", currentLang), 
                            fontSize = 11.sp, 
                            fontWeight = FontWeight.Bold,
                            color = if (activeTab.intValue == 2) BentoOliveDark else BentoOliveDark.copy(alpha = 0.6f),
                            maxLines = 1
                        ) 
                    },
                    colors = NavigationBarItemDefaults.colors(
                        indicatorColor = Color.Transparent
                    ),
                    modifier = Modifier.testTag("tab_gallery_button")
                )
                NavigationBarItem(
                    selected = activeTab.intValue == 3,
                    onClick = { activeTab.intValue = 3 },
                    icon = { 
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (activeTab.intValue == 3) BentoOliveLight else Color.Transparent)
                                .padding(horizontal = 12.dp, vertical = 4.dp)
                        ) {
                            Icon(
                                imageVector = if (activeTab.intValue == 3) Icons.Filled.Forum else Icons.Outlined.Forum, 
                                contentDescription = "Chat",
                                tint = if (activeTab.intValue == 3) BentoOliveDark else BentoOliveDark.copy(alpha = 0.6f)
                            )
                        }
                    },
                    label = { 
                        Text(
                            text = Translation.getString("tab_chat", currentLang), 
                            fontSize = 11.sp, 
                            fontWeight = FontWeight.Bold,
                            color = if (activeTab.intValue == 3) BentoOliveDark else BentoOliveDark.copy(alpha = 0.6f),
                            maxLines = 1
                        ) 
                    },
                    colors = NavigationBarItemDefaults.colors(
                        indicatorColor = Color.Transparent
                    ),
                    modifier = Modifier.testTag("tab_chat_button")
                )
                if (currentRole == "Superadmin") {
                    NavigationBarItem(
                        selected = activeTab.intValue == 4,
                        onClick = { activeTab.intValue = 4 },
                        icon = { 
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (activeTab.intValue == 4) BentoOliveLight else Color.Transparent)
                                    .padding(horizontal = 12.dp, vertical = 4.dp)
                            ) {
                                Icon(
                                    imageVector = if (activeTab.intValue == 4) Icons.Filled.SupervisorAccount else Icons.Outlined.SupervisorAccount, 
                                    contentDescription = "Superadmin",
                                    tint = if (activeTab.intValue == 4) BentoOliveDark else BentoOliveDark.copy(alpha = 0.6f)
                                )
                            }
                        },
                        label = { 
                            Text(
                                text = Translation.getString("superadmin_panel", currentLang).split(" ").first(), 
                                fontSize = 11.sp, 
                                fontWeight = FontWeight.Bold,
                                color = if (activeTab.intValue == 4) BentoOliveDark else BentoOliveDark.copy(alpha = 0.6f),
                                maxLines = 1
                            ) 
                        },
                        colors = NavigationBarItemDefaults.colors(
                            indicatorColor = Color.Transparent
                        ),
                        modifier = Modifier.testTag("tab_superadmin_button")
                    )
                }
            }
        },
        floatingActionButton = {
            // Contextual Add buttons for Admin role in Bento style
            if (currentRole == "Admin" || currentRole == "Superadmin") {
                when (activeTab.intValue) {
                    0 -> {
                        FloatingActionButton(
                            onClick = { showAddNewsDialog.value = true },
                            containerColor = BentoOliveDark,
                            contentColor = Color.White,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.testTag("fab_add_news")
                        ) {
                            Icon(Icons.Default.AddComment, contentDescription = "Add News")
                        }
                    }
                    1 -> {
                        FloatingActionButton(
                            onClick = { showAddBillDialog.value = true },
                            containerColor = BentoOliveDark,
                            contentColor = Color.White,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.testTag("fab_add_bill")
                        ) {
                            Icon(Icons.Default.PostAdd, contentDescription = "Add Bill")
                        }
                    }
                    2 -> {
                        FloatingActionButton(
                            onClick = { showAddGalleryDialog.value = true },
                            containerColor = BentoOliveDark,
                            contentColor = Color.White,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.testTag("fab_add_photo")
                        ) {
                            Icon(Icons.Default.AddPhotoAlternate, contentDescription = "Add Photo")
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        ) {
            // Header / Hero & Role Switching section
            RoleAndHeaderCard(
                viewModel = viewModel,
                currentLang = currentLang,
                currentRole = currentRole
            )

            // Main Tab Contents
            Box(modifier = Modifier.fillMaxSize()) {
                when (activeTab.intValue) {
                    0 -> NewsAndNoticeTab(
                        viewModel = viewModel,
                        currentLang = currentLang,
                        currentRole = currentRole
                    )
                    1 -> BillsTab(
                        viewModel = viewModel,
                        currentLang = currentLang,
                        currentRole = currentRole,
                        onPayClick = { bill -> billToPay.value = bill }
                    )
                    2 -> PhotoGalleryTab(
                        viewModel = viewModel,
                        currentLang = currentLang,
                        currentRole = currentRole,
                        onPhotoClick = { galleryItem -> selectedImageForZoom.value = galleryItem }
                    )
                    3 -> CommunicationChatTab(
                        viewModel = viewModel,
                        currentLang = currentLang,
                        currentRole = currentRole,
                        onCreateGroupClick = { showCreateGroupDialog.value = true }
                    )
                    4 -> if (currentRole == "Superadmin") {
                        SuperadminTab(
                            viewModel = viewModel,
                            currentLang = currentLang
                        )
                    }
                }
            }
        }
    }

    // Modal Dialog implementations
    if (showAddBillDialog.value) {
        AddBillDialog(
            currentLang = currentLang,
            onDismiss = { showAddBillDialog.value = false },
            onSave = { title, amount, consId, bType, bDate, status ->
                viewModel.addBill(title, amount, consId, bType, bDate, status)
                showAddBillDialog.value = false
            }
        )
    }

    if (showAddNewsDialog.value) {
        AddNewsDialog(
            currentLang = currentLang,
            onDismiss = { showAddNewsDialog.value = false },
            onSave = { title, desc, img, type, meetingDate, venue, isOfficial ->
                viewModel.addNewsOrEvent(
                    title = title,
                    description = desc,
                    imageUrl = img,
                    type = type,
                    meetingDate = meetingDate,
                    venue = venue,
                    isOfficial = isOfficial
                )
                showAddNewsDialog.value = false
            }
        )
    }

    if (showAddGalleryDialog.value) {
        AddPhotoDialog(
            currentLang = currentLang,
            onDismiss = { showAddGalleryDialog.value = false },
            onSave = { title, desc, img ->
                viewModel.addNewsOrEvent(title, desc, img, "Gallery")
                showAddGalleryDialog.value = false
            }
        )
    }

    if (showCreateGroupDialog.value) {
        CreateGroupDialog(
            currentLang = currentLang,
            onDismiss = { showCreateGroupDialog.value = false },
            onSave = { groupName ->
                viewModel.createChatGroup(groupName, if (currentRole == "Admin") "प्रशासक" else "ग्रामस्थ")
                showCreateGroupDialog.value = false
            }
        )
    }

    selectedImageForZoom.value?.let { item ->
        FullscreenImageDialog(
            item = item,
            onDismiss = { selectedImageForZoom.value = null },
            onDownloadClick = { type, name, size -> viewModel.triggerDownload(type, name, size) }
        )
    }

    billToPay.value?.let { bill ->
        PayBillDialog(
            bill = bill,
            currentLang = currentLang,
            onDismiss = { billToPay.value = null },
            onPaymentComplete = {
                viewModel.updateBillStatus(bill, "Paid")
                billToPay.value = null
            }
        )
    }

    activeDownload?.let { details ->
        ChunkedDownloadProgressDialog(
            currentLang = currentLang,
            details = details,
            onDismiss = { viewModel.clearDownload() },
            onComplete = { type, name ->
                val success = saveFileToPublicDirectory(context, name, type)
                if (success) {
                    Toast.makeText(context, Translation.getString("download_success", currentLang), Toast.LENGTH_LONG).show()
                } else {
                    Toast.makeText(context, Translation.getString("download_error", currentLang), Toast.LENGTH_LONG).show()
                }
                viewModel.clearDownload()
            }
        )
    }

    if (showChangePasswordDialog.value) {
        ChangePasswordDialog(
            currentLang = currentLang,
            onDismiss = { showChangePasswordDialog.value = false },
            onSave = { newPassword ->
                viewModel.updatePassword(newPassword) { success, err ->
                    if (success) {
                        Toast.makeText(context, Translation.getString("password_changed_success", currentLang), Toast.LENGTH_LONG).show()
                        showChangePasswordDialog.value = false
                    } else {
                        val errMsg = if (err == "fields_required") "fields_required" else "password_changed_error"
                        Toast.makeText(context, Translation.getString(errMsg, currentLang), Toast.LENGTH_LONG).show()
                    }
                }
            }
        )
    }
    }
}

// ==========================================
// COMPOSABLE: Hero Header & Role Toggle
// ==========================================
@Composable
fun RoleAndHeaderCard(
    viewModel: VillageViewModel,
    currentLang: AppLanguage,
    currentRole: String
) {
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(12.dp)
            .border(BorderStroke(1.dp, BentoBorder), RoundedCornerShape(28.dp)),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = BentoWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column {
            // Visual Hero Header (Using our generated village banner)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(115.dp)
            ) {
                // Coil implementation to render the village banner we generated
                Image(
                    painter = painterResource(id = R.drawable.img_village_banner_1783011099055),
                    contentDescription = "Village Banner",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                // Black translucent overlay
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.75f))
                            )
                        )
                )
                // Text over image
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(16.dp)
                ) {
                    Text(
                        text = Translation.getString("app_name", currentLang),
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = (-0.3).sp
                    )
                    Text(
                        text = Translation.getString("app_subtitle", currentLang),
                        color = Color.White.copy(alpha = 0.85f),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            // Role Toggle Buttons in Bento Style
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(BentoCardBg.copy(alpha = 0.5f))
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.SupervisedUserCircle,
                        contentDescription = "Role Selector",
                        tint = BentoOliveDark,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = Translation.getString("select_role", currentLang),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = BentoOliveDark
                    )
                }

                // Segmented control style buttons matching Bento design
                val dbRole = currentUser?.role ?: "Villager"
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(24.dp))
                        .background(BentoWhite)
                        .border(1.dp, BentoBorder, RoundedCornerShape(24.dp))
                ) {
                    // Villager Button
                    Button(
                        onClick = { viewModel.selectRole("Villager") },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (currentRole == "Villager") BentoOliveDark else Color.Transparent,
                            contentColor = if (currentRole == "Villager") Color.White else BentoOliveDark
                        ),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 2.dp),
                        modifier = Modifier
                            .height(32.dp)
                            .testTag("role_villager"),
                        shape = RoundedCornerShape(topStart = 24.dp, bottomStart = 24.dp, topEnd = 0.dp, bottomEnd = 0.dp)
                    ) {
                        Text(Translation.getString("villager", currentLang).split(" ").last(), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }

                    // Admin Button
                    Button(
                        onClick = { viewModel.selectRole("Admin") },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (currentRole == "Admin") BentoOliveDark else Color.Transparent,
                            contentColor = if (currentRole == "Admin") Color.White else BentoOliveDark
                        ),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 2.dp),
                        modifier = Modifier
                            .height(32.dp)
                            .testTag("role_admin"),
                        shape = if (dbRole == "Superadmin") {
                            RoundedCornerShape(0.dp)
                        } else {
                            RoundedCornerShape(topEnd = 24.dp, bottomEnd = 24.dp, topStart = 0.dp, bottomStart = 0.dp)
                        }
                    ) {
                        Text(Translation.getString("admin", currentLang).split(" ").last(), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }

                    // Superadmin Button (Only visible if database role is Superadmin)
                    if (dbRole == "Superadmin") {
                        Button(
                            onClick = { viewModel.selectRole("Superadmin") },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (currentRole == "Superadmin") BentoOliveDark else Color.Transparent,
                                contentColor = if (currentRole == "Superadmin") Color.White else BentoOliveDark
                            ),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 2.dp),
                            modifier = Modifier
                                .height(32.dp)
                                .testTag("role_superadmin"),
                            shape = RoundedCornerShape(topEnd = 24.dp, bottomEnd = 24.dp, topStart = 0.dp, bottomStart = 0.dp)
                        ) {
                            Text("Super", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// COMPOSABLE: TAB 1 - News, Notices, and Events
// ==========================================
@Composable
fun NewsAndNoticeTab(
    viewModel: VillageViewModel,
    currentLang: AppLanguage,
    currentRole: String
) {
    val items by viewModel.newsAndEvents.collectAsStateWithLifecycle()
    // Filter out gallery items
    val newsAndNoticesAll = items.filter { it.type != "Gallery" }

    // Tab state: "All" or "Notice"
    var selectedFilter by remember { mutableStateOf("All") } // "All" or "Notice"

    val newsAndNotices = if (selectedFilter == "Notice") {
        newsAndNoticesAll.filter { it.type == "Notice" }
    } else {
        newsAndNoticesAll
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // High polish Tab Selector
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .background(BentoCardBg, RoundedCornerShape(16.dp))
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            // Option 1: All Updates
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (selectedFilter == "All") BentoOliveDark else Color.Transparent)
                    .clickable { selectedFilter = "All" }
                    .padding(vertical = 8.dp)
                    .testTag("tab_all_updates"),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Campaign,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = if (selectedFilter == "All") Color.White else BentoOliveDark
                    )
                    Text(
                        text = Translation.getString("tab_all_updates", currentLang),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (selectedFilter == "All") Color.White else BentoOliveDark
                    )
                }
            }

            // Option 2: Notice Board Only
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (selectedFilter == "Notice") BentoOliveDark else Color.Transparent)
                    .clickable { selectedFilter = "Notice" }
                    .padding(vertical = 8.dp)
                    .testTag("tab_notice_board_only"),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.PushPin,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = if (selectedFilter == "Notice") Color.White else BentoOliveDark
                    )
                    Text(
                        text = Translation.getString("tab_notice_board_only", currentLang),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (selectedFilter == "Notice") Color.White else BentoOliveDark
                    )
                }
            }
        }

        // Dedicated Notice Board Banner when Notice mode is active
        if (selectedFilter == "Notice") {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
                    .border(BorderStroke(1.dp, BentoBorder), RoundedCornerShape(16.dp)),
                colors = CardDefaults.cardColors(containerColor = BentoWhite),
                shape = RoundedCornerShape(16.dp)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .background(BentoOliveLight, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.PushPin,
                            contentDescription = null,
                            tint = BentoOliveDark,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = Translation.getString("village_notice_board", currentLang),
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = BentoText
                        )
                        Text(
                            text = if (currentLang == AppLanguage.MARATHI) 
                                "ग्रामपंचायतीद्वारे प्रसिद्ध केलेली अधिकृत पत्रके आणि सभेचे आयोजन."
                            else if (currentLang == AppLanguage.HINDI)
                                "ग्राम पंचायत द्वारा जारी आधिकारिक पत्रक और बैठकों का आयोजन।"
                            else
                                "Official notices and meeting plans issued by the Grampanchayat.",
                            fontSize = 11.sp,
                            color = BentoText.copy(alpha = 0.6f)
                        )
                    }
                    // Animated blinking red light representing "Live Board"
                    val infiniteTransition = rememberInfiniteTransition(label = "live_notif")
                    val pulseAlpha by infiniteTransition.animateFloat(
                        initialValue = 0.2f,
                        targetValue = 1.0f,
                        animationSpec = infiniteRepeatable(
                            animation = tween(800, easing = LinearEasing),
                            repeatMode = RepeatMode.Reverse
                        ),
                        label = "alpha"
                    )
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .background(Color.Red.copy(alpha = pulseAlpha), CircleShape)
                    )
                }
            }
        }

        if (newsAndNotices.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Default.Campaign,
                    contentDescription = "Empty news",
                    modifier = Modifier.size(64.dp),
                    tint = MaterialTheme.colorScheme.secondary.copy(alpha = 0.5f)
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = Translation.getString("empty_news", currentLang),
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(newsAndNotices, key = { it.id }) { item ->
                    NewsItemCard(
                        item = item,
                        currentLang = currentLang,
                        currentRole = currentRole,
                        onDelete = { viewModel.deleteNewsOrEvent(item) }
                    )
                }
                item { Spacer(modifier = Modifier.height(80.dp)) }
            }
        }
    }
}

@Composable
fun NewsItemCard(
    item: VillageNewsOrEvent,
    currentLang: AppLanguage,
    currentRole: String,
    onDelete: () -> Unit
) {
    val isExpanded = remember { mutableStateOf(false) }

    // Pulsing live light animations
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.8f,
        targetValue = 1.4f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scale"
    )
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 0.2f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "alpha"
    )

    // Bento Asymmetry Background coloring
    val bentoTileBg = when (item.type) {
        "Notice" -> Color(0xFFFFFDF6) // Soft parchment paper look
        "Event" -> BentoCardBg
        else -> BentoWhite
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { isExpanded.value = !isExpanded.value }
            .border(
                BorderStroke(
                    width = if (item.type == "Notice") 1.5.dp else 1.dp, 
                    color = if (item.type == "Notice") BentoOliveDark.copy(alpha = 0.6f) else BentoBorder
                ), 
                RoundedCornerShape(28.dp)
            )
            .testTag("news_card_${item.id}"),
        colors = CardDefaults.cardColors(
            containerColor = bentoTileBg
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (item.type == "Notice") 2.dp else 0.dp),
        shape = RoundedCornerShape(28.dp)
    ) {
        Column {
            // Optional News Header Image (Supports preset image or banner reference)
            if (item.imageUrl != null) {
                val imgRes = if (item.imageUrl == "img_app_icon_1783011081221") {
                    R.drawable.img_app_icon_1783011081221
                } else {
                    R.drawable.img_village_banner_1783011099055
                }
                Image(
                    painter = painterResource(id = imgRes),
                    contentDescription = "News Header",
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(130.dp)
                        .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)),
                    contentScale = ContentScale.Crop
                )
            }

            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Pulsing live light
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .drawBehind {
                                    drawCircle(
                                        color = Color(0xFF4CAF50).copy(alpha = pulseAlpha),
                                        radius = (size.minDimension / 2) * pulseScale
                                    )
                                    drawCircle(
                                        color = Color(0xFF4CAF50),
                                        radius = size.minDimension / 3
                                    )
                                }
                        )

                        // Type capsule badge
                        val badgeColor = when (item.type) {
                            "Notice" -> BentoOliveDark
                            "Event" -> BentoOliveLight
                            else -> BentoWhite
                        }
                        val badgeTextColor = when (item.type) {
                            "Notice" -> Color.White
                            "Event" -> BentoOliveDark
                            else -> BentoOliveDark
                        }
                        val badgeLabel = when (item.type) {
                            "Notice" -> Translation.getString("news_type_notice", currentLang)
                            "Event" -> Translation.getString("news_type_event", currentLang)
                            else -> Translation.getString("news_type_news", currentLang)
                        }

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(badgeColor)
                                .border(1.dp, BentoBorder, RoundedCornerShape(12.dp))
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = badgeLabel,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = badgeTextColor
                            )
                        }

                        // Official Seal Check Badge
                        if (item.type == "Notice" && item.isOfficial) {
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(BentoAlertGreenBg)
                                    .border(0.5.dp, BentoAlertGreen.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                                    .padding(horizontal = 6.dp, vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Verified,
                                    contentDescription = "Verified Official",
                                    tint = BentoAlertGreen,
                                    modifier = Modifier.size(11.dp)
                                )
                                Text(
                                    text = Translation.getString("is_official_badge", currentLang),
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = BentoAlertGreen
                                )
                            }
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Push pin visual marker
                        if (item.type == "Notice") {
                            Icon(
                                imageVector = Icons.Default.PushPin,
                                contentDescription = "Pinned",
                                tint = BentoOliveDark,
                                modifier = Modifier.size(16.dp)
                            )
                        }

                        // Admin Delete option
                        if (currentRole == "Admin" || currentRole == "Superadmin") {
                            IconButton(
                                onClick = onDelete,
                                modifier = Modifier
                                    .size(28.dp)
                                    .background(BentoWhite, CircleShape)
                                    .border(1.dp, BentoBorder, CircleShape)
                                    .testTag("delete_news_${item.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.DeleteOutline,
                                    contentDescription = "Delete News",
                                    tint = BentoAlertRed,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = BentoText,
                    letterSpacing = (-0.3).sp
                )

                // Render Meeting Details inside Notice Board
                if (item.type == "Notice" && (item.meetingDate != null || item.venue != null)) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = BentoWhite.copy(alpha = 0.7f)),
                        border = BorderStroke(1.dp, BentoBorder.copy(alpha = 0.5f)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            if (item.meetingDate != null) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.CalendarToday,
                                        contentDescription = "Meeting Date",
                                        tint = BentoOliveDark,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Column {
                                        Text(
                                            text = Translation.getString("meeting_date", currentLang),
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = BentoOliveDark
                                        )
                                        Text(
                                            text = item.meetingDate,
                                            fontSize = 11.sp,
                                            color = BentoText,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }
                            }

                            if (item.venue != null) {
                                if (item.meetingDate != null) {
                                    Divider(color = BentoBorder.copy(alpha = 0.5f), thickness = 0.5.dp)
                                }
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Place,
                                        contentDescription = "Venue",
                                        tint = BentoOliveDark,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Column {
                                        Text(
                                            text = Translation.getString("venue", currentLang),
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = BentoOliveDark
                                        )
                                        Text(
                                            text = item.venue,
                                            fontSize = 11.sp,
                                            color = BentoText,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = item.description,
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = if (isExpanded.value) 20 else 2,
                    overflow = TextOverflow.Ellipsis,
                    color = BentoText.copy(alpha = 0.8f),
                    lineHeight = 18.sp
                )

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = java.text.SimpleDateFormat("dd MMM yyyy, hh:mm a", java.util.Locale.getDefault()).format(java.util.Date(item.createdAt)),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Medium,
                            color = BentoText.copy(alpha = 0.5f)
                        )
                        if (item.type == "Notice" && item.isOfficial) {
                            Text(
                                text = " • " + Translation.getString("official_seal", currentLang),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = BentoAlertGreen.copy(alpha = 0.8f)
                            )
                        }
                    }
                    
                    Icon(
                        imageVector = if (isExpanded.value) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                        contentDescription = "Expand Indicator",
                        tint = BentoOliveDark,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

// ==========================================
// COMPOSABLE: TAB 2 - Grampanchayat Bills
// ==========================================
@Composable
fun BillsTab(
    viewModel: VillageViewModel,
    currentLang: AppLanguage,
    currentRole: String,
    onPayClick: (GrampanchayatBill) -> Unit
) {
    val allBills by viewModel.bills.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    var selectedSubTab by remember { mutableStateOf(0) } // 0 = Standard Bills, 1 = Sheet Records

    // Filter bills based on search query
    val filteredBills = if (searchQuery.trim().isEmpty()) {
        allBills
    } else {
        allBills.filter { it.consumerId.contains(searchQuery, ignoreCase = true) || it.title.contains(searchQuery, ignoreCase = true) }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp)
    ) {
        // Bento segmented selector for Sub-tabs
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(BentoCardBg)
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            listOf(
                Translation.getString("standard_bills_tab", currentLang),
                Translation.getString("sheet_records_title", currentLang)
            ).withIndex().forEach { (idx, label) ->
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (selectedSubTab == idx) BentoOliveDark else Color.Transparent)
                        .clickable { selectedSubTab = idx }
                        .padding(vertical = 10.dp)
                        .testTag("sub_tab_$idx"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label,
                        color = if (selectedSubTab == idx) Color.White else BentoText.copy(alpha = 0.7f),
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                }
            }
        }

        // Search bar
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { viewModel.setSearchQuery(it) },
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp)
                .testTag("bill_search_input"),
            placeholder = { Text(Translation.getString("search_bill", currentLang)) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search Icon") },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { viewModel.setSearchQuery("") }) {
                        Icon(Icons.Default.Clear, contentDescription = "Clear")
                    }
                }
            },
            shape = RoundedCornerShape(24.dp),
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surface,
                unfocusedContainerColor = MaterialTheme.colorScheme.surface
            )
        )

        if (selectedSubTab == 0) {
            // Citizen notice message
            if (currentRole == "Villager" && searchQuery.isEmpty()) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Info, contentDescription = "Info", tint = MaterialTheme.colorScheme.primary)
                        Text(
                            text = Translation.getString("citizen_bills_desc", currentLang),
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }

            if (filteredBills.isEmpty()) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Default.Receipt,
                        contentDescription = "Empty bills",
                        modifier = Modifier.size(64.dp),
                        tint = MaterialTheme.colorScheme.secondary.copy(alpha = 0.5f)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = Translation.getString("empty_bills", currentLang),
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filteredBills, key = { it.id }) { bill ->
                        BillItemCard(
                            bill = bill,
                            currentLang = currentLang,
                            currentRole = currentRole,
                            onPayClick = { onPayClick(bill) },
                            onDeleteClick = { viewModel.deleteBill(bill) },
                            onMarkPaidClick = { viewModel.updateBillStatus(bill, "Paid") },
                            onDownloadClick = {
                                val fileName = "Bill_${bill.billType}_${bill.consumerId}.pdf"
                                viewModel.triggerDownload("Bill", fileName, "450 KB")
                            }
                        )
                    }
                    item { Spacer(modifier = Modifier.height(80.dp)) }
                }
            }
        } else {
            // Excel/Google Sheets parsed records full screen interactive view
            Box(modifier = Modifier.weight(1f)) {
                SheetRecordsView(
                    viewModel = viewModel,
                    currentLang = currentLang,
                    currentRole = currentRole
                )
            }
        }
    }
}

@Composable
fun BillItemCard(
    bill: GrampanchayatBill,
    currentLang: AppLanguage,
    currentRole: String,
    onPayClick: () -> Unit,
    onDeleteClick: () -> Unit,
    onMarkPaidClick: () -> Unit,
    onDownloadClick: () -> Unit
) {
    val isPaid = bill.status == "Paid"
    val icon = when (bill.billType) {
        "Water" -> Icons.Default.WaterDrop
        "Electricity" -> Icons.Default.Lightbulb
        else -> Icons.Default.Home
    }
    val iconColor = when (bill.billType) {
        "Water" -> Color(0xFF1E88E5)
        "Electricity" -> BentoGold
        else -> BentoClay
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(BorderStroke(1.dp, BentoBorder), RoundedCornerShape(28.dp))
            .testTag("bill_card_${bill.id}"),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = BentoWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Circle Icon Indicator styled as a mini Bento Tile
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .background(iconColor.copy(alpha = 0.12f), CircleShape)
                    .border(1.dp, BentoBorder, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = bill.billType,
                    tint = iconColor,
                    modifier = Modifier.size(24.dp)
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            // Main Bill Text
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = bill.title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = BentoText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${Translation.getString("consumer_id", currentLang).split("/").first()}: ${bill.consumerId}",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = BentoText.copy(alpha = 0.6f)
                )
                Text(
                    text = "${Translation.getString("bill_date", currentLang)}: ${bill.billDate}",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Normal,
                    color = BentoText.copy(alpha = 0.5f)
                )
            }

            // Amount and status / pay button
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "₹${bill.amount}",
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp,
                    color = BentoText,
                    letterSpacing = (-0.5).sp
                )

                // Paid/Unpaid badge in Bento Alert colors
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (isPaid) BentoAlertGreenBg else BentoAlertRedBg)
                        .border(1.dp, if (isPaid) BentoAlertGreen.copy(alpha = 0.3f) else BentoAlertRed.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = if (isPaid) Translation.getString("paid", currentLang).split(" ").first() else Translation.getString("unpaid", currentLang).split(" ").first(),
                        color = if (isPaid) BentoAlertGreen else BentoAlertRed,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Interactive flow in Bento theme
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    // PDF Download Button always visible for both paid & unpaid bills!
                    IconButton(
                        onClick = onDownloadClick,
                        modifier = Modifier
                            .size(28.dp)
                            .background(BentoOliveLight, CircleShape)
                            .border(1.dp, BentoBorder, CircleShape)
                            .testTag("download_bill_${bill.id}")
                    ) {
                        Icon(Icons.Default.Download, contentDescription = "Download Bill PDF", tint = BentoOliveDark, modifier = Modifier.size(16.dp))
                    }

                    if (!isPaid) {
                        if (currentRole == "Villager") {
                            Button(
                                onClick = onPayClick,
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                                modifier = Modifier
                                    .height(28.dp)
                                    .testTag("pay_button_${bill.id}"),
                                colors = ButtonDefaults.buttonColors(containerColor = BentoOliveDark, contentColor = Color.White)
                            ) {
                                Text(Translation.getString("pay_bill", currentLang).split(" ").first(), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                        } else {
                            // Admin fast actions
                            IconButton(
                                onClick = onMarkPaidClick,
                                modifier = Modifier
                                    .size(28.dp)
                                    .background(BentoOliveLight, CircleShape)
                                    .border(1.dp, BentoBorder, CircleShape)
                                    .testTag("mark_paid_${bill.id}")
                            ) {
                                Icon(Icons.Default.CheckCircle, contentDescription = "Mark Paid", tint = BentoAlertGreen, modifier = Modifier.size(16.dp))
                            }
                            IconButton(
                                onClick = onDeleteClick,
                                modifier = Modifier
                                    .size(28.dp)
                                    .background(BentoWhite, CircleShape)
                                    .border(1.dp, BentoBorder, CircleShape)
                                    .testTag("delete_bill_${bill.id}")
                            ) {
                                Icon(Icons.Default.DeleteOutline, contentDescription = "Delete", tint = BentoAlertRed, modifier = Modifier.size(16.dp))
                            }
                        }
                    } else if (currentRole == "Admin" || currentRole == "Superadmin") {
                        IconButton(
                            onClick = onDeleteClick,
                            modifier = Modifier
                                .size(28.dp)
                                .background(BentoWhite, CircleShape)
                                .border(1.dp, BentoBorder, CircleShape)
                                .testTag("delete_bill_paid_${bill.id}")
                        ) {
                            Icon(Icons.Default.DeleteOutline, contentDescription = "Delete", tint = BentoAlertRed, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// COMPOSABLE: TAB 3 - Photo Gallery
// ==========================================
@Composable
fun PhotoGalleryTab(
    viewModel: VillageViewModel,
    currentLang: AppLanguage,
    currentRole: String,
    onPhotoClick: (VillageNewsOrEvent) -> Unit
) {
    val items by viewModel.newsAndEvents.collectAsStateWithLifecycle()
    // Filters ONLY gallery photo entries
    val galleryItems = items.filter { it.type == "Gallery" }

    Column(modifier = Modifier.fillMaxSize()) {
        Text(
            text = Translation.getString("village_gallery", currentLang),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(12.dp),
            color = MaterialTheme.colorScheme.primary
        )

        if (galleryItems.isEmpty()) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Default.Collections,
                    contentDescription = "Empty gallery",
                    modifier = Modifier.size(64.dp),
                    tint = MaterialTheme.colorScheme.secondary.copy(alpha = 0.5f)
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = Translation.getString("empty_gallery", currentLang),
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)
                )
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(galleryItems, key = { it.id }) { item ->
                    GalleryCard(
                        item = item,
                        currentRole = currentRole,
                        onClick = { onPhotoClick(item) },
                        onDelete = { viewModel.deleteNewsOrEvent(item) },
                        onDownload = {
                            val fileName = item.title.trim().replace(" ", "_") + ".jpg"
                            viewModel.triggerDownload("Photo", fileName, "1.8 MB")
                        }
                    )
                }
                item { Spacer(modifier = Modifier.height(80.dp)) }
                item { Spacer(modifier = Modifier.height(80.dp)) }
            }
        }
    }
}

@Composable
fun GalleryCard(
    item: VillageNewsOrEvent,
    currentRole: String,
    onClick: () -> Unit,
    onDelete: () -> Unit,
    onDownload: () -> Unit
) {
    val imgRes = if (item.imageUrl == "img_app_icon_1783011081221") {
        R.drawable.img_app_icon_1783011081221
    } else {
        R.drawable.img_village_banner_1783011099055
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .border(BorderStroke(1.dp, BentoBorder), RoundedCornerShape(28.dp))
            .testTag("gallery_card_${item.id}"),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = BentoWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column {
            Box(modifier = Modifier.fillMaxWidth()) {
                Image(
                    painter = painterResource(id = imgRes),
                    contentDescription = item.title,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(115.dp)
                        .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)),
                    contentScale = ContentScale.Crop
                )

                IconButton(
                    onClick = onDownload,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(8.dp)
                        .background(Color.Black.copy(alpha = 0.5f), CircleShape)
                        .size(26.dp)
                        .testTag("download_photo_${item.id}")
                ) {
                    Icon(
                        imageVector = Icons.Default.Download,
                        contentDescription = "Download photo",
                        tint = Color.White,
                        modifier = Modifier.size(14.dp)
                    )
                }

                if (currentRole == "Admin" || currentRole == "Superadmin") {
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(8.dp)
                            .background(Color.Black.copy(alpha = 0.5f), CircleShape)
                            .size(26.dp)
                            .testTag("delete_photo_${item.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Delete photo",
                            tint = Color.White,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }

            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = item.title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = BentoText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = item.description,
                    fontSize = 11.sp,
                    color = BentoText.copy(alpha = 0.6f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

// ==========================================
// COMPOSABLE: TAB 4 - Real-time Village Groups Chat
// ==========================================
@Composable
fun CommunicationChatTab(
    viewModel: VillageViewModel,
    currentLang: AppLanguage,
    currentRole: String,
    onCreateGroupClick: () -> Unit
) {
    val chatGroups by viewModel.chatGroups.collectAsStateWithLifecycle()
    val activeGroupId by viewModel.activeGroupId.collectAsStateWithLifecycle()
    val activeMessages by viewModel.activeGroupMessages.collectAsStateWithLifecycle()
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()

    Column(modifier = Modifier.fillMaxSize()) {
        // Horizontal Chat Group selector
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // '+' Add group button
            IconButton(
                onClick = onCreateGroupClick,
                modifier = Modifier
                    .background(BentoOliveLight, CircleShape)
                    .border(1.dp, BentoBorder, CircleShape)
                    .size(36.dp)
                    .testTag("create_group_button")
            ) {
                Icon(Icons.Default.Add, contentDescription = "Create Group", tint = BentoOliveDark)
            }

            // Loop through all chat groups
            chatGroups.forEach { grp ->
                val isSelected = activeGroupId == grp.id
                val grpBg = if (isSelected) BentoOliveDark else BentoWhite
                val grpTxt = if (isSelected) Color.White else BentoOliveDark
                val grpBorder = if (isSelected) BentoOliveDark else BentoBorder

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(grpBg)
                        .border(1.dp, grpBorder, RoundedCornerShape(20.dp))
                        .clickable { viewModel.selectGroup(grp.id) }
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                        .testTag("chat_group_tab_${grp.id}")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = grp.groupName,
                            color = grpTxt,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                        // Admin can delete chat groups
                        if (currentRole == "Admin" || currentRole == "Superadmin") {
                            IconButton(
                                onClick = { viewModel.deleteChatGroup(grp) },
                                modifier = Modifier.size(16.dp)
                            ) {
                                Icon(Icons.Default.Close, contentDescription = "Delete Group", tint = grpTxt.copy(alpha = 0.7f), modifier = Modifier.size(10.dp))
                            }
                        }
                    }
                }
            }
        }

        Divider(color = BentoBorder.copy(alpha = 0.4f), thickness = 1.dp)

        if (activeGroupId == null) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Default.Forum,
                    contentDescription = "Empty chats",
                    modifier = Modifier.size(64.dp),
                    tint = MaterialTheme.colorScheme.secondary.copy(alpha = 0.5f)
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = Translation.getString("empty_chat", currentLang),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 24.dp),
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)
                )
            }
        } else {
            // Chat messages pane
            Column(modifier = Modifier.weight(1f)) {
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    item { Spacer(modifier = Modifier.height(6.dp)) }
                    items(activeMessages, key = { it.id }) { msg ->
                        ChatMessageBubble(
                            msg = msg,
                            currentRole = currentRole,
                            onDelete = { viewModel.deleteChatMessage(msg) },
                            onDownloadClick = { type, name, size -> viewModel.triggerDownload(type, name, size) }
                        )
                    }
                    item { Spacer(modifier = Modifier.height(12.dp)) }
                }

                // Chat Input box with file upload options
                ChatInputBar(
                    currentLang = currentLang,
                    onSendText = { text ->
                        val senderName = currentUser?.fullName ?: (if (currentRole == "Admin") "सरपंच / प्रशासक" else "रामभाऊ देवकर")
                        viewModel.sendChatMessage(activeGroupId!!, senderName, text)
                    },
                    onAttachFile = { fileType, fileName ->
                        val senderName = currentUser?.fullName ?: (if (currentRole == "Admin") "सरपंच / प्रशासक" else "रामभाऊ देवकर")
                        viewModel.sendChatMessage(
                            groupId = activeGroupId!!,
                            senderName = senderName,
                            messageText = "Attached $fileType: $fileName",
                            fileType = fileType,
                            fileUrl = fileName
                        )
                    }
                )
            }
        }
    }
}

@Composable
fun ChatMessageBubble(
    msg: ChatMessage,
    currentRole: String,
    onDelete: () -> Unit,
    onDownloadClick: (String, String, String) -> Unit
) {
    val isAdmin = msg.senderRole == "Admin"
    val alignEnd = msg.senderName.contains("रामभाऊ") // Let's pretend the mock active villager is Ramhbahu

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalAlignment = if (alignEnd) Alignment.End else Alignment.Start
    ) {
        // Name & Role label
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = msg.senderName,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                color = BentoText.copy(alpha = 0.8f)
            )

            // Dynamic Crown/Admin tag
            if (isAdmin) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(BentoOliveLight)
                        .border(0.5.dp, BentoBorder, RoundedCornerShape(6.dp))
                        .padding(horizontal = 6.dp, vertical = 1.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.MilitaryTech, contentDescription = "Admin icon", tint = BentoOliveDark, modifier = Modifier.size(10.dp))
                        Text("प्रशासक", color = BentoOliveDark, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(3.dp))

        // Message body container in Bento Style
        val bubbleColor = when {
            alignEnd -> BentoOliveLight
            isAdmin -> BentoWhite
            else -> BentoCardBg
        }
        val borderModifier = Modifier.border(1.dp, BentoBorder, RoundedCornerShape(
            topStart = 16.dp,
            topEnd = 16.dp,
            bottomStart = if (alignEnd) 16.dp else 4.dp,
            bottomEnd = if (alignEnd) 4.dp else 16.dp
        ))

        Card(
            shape = RoundedCornerShape(
                topStart = 16.dp,
                topEnd = 16.dp,
                bottomStart = if (alignEnd) 16.dp else 4.dp,
                bottomEnd = if (alignEnd) 4.dp else 16.dp
            ),
            colors = CardDefaults.cardColors(containerColor = bubbleColor),
            modifier = Modifier
                .widthIn(max = 280.dp)
                .then(borderModifier)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                // Media attachment renders (Module 3 requirement)
                if (msg.fileType != null) {
                    RenderMediaBubble(fileType = msg.fileType, fileUrl = msg.fileUrl ?: "File", onDownloadClick = onDownloadClick)
                    Spacer(modifier = Modifier.height(4.dp))
                }

                Text(
                    text = msg.messageText,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    color = BentoText
                )

                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    modifier = Modifier.widthIn(min = 60.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = java.text.SimpleDateFormat("hh:mm a", java.util.Locale.getDefault()).format(java.util.Date(msg.timestamp)),
                        fontSize = 8.sp,
                        color = BentoText.copy(alpha = 0.5f)
                    )

                    // Moderation action (Module 3 requirement)
                    // Admin can delete *any* message, villager can delete only *their own*
                    val canDelete = currentRole == "Admin" || currentRole == "Superadmin" || alignEnd
                    if (canDelete) {
                        Spacer(modifier = Modifier.width(16.dp))
                        IconButton(
                            onClick = onDelete,
                            modifier = Modifier
                                .size(18.dp)
                                .testTag("delete_message_${msg.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Default.DeleteSweep,
                                contentDescription = "Delete Message",
                                tint = BentoAlertRed.copy(alpha = 0.8f),
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

// Subcomponent: Chat Media Visualizer
@Composable
fun RenderMediaBubble(fileType: String, fileUrl: String, onDownloadClick: (String, String, String) -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(Color.Black.copy(alpha = 0.05f))
            .padding(6.dp)
    ) {
        when (fileType) {
            "Photo" -> {
                Box {
                    Column {
                        Image(
                            painter = painterResource(id = R.drawable.img_village_banner_1783011099055),
                            contentDescription = "Shared Photo",
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(100.dp),
                            contentScale = ContentScale.Crop
                        )
                        Text("📷 $fileUrl", fontSize = 10.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                    }
                    IconButton(
                        onClick = { onDownloadClick("Photo", fileUrl, "1.5 MB") },
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(4.dp)
                            .background(Color.Black.copy(alpha = 0.4f), CircleShape)
                            .size(26.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Download,
                            contentDescription = "Download Photo",
                            tint = Color.White,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }
            "Video" -> {
                Box(contentAlignment = Alignment.Center) {
                    Image(
                        painter = painterResource(id = R.drawable.img_village_banner_1783011099055),
                        contentDescription = "Video Thumbnail",
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(100.dp),
                        contentScale = ContentScale.Crop
                    )
                    // Semi-transparent play circle
                    Icon(
                        imageVector = Icons.Default.PlayCircleFilled,
                        contentDescription = "Play Video",
                        tint = Color.White,
                        modifier = Modifier.size(40.dp)
                    )
                    Text(
                        text = "🎥 $fileUrl",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .background(Color.Black.copy(alpha = 0.5f))
                            .padding(horizontal = 4.dp)
                    )
                    IconButton(
                        onClick = { onDownloadClick("Video", fileUrl, "12.4 MB") },
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(4.dp)
                            .background(Color.Black.copy(alpha = 0.4f), CircleShape)
                            .size(26.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Download,
                            contentDescription = "Download Video",
                            tint = Color.White,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }
            "Audio" -> {
                var isPlaying = remember { mutableStateOf(false) }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    IconButton(
                        onClick = { isPlaying.value = !isPlaying.value },
                        modifier = Modifier
                            .background(MaterialTheme.colorScheme.primary, CircleShape)
                            .size(28.dp)
                    ) {
                        Icon(
                            imageVector = if (isPlaying.value) Icons.Default.Pause else Icons.Default.PlayArrow,
                            contentDescription = "Play audio",
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text("🎵 $fileUrl", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        // Styled voice visualizer bar
                        Canvas(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(12.dp)
                        ) {
                            val activeColor = Color(0xFF4CAF50)
                            val barWidth = 4.dp.toPx()
                            val space = 2.dp.toPx()
                            var x = 0f
                            while (x < size.width) {
                                val heightVal = if (isPlaying.value) {
                                    (10..24).random().dp.toPx()
                                } else {
                                    6.dp.toPx()
                                }
                                drawRoundRect(
                                    color = activeColor,
                                    topLeft = androidx.compose.ui.geometry.Offset(x, (size.height - heightVal) / 2),
                                    size = androidx.compose.ui.geometry.Size(barWidth, heightVal),
                                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(2.dp.toPx())
                                )
                                x += barWidth + space
                            }
                        }
                    }
                    IconButton(
                        onClick = { onDownloadClick("Audio", fileUrl, "2.1 MB") },
                        modifier = Modifier
                            .background(Color.Black.copy(alpha = 0.05f), CircleShape)
                            .size(28.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Download,
                            contentDescription = "Download Audio",
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }
            "Document" -> {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.PictureAsPdf, contentDescription = "PDF Icon", tint = Color(0xFFC62828), modifier = Modifier.size(32.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(fileUrl, fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text("PDF Document • 1.2 MB", fontSize = 9.sp, color = Color.Gray)
                    }
                    IconButton(
                        onClick = { onDownloadClick("Document", fileUrl, "1.2 MB") },
                        modifier = Modifier
                            .background(Color.Black.copy(alpha = 0.05f), CircleShape)
                            .size(28.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Download,
                            contentDescription = "Download Document",
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }
        }
    }
}

data class UploadDetails(
    val type: String,
    val name: String,
    val sizeStr: String
)

fun getUriNameAndSize(context: android.content.Context, uri: Uri): Pair<String, String> {
    var name = ""
    var sizeBytes = 0L
    try {
        context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            val sizeIndex = cursor.getColumnIndex(OpenableColumns.SIZE)
            if (cursor.moveToFirst()) {
                if (nameIndex != -1) {
                    name = cursor.getString(nameIndex)
                }
                if (sizeIndex != -1) {
                    sizeBytes = cursor.getLong(sizeIndex)
                }
            }
        }
    } catch (e: Exception) {
        // Fallback
    }
    if (name.isEmpty()) {
        name = uri.lastPathSegment ?: "selected_file"
    }
    val sizeText = if (sizeBytes > 0) {
        if (sizeBytes > 1024 * 1024) {
            String.format("%.1f MB", sizeBytes.toFloat() / (1024 * 1024))
        } else {
            String.format("%.1f KB", sizeBytes.toFloat() / 1024)
        }
    } else {
        "2.4 MB"
    }
    return Pair(name, sizeText)
}

@Composable
fun ChunkedUploadProgressDialog(
    currentLang: AppLanguage,
    details: UploadDetails,
    onDismiss: () -> Unit,
    onComplete: (String, String) -> Unit
) {
    var progress by remember { mutableFloatStateOf(0f) }
    var currentStepText by remember { mutableStateOf("") }
    
    val steps = listOf(
        Pair(0.15f, Translation.getString("mime_verified", currentLang)),
        Pair(0.30f, String.format(Translation.getString("chunk_progress", currentLang), 1, 5)),
        Pair(0.45f, String.format(Translation.getString("chunk_progress", currentLang), 2, 5)),
        Pair(0.60f, String.format(Translation.getString("chunk_progress", currentLang), 3, 5)),
        Pair(0.75f, String.format(Translation.getString("chunk_progress", currentLang), 4, 5)),
        Pair(0.85f, String.format(Translation.getString("chunk_progress", currentLang), 5, 5)),
        Pair(0.95f, Translation.getString("assembling_chunks", currentLang)),
        Pair(1.00f, Translation.getString("upload_success", currentLang))
    )

    LaunchedEffect(details) {
        for (step in steps) {
            currentStepText = step.second
            val targetProgress = step.first
            while (progress < targetProgress) {
                progress += 0.05f
                kotlinx.coroutines.delay(100)
            }
            kotlinx.coroutines.delay(150)
        }
        kotlinx.coroutines.delay(500)
        onComplete(details.type, details.name)
    }

    Dialog(onDismissRequest = {}) {
        Card(
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .border(BorderStroke(1.5.dp, BentoBorder), RoundedCornerShape(24.dp)),
            colors = CardDefaults.cardColors(containerColor = BentoWhite)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Header Icon
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .background(BentoOliveLight, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.CloudUpload,
                        contentDescription = "Upload progress",
                        tint = BentoOliveDark,
                        modifier = Modifier.size(32.dp)
                    )
                }

                Text(
                    text = Translation.getString("uploading_file", currentLang),
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = BentoOliveDark
                )

                // File Details Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = BentoCardBg.copy(alpha = 0.5f)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        val icon = when (details.type) {
                            "Photo" -> Icons.Default.Image
                            "Video" -> Icons.Default.Videocam
                            "Audio" -> Icons.Default.Mic
                            else -> Icons.Default.Description
                        }
                        Icon(icon, contentDescription = details.type, tint = BentoOliveDark)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = details.name,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                color = BentoText
                            )
                            Text(
                                text = details.sizeStr,
                                fontSize = 10.sp,
                                color = BentoText.copy(alpha = 0.6f)
                            )
                        }
                    }
                }

                // Progress Info
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = BentoOliveDark,
                        trackColor = BentoOliveLight
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = currentStepText,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = BentoText,
                            modifier = Modifier.weight(1f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${(progress * 100).toInt()}%",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = BentoOliveDark
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ChatInputBar(
    currentLang: AppLanguage,
    onSendText: (String) -> Unit,
    onAttachFile: (String, String) -> Unit
) {
    val context = LocalContext.current
    var textState by remember { mutableStateOf("") }
    var showAttachmentMenu by remember { mutableStateOf(false) }
    var selectedTypeForSourceChooser by remember { mutableStateOf<String?>(null) }
    var uploadDetails by remember { mutableStateOf<UploadDetails?>(null) }

    // Scoped Storage Launchers
    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            val (name, size) = getUriNameAndSize(context, uri)
            uploadDetails = UploadDetails("Photo", name, size)
        }
    }

    val videoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            val (name, size) = getUriNameAndSize(context, uri)
            uploadDetails = UploadDetails("Video", name, size)
        }
    }

    val audioPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            val (name, size) = getUriNameAndSize(context, uri)
            uploadDetails = UploadDetails("Audio", name, size)
        }
    }

    val docPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            val (name, size) = getUriNameAndSize(context, uri)
            uploadDetails = UploadDetails("Document", name, size)
        }
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(BentoBg)
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // '+' Attachment menu button in Bento Style
        IconButton(
            onClick = { showAttachmentMenu = true },
            modifier = Modifier
                .background(BentoOliveLight, CircleShape)
                .border(1.dp, BentoBorder, CircleShape)
                .size(36.dp)
                .testTag("attach_file_button")
        ) {
            Icon(Icons.Default.AddCircleOutline, contentDescription = "Attach file", tint = BentoOliveDark)
        }

        // Text input field
        OutlinedTextField(
            value = textState,
            onValueChange = { textState = it },
            placeholder = { Text(Translation.getString("write_msg", currentLang)) },
            modifier = Modifier
                .weight(1f)
                .heightIn(max = 80.dp)
                .testTag("chat_text_input"),
            singleLine = false,
            shape = RoundedCornerShape(20.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = BentoWhite,
                unfocusedContainerColor = BentoWhite,
                focusedBorderColor = BentoOliveDark,
                unfocusedBorderColor = BentoBorder
            )
        )

        // Send Button
        IconButton(
            onClick = {
                if (textState.trim().isNotEmpty()) {
                    onSendText(textState)
                    textState = ""
                }
            },
            modifier = Modifier
                .background(BentoOliveDark, CircleShape)
                .size(36.dp)
                .testTag("chat_send_button")
        ) {
            Icon(Icons.Default.Send, contentDescription = "Send", tint = Color.White, modifier = Modifier.size(16.dp))
        }
    }

    // Dynamic Attachment Dropdown choice dialog
    if (showAttachmentMenu) {
        Dialog(onDismissRequest = { showAttachmentMenu = false }) {
            Card(
                shape = RoundedCornerShape(28.dp),
                modifier = Modifier.border(BorderStroke(1.dp, BentoBorder), RoundedCornerShape(28.dp)),
                colors = CardDefaults.cardColors(containerColor = BentoWhite),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = Translation.getString("select_media_type", currentLang),
                        fontWeight = FontWeight.Bold,
                        color = BentoText,
                        fontSize = 15.sp,
                        letterSpacing = (-0.3).sp
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        // Photo
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            IconButton(
                                onClick = {
                                    selectedTypeForSourceChooser = "Photo"
                                    showAttachmentMenu = false
                                },
                                modifier = Modifier
                                    .background(Color(0xFFE3F2FD), CircleShape)
                                    .border(1.dp, Color(0xFF1E88E5).copy(alpha = 0.2f), CircleShape)
                            ) {
                                Icon(Icons.Default.Image, contentDescription = "Photo", tint = Color(0xFF1E88E5))
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(Translation.getString("photo", currentLang).split(" ").first(), fontSize = 10.sp, fontWeight = FontWeight.Bold, color = BentoText)
                        }

                        // Video
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            IconButton(
                                onClick = {
                                    selectedTypeForSourceChooser = "Video"
                                    showAttachmentMenu = false
                                },
                                modifier = Modifier
                                    .background(Color(0xFFE8F5E9), CircleShape)
                                    .border(1.dp, Color(0xFF4CAF50).copy(alpha = 0.2f), CircleShape)
                            ) {
                                Icon(Icons.Default.Videocam, contentDescription = "Video", tint = Color(0xFF4CAF50))
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(Translation.getString("video", currentLang).split(" ").first(), fontSize = 10.sp, fontWeight = FontWeight.Bold, color = BentoText)
                        }

                        // Audio
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            IconButton(
                                onClick = {
                                    selectedTypeForSourceChooser = "Audio"
                                    showAttachmentMenu = false
                                },
                                modifier = Modifier
                                    .background(Color(0xFFFFF8E1), CircleShape)
                                    .border(1.dp, BentoGold.copy(alpha = 0.2f), CircleShape)
                            ) {
                                Icon(Icons.Default.Mic, contentDescription = "Audio", tint = BentoGold)
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(Translation.getString("audio", currentLang).split(" ").first(), fontSize = 10.sp, fontWeight = FontWeight.Bold, color = BentoText)
                        }

                        // Document
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            IconButton(
                                onClick = {
                                    selectedTypeForSourceChooser = "Document"
                                    showAttachmentMenu = false
                                },
                                modifier = Modifier
                                    .background(Color(0xFFFFEBEE), CircleShape)
                                    .border(1.dp, Color(0xFFE53935).copy(alpha = 0.2f), CircleShape)
                            ) {
                                Icon(Icons.Default.Description, contentDescription = "Document", tint = Color(0xFFE53935))
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(Translation.getString("document", currentLang).split(" ").first(), fontSize = 10.sp, fontWeight = FontWeight.Bold, color = BentoText)
                        }
                    }

                    TextButton(onClick = { showAttachmentMenu = false }) {
                        Text(Translation.getString("cancel", currentLang), color = BentoOliveDark, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }

    // Source Chooser Dialog (Choose between real device picker & standard templates)
    if (selectedTypeForSourceChooser != null) {
        val mediaType = selectedTypeForSourceChooser!!
        Dialog(onDismissRequest = { selectedTypeForSourceChooser = null }) {
            Card(
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier.border(BorderStroke(1.dp, BentoBorder), RoundedCornerShape(24.dp)),
                colors = CardDefaults.cardColors(containerColor = BentoWhite)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = Translation.getString("select_file_source", currentLang) + " ($mediaType)",
                        fontWeight = FontWeight.Bold,
                        color = BentoText,
                        fontSize = 15.sp,
                        letterSpacing = (-0.3).sp
                    )

                    Button(
                        onClick = {
                            when (mediaType) {
                                "Photo" -> photoPicker.launch("image/*")
                                "Video" -> videoPicker.launch("video/*")
                                "Audio" -> audioPicker.launch("audio/*")
                                "Document" -> docPicker.launch("*/*")
                            }
                            selectedTypeForSourceChooser = null
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = BentoOliveDark),
                        modifier = Modifier.fillMaxWidth().testTag("source_device_button"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Folder, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                            Text(Translation.getString("pick_from_device", currentLang), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    OutlinedButton(
                        onClick = {
                            when (mediaType) {
                                "Photo" -> {
                                    uploadDetails = UploadDetails("Photo", "शिवार_पाणी_प्रकल्प_२०२६.jpg", "1.5 MB")
                                }
                                "Video" -> {
                                    uploadDetails = UploadDetails("Video", "ग्रामसभा_मार्गदर्शन_व्हिडीओ.mp4", "18.4 MB")
                                }
                                "Audio" -> {
                                    uploadDetails = UploadDetails("Audio", "सरपंच_भाषण_ऑडिओ.mp3", "4.2 MB")
                                }
                                "Document" -> {
                                    uploadDetails = UploadDetails("Document", "ग्रामपंचायत_निवडणूक_नियम_२०२६.pdf", "850 KB")
                                }
                            }
                            selectedTypeForSourceChooser = null
                        },
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = BentoOliveDark),
                        border = BorderStroke(1.dp, BentoOliveDark),
                        modifier = Modifier.fillMaxWidth().testTag("source_sample_button"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Star, contentDescription = null, tint = BentoOliveDark, modifier = Modifier.size(16.dp))
                            Text(Translation.getString("use_sample_file", currentLang), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    TextButton(onClick = { selectedTypeForSourceChooser = null }) {
                        Text(Translation.getString("cancel", currentLang), color = BentoOliveDark, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }

    // Render Chunked Upload Progress overlay
    if (uploadDetails != null) {
        ChunkedUploadProgressDialog(
            currentLang = currentLang,
            details = uploadDetails!!,
            onDismiss = { uploadDetails = null },
            onComplete = { type, name ->
                onAttachFile(type, name)
                uploadDetails = null
            }
        )
    }
}

// ==========================================
// MODAL DIALOG COMPOSABLES (ADMIN & ACTIONS)
// ==========================================

// Add Bill Modal
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddBillDialog(
    currentLang: AppLanguage,
    onDismiss: () -> Unit,
    onSave: (title: String, amount: Double, consId: String, bType: String, bDate: String, status: String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }
    var consId by remember { mutableStateOf("") }
    var billType by remember { mutableStateOf("Water") } // Water, Tax, Electricity
    val billDate = java.text.SimpleDateFormat("dd/MM/yyyy", java.util.Locale.getDefault()).format(java.util.Date())

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .border(BorderStroke(1.dp, BentoBorder), RoundedCornerShape(28.dp)),
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = BentoWhite),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = Translation.getString("add_bill_btn", currentLang),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = BentoOliveDark
                )

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text(Translation.getString("title", currentLang)) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("dialog_bill_title"),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = BentoOliveDark,
                        unfocusedBorderColor = BentoBorder
                    )
                )

                OutlinedTextField(
                    value = amount,
                    onValueChange = { amount = it },
                    label = { Text(Translation.getString("amount", currentLang)) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("dialog_bill_amount"),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = BentoOliveDark,
                        unfocusedBorderColor = BentoBorder
                    )
                )

                OutlinedTextField(
                    value = consId,
                    onValueChange = { consId = it },
                    label = { Text(Translation.getString("consumer_id", currentLang).split("/").first()) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("dialog_bill_consid"),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = BentoOliveDark,
                        unfocusedBorderColor = BentoBorder
                    )
                )

                // Bill Type Selector
                Text(Translation.getString("bill_type", currentLang), fontWeight = FontWeight.Bold, fontSize = 12.sp, color = BentoText)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("Water", "Tax", "Electricity").forEach { type ->
                        val label = when (type) {
                            "Water" -> Translation.getString("water_tax", currentLang).split(" ").first()
                            "Tax" -> Translation.getString("home_tax", currentLang).split(" ").first()
                            else -> Translation.getString("elec_tax", currentLang).split(" ").first()
                        }
                        FilterChip(
                            selected = billType == type,
                            onClick = { billType = type },
                            label = { Text(label) }
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDismiss) {
                        Text(Translation.getString("cancel", currentLang), color = BentoOliveDark, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            val amt = amount.toDoubleOrNull() ?: 0.0
                            if (title.isNotEmpty() && consId.isNotEmpty() && amt > 0.0) {
                                onSave(title, amt, consId, billType, billDate, "Unpaid")
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = BentoOliveDark),
                        modifier = Modifier.testTag("dialog_bill_save_button")
                    ) {
                        Text(Translation.getString("save", currentLang), color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

// Add News/Notice Modal
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddNewsDialog(
    currentLang: AppLanguage,
    onDismiss: () -> Unit,
    onSave: (title: String, desc: String, img: String?, type: String, meetingDate: String?, venue: String?, isOfficial: Boolean) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var desc by remember { mutableStateOf("") }
    var newsType by remember { mutableStateOf("News") } // News, Notice, Event
    var addBannerImg by remember { mutableStateOf(false) }

    // Notice-specific states
    var meetingDate by remember { mutableStateOf("") }
    var venue by remember { mutableStateOf("") }
    var isOfficial by remember { mutableStateOf(true) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .border(BorderStroke(1.dp, BentoBorder), RoundedCornerShape(28.dp)),
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = BentoWhite),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = Translation.getString("add_news_btn", currentLang),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = BentoOliveDark
                )

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text(Translation.getString("title", currentLang)) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("dialog_news_title"),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = BentoOliveDark,
                        unfocusedBorderColor = BentoBorder
                    )
                )

                OutlinedTextField(
                    value = desc,
                    onValueChange = { desc = it },
                    label = { Text(Translation.getString("desc", currentLang)) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(100.dp)
                        .testTag("dialog_news_desc"),
                    singleLine = false,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = BentoOliveDark,
                        unfocusedBorderColor = BentoBorder
                    )
                )

                // Notice / Event / News chips
                Text(Translation.getString("news_type", currentLang), fontWeight = FontWeight.Bold, fontSize = 12.sp, color = BentoText)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("News", "Notice", "Event").forEach { type ->
                        val label = when (type) {
                            "Notice" -> Translation.getString("news_type_notice", currentLang).split(" ").first()
                            "Event" -> Translation.getString("news_type_event", currentLang).split(" ").first()
                            else -> Translation.getString("news_type_news", currentLang).split(" ").first()
                        }
                        FilterChip(
                            selected = newsType == type,
                            onClick = { newsType = type },
                            label = { Text(label) }
                        )
                    }
                }

                // Notice-specific inputs when type is Notice
                if (newsType == "Notice") {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = BentoOliveLight.copy(alpha = 0.3f)),
                        border = BorderStroke(1.dp, BentoBorder),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "सूचना फलक तपशील (Notice Details)",
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                color = BentoOliveDark
                            )

                            OutlinedTextField(
                                value = meetingDate,
                                onValueChange = { meetingDate = it },
                                label = { Text(Translation.getString("meeting_date", currentLang)) },
                                placeholder = { Text("उदा. ०५/०७/२०२६ सकाळी १०:०० वा.") },
                                modifier = Modifier.fillMaxWidth().testTag("dialog_notice_meeting_date"),
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = BentoOliveDark,
                                    unfocusedBorderColor = BentoBorder
                                )
                            )

                            OutlinedTextField(
                                value = venue,
                                onValueChange = { venue = it },
                                label = { Text(Translation.getString("venue", currentLang)) },
                                placeholder = { Text("उदा. ग्रामपंचायत कार्यालय") },
                                modifier = Modifier.fillMaxWidth().testTag("dialog_notice_venue"),
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = BentoOliveDark,
                                    unfocusedBorderColor = BentoBorder
                                )
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Checkbox(
                                    checked = isOfficial,
                                    onCheckedChange = { isOfficial = it },
                                    colors = CheckboxDefaults.colors(checkedColor = BentoOliveDark)
                                )
                                Text("ग्रामपंचायत अधिकृत शिक्का जोडा (Official GP Notice)", fontSize = 11.sp, color = BentoText)
                            }
                        }
                    }
                }

                // Attach banner image toggle
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Checkbox(
                        checked = addBannerImg,
                        onCheckedChange = { addBannerImg = it },
                        colors = CheckboxDefaults.colors(checkedColor = BentoOliveDark)
                    )
                    Text("गावचे छायाचित्र जोडा (Attach Village Photo)", fontSize = 12.sp, color = BentoText)
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDismiss) {
                        Text(Translation.getString("cancel", currentLang), color = BentoOliveDark, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            if (title.isNotEmpty() && desc.isNotEmpty()) {
                                val img = if (addBannerImg) "img_village_banner_1783011099055" else null
                                onSave(
                                    title,
                                    desc,
                                    img,
                                    newsType,
                                    if (newsType == "Notice" && meetingDate.isNotEmpty()) meetingDate else null,
                                    if (newsType == "Notice" && venue.isNotEmpty()) venue else null,
                                    if (newsType == "Notice") isOfficial else false
                                )
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = BentoOliveDark),
                        modifier = Modifier.testTag("dialog_news_save_button")
                    ) {
                        Text(Translation.getString("save", currentLang), color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

// Add Photo Modal
@Composable
fun AddPhotoDialog(
    currentLang: AppLanguage,
    onDismiss: () -> Unit,
    onSave: (title: String, desc: String, img: String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var desc by remember { mutableStateOf("") }
    var selectedImgPreset by remember { mutableStateOf("img_village_banner_1783011099055") }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .border(BorderStroke(1.dp, BentoBorder), RoundedCornerShape(28.dp)),
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = BentoWhite),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = Translation.getString("upload_to_gallery", currentLang),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = BentoOliveDark
                )

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text(Translation.getString("title", currentLang)) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("dialog_photo_title"),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = BentoOliveDark,
                        unfocusedBorderColor = BentoBorder
                    )
                )

                OutlinedTextField(
                    value = desc,
                    onValueChange = { desc = it },
                    label = { Text(Translation.getString("desc", currentLang)) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("dialog_photo_desc"),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = BentoOliveDark,
                        unfocusedBorderColor = BentoBorder
                    )
                )

                // Photo presets
                Text("प्रतिमा निवडा (Choose Image Asset)", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = BentoText)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Image(
                            painter = painterResource(id = R.drawable.img_village_banner_1783011099055),
                            contentDescription = "Option 1",
                            modifier = Modifier
                                .size(50.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .border(
                                    2.dp,
                                    if (selectedImgPreset == "img_village_banner_1783011099055") BentoOliveDark else Color.Transparent,
                                    RoundedCornerShape(8.dp)
                                )
                                .clickable { selectedImgPreset = "img_village_banner_1783011099055" },
                            contentScale = ContentScale.Crop
                        )
                        Text("गाव देखावा", fontSize = 9.sp, color = BentoText)
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Image(
                            painter = painterResource(id = R.drawable.img_app_icon_1783011081221),
                            contentDescription = "Option 2",
                            modifier = Modifier
                                .size(50.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .border(
                                    2.dp,
                                    if (selectedImgPreset == "img_app_icon_1783011081221") BentoOliveDark else Color.Transparent,
                                    RoundedCornerShape(8.dp)
                                )
                                .clickable { selectedImgPreset = "img_app_icon_1783011081221" },
                            contentScale = ContentScale.Crop
                        )
                        Text("गाव चिन्ह", fontSize = 9.sp, color = BentoText)
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDismiss) {
                        Text(Translation.getString("cancel", currentLang), color = BentoOliveDark, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            if (title.isNotEmpty() && desc.isNotEmpty()) {
                                onSave(title, desc, selectedImgPreset)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = BentoOliveDark),
                        modifier = Modifier.testTag("dialog_photo_save_button")
                    ) {
                        Text(Translation.getString("save", currentLang), color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

// Create Chat Group Modal
@Composable
fun CreateGroupDialog(
    currentLang: AppLanguage,
    onDismiss: () -> Unit,
    onSave: (groupName: String) -> Unit
) {
    var groupName by remember { mutableStateOf("") }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .border(BorderStroke(1.dp, BentoBorder), RoundedCornerShape(28.dp)),
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = BentoWhite),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = Translation.getString("create_group", currentLang),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = BentoOliveDark
                )

                OutlinedTextField(
                    value = groupName,
                    onValueChange = { groupName = it },
                    label = { Text(Translation.getString("group_name", currentLang)) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("dialog_group_name"),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = BentoOliveDark,
                        unfocusedBorderColor = BentoBorder
                    )
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDismiss) {
                        Text(Translation.getString("cancel", currentLang), color = BentoOliveDark, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            if (groupName.isNotEmpty()) {
                                onSave(groupName)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = BentoOliveDark),
                        modifier = Modifier.testTag("dialog_group_save_button")
                    ) {
                        Text(Translation.getString("save", currentLang), color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

// Fullscreen Image dialog
@Composable
fun FullscreenImageDialog(
    item: VillageNewsOrEvent,
    onDismiss: () -> Unit,
    onDownloadClick: (String, String, String) -> Unit
) {
    val imgRes = if (item.imageUrl == "img_app_icon_1783011081221") {
        R.drawable.img_app_icon_1783011081221
    } else {
        R.drawable.img_village_banner_1783011099055
    }

    Dialog(onDismissRequest = onDismiss) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.9f))
                .clickable { onDismiss() }
        ) {
            Column(
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Image(
                    painter = painterResource(id = imgRes),
                    contentDescription = item.title,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9f)
                        .clip(RoundedCornerShape(8.dp)),
                    contentScale = ContentScale.Fit
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = item.title,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = item.description,
                    color = Color.White.copy(alpha = 0.8f),
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(24.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onDismiss,
                        colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.2f))
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.White)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("बंद करा (Close)", color = Color.White)
                    }

                    Button(
                        onClick = {
                            val fileName = item.title.trim().replace(" ", "_") + ".jpg"
                            onDownloadClick("Photo", fileName, "1.8 MB")
                            onDismiss()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = BentoOliveDark)
                    ) {
                        Icon(Icons.Default.Download, contentDescription = "Download Image", tint = Color.White)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("डाऊनलोड (Download)", color = Color.White)
                    }
                }
            }
        }
    }
}

// UPI Payment dialog (Module 2 view/pay requirement)
@Composable
fun PayBillDialog(
    bill: GrampanchayatBill,
    currentLang: AppLanguage,
    onDismiss: () -> Unit,
    onPaymentComplete: () -> Unit
) {
    var step by remember { mutableIntStateOf(1) } // 1: QR/UPI info, 2: Success simulation

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(28.dp),
            modifier = Modifier.border(BorderStroke(1.dp, BentoBorder), RoundedCornerShape(28.dp)),
            colors = CardDefaults.cardColors(containerColor = BentoWhite),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                if (step == 1) {
                    Text(
                        text = "ग्रामपंचायत डिजिटल कर भरणा (Digital GP Pay)",
                        fontWeight = FontWeight.Bold,
                        color = BentoOliveDark,
                        fontSize = 16.sp
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    // Bill Summary
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(BentoCardBg)
                            .border(BorderStroke(1.dp, BentoBorder), RoundedCornerShape(16.dp))
                            .padding(14.dp)
                    ) {
                        Column {
                            Text(bill.title, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = BentoText)
                            Text("ग्राहक क्र: ${bill.consumerId}", fontSize = 11.sp, color = BentoText.copy(alpha = 0.6f))
                            Divider(color = BentoBorder.copy(alpha = 0.4f), modifier = Modifier.padding(vertical = 6.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("एकूण रक्कम (Total Due):", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = BentoText)
                                Text("₹${bill.amount}", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = BentoOliveDark)
                            }
                        }
                    }

                    // Simulated Payment Details
                    Text("स्कॅन करा किंवा युपीआय (UPI) द्वारे पैसे भरा:", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = BentoText)

                    // Fake QR code using graphic Box
                    Box(
                        modifier = Modifier
                            .size(140.dp)
                            .border(1.dp, BentoBorder, RoundedCornerShape(16.dp))
                            .background(Color.White)
                            .padding(8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.QrCode2, contentDescription = "QR Code", modifier = Modifier.size(100.dp), tint = Color.Black)
                            Text("GP-PAY-UPI@OKAXIS", fontSize = 8.sp, color = Color.DarkGray, fontWeight = FontWeight.Bold)
                        }
                    }

                    Text("भीम युपीआय (BHIM UPI), गुगल पे, phonepe द्वारे सुरक्षित व्यवहार", fontSize = 9.sp, color = BentoText.copy(alpha = 0.5f))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(onClick = onDismiss) {
                            Text(Translation.getString("cancel", currentLang), color = BentoOliveDark, fontWeight = FontWeight.Bold)
                        }
                        Button(
                            onClick = { step = 2 },
                            colors = ButtonDefaults.buttonColors(containerColor = BentoOliveDark),
                            modifier = Modifier.testTag("complete_payment_sim")
                        ) {
                            Text("पेमेंट पूर्ण झाले (Complete Pay)", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                } else {
                    // Step 2: Payment Success Animation Simulation
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = "Success",
                        tint = Color(0xFF2E7D32),
                        modifier = Modifier.size(72.dp)
                    )

                    Text(
                        text = Translation.getString("bill_paid_success", currentLang),
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = Color(0xFF2E7D32),
                        textAlign = TextAlign.Center
                    )

                    Text(
                        text = "बिलाचा भरणा यशस्वी झाला असून कर जमा केल्याची पावती तुमच्या खात्यात जमा झाली आहे.",
                        fontSize = 11.sp,
                        color = BentoText.copy(alpha = 0.7f),
                        textAlign = TextAlign.Center
                    )

                    Button(
                        onClick = onPaymentComplete,
                        colors = ButtonDefaults.buttonColors(containerColor = BentoOliveDark),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("payment_success_done")
                    ) {
                        Text("धन्यवाद (Close)", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

// Universal Scoped Storage Downloader Helper
fun saveFileToPublicDirectory(context: android.content.Context, fileName: String, fileType: String): Boolean {
    val resolver = context.contentResolver
    val mimeType = when (fileType) {
        "Photo" -> "image/jpeg"
        "Video" -> "video/mp4"
        "Audio" -> "audio/mpeg"
        "Document" -> "application/pdf"
        "Bill" -> "application/pdf"
        else -> "application/octet-stream"
    }
    val directory = if (fileType == "Photo") {
        Environment.DIRECTORY_PICTURES + "/AmdiAmcheGaon"
    } else {
        Environment.DIRECTORY_DOWNLOADS + "/AmdiAmcheGaon"
    }
    
    if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q) {
        val collectionUri = if (fileType == "Photo") {
            MediaStore.Images.Media.EXTERNAL_CONTENT_URI
        } else {
            MediaStore.Downloads.EXTERNAL_CONTENT_URI
        }

        try {
            val contentValues = ContentValues().apply {
                put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
                put(MediaStore.MediaColumns.MIME_TYPE, mimeType)
                put(MediaStore.MediaColumns.RELATIVE_PATH, directory)
            }
            val uri = resolver.insert(collectionUri, contentValues)
            if (uri != null) {
                resolver.openOutputStream(uri)?.use { outputStream ->
                    val sampleContent = "आमडी आमचे गाव (Amdi Amche Gaon)\n" +
                            "---------------------------------------\n" +
                            "ऑनलाईन क्लाउडवरून सुरक्षितपणे डाऊनलोड केलेला डेटा (Offline Saved File)\n" +
                            "फाईलचे नाव (File Name): $fileName\n" +
                            "प्रकार (Type): $fileType\n" +
                            "साठवण्याची जागा (Storage Folder): Internal Storage/Downloads/AmdiAmcheGaon\n" +
                            "गावाचे नाव: आमडी, महाराष्ट्र"
                    outputStream.write(sampleContent.toByteArray())
                    return true
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    } else {
        @Suppress("DEPRECATION")
        val baseDir = Environment.getExternalStoragePublicDirectory(
            if (fileType == "Photo") Environment.DIRECTORY_PICTURES else Environment.DIRECTORY_DOWNLOADS
        )
        val dir = java.io.File(baseDir, "AmdiAmcheGaon")
        if (!dir.exists()) {
            dir.mkdirs()
        }
        val file = java.io.File(dir, fileName)
        try {
            file.outputStream().use { fos ->
                val sampleContent = "आमडी आमचे गाव (Amdi Amche Gaon)\n" +
                        "---------------------------------------\n" +
                        "ऑनलाईन क्लाउडवरून सुरक्षितपणे डाऊनलोड केलेला डेटा (Offline Saved File)\n" +
                        "फाईलचे नाव (File Name): $fileName\n" +
                        "प्रकार (Type): $fileType\n" +
                        "साठवण्याची जागा (Storage Folder): Internal Storage/Downloads/AmdiAmcheGaon\n" +
                        "गावाचे नाव: आमडी, महाराष्ट्र"
                fos.write(sampleContent.toByteArray())
            }
            return true
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
    return false
}

// Universal Chunked Download Progress Dialog Composable
@Composable
fun ChunkedDownloadProgressDialog(
    currentLang: AppLanguage,
    details: DownloadState,
    onDismiss: () -> Unit,
    onComplete: (String, String) -> Unit
) {
    var chunkIndex by remember { mutableIntStateOf(1) }
    val totalChunks = 5
    var downloadProgress by remember { mutableFloatStateOf(0f) }
    var currentStatus by remember { mutableStateOf("Connecting to Amdi Village Cloud Server...") }

    LaunchedEffect(Unit) {
        currentStatus = "Connecting to Amdi Village Cloud Server..."
        kotlinx.coroutines.delay(600)
        
        chunkIndex = 1
        downloadProgress = 0.2f
        currentStatus = "Downloading chunk 1 of $totalChunks (${(downloadProgress * 100).toInt()}%)"
        kotlinx.coroutines.delay(800)

        chunkIndex = 2
        downloadProgress = 0.4f
        currentStatus = "Downloading chunk 2 of $totalChunks (${(downloadProgress * 100).toInt()}%)"
        kotlinx.coroutines.delay(800)

        chunkIndex = 3
        downloadProgress = 0.6f
        currentStatus = "Downloading chunk 3 of $totalChunks (${(downloadProgress * 100).toInt()}%)"
        kotlinx.coroutines.delay(800)

        chunkIndex = 4
        downloadProgress = 0.8f
        currentStatus = "Downloading chunk 4 of $totalChunks (${(downloadProgress * 100).toInt()}%)"
        kotlinx.coroutines.delay(800)

        chunkIndex = 5
        downloadProgress = 1.0f
        currentStatus = "Downloading chunk 5 of $totalChunks (${(downloadProgress * 100).toInt()}%)"
        kotlinx.coroutines.delay(700)

        currentStatus = Translation.getString("saving_file", currentLang)
        kotlinx.coroutines.delay(600)

        onComplete(details.type, details.name)
    }

    Dialog(onDismissRequest = {}) {
        Card(
            shape = RoundedCornerShape(28.dp),
            modifier = Modifier.border(BorderStroke(1.dp, BentoBorder), RoundedCornerShape(28.dp)),
            colors = CardDefaults.cardColors(containerColor = BentoWhite),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(24.dp)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .background(BentoOliveLight, CircleShape)
                        .border(1.dp, BentoBorder, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.CloudDownload,
                        contentDescription = "Downloading",
                        tint = BentoOliveDark,
                        modifier = Modifier.size(32.dp)
                    )
                }

                Text(
                    text = Translation.getString("downloading_file", currentLang),
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = BentoText,
                    textAlign = TextAlign.Center
                )

                Text(
                    text = "${details.name} (${details.sizeStr})",
                    fontSize = 12.sp,
                    color = BentoText.copy(alpha = 0.6f),
                    textAlign = TextAlign.Center,
                    fontWeight = FontWeight.Medium
                )

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    LinearProgressIndicator(
                        progress = { downloadProgress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(5.dp)),
                        color = BentoOliveDark,
                        trackColor = BentoOliveLight
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Chunk $chunkIndex/$totalChunks",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = BentoOliveDark
                        )
                        Text(
                            text = "${(downloadProgress * 100).toInt()}%",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = BentoOliveDark
                        )
                    }
                }

                Text(
                    text = currentStatus,
                    style = MaterialTheme.typography.bodySmall,
                    color = BentoText.copy(alpha = 0.8f),
                    textAlign = TextAlign.Center,
                    fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
                )
            }
        }
    }
}

@Composable
fun ChangePasswordDialog(
    currentLang: AppLanguage,
    onDismiss: () -> Unit,
    onSave: (newPassword: String) -> Unit
) {
    var newPassword by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .border(BorderStroke(1.dp, BentoBorder), RoundedCornerShape(28.dp)),
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = BentoWhite),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = Translation.getString("change_password", currentLang),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = BentoText
                )

                OutlinedTextField(
                    value = newPassword,
                    onValueChange = { newPassword = it },
                    label = { Text(Translation.getString("new_password_label", currentLang)) },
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
                        .testTag("dialog_new_password_input"),
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = BentoOliveDark,
                        unfocusedBorderColor = BentoBorder
                    ),
                    singleLine = true
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.End)
                ) {
                    TextButton(
                        onClick = onDismiss,
                        colors = ButtonDefaults.textButtonColors(contentColor = BentoText),
                        modifier = Modifier.testTag("dialog_change_password_cancel_button")
                    ) {
                        Text(Translation.getString("cancel", currentLang), fontWeight = FontWeight.Bold)
                    }

                    Button(
                        onClick = {
                            onSave(newPassword)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = BentoOliveDark),
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier.testTag("dialog_change_password_save_button")
                    ) {
                        Text(Translation.getString("save", currentLang), color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

// ==========================================
// COMPOSABLE: TAB 5 - Superadmin Control Panel
// ==========================================
@Composable
fun SuperadminTab(
    viewModel: VillageViewModel,
    currentLang: AppLanguage
) {
    val users by viewModel.users.collectAsStateWithLifecycle()
    val context = LocalContext.current

    val pendingAdmins = users.filter { it.role == "Admin" && !it.isApproved }
    val otherUsers = users.filter { !(it.role == "Admin" && !it.isApproved) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Section 1: Pending Admin Accounts
        item {
            Text(
                text = Translation.getString("pending_admins", currentLang),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = BentoText
            )
        }

        if (pendingAdmins.isEmpty()) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp)
                        .border(BorderStroke(1.dp, BentoBorder.copy(alpha = 0.5f)), RoundedCornerShape(20.dp)),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = BentoCardBg.copy(alpha = 0.5f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircleOutline,
                            contentDescription = "No pending approvals",
                            tint = BentoAlertGreen,
                            modifier = Modifier.size(48.dp)
                        )
                        Text(
                            text = if (currentLang == AppLanguage.MARATHI) "सर्व ॲडमिन मंजूर आहेत! नवीन प्रलंबित विनंती नाही." 
                                   else if (currentLang == AppLanguage.HINDI) "सभी एडमिन स्वीकृत हैं! कोई लंबित अनुरोध नहीं।" 
                                   else "All admins approved! No pending requests.",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            color = BentoText.copy(alpha = 0.7f),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        } else {
            items(pendingAdmins) { user ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(BorderStroke(1.dp, BentoBorder), RoundedCornerShape(20.dp))
                        .testTag("pending_admin_card_${user.phoneNumber}"),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = BentoWhite)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = user.fullName,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = BentoText
                                )
                                Text(
                                    text = "📞 ${user.phoneNumber}",
                                    fontSize = 12.sp,
                                    color = BentoText.copy(alpha = 0.6f)
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(BentoAlertRedBg)
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = if (currentLang == AppLanguage.MARATHI) "अमंजूर ⏳" else "Pending ⏳",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = BentoAlertRed
                                )
                            }
                        }

                        Divider(color = BentoBorder.copy(alpha = 0.5f))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.End)
                        ) {
                            Button(
                                onClick = {
                                    viewModel.toggleUserApproval(user.phoneNumber) { success ->
                                        if (success) {
                                            Toast.makeText(context, if (currentLang == AppLanguage.MARATHI) "ॲडमिन मंजूर केला! ✅" else "Admin Approved! ✅", Toast.LENGTH_SHORT).show()
                                        }
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = BentoOliveDark),
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier
                                    .height(36.dp)
                                    .testTag("approve_btn_${user.phoneNumber}"),
                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 0.dp)
                            ) {
                                Icon(Icons.Default.Check, contentDescription = "Approve", tint = Color.White, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(Translation.getString("approve_btn", currentLang), color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        // Section 2: Other Registered Users
        item {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = Translation.getString("all_users_title", currentLang),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = BentoText
            )
        }

        if (otherUsers.isEmpty()) {
            item {
                Text(
                    text = "No users found",
                    fontSize = 13.sp,
                    color = BentoText.copy(alpha = 0.5f)
                )
            }
        } else {
            items(otherUsers) { user ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(BorderStroke(1.dp, BentoBorder.copy(alpha = 0.5f)), RoundedCornerShape(16.dp)),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = BentoCardBg.copy(alpha = 0.3f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = user.fullName,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = BentoText
                            )
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "📞 ${user.phoneNumber}",
                                    fontSize = 11.sp,
                                    color = BentoText.copy(alpha = 0.6f)
                                )
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(BentoOliveLight)
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = user.role,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = BentoOliveDark
                                    )
                                }
                            }
                        }

                        // Toggle status button for registered Admins to Block/Unapprove them
                        if (user.role == "Admin") {
                            TextButton(
                                onClick = {
                                    viewModel.toggleUserApproval(user.phoneNumber) { success ->
                                        if (success) {
                                            Toast.makeText(context, if (currentLang == AppLanguage.MARATHI) "ॲडमिन स्थिती बदलली! 🔄" else "Admin status updated! 🔄", Toast.LENGTH_SHORT).show()
                                        }
                                    }
                                },
                                modifier = Modifier.testTag("toggle_approval_${user.phoneNumber}")
                            ) {
                                Text(
                                    text = if (user.isApproved) Translation.getString("block_btn", currentLang) else Translation.getString("approve_btn", currentLang),
                                    color = if (user.isApproved) BentoAlertRed else BentoOliveDark,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// COMPOSABLE: SHEET RECORDS INTERACTIVE LIST VIEW
// ==========================================
@Composable
fun SheetRecordsView(
    viewModel: VillageViewModel,
    currentLang: AppLanguage,
    currentRole: String
) {
    val sheetRecords by viewModel.filteredSheetRecords.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    
    val context = LocalContext.current
    
    var importModeIsUrl by remember { mutableStateOf(true) } // true = Google Sheet Link, false = CSV Text
    var sheetInputUrl by remember { mutableStateOf("") }
    var csvInputText by remember { mutableStateOf("") }
    var isImporting by remember { mutableStateOf(false) }

    // Filtered sheet records based on search
    val filteredRecords = if (searchQuery.trim().isEmpty()) {
        sheetRecords
    } else {
        sheetRecords.filter {
            it.fullName.contains(searchQuery, ignoreCase = true) ||
            it.title.contains(searchQuery, ignoreCase = true) ||
            it.citizenPhone.contains(searchQuery, ignoreCase = true) ||
            it.extraDetails.contains(searchQuery, ignoreCase = true)
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. Admin/Superadmin Import Panel
        if (currentRole == "Admin" || currentRole == "Superadmin") {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(BorderStroke(1.dp, BentoBorder), RoundedCornerShape(20.dp)),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = BentoWhite)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = Translation.getString("excel_import_title", currentLang),
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = BentoText
                        )
                        
                        // Switch between URL and CSV text mode
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(BentoCardBg)
                                .padding(2.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (importModeIsUrl) BentoOliveDark else Color.Transparent)
                                    .clickable { importModeIsUrl = true }
                                    .padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (currentLang == AppLanguage.MARATHI) "गुगल शीट लिंक" else if (currentLang == AppLanguage.HINDI) "गूगल शीट लिंक" else "Google Sheet Link",
                                    color = if (importModeIsUrl) Color.White else BentoText.copy(alpha = 0.7f),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (!importModeIsUrl) BentoOliveDark else Color.Transparent)
                                    .clickable { importModeIsUrl = false }
                                    .padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (currentLang == AppLanguage.MARATHI) "थेट CSV मजकूर" else if (currentLang == AppLanguage.HINDI) "सीधे CSV टेक्स्ट" else "Raw CSV Text",
                                    color = if (!importModeIsUrl) Color.White else BentoText.copy(alpha = 0.7f),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp
                                )
                            }
                        }

                        if (importModeIsUrl) {
                            // Google Sheet URL Input
                            OutlinedTextField(
                                value = sheetInputUrl,
                                onValueChange = { sheetInputUrl = it },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("google_sheet_url_input"),
                                placeholder = { Text(Translation.getString("pasted_link_placeholder", currentLang)) },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                textStyle = TextStyle(fontSize = 13.sp)
                            )
                        } else {
                            // Raw CSV Text Input
                            OutlinedTextField(
                                value = csvInputText,
                                onValueChange = { csvInputText = it },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(100.dp)
                                    .testTag("csv_text_input"),
                                placeholder = { Text(Translation.getString("csv_import_placeholder", currentLang)) },
                                maxLines = 5,
                                shape = RoundedCornerShape(14.dp),
                                textStyle = TextStyle(fontSize = 12.sp)
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            // Clear Button
                            Button(
                                onClick = {
                                    viewModel.clearAllSheetRecords {
                                        Toast.makeText(context, if (currentLang == AppLanguage.MARATHI) "डेटा साफ केला! 🧹" else "Data Cleared! 🧹", Toast.LENGTH_SHORT).show()
                                    }
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("clear_sheet_records_btn"),
                                colors = ButtonDefaults.buttonColors(containerColor = BentoAlertRedBg),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Text(
                                    text = Translation.getString("clear_data_btn", currentLang),
                                    color = BentoAlertRed,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                            }

                            // Import Button
                            Button(
                                onClick = {
                                    val input = if (importModeIsUrl) sheetInputUrl else csvInputText
                                    if (input.isBlank()) {
                                        Toast.makeText(context, if (currentLang == AppLanguage.MARATHI) "कृपया इनपुट भरा!" else "Please fill input!", Toast.LENGTH_SHORT).show()
                                        return@Button
                                    }
                                    isImporting = true
                                    viewModel.importDataFromSheet(importModeIsUrl, input) { success, msg ->
                                        isImporting = false
                                        Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                                        if (success) {
                                            sheetInputUrl = ""
                                            csvInputText = ""
                                        }
                                    }
                                },
                                modifier = Modifier
                                    .weight(1.2f)
                                    .testTag("import_sheet_records_btn"),
                                colors = ButtonDefaults.buttonColors(containerColor = BentoOliveDark),
                                shape = RoundedCornerShape(14.dp),
                                enabled = !isImporting
                            ) {
                                Text(
                                    text = if (isImporting) "Wait..." else Translation.getString("import_btn", currentLang),
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                            }
                        }
                        
                        // Help Info for Admin
                        Text(
                            text = if (currentLang == AppLanguage.MARATHI) 
                                   "💡 टीप: शीटच्या पहिल्या ओळीत 'संपर्क/मोबाईल/Phone', 'नाव/Name', 'तपशील/Title', 'रक्कम/Amount' अशा शीर्षकांची खात्री करा जेणेकरून डेटा अचूक मॅप होईल."
                                   else "💡 Note: Ensure first row has columns like 'Phone', 'Name', 'Title', 'Amount', 'Due Date' for accurate field mapping.",
                            fontSize = 10.sp,
                            color = BentoText.copy(alpha = 0.5f)
                        )
                    }
                }
            }
        } else {
            // 2. Villager Personal Profile Card
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(BorderStroke(1.dp, BentoOliveLight), RoundedCornerShape(20.dp)),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = BentoOliveLight.copy(alpha = 0.4f))
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = if (currentLang == AppLanguage.MARATHI) "🔒 माझी सुरक्षित प्रोफाईल (Strict Privacy View)" else "🔒 My Secure Profile (Strict Privacy View)",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = BentoOliveDark
                        )
                        Text(
                            text = "${currentUser?.fullName ?: "Resident"} (📞 ${currentUser?.phoneNumber ?: ""})",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = BentoText
                        )
                        Text(
                            text = if (currentLang == AppLanguage.MARATHI) "फक्त तुमच्या मोबाईल नंबरशी जोडलेला डेटा येथे सुरक्षितपणे प्रदर्शित केला जात आहे." else "Only data rows matching your registered mobile number are shown here.",
                            fontSize = 10.sp,
                            color = BentoText.copy(alpha = 0.6f)
                        )
                    }
                }
            }
        }

        // List Header or Title
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (currentLang == AppLanguage.MARATHI) "आयात केलेले कर व बिले (${filteredRecords.size})" else "Sheet Bills List (${filteredRecords.size})",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = BentoText
                )
            }
        }

        // Records List
        if (filteredRecords.isEmpty()) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(BorderStroke(1.dp, BentoBorder.copy(alpha = 0.5f)), RoundedCornerShape(16.dp)),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = BentoCardBg.copy(alpha = 0.3f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.Feed, contentDescription = "No Records", modifier = Modifier.size(48.dp), tint = BentoBorder)
                        Text(
                            text = Translation.getString("no_records_found", currentLang),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = BentoText.copy(alpha = 0.5f),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        } else {
            items(filteredRecords) { record ->
                SheetRecordCard(
                    record = record,
                    currentLang = currentLang,
                    currentRole = currentRole,
                    onDownloadClick = {
                        val fileName = "TaxRecord_${record.fullName.replace(" ", "_")}_${record.id}.pdf"
                        viewModel.triggerDownload("Tax Record", fileName, "320 KB")
                    }
                )
            }
        }

        item { Spacer(modifier = Modifier.height(100.dp)) }
    }
}

@Composable
fun SheetRecordCard(
    record: SheetRecord,
    currentLang: AppLanguage,
    currentRole: String,
    onDownloadClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(BorderStroke(1.dp, BentoBorder), RoundedCornerShape(20.dp))
            .testTag("sheet_record_${record.id}"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = BentoWhite)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Card Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = record.title,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = BentoText
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "📞 ${record.citizenPhone}",
                            fontSize = 11.sp,
                            color = BentoText.copy(alpha = 0.6f)
                        )
                        if (currentRole == "Admin" || currentRole == "Superadmin") {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(BentoOliveLight)
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "Admin View",
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = BentoOliveDark
                                )
                            }
                        }
                    }
                }

                // Status chip
                val isPaid = record.status.lowercase().contains("paid") || record.status.contains("भरले") || record.status.contains("yes")
                val statusBg = if (isPaid) BentoAlertGreenBg else BentoAlertRedBg
                val statusText = if (isPaid) BentoAlertGreen else BentoAlertRed
                
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(statusBg)
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = if (isPaid) {
                            if (currentLang == AppLanguage.MARATHI) "भरले ✅" else "Paid ✅"
                        } else {
                            if (currentLang == AppLanguage.MARATHI) "थकीत ⏳" else "Unpaid ⏳"
                        },
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = statusText
                    )
                }
            }

            Divider(color = BentoBorder.copy(alpha = 0.5f))

            // Body Fields in structured Bento grid style
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                // Citizen Name
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = Translation.getString("owner_name", currentLang),
                        fontSize = 12.sp,
                        color = BentoText.copy(alpha = 0.6f)
                    )
                    Text(
                        text = record.fullName,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = BentoText
                    )
                }

                // Amount
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = Translation.getString("amount_rs", currentLang),
                        fontSize = 12.sp,
                        color = BentoText.copy(alpha = 0.6f)
                    )
                    Text(
                        text = "₹ ${record.amount}",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = BentoOliveDark
                    )
                }

                // Due date
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = Translation.getString("due_date", currentLang),
                        fontSize = 12.sp,
                        color = BentoText.copy(alpha = 0.6f)
                    )
                    Text(
                        text = record.dueDate,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = BentoText
                    )
                }

                // Extra Custom details (if any)
                if (record.extraDetails.isNotBlank()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(BentoCardBg.copy(alpha = 0.5f))
                            .padding(8.dp)
                    ) {
                        Text(
                            text = Translation.getString("extra_info", currentLang),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = BentoText.copy(alpha = 0.5f)
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = record.extraDetails,
                            fontSize = 11.sp,
                            color = BentoText.copy(alpha = 0.7f),
                            lineHeight = 14.sp
                        )
                    }
                }
            }

            // Actions row (Download PDF button!)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                IconButton(
                    onClick = onDownloadClick,
                    modifier = Modifier
                        .size(36.dp)
                        .background(BentoOliveLight, RoundedCornerShape(10.dp))
                ) {
                    Icon(
                        imageVector = Icons.Default.Download,
                        contentDescription = "Download Receipt",
                        tint = BentoOliveDark,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

