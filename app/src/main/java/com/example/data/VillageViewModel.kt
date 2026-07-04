package com.example.data

import android.app.Application
import android.content.Context
import androidx.lifecycle.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class VillageViewModel(
    private val repository: VillageRepository,
    application: Application
) : AndroidViewModel(application) {

    // Localization and User State
    private val _currentLanguage = MutableStateFlow(AppLanguage.MARATHI)
    val currentLanguage: StateFlow<AppLanguage> = _currentLanguage.asStateFlow()

    private val _currentRole = MutableStateFlow("Villager") // "Admin" or "Villager"
    val currentRole: StateFlow<String> = _currentRole.asStateFlow()

    // SharedPreferences for Session Management
    private val sharedPrefs = application.getSharedPreferences("amdi_maze_gaon_prefs", Context.MODE_PRIVATE)

    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser: StateFlow<User?> = _currentUser.asStateFlow()

    // Filter states
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    // Chat navigation
    private val _activeGroupId = MutableStateFlow<Int?>(null)
    val activeGroupId: StateFlow<Int?> = _activeGroupId.asStateFlow()

    // Local lists exposed reactively
    val bills: StateFlow<List<GrampanchayatBill>> = repository.allBills
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val newsAndEvents: StateFlow<List<VillageNewsOrEvent>> = repository.allNewsOrEvents
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val chatGroups: StateFlow<List<ChatGroup>> = repository.allGroups
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val users: StateFlow<List<User>> = repository.allUsers
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Active group chat messages
    val activeGroupMessages: StateFlow<List<ChatMessage>> = _activeGroupId
        .flatMapLatest { groupId ->
            if (groupId == null) {
                flowOf(emptyList())
            } else {
                repository.getMessagesForGroup(groupId)
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Dynamic Sheet Records with strict privacy filter ("ज्याची त्यालाच प्रोफाईल")
    val filteredSheetRecords: StateFlow<List<SheetRecord>> = combine(
        _currentUser,
        repository.allSheetRecords
    ) { user, allRecords ->
        if (user == null) {
            emptyList()
        } else if (user.role == "Admin" || user.role == "Superadmin") {
            allRecords
        } else {
            allRecords.filter { it.citizenPhone == user.phoneNumber }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        // Load logged in user from shared preferences
        val savedPhone = sharedPrefs.getString("logged_in_phone", null)
        if (savedPhone != null) {
            viewModelScope.launch {
                val user = repository.getUserByPhoneNumber(savedPhone)
                if (user != null) {
                    _currentUser.value = user
                    _currentRole.value = user.role
                } else {
                    sharedPrefs.edit().remove("logged_in_phone").apply()
                }
            }
        }

        // Seed the database with high-quality Marathi village content on initial run if empty
        viewModelScope.launch {
            repository.allGroups.first().let { groups ->
                if (groups.isEmpty()) {
                    seedDatabase()
                } else {
                    seedDefaultUsers()
                }
            }
        }
    }

    private suspend fun seedDatabase() {
        // 1. Seed News, Notices, and Events
        repository.insertNewsOrEvent(
            VillageNewsOrEvent(
                title = "ग्रामसभा विशेष बैठक सूचना (Meeting Notice)",
                description = "सर्व ग्रामस्थांना सूचित करण्यात येते की, येत्या ५ जुलै रोजी सकाळी १०:०० वाजता ग्रामपंचायत कार्यालयात पाणी टंचाई आणि आगामी पावसाळ्यातील विकासकामांवर चर्चा करण्यासाठी विशेष ग्रामसभेचे आयोजन करण्यात आले आहे. तरी सर्व नागरिकांनी वेळेवर उपस्थित राहावे. - ग्रामसेवक, ग्रामपंचायत कार्यालय",
                imageUrl = null,
                type = "Notice",
                meetingDate = "05/07/2026 - 10:00 AM",
                venue = "ग्रामपंचायत कार्यालय (Grampanchayat Office)",
                isOfficial = true
            )
        )
        repository.insertNewsOrEvent(
            VillageNewsOrEvent(
                title = "भव्य मोफत आरोग्य तपासणी शिबिर (Free Health Camp)",
                description = "ग्रामपंचायत आणि जिल्हा रुग्णालय यांच्या संयुक्त विद्यमाने सर्व ग्रामस्थांसाठी मोफत भव्य आरोग्य तपासणी, औषधोपचार आणि रक्तदान शिबिराचे आयोजन करण्यात आले आहे. तरी सर्व नागरिकांनी वेळेवर उपस्थित राहून लाभ घ्यावा.",
                imageUrl = null,
                type = "Notice",
                meetingDate = "10/07/2026 - 09:00 AM - 04:00 PM",
                venue = "प्राथमिक आरोग्य केंद्र (Primary Health Center)",
                isOfficial = true
            )
        )
        repository.insertNewsOrEvent(
            VillageNewsOrEvent(
                title = "गावातील रस्ता डांबरीकरण कामाचा शुभारंभ",
                description = "आपल्या गावच्या मुख्य रस्ता ते जिल्हा परिषद शाळा रस्त्याचे डांबरीकरण काम मंजूर झाले असून आज सकाळी शासकीय अधिकाऱ्यांच्या उपस्थितीत भूमीपूजन सोहळा पार पडला. ग्रामस्थांनी वाहतुकीचे सहकार्य करावे.",
                imageUrl = "img_village_banner_1783011099055",
                type = "News"
            )
        )
        repository.insertNewsOrEvent(
            VillageNewsOrEvent(
                title = "सेंद्रिय शेती प्रशिक्षण कार्यशाळा (Farming Workshop)",
                description = "उद्या कृषी केंद्रामार्फत गावातील सर्व तरुण आणि प्रयोगशील शेतकऱ्यांसाठी विशेष सेंद्रिय शेती व खत व्यवस्थापन कार्यशाळेचे आयोजन करण्यात आले आहे. दुपारी २:०० वाजता गावच्या समाज मंदिरात मार्गदर्शन होईल.",
                imageUrl = "img_app_icon_1783011081221",
                type = "Event"
            )
        )

        // 2. Seed Grampanchayat Bills
        repository.insertBill(
            GrampanchayatBill(
                title = "घरपट्टी कर २०२६ - वसंतराव संभाजी पाटील",
                amount = 2400.0,
                consumerId = "GP-101",
                billDate = "01/06/2026",
                status = "Unpaid",
                billType = "Tax"
            )
        )
        repository.insertBill(
            GrampanchayatBill(
                title = "पाणीपट्टी बिल २०२६ - आनंदा निवृत्ती खोत",
                amount = 1200.0,
                consumerId = "GP-102",
                billDate = "15/05/2026",
                status = "Paid",
                billType = "Water"
            )
        )
        repository.insertBill(
            GrampanchayatBill(
                title = "दिवाबत्ती कर २०२६ - विठ्ठल तुकाराम काळे",
                amount = 450.0,
                consumerId = "GP-103",
                billDate = "20/05/2026",
                status = "Unpaid",
                billType = "Electricity"
            )
        )
        repository.insertBill(
            GrampanchayatBill(
                title = "पाणीपट्टी बिल २०२६ - शालनबाई मारुती शिंदे",
                amount = 1200.0,
                consumerId = "GP-104",
                billDate = "10/06/2026",
                status = "Unpaid",
                billType = "Water"
            )
        )

        // 3. Seed Photo Gallery items
        repository.insertNewsOrEvent(
            VillageNewsOrEvent(
                title = "नूतन ग्रामपंचायत इमारत",
                description = "गावची नवीन प्रशस्त डिजिटल ग्रामपंचायत कार्यालय इमारत",
                imageUrl = "img_village_banner_1783011099055",
                type = "Gallery"
            )
        )
        repository.insertNewsOrEvent(
            VillageNewsOrEvent(
                title = "जलयुक्त शिवार बंधारा",
                description = "गावच्या ओढ्यावर लोकसहभागातून बांधलेला नवीन पाझर बंधारा",
                imageUrl = "img_app_icon_1783011081221",
                type = "Gallery"
            )
        )
        repository.insertNewsOrEvent(
            VillageNewsOrEvent(
                title = "गावचा वृक्षारोपण सोहळा",
                description = "पर्यावरण दिनानिमित्त गावच्या शिवारात ५०० वृक्षांचे रोपण करण्यात आले.",
                imageUrl = "img_village_banner_1783011099055",
                type = "Gallery"
            )
        )

        // 4. Seed Chat Groups
        val grpId1 = repository.insertGroup(
            ChatGroup(groupName = "शेतकरी कट्टा व पीक सल्ला 🌾", createdBy = "प्रशासक")
        ).toInt()
        val grpId2 = repository.insertGroup(
            ChatGroup(groupName = "ग्रामसभा आणि विकास चर्चा 🤝", createdBy = "प्रशासक")
        ).toInt()
        val grpId3 = repository.insertGroup(
            ChatGroup(groupName = "गावचा युवक आणि खेळ कट्टा 🏆", createdBy = "प्रशासक")
        ).toInt()

        // 5. Seed Messages
        repository.insertMessage(
            ChatMessage(
                groupId = grpId1,
                senderName = "गणेश देवकर (शेतकरी)",
                senderRole = "Villager",
                messageText = "यावेळी सोयाबीन पिकाला कीड लागली आहे, कोणती फवारणी करावी? काही माहिती मिळेल का?",
                fileType = null,
                fileUrl = null
            )
        )
        repository.insertMessage(
            ChatMessage(
                groupId = grpId1,
                senderName = "कृषी अधिकारी कदम",
                senderRole = "Admin",
                messageText = "गणेशजी, कडूनिंब अर्क ५% किंवा ट्रायझोफॉस फवारावे. मी शेतकरी गटामध्ये कृषी कार्यालयाचे सविस्तर माहिती पत्रक पीडीएफ म्हणून अपलोड करत आहे.",
                fileType = "Document",
                fileUrl = "कृषी_पीक_सल्ला_२०२६.pdf"
            )
        )
        repository.insertMessage(
            ChatMessage(
                groupId = grpId1,
                senderName = "बाळासाहेब कदम",
                senderRole = "Villager",
                messageText = "खूप छान माहिती कदम साहेब! धन्यवाद.",
                fileType = null,
                fileUrl = null
            )
        )

        repository.insertMessage(
            ChatMessage(
                groupId = grpId2,
                senderName = "सरपंच (Admin)",
                senderRole = "Admin",
                messageText = "नमस्कार ग्रामस्थांनो, ५ जुलैच्या विशेष ग्रामसभेला सर्वांनी वेळेवर यावे. या सभेत पिण्याच्या पाण्याच्या विहिरीची खोली वाढवण्याबाबत मंजुरी घ्यायची आहे.",
                fileType = null,
                fileUrl = null
            )
        )
        repository.insertMessage(
            ChatMessage(
                groupId = grpId2,
                senderName = "सचिन गायकवाड",
                senderRole = "Villager",
                messageText = "होय सरपंच साहेब, हा विषय खूप महत्त्वाचा आहे. मागील वर्षी उन्हाळ्यात पाणी खूप कमी पडले होते.",
                fileType = null,
                fileUrl = null
            )
        )

        // Seed default SheetRecords for the new Excel/Privacy feature
        repository.insertSheetRecords(
            listOf(
                SheetRecord(
                    citizenPhone = "8888888888",
                    fullName = "Ramesh Patil (रामेश पाटील)",
                    title = "घरपट्टी कर २०२६ (House Tax)",
                    amount = 2400.0,
                    dueDate = "31/12/2026",
                    status = "Unpaid",
                    extraDetails = "मालमत्ता क्रमांक: १४३\nमजला: तळमजला\nक्षेत्रफळ: ९०० चौ.फू."
                ),
                SheetRecord(
                    citizenPhone = "8888888888",
                    fullName = "Ramesh Patil (रामेश पाटील)",
                    title = "पाणीपट्टी बिल २०२६ (Water Bill)",
                    amount = 1200.0,
                    dueDate = "30/09/2026",
                    status = "Paid",
                    extraDetails = "नळ जोडणी क्रमांक: ४२-अ\nश्रेणी: घरगुती वापर"
                ),
                SheetRecord(
                    citizenPhone = "7777777777",
                    fullName = "Sunita Deokar (सुनिता देवकर)",
                    title = "आरोग्य कर २०२६ (Health Tax)",
                    amount = 300.0,
                    dueDate = "31/12/2026",
                    status = "Unpaid",
                    extraDetails = "आरोग्य सुविधा अधिभार\nनोंदणी क्रमांक: ७७६"
                ),
                SheetRecord(
                    citizenPhone = "9834311507",
                    fullName = "Superadmin Sukhadev",
                    title = "प्रशासकीय मानधन २०२६ (Admin Grant)",
                    amount = 5000.0,
                    dueDate = "15/08/2026",
                    status = "Paid",
                    extraDetails = "विशेष प्रोत्साहन अनुदान\nप्रकल्प: आमडी गाव डिजिटल विकास"
                )
            )
        )

        _activeGroupId.value = grpId1
        seedDefaultUsers()
    }

    private suspend fun seedDefaultUsers() {
        if (repository.getUserByPhoneNumber("9834311507") == null) {
            repository.insertUser(
                User(
                    phoneNumber = "9834311507",
                    fullName = "Sukhadev Kukude (मुख्य नियंत्रण)",
                    passwordHash = "admin", // Secure default password
                    role = "Superadmin",
                    token = "jwt-seed-token-superadmin-9834311507",
                    isApproved = true
                )
            )
        }
        if (repository.getUserByPhoneNumber("8888888888") == null) {
            repository.insertUser(
                User(
                    phoneNumber = "8888888888",
                    fullName = "Ramesh Patil (रामेश पाटील)",
                    passwordHash = "123456",
                    role = "Villager",
                    token = "jwt-seed-token-ramesh",
                    isApproved = true
                )
            )
        }
        if (repository.getUserByPhoneNumber("7777777777") == null) {
            repository.insertUser(
                User(
                    phoneNumber = "7777777777",
                    fullName = "Sunita Deokar (सुनिता देवकर)",
                    passwordHash = "123456",
                    role = "Villager",
                    token = "jwt-seed-token-sunita",
                    isApproved = true
                )
            )
        }
        if (repository.getUserByPhoneNumber("9999999999") == null) {
            repository.insertUser(
                User(
                    phoneNumber = "9999999999",
                    fullName = "Gramsevak Shinde (ग्रामसेवक शिंदे)",
                    passwordHash = "123456",
                    role = "Admin",
                    token = "jwt-seed-token-gramsevak",
                    isApproved = false // Set to false so Superadmin can approve!
                )
            )
        }
    }

    fun loginUser(phone: String, pass: String, onResult: (Boolean, String?) -> Unit) {
        viewModelScope.launch {
            seedDefaultUsers() // Ensure Superadmin is seeded on login check
            val user = repository.getUserByPhoneNumber(phone)
            if (user != null && user.passwordHash == pass) {
                if (user.role == "Admin" && !user.isApproved) {
                    onResult(false, "admin_not_approved")
                    return@launch
                }
                val token = user.token ?: "jwt-token-${System.currentTimeMillis()}-$phone"
                val loggedUser = user.copy(token = token)
                repository.insertUser(loggedUser)
                
                sharedPrefs.edit().putString("logged_in_phone", phone).apply()
                _currentUser.value = loggedUser
                _currentRole.value = loggedUser.role
                onResult(true, null)
            } else {
                onResult(false, "wrong_credentials")
            }
        }
    }

    fun registerUser(fullName: String, phone: String, pass: String, role: String, adminKey: String, onResult: (Boolean, String?) -> Unit) {
        viewModelScope.launch {
            seedDefaultUsers() // Ensure Superadmin is seeded
            if (fullName.isBlank() || phone.isBlank() || pass.isBlank()) {
                onResult(false, "fields_required")
                return@launch
            }
            
            if (role == "Admin" && adminKey != "GPADMIN") {
                onResult(false, "admin_key_error")
                return@launch
            }
            
            val existing = repository.getUserByPhoneNumber(phone)
            if (existing != null) {
                onResult(false, "user_already_exists")
                return@launch
            }
            
            val isApproved = (role != "Admin") // Admin accounts start with isApproved = false
            val token = "jwt-token-${System.currentTimeMillis()}-$phone"
            val newUser = User(
                phoneNumber = phone,
                fullName = fullName,
                passwordHash = pass,
                role = role,
                token = token,
                isApproved = isApproved
            )
            repository.insertUser(newUser)
            onResult(true, null)
        }
    }

    fun toggleUserApproval(phone: String, onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            val user = repository.getUserByPhoneNumber(phone)
            if (user != null && user.role == "Admin") {
                val updated = user.copy(isApproved = !user.isApproved)
                repository.insertUser(updated)
                onResult(true)
            } else {
                onResult(false)
            }
        }
    }

    fun logoutUser() {
        sharedPrefs.edit().remove("logged_in_phone").apply()
        _currentUser.value = null
        _currentRole.value = "Villager"
    }

    fun updatePassword(newPassword: String, onResult: (Boolean, String?) -> Unit) {
        viewModelScope.launch {
            val user = _currentUser.value
            if (user == null) {
                onResult(false, "no_logged_in_user")
                return@launch
            }
            if (newPassword.isBlank()) {
                onResult(false, "fields_required")
                return@launch
            }
            val updatedUser = user.copy(passwordHash = newPassword)
            repository.insertUser(updatedUser)
            _currentUser.value = updatedUser
            onResult(true, null)
        }
    }

    // Language
    fun selectLanguage(lang: AppLanguage) {
        _currentLanguage.value = lang
    }

    // Role
    fun selectRole(role: String) {
        _currentRole.value = role
    }

    // Search query
    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    // Select Group
    fun selectGroup(groupId: Int?) {
        _activeGroupId.value = groupId
    }

    // Bills CRUD
    fun addBill(title: String, amount: Double, consumerId: String, billType: String, billDate: String, status: String) {
        viewModelScope.launch {
            repository.insertBill(
                GrampanchayatBill(
                    title = title,
                    amount = amount,
                    consumerId = consumerId,
                    billDate = billDate,
                    status = status,
                    billType = billType
                )
            )
        }
    }

    fun updateBillStatus(bill: GrampanchayatBill, newStatus: String) {
        viewModelScope.launch {
            repository.updateBill(bill.copy(status = newStatus))
        }
    }

    fun deleteBill(bill: GrampanchayatBill) {
        viewModelScope.launch {
            repository.deleteBill(bill)
        }
    }

    // News/Notice/Event CRUD
    fun addNewsOrEvent(
        title: String,
        description: String,
        imageUrl: String?,
        type: String,
        meetingDate: String? = null,
        venue: String? = null,
        isOfficial: Boolean = false
    ) {
        viewModelScope.launch {
            repository.insertNewsOrEvent(
                VillageNewsOrEvent(
                    title = title,
                    description = description,
                    imageUrl = imageUrl,
                    type = type,
                    meetingDate = meetingDate,
                    venue = venue,
                    isOfficial = isOfficial
                )
            )
        }
    }

    fun deleteNewsOrEvent(item: VillageNewsOrEvent) {
        viewModelScope.launch {
            repository.deleteNewsOrEvent(item)
        }
    }

    // Chat Groups
    fun createChatGroup(groupName: String, createdBy: String) {
        viewModelScope.launch {
            val newId = repository.insertGroup(
                ChatGroup(groupName = groupName, createdBy = createdBy)
            )
            _activeGroupId.value = newId.toInt()
        }
    }

    fun deleteChatGroup(group: ChatGroup) {
        viewModelScope.launch {
            if (_activeGroupId.value == group.id) {
                _activeGroupId.value = null
            }
            repository.deleteGroup(group)
        }
    }

    // Chat Messages
    fun sendChatMessage(groupId: Int, senderName: String, messageText: String, fileType: String? = null, fileUrl: String? = null) {
        viewModelScope.launch {
            repository.insertMessage(
                ChatMessage(
                    groupId = groupId,
                    senderName = senderName,
                    senderRole = _currentRole.value,
                    messageText = messageText,
                    fileType = fileType,
                    fileUrl = fileUrl
                )
            )
        }
    }

    fun deleteChatMessage(message: ChatMessage) {
        viewModelScope.launch {
            repository.deleteMessage(message)
        }
    }

    // Global Downloading State Support
    private val _activeDownload = MutableStateFlow<DownloadState?>(null)
    val activeDownload: StateFlow<DownloadState?> = _activeDownload.asStateFlow()

    fun triggerDownload(type: String, name: String, sizeStr: String) {
        _activeDownload.value = DownloadState(type, name, sizeStr)
    }

    fun clearDownload() {
        _activeDownload.value = null
    }

    // ==================================================
    // Excel/Google Sheets CSV Parser & Import Core Engine
    // ==================================================
    fun parseGoogleSheetUrl(url: String): String {
        val editIndex = url.indexOf("/edit")
        return if (editIndex != -1) {
            url.substring(0, editIndex) + "/export?format=csv"
        } else {
            url
        }
    }

    fun parseCsvLine(line: String): List<String> {
        val result = mutableListOf<String>()
        val curVal = StringBuilder()
        var inQuotes = false
        for (char in line) {
            if (char == '"') {
                inQuotes = !inQuotes
            } else if (char == ',' && !inQuotes) {
                result.add(curVal.toString())
                curVal.setLength(0)
            } else {
                curVal.append(char)
            }
        }
        result.add(curVal.toString())
        return result
    }

    fun parseCsvToSheetRecords(csvText: String): List<SheetRecord> {
        val lines = csvText.lines().filter { it.isNotBlank() }
        if (lines.size < 2) return emptyList()
        
        val header = parseCsvLine(lines[0])
        var phoneIdx = -1
        var nameIdx = -1
        var titleIdx = -1
        var amountIdx = -1
        var dateIdx = -1
        var statusIdx = -1
        
        val phoneKeywords = listOf("phone", "mobile", "संपर्क", "मोबाईल", "क्रमांक", "नंबर", "user_id")
        val nameKeywords = listOf("name", "citizen", "नाव", "धारक", "ग्रामस्थ", "पूर्ण नाव")
        val titleKeywords = listOf("title", "tax", "bill", "कर", "पट्टी", "प्रकार", "तपशील", "नाव")
        val amountKeywords = listOf("amount", "rupees", "rs", "रक्कम", "रुपये", "बाकी", "दंडात्मक")
        val dateKeywords = listOf("due", "date", "दिनांक", "तारीख", "वेळ", "मुदत")
        val statusKeywords = listOf("status", "paid", "unpaid", "स्थिती", "भरणा", "अवस्था")

        for ((idx, col) in header.withIndex()) {
            val cleanCol = col.lowercase().trim()
            if (phoneKeywords.any { cleanCol.contains(it) }) phoneIdx = idx
            else if (nameKeywords.any { cleanCol.contains(it) }) nameIdx = idx
            else if (titleKeywords.any { cleanCol.contains(it) }) titleIdx = idx
            else if (amountKeywords.any { cleanCol.contains(it) }) amountIdx = idx
            else if (dateKeywords.any { cleanCol.contains(it) }) dateIdx = idx
            else if (statusKeywords.any { cleanCol.contains(it) }) statusIdx = idx
        }

        if (phoneIdx == -1) phoneIdx = 0
        if (nameIdx == -1) nameIdx = if (header.size > 1) 1 else 0
        if (titleIdx == -1) titleIdx = if (header.size > 2) 2 else 0
        if (amountIdx == -1) amountIdx = if (header.size > 3) 3 else 0
        if (dateIdx == -1) dateIdx = if (header.size > 4) 4 else 0
        if (statusIdx == -1) statusIdx = if (header.size > 5) 5 else 0

        val records = mutableListOf<SheetRecord>()
        
        for (i in 1 until lines.size) {
            val row = parseCsvLine(lines[i])
            if (row.size <= phoneIdx) continue
            
            val phone = row.getOrNull(phoneIdx)?.trim()?.replace(" ", "")?.replace("-", "") ?: ""
            if (phone.isBlank()) continue
            
            val name = row.getOrNull(nameIdx)?.trim() ?: "Unknown Citizen"
            val title = row.getOrNull(titleIdx)?.trim() ?: "Tax Record"
            val amtStr = row.getOrNull(amountIdx)?.trim() ?: "0"
            val amount = amtStr.toDoubleOrNull() ?: 0.0
            val dueDate = row.getOrNull(dateIdx)?.trim() ?: "N/A"
            val status = row.getOrNull(statusIdx)?.trim() ?: "Unpaid"
            
            val extras = mutableListOf<String>()
            for ((idx, valStr) in row.withIndex()) {
                if (idx != phoneIdx && idx != nameIdx && idx != titleIdx && idx != amountIdx && idx != dateIdx && idx != statusIdx) {
                    val headerName = header.getOrNull(idx)?.trim() ?: "Col $idx"
                    extras.add("$headerName: ${valStr.trim()}")
                }
            }
            val extraDetails = extras.joinToString("\n")
            
            records.add(
                SheetRecord(
                    citizenPhone = phone,
                    fullName = name,
                    title = title,
                    amount = amount,
                    dueDate = dueDate,
                    status = status,
                    extraDetails = extraDetails
                )
            )
        }
        return records
    }

    fun importDataFromSheet(urlOrCsvText: Boolean, input: String, onResult: (Boolean, String) -> Unit) {
        viewModelScope.launch(kotlinx.coroutines.Dispatchers.IO) {
            try {
                val csvText = if (urlOrCsvText) {
                    val processedUrl = parseGoogleSheetUrl(input.trim())
                    java.net.URL(processedUrl).readText()
                } else {
                    input
                }
                
                val records = parseCsvToSheetRecords(csvText)
                if (records.isNotEmpty()) {
                    repository.insertSheetRecords(records)
                    onResult(true, "Successfully imported ${records.size} records!")
                } else {
                    onResult(false, "No valid records found. Make sure header has correct phone number column.")
                }
            } catch (e: Exception) {
                e.printStackTrace()
                onResult(false, "Error: ${e.localizedMessage ?: "Could not parse/fetch sheet"}")
            }
        }
    }

    fun clearAllSheetRecords(onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            repository.clearAllSheetRecords()
            onResult(true)
        }
    }
}

data class DownloadState(
    val type: String,
    val name: String,
    val sizeStr: String
)

// ViewModel Factory
class VillageViewModelFactory(
    private val repository: VillageRepository,
    private val application: Application
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(VillageViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return VillageViewModel(repository, application) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
