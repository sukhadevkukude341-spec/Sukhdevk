package com.example.data

enum class AppLanguage(val code: String, val displayName: String) {
    MARATHI("mr", "मराठी"),
    HINDI("hi", "हिंदी"),
    ENGLISH("en", "English")
}

object Translation {
    private val dict = mapOf(
        "app_name" to mapOf(
            AppLanguage.MARATHI to "आमडी आमचे गाव",
            AppLanguage.HINDI to "आमडी हमारा गाँव",
            AppLanguage.ENGLISH to "Amdi Amche Gaon"
        ),
        "app_subtitle" to mapOf(
            AppLanguage.MARATHI to "आपले डिजिटल ग्रामपंचायत कार्यालय आणि सोशल कट्टा",
            AppLanguage.HINDI to "आपका डिजिटल ग्राम पंचायत कार्यालय और सोशल कट्टा",
            AppLanguage.ENGLISH to "Your Digital Grampanchayat & Community Social"
        ),
        "select_role" to mapOf(
            AppLanguage.MARATHI to "वापरकर्ता भूमिका निवडा",
            AppLanguage.HINDI to "उपयोगकर्ता भूमिका चुनें",
            AppLanguage.ENGLISH to "Select User Role"
        ),
        "admin" to mapOf(
            AppLanguage.MARATHI to "ग्रामपंचायत प्रशासक",
            AppLanguage.HINDI to "ग्राम पंचायत प्रशासक",
            AppLanguage.ENGLISH to "Grampanchayat Admin"
        ),
        "villager" to mapOf(
            AppLanguage.MARATHI to "गावातील नागरिक / ग्रामस्थ",
            AppLanguage.HINDI to "गाँव का नागरिक / ग्रामीण",
            AppLanguage.ENGLISH to "Village Citizen / Villager"
        ),
        "admin_desc" to mapOf(
            AppLanguage.MARATHI to "सर्व अधिकार (बिलांचे व्यवस्थापन, सूचना फलक, फोटो गॅलरी, तसेच चॅट नियंत्रण)",
            AppLanguage.HINDI to "पूर्ण अधिकार (बिल प्रबंधन, नोटिस बोर्ड, फोटो गैलरी और चैट नियंत्रण)",
            AppLanguage.ENGLISH to "Full control (Manage bills, notice board, photo gallery, and moderate chats)"
        ),
        "villager_desc" to mapOf(
            AppLanguage.MARATHI to "फक्त पाहण्याची व डाऊनलोड करण्याची परवानगी आणि चर्चा गटात सहभाग",
            AppLanguage.HINDI to "केवल देखने और डाउनलोड करने की अनुमति और चर्चा समूहों में भागीदारी",
            AppLanguage.ENGLISH to "View-only access for bills & news, read-write access to group chats"
        ),
        "tab_news" to mapOf(
            AppLanguage.MARATHI to "बातम्या व सूचना",
            AppLanguage.HINDI to "समाचार और सूचना",
            AppLanguage.ENGLISH to "News & Notices"
        ),
        "tab_bills" to mapOf(
            AppLanguage.MARATHI to "ग्रामपंचायत कर",
            AppLanguage.HINDI to "ग्राम पंचायत कर",
            AppLanguage.ENGLISH to "GP Bills"
        ),
        "tab_gallery" to mapOf(
            AppLanguage.MARATHI to "फोटो गॅलरी",
            AppLanguage.HINDI to "फोटो गैलरी",
            AppLanguage.ENGLISH to "Gallery"
        ),
        "tab_chat" to mapOf(
            AppLanguage.MARATHI to "चर्चा गट",
            AppLanguage.HINDI to "चर्चा समूह",
            AppLanguage.ENGLISH to "Group Chat"
        ),
        "add_new" to mapOf(
            AppLanguage.MARATHI to "नवीन जोडा",
            AppLanguage.HINDI to "नया जोड़ें",
            AppLanguage.ENGLISH to "Add New"
        ),
        "title" to mapOf(
            AppLanguage.MARATHI to "शीर्षक",
            AppLanguage.HINDI to "शीर्षक",
            AppLanguage.ENGLISH to "Title"
        ),
        "desc" to mapOf(
            AppLanguage.MARATHI to "सविस्तर माहिती / वर्णन",
            AppLanguage.HINDI to "विस्तृत विवरण",
            AppLanguage.ENGLISH to "Detailed Description"
        ),
        "amount" to mapOf(
            AppLanguage.MARATHI to "रक्कम (₹)",
            AppLanguage.HINDI to "राशि (₹)",
            AppLanguage.ENGLISH to "Amount (₹)"
        ),
        "consumer_id" to mapOf(
            AppLanguage.MARATHI to "ग्राहक क्रमांक / खाते क्र.",
            AppLanguage.HINDI to "ग्राहक आईडी / खाता क्र.",
            AppLanguage.ENGLISH to "Consumer ID / Account No."
        ),
        "bill_type" to mapOf(
            AppLanguage.MARATHI to "कराचा प्रकार",
            AppLanguage.HINDI to "कर का प्रकार",
            AppLanguage.ENGLISH to "Tax/Bill Type"
        ),
        "bill_date" to mapOf(
            AppLanguage.MARATHI to "बिलाची तारीख",
            AppLanguage.HINDI to "बिल की तारीख",
            AppLanguage.ENGLISH to "Bill Date"
        ),
        "save" to mapOf(
            AppLanguage.MARATHI to "जतन करा",
            AppLanguage.HINDI to "सहेजें",
            AppLanguage.ENGLISH to "Save"
        ),
        "cancel" to mapOf(
            AppLanguage.MARATHI to "रद्द करा",
            AppLanguage.HINDI to "रद्द करें",
            AppLanguage.ENGLISH to "Cancel"
        ),
        "delete" to mapOf(
            AppLanguage.MARATHI to "हटवा",
            AppLanguage.HINDI to "हटाएं",
            AppLanguage.ENGLISH to "Delete"
        ),
        "search_bill" to mapOf(
            AppLanguage.MARATHI to "ग्राहक क्रमांक टाकून शोधा...",
            AppLanguage.HINDI to "ग्राहक आईडी डालकर खोजें...",
            AppLanguage.ENGLISH to "Search by Consumer ID..."
        ),
        "water_tax" to mapOf(
            AppLanguage.MARATHI to "पाणीपट्टी (Water Bill)",
            AppLanguage.HINDI to "पानी कर (Water Bill)",
            AppLanguage.ENGLISH to "Water Bill"
        ),
        "home_tax" to mapOf(
            AppLanguage.MARATHI to "घरपट्टी (House Tax)",
            AppLanguage.HINDI to "गृह कर (House Tax)",
            AppLanguage.ENGLISH to "House Tax"
        ),
        "elec_tax" to mapOf(
            AppLanguage.MARATHI to "दिवाबत्ती कर (Lighting Tax)",
            AppLanguage.HINDI to "बिजली कर (Lighting Tax)",
            AppLanguage.ENGLISH to "Lighting Tax"
        ),
        "all_bills" to mapOf(
            AppLanguage.MARATHI to "सर्व कर बिले",
            AppLanguage.HINDI to "सभी कर बिल",
            AppLanguage.ENGLISH to "All GP Bills"
        ),
        "unpaid" to mapOf(
            AppLanguage.MARATHI to "थकीत कर (Unpaid)",
            AppLanguage.HINDI to "बकाया कर (Unpaid)",
            AppLanguage.ENGLISH to "Unpaid"
        ),
        "paid" to mapOf(
            AppLanguage.MARATHI to "भरलेला कर (Paid)",
            AppLanguage.HINDI to "भुगतान किया गया (Paid)",
            AppLanguage.ENGLISH to "Paid"
        ),
        "news_type" to mapOf(
            AppLanguage.MARATHI to "प्रकार",
            AppLanguage.HINDI to "प्रकार",
            AppLanguage.ENGLISH to "Type"
        ),
        "news_type_news" to mapOf(
            AppLanguage.MARATHI to "बातमी (News)",
            AppLanguage.HINDI to "समाचार (News)",
            AppLanguage.ENGLISH to "News"
        ),
        "news_type_notice" to mapOf(
            AppLanguage.MARATHI to "सूचना (Notice Board)",
            AppLanguage.HINDI to "सूचना (Notice)",
            AppLanguage.ENGLISH to "Notice"
        ),
        "news_type_event" to mapOf(
            AppLanguage.MARATHI to "घटना / नियोजन (Event)",
            AppLanguage.HINDI to "आयोजन / घटना (Event)",
            AppLanguage.ENGLISH to "Event/Incident"
        ),
        "village_notice_board" to mapOf(
            AppLanguage.MARATHI to "ग्रामपंचायत अधिकृत सूचना फलक 📌",
            AppLanguage.HINDI to "ग्राम पंचायत आधिकारिक नोटिस बोर्ड 📌",
            AppLanguage.ENGLISH to "Official GP Notice Board 📌"
        ),
        "meeting_date" to mapOf(
            AppLanguage.MARATHI to "बैठक तारीख / वेळ",
            AppLanguage.HINDI to "बैठक तिथि और समय",
            AppLanguage.ENGLISH to "Meeting Date & Time"
        ),
        "venue" to mapOf(
            AppLanguage.MARATHI to "बैठक स्थळ",
            AppLanguage.HINDI to "बैठक का स्थान",
            AppLanguage.ENGLISH to "Venue"
        ),
        "is_official_badge" to mapOf(
            AppLanguage.MARATHI to "अधिकृत",
            AppLanguage.HINDI to "आधिकारिक",
            AppLanguage.ENGLISH to "OFFICIAL"
        ),
        "tab_all_updates" to mapOf(
            AppLanguage.MARATHI to "सर्व अपडेट्स",
            AppLanguage.HINDI to "सभी अपडेट",
            AppLanguage.ENGLISH to "All Updates"
        ),
        "tab_notice_board_only" to mapOf(
            AppLanguage.MARATHI to "सूचना फलक 📌",
            AppLanguage.HINDI to "नोटिस बोर्ड 📌",
            AppLanguage.ENGLISH to "Notice Board 📌"
        ),
        "official_seal" to mapOf(
            AppLanguage.MARATHI to "ग्रामपंचायत प्रशासन",
            AppLanguage.HINDI to "ग्राम पंचायत प्रशासन",
            AppLanguage.ENGLISH to "GP Administration"
        ),
        "empty_news" to mapOf(
            AppLanguage.MARATHI to "सध्या कोणतीही बातमी किंवा सूचना उपलब्ध नाही.",
            AppLanguage.HINDI to "वर्तमान में कोई समाचार या सूचना उपलब्ध नहीं है।",
            AppLanguage.ENGLISH to "No news or notices posted yet."
        ),
        "empty_bills" to mapOf(
            AppLanguage.MARATHI to "कोणतीही बिले आढळली नाहीत.",
            AppLanguage.HINDI to "कोई बिल नहीं मिला।",
            AppLanguage.ENGLISH to "No bills found."
        ),
        "empty_gallery" to mapOf(
            AppLanguage.MARATHI to "गॅलरीमध्ये कोणतेही फोटो नाहीत.",
            AppLanguage.HINDI to "गैलरी में कोई फोटो नहीं है।",
            AppLanguage.ENGLISH to "No gallery photos uploaded yet."
        ),
        "empty_chat" to mapOf(
            AppLanguage.MARATHI to "कोणताही चर्चा गट उपलब्ध नाही. डाव्या कोपऱ्यात नवीन गट तयार करा.",
            AppLanguage.HINDI to "कोई चर्चा समूह उपलब्ध नहीं है। नया समूह बनाएं।",
            AppLanguage.ENGLISH to "No chat groups available. Create one to begin!"
        ),
        "create_group" to mapOf(
            AppLanguage.MARATHI to "नवीन चर्चा गट तयार करा",
            AppLanguage.HINDI to "नया चर्चा समूह बनाएं",
            AppLanguage.ENGLISH to "Create New Chat Group"
        ),
        "group_name" to mapOf(
            AppLanguage.MARATHI to "गटाचे नाव (उदा. शेतकरी गट)",
            AppLanguage.HINDI to "समूह का नाम (उदा. किसान समूह)",
            AppLanguage.ENGLISH to "Group Name (e.g., Farmer Group)"
        ),
        "send" to mapOf(
            AppLanguage.MARATHI to "पाठवा",
            AppLanguage.HINDI to "भेजें",
            AppLanguage.ENGLISH to "Send"
        ),
        "write_msg" to mapOf(
            AppLanguage.MARATHI to "संदेश लिहा...",
            AppLanguage.HINDI to "संदेश लिखें...",
            AppLanguage.ENGLISH to "Type a message..."
        ),
        "add_file" to mapOf(
            AppLanguage.MARATHI to "मीडिया जोडा (फोटो/व्हिडीओ/ऑडिओ/दस्तऐवज)",
            AppLanguage.HINDI to "मीडिया जोड़ें (फोटो/वीडियो/ऑडियो/दस्तावेज)",
            AppLanguage.ENGLISH to "Attach Media (Photo/Video/Audio/Doc)"
        ),
        "select_media_type" to mapOf(
            AppLanguage.MARATHI to "फाइलचा प्रकार निवडा",
            AppLanguage.HINDI to "फ़ाइल का प्रकार चुनें",
            AppLanguage.ENGLISH to "Select Attachment Type"
        ),
        "photo" to mapOf(
            AppLanguage.MARATHI to "फोटो (Photo)",
            AppLanguage.HINDI to "फोटो (Photo)",
            AppLanguage.ENGLISH to "Photo"
        ),
        "video" to mapOf(
            AppLanguage.MARATHI to "व्हिडीओ (Video)",
            AppLanguage.HINDI to "वीडियो (Video)",
            AppLanguage.ENGLISH to "Video"
        ),
        "audio" to mapOf(
            AppLanguage.MARATHI to "ध्वनी संदेश (Audio Recording)",
            AppLanguage.HINDI to "ऑडियो संदेश (Audio)",
            AppLanguage.ENGLISH to "Audio Recording"
        ),
        "document" to mapOf(
            AppLanguage.MARATHI to "दस्तऐवज (PDF/Doc)",
            AppLanguage.HINDI to "दस्तावेज (PDF/Doc)",
            AppLanguage.ENGLISH to "Document (PDF/Doc)"
        ),
        "deleted_message" to mapOf(
            AppLanguage.MARATHI to "हा संदेश प्रशासकाद्वारे हटवला गेला आहे.",
            AppLanguage.HINDI to "यह संदेश व्यवस्थापक द्वारा हटा दिया गया है।",
            AppLanguage.ENGLISH to "This message was deleted by the Admin."
        ),
        "village_gallery" to mapOf(
            AppLanguage.MARATHI to "गावाचे छायाचित्र दालन",
            AppLanguage.HINDI to "गाँव की फोटो गैलरी",
            AppLanguage.ENGLISH to "Village Photo Gallery"
        ),
        "upload_to_gallery" to mapOf(
            AppLanguage.MARATHI to "छायाचित्र अपलोड करा",
            AppLanguage.HINDI to "फोटो अपलोड करें",
            AppLanguage.ENGLISH to "Upload to Gallery"
        ),
        "add_bill_btn" to mapOf(
            AppLanguage.MARATHI to "नवीन कर बिल जोडा",
            AppLanguage.HINDI to "नया कर बिल जोड़ें",
            AppLanguage.ENGLISH to "Add GP Bill"
        ),
        "add_news_btn" to mapOf(
            AppLanguage.MARATHI to "नवीन बातमी / सूचना जोडा",
            AppLanguage.HINDI to "नया समाचार / सूचना जोड़ें",
            AppLanguage.ENGLISH to "Post News/Notice"
        ),
        "lang_select" to mapOf(
            AppLanguage.MARATHI to "भाषा निवडा / Switch Language",
            AppLanguage.HINDI to "भाषा चुनें / Switch Language",
            AppLanguage.ENGLISH to "Choose Language"
        ),
        "citizen_bills_desc" to mapOf(
            AppLanguage.MARATHI to "तुमचे पाणीपट्टी, घरपट्टी व इतर कर बिले पाहण्यासाठी खालील रकान्यात ग्राहक क्रमांक टाका.",
            AppLanguage.HINDI to "अपना पानी, गृह और अन्य कर बिल देखने के लिए नीचे ग्राहक आईडी दर्ज करें।",
            AppLanguage.ENGLISH to "To view your water, house or other tax bills, enter your Consumer ID below."
        ),
        "pay_bill" to mapOf(
            AppLanguage.MARATHI to "कर भरा (Pay Now)",
            AppLanguage.HINDI to "कर भुगतान (Pay Now)",
            AppLanguage.ENGLISH to "Pay Bill"
        ),
        "bill_paid_success" to mapOf(
            AppLanguage.MARATHI to "कराचा यशस्वी भरणा झाला!",
            AppLanguage.HINDI to "कर का भुगतान सफल रहा!",
            AppLanguage.ENGLISH to "Tax Bill Paid Successfully!"
        ),
        "login_btn" to mapOf(
            AppLanguage.MARATHI to "लॉगिन करा (Login)",
            AppLanguage.HINDI to "लॉगिन करें (Login)",
            AppLanguage.ENGLISH to "Log In"
        ),
        "register_btn" to mapOf(
            AppLanguage.MARATHI to "नवीन नोंदणी (Register)",
            AppLanguage.HINDI to "पंजीकरण करें (Register)",
            AppLanguage.ENGLISH to "Register"
        ),
        "full_name_label" to mapOf(
            AppLanguage.MARATHI to "पूर्ण नाव (Full Name)",
            AppLanguage.HINDI to "पूरा नाम (Full Name)",
            AppLanguage.ENGLISH to "Full Name"
        ),
        "mobile_no_label" to mapOf(
            AppLanguage.MARATHI to "मोबाईल नंबर (Mobile Number)",
            AppLanguage.HINDI to "मोबाइल नंबर (Mobile Number)",
            AppLanguage.ENGLISH to "Mobile Number"
        ),
        "password_label" to mapOf(
            AppLanguage.MARATHI to "पासवर्ड (Password)",
            AppLanguage.HINDI to "पासवर्ड (Password)",
            AppLanguage.ENGLISH to "Password"
        ),
        "admin_key_label" to mapOf(
            AppLanguage.MARATHI to "प्रशासक गुप्त कोड (Admin Secret Key)",
            AppLanguage.HINDI to "प्रशासक गुप्त कोड (Admin Secret Key)",
            AppLanguage.ENGLISH to "Admin Secret Key"
        ),
        "already_have_acc" to mapOf(
            AppLanguage.MARATHI to "आधीच खाते आहे? लॉगिन करा",
            AppLanguage.HINDI to "पहले से ही खाता है? लॉगिन करें",
            AppLanguage.ENGLISH to "Already have an account? Log In"
        ),
        "dont_have_acc" to mapOf(
            AppLanguage.MARATHI to "खाते नाही? नवीन नोंदणी करा",
            AppLanguage.HINDI to "खाता नहीं है? पंजीकरण करें",
            AppLanguage.ENGLISH to "Don't have an account? Register"
        ),
        "logout_btn" to mapOf(
            AppLanguage.MARATHI to "लॉगआउट (Logout)",
            AppLanguage.HINDI to "लॉगआउट (Logout)",
            AppLanguage.ENGLISH to "Log Out"
        ),
        "wrong_credentials" to mapOf(
            AppLanguage.MARATHI to "चुकीचा मोबाईल नंबर किंवा पासवर्ड!",
            AppLanguage.HINDI to "गलत मोबाइल नंबर या पासवर्ड!",
            AppLanguage.ENGLISH to "Invalid mobile number or password!"
        ),
        "admin_not_approved" to mapOf(
            AppLanguage.MARATHI to "तुमचे ॲडमिन अकाउंट अद्याप सुपर ॲडमिन कडून मंजूर केलेले नाही. कृपया वाट पहा.",
            AppLanguage.HINDI to "आपका एडमिन खाता अभी तक सुपर एडमिन द्वारा स्वीकृत नहीं किया गया है। कृपया प्रतीक्षा करें।",
            AppLanguage.ENGLISH to "Your admin account is pending approval from the super admin. Please wait."
        ),
        "superadmin_panel" to mapOf(
            AppLanguage.MARATHI to "मुख्य नियंत्रण (Superadmin)",
            AppLanguage.HINDI to "मुख्य नियंत्रण (Superadmin)",
            AppLanguage.ENGLISH to "Superadmin Control"
        ),
        "pending_admins" to mapOf(
            AppLanguage.MARATHI to "प्रलंबित ॲडमिन यादी",
            AppLanguage.HINDI to "लंबित एडमिन सूची",
            AppLanguage.ENGLISH to "Pending Admins List"
        ),
        "approve_btn" to mapOf(
            AppLanguage.MARATHI to "मंजूर करा",
            AppLanguage.HINDI to "मंजूर करें",
            AppLanguage.ENGLISH to "Approve"
        ),
        "block_btn" to mapOf(
            AppLanguage.MARATHI to "ब्लॉक करा",
            AppLanguage.HINDI to "ब्लॉक करें",
            AppLanguage.ENGLISH to "Block"
        ),
        "all_users_title" to mapOf(
            AppLanguage.MARATHI to "सर्व नोंदणीकृत युजर्स",
            AppLanguage.HINDI to "सभी पंजीकृत उपयोगकर्ता",
            AppLanguage.ENGLISH to "All Registered Users"
        ),
        "excel_import_title" to mapOf(
            AppLanguage.MARATHI to "गुगल शीट किंवा एक्सेल आयात करा 📊",
            AppLanguage.HINDI to "गूगल शीट या एक्सेल आयात करें 📊",
            AppLanguage.ENGLISH to "Import Google Sheet or Excel 📊"
        ),
        "standard_bills_tab" to mapOf(
            AppLanguage.MARATHI to "नियमित बिले",
            AppLanguage.HINDI to "नियमित बिल",
            AppLanguage.ENGLISH to "Standard Bills"
        ),
        "sheet_records_title" to mapOf(
            AppLanguage.MARATHI to "डिजिटल कर व बिल अहवाल (Sheet Data)",
            AppLanguage.HINDI to "डिजिटल कर और बिल रिपोर्ट (Sheet Data)",
            AppLanguage.ENGLISH to "Digital Tax & Bills (Sheet Data)"
        ),
        "no_records_found" to mapOf(
            AppLanguage.MARATHI to "तुमच्या प्रोफाईलशी संबंधित कोणतीही माहिती आढळली नाही.",
            AppLanguage.HINDI to "आपके प्रोफाइल से संबंधित कोई जानकारी नहीं मिली।",
            AppLanguage.ENGLISH to "No records found matching your profile."
        ),
        "import_btn" to mapOf(
            AppLanguage.MARATHI to "आयात करा",
            AppLanguage.HINDI to "आयात करें",
            AppLanguage.ENGLISH to "Import Now"
        ),
        "clear_data_btn" to mapOf(
            AppLanguage.MARATHI to "सर्व डेटा साफ करा",
            AppLanguage.HINDI to "सारा डेटा हटाएं",
            AppLanguage.ENGLISH to "Clear Master Data"
        ),
        "pasted_link_placeholder" to mapOf(
            AppLanguage.MARATHI to "सार्वजनिक गुगल शीट लिंक येथे टाका...",
            AppLanguage.HINDI to "सार्वजनिक गूगल शीट लिंक यहाँ डालें...",
            AppLanguage.ENGLISH to "Paste public Google Sheet link here..."
        ),
        "csv_import_placeholder" to mapOf(
            AppLanguage.MARATHI to "किंवा थेट स्वल्पविरामयुक्त (CSV) मजकूर टाका...",
            AppLanguage.HINDI to "या सीधे अल्पविरामयुक्त (CSV) टेक्स्ट डालें...",
            AppLanguage.ENGLISH to "Or paste raw comma-separated (CSV) text directly..."
        ),
        "owner_name" to mapOf(
            AppLanguage.MARATHI to "धारक/नाव:",
            AppLanguage.HINDI to "धारक/नाम:",
            AppLanguage.ENGLISH to "Owner Name:"
        ),
        "due_date" to mapOf(
            AppLanguage.MARATHI to "अंतिम तारीख:",
            AppLanguage.HINDI to "अंतिम तिथि:",
            AppLanguage.ENGLISH to "Due Date:"
        ),
        "status" to mapOf(
            AppLanguage.MARATHI to "स्थिती:",
            AppLanguage.HINDI to "स्थिति:",
            AppLanguage.ENGLISH to "Status:"
        ),
        "extra_info" to mapOf(
            AppLanguage.MARATHI to "अतिरिक्त तपशील:",
            AppLanguage.HINDI to "अतिरिक्त विवरण:",
            AppLanguage.ENGLISH to "Extra Details:"
        ),
        "amount_rs" to mapOf(
            AppLanguage.MARATHI to "रक्कम (₹):",
            AppLanguage.HINDI to "राशि (₹):",
            AppLanguage.ENGLISH to "Amount (₹):"
        ),
        "admin_key_error" to mapOf(
            AppLanguage.MARATHI to "प्रशासक गुप्त कोड चुकीचा आहे! (Use: GPADMIN)",
            AppLanguage.HINDI to "प्रशासक गुप्त कोड गलत है! (Use: GPADMIN)",
            AppLanguage.ENGLISH to "Incorrect Admin secret key! (Use: GPADMIN)"
        ),
        "fields_required" to mapOf(
            AppLanguage.MARATHI to "सर्व रकाने भरणे आवश्यक आहे!",
            AppLanguage.HINDI to "सभी फ़ील्ड भरना आवश्यक हैं!",
            AppLanguage.ENGLISH to "All fields are required!"
        ),
        "reg_success" to mapOf(
            AppLanguage.MARATHI to "नोंदणी यशस्वी! कृपया लॉगिन करा.",
            AppLanguage.HINDI to "पंजीकरण सफल! कृपया लॉगिन करें।",
            AppLanguage.ENGLISH to "Registration successful! Please Log In."
        ),
        "uploading_file" to mapOf(
            AppLanguage.MARATHI to "फाईल अपलोड होत आहे... 📤",
            AppLanguage.HINDI to "फ़ाइल अपलोड हो रही है... 📤",
            AppLanguage.ENGLISH to "Uploading file... 📤"
        ),
        "chunk_progress" to mapOf(
            AppLanguage.MARATHI to "भाग (Chunk) %d/%d अपलोड झाला",
            AppLanguage.HINDI to "भाग (Chunk) %d/%d अपलोड हुआ",
            AppLanguage.ENGLISH to "Chunk %d/%d Uploaded"
        ),
        "assembling_chunks" to mapOf(
            AppLanguage.MARATHI to "सर्व भाग एकत्र केले जात आहेत...",
            AppLanguage.HINDI to "सभी भागों को इकट्ठा किया जा रहा है...",
            AppLanguage.ENGLISH to "Assembling chunks on server..."
        ),
        "mime_verified" to mapOf(
            AppLanguage.MARATHI to "MIME-Type सुरक्षितता तपासणी यशस्वी!",
            AppLanguage.HINDI to "MIME-Type सुरक्षा जांच सफल!",
            AppLanguage.ENGLISH to "MIME-Type security check successful!"
        ),
        "upload_success" to mapOf(
            AppLanguage.MARATHI to "अपलोड यशस्वी! क्लाउडवर सुरक्षित साठवले.",
            AppLanguage.HINDI to "अपलोड सफल! क्लाउड पर सुरक्षित रूप से सहेजा गया।",
            AppLanguage.ENGLISH to "Upload successful! Securely stored on Cloud storage."
        ),
        "pick_from_device" to mapOf(
            AppLanguage.MARATHI to "मोबाईल स्टोरेजमधून निवडा (Scoped Storage)",
            AppLanguage.HINDI to "मोबाइल स्टोरेज से चुनें (Scoped Storage)",
            AppLanguage.ENGLISH to "Choose from Device (Scoped Storage)"
        ),
        "use_sample_file" to mapOf(
            AppLanguage.MARATHI to "नमुना फाईल वापरा (Fast Trial)",
            AppLanguage.HINDI to "नमूना फ़ाइल का उपयोग करें (Fast Trial)",
            AppLanguage.ENGLISH to "Use Sample Template (Fast Trial)"
        ),
        "select_file_source" to mapOf(
            AppLanguage.MARATHI to "फाईल निवडण्याचा मार्ग",
            AppLanguage.HINDI to "फ़ाइल चुनने का माध्यम",
            AppLanguage.ENGLISH to "Select File Source"
        ),
        "downloading_file" to mapOf(
            AppLanguage.MARATHI to "फाईल डाऊनलोड होत आहे... 📥",
            AppLanguage.HINDI to "फ़ाइल डाउनलोड हो रही है... 📥",
            AppLanguage.ENGLISH to "Downloading file... 📥"
        ),
        "download_success" to mapOf(
            AppLanguage.MARATHI to "यशस्वीरित्या डाऊनलोड झाले! गॅलरी / Downloads फोल्डरमध्ये सेव्ह केले. ✅",
            AppLanguage.HINDI to "सफलतापूर्वक डाउनलोड हो गया! गैलरी / Downloads फ़ोल्डर में सहेजा गया। ✅",
            AppLanguage.ENGLISH to "Downloaded successfully! Saved to Gallery/Downloads folder. ✅"
        ),
        "download_error" to mapOf(
            AppLanguage.MARATHI to "डाऊनलोड करताना त्रुटी आली! ❌",
            AppLanguage.HINDI to "डाउनलोड के दौरान त्रुटि आई! ❌",
            AppLanguage.ENGLISH to "Error occurred while downloading! ❌"
        ),
        "download_btn" to mapOf(
            AppLanguage.MARATHI to "डाऊनलोड (Download)",
            AppLanguage.HINDI to "डाउनलोड (Download)",
            AppLanguage.ENGLISH to "Download"
        ),
        "saving_file" to mapOf(
            AppLanguage.MARATHI to "फाईल सेव्ह केली जात आहे...",
            AppLanguage.HINDI to "फ़ाइल सहेजी जा रही है...",
            AppLanguage.ENGLISH to "Saving file to device storage..."
        ),
        "change_password" to mapOf(
            AppLanguage.MARATHI to "पासवर्ड बदला",
            AppLanguage.HINDI to "पासवर्ड बदलें",
            AppLanguage.ENGLISH to "Change Password"
        ),
        "new_password_label" to mapOf(
            AppLanguage.MARATHI to "नवीन पासवर्ड टाका",
            AppLanguage.HINDI to "नया पासवर्ड दर्ज करें",
            AppLanguage.ENGLISH to "Enter New Password"
        ),
        "password_changed_success" to mapOf(
            AppLanguage.MARATHI to "पासवर्ड यशस्वीरित्या बदलला आहे! ✅",
            AppLanguage.HINDI to "पासवर्ड सफलतापूर्वक बदला गया! ✅",
            AppLanguage.ENGLISH to "Password changed successfully! ✅"
        ),
        "password_changed_error" to mapOf(
            AppLanguage.MARATHI to "पासवर्ड बदलण्यात त्रुटी आली! ❌",
            AppLanguage.HINDI to "पासवर्ड बदलने में त्रुटि आई! ❌",
            AppLanguage.ENGLISH to "Error changing password! ❌"
        )
    )

    fun getString(key: String, lang: AppLanguage): String {
        return dict[key]?.get(lang) ?: dict[key]?.get(AppLanguage.MARATHI) ?: key
    }
}
