package com.example.ui

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.Contact
import com.example.data.Document
import com.example.ui.theme.*
import com.example.util.AstroEngine
import com.example.util.NakshatraInfo
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit

enum class AppTab {
    DASHBOARD,
    CONTACTS,
    DOCUMENTS,
    FAMILY_TREE
}

enum class AppLang {
    EN,
    TA
}

fun getString(lang: AppLang, key: String): String {
    return when (lang) {
        AppLang.EN -> when (key) {
            "app_title" -> "★ NATCHATHIRAM ★"
            "app_subtitle" -> "Tamil Star Birthday & Personal Life Organizer"
            "tab_home" -> "Dashboard"
            "tab_contacts" -> "Birthstars"
            "tab_documents" -> "Documents"
            "tab_family" -> "Family Circle"
            "active_star_today" -> "Today's Active Star"
            "seven_days" -> "7 Days"
            "thirty_days" -> "30 Days"
            "all" -> "All"
            "empty_events" -> "No upcoming events in this range."
            "seed_data" -> "Seed Sample Profiles"
            "seed_tip" -> "New to Natchathiram? Pre-populate with beautiful, traditional family templates to see the annual calculation instantly!"
            "add_contact" -> "Add Contact"
            "edit_contact" -> "Edit Profile"
            "relationship" -> "Relationship"
            "dob" -> "Date of Birth (YYYY-MM-DD)"
            "tob" -> "Time of Birth (Optional HH:MM)"
            "notes" -> "Notes / Remarks"
            "cancel" -> "Cancel"
            "save" -> "Save Profile"
            "add" -> "Add"
            "delete" -> "Delete"
            "edit" -> "Edit"
            "contact_details" -> "Natchathiram Birthday Profile"
            "document_renewals" -> "Official Document Visas"
            "add_document" -> "Add Document Renewal"
            "doc_type" -> "Document / Subscription Type"
            "doc_number" -> "Document ID / Reference (Optional)"
            "expiry_date" -> "Expiry Date (YYYY-MM-DD)"
            "issuing_country" -> "Issuing Country / Partner"
            "remind_lead" -> "Alert Lead Time (Days Before)"
            "milestones" -> "Achieved Milestones"
            "add_milestone" -> "Add Milestone"
            "milestone_name" -> "Milestone Title / Name"
            "milestone_date" -> "Date (YYYY-MM-DD)"
            "milestone_type" -> "Milestone Category"
            "relationship_summary" -> "Genealogical Relationship View"
            "no_contacts" -> "No profiles. Click '+' at bottom right to add."
            "no_docs" -> "No documents tracked. Keep licenses and visas safe!"
            "greg_bday" -> "Gregorian Solar Birthday"
            "star_bday" -> "Natchathiram Lunar Birthday"
            "birth_month" -> "Tamil Sidereal Month"
            "star_symbol" -> "Nakshatra Symbol"
            "ruling_planet" -> "Ruling Planet"
            "rasi" -> "Tamil Zodiac (Rasi)"
            "rasi_symbol" -> "Rasi Symbol"
            "days_left" -> "days remaining"
            "today" -> "Today! ✨"
            "tomorrow" -> "Tomorrow"
            "test_notify" -> "Test Alerts"
            "test_notify_msg" -> "Simulated local notification service active."
            "noti_title" -> "MOCK ALERTS PIPELINE"
            "noti_desc" -> "Natchathiram utilizes local system alarms to broadcast annual star birthday alerts at 2-day intervals plus standard 90/30/7 day document pre-warnings completely offline."
            "predictor_title" -> "Lunisolar Birth Star & Cycle Predictor"
            "predictor_subtitle" -> "Find Janma Nakshatra birthdays in any target year and calculate future shifts."
            "predictor_month" -> "Tamil Solar Month / Rasi"
            "predictor_star" -> "Birth Nakshatra"
            "predictor_year" -> "Target Year for Prediction"
            "predictor_btn" -> "Calculate Star Birthday Cycle"
            "predictor_copy" -> "Copy Integration JSON"
            "predictor_copied" -> "JSON Copied to Clipboard!"
            "cal_today" -> "Today"
            "cal_prev" -> "◀ Prev"
            "cal_next" -> "Next ▶"
            "cal_grid_view" -> "Calendar View 📅"
            "cal_list_view" -> "List View 🗓️"
            "cal_legend" -> "COLOUR CODES KEY"
            "cal_selected_day" -> "ASTRO DETAILS FOR"
            "cal_no_events" -> "No special reminders or transits scheduled."
            else -> key
        }
        AppLang.TA -> when (key) {
            "app_title" -> "★ நட்சத்திரம் ★"
            "app_subtitle" -> "தமிழ் நட்சத்திர பிறந்தநாள் நாட்காட்டி"
            "tab_home" -> "டேஷ்போர்டு"
            "tab_contacts" -> "சுயவிவரம்"
            "tab_documents" -> "சான்றிதழ்கள்"
            "tab_family" -> "உறவுகள் வரைபடம்"
            "active_star_today" -> "இன்றைய நட்சத்திரம்"
            "seven_days" -> "7 நாட்கள்"
            "thirty_days" -> "30 நாட்கள்"
            "all" -> "அனைத்தும்"
            "empty_events" -> "இந்த நாட்களுக்குள் எந்த நிகழ்வுகளும் இல்லை."
            "seed_data" -> "மாதிரி சுயவிவரம் சேர்க்க"
            "seed_tip" -> "செயலி எவ்வாறு செயல்படுகிறது என்பதைப் பார்க்க மாதிரித் தரவுகளைச் சேர்த்து நட்சத்திர பிறந்தநாளைக் காண்க!"
            "add_contact" -> "நபர் சேர்க்க"
            "edit_contact" -> "சுயவிவரம் திருத்து"
            "relationship" -> "உறவுமுறை"
            "dob" -> "பிறந்த தேதி (YYYY-MM-DD)"
            "tob" -> "பிறந்த நேரம் (HH:MM)"
            "notes" -> "குறிப்புகள்"
            "cancel" -> "இரத்து"
            "save" -> "சுயவிவரம் சேமி"
            "add" -> "சேர்க்க"
            "delete" -> "நீக்குக"
            "edit" -> "தொகு"
            "contact_details" -> "நட்சத்திர பிறந்தநாள் சுயவிவரம்"
            "document_renewals" -> "காலாவதி ஆவணங்கள்"
            "add_document" -> "புதிய ஆவணம் சேர்க்க"
            "doc_type" -> "ஆவண வகை"
            "doc_number" -> "ஆவண எண்"
            "expiry_date" -> "காலாவதி தேதி (YYYY-MM-DD)"
            "issuing_country" -> "வழங்கிய நாடு / நிறுவனம்"
            "remind_lead" -> "எச்சரிக்கை நாட்கள் முன்னதாக"
            "milestones" -> "நினைவு நாட்கள்"
            "add_milestone" -> "புதிய நினைவு நாள்"
            "milestone_name" -> "நினைவு நாள் தலைப்பு"
            "milestone_date" -> "தேதி (YYYY-MM-DD)"
            "milestone_type" -> "வகை"
            "relationship_summary" -> "உறவுமுறை குடும்ப வட்டம்"
            "no_contacts" -> "சுயவிவரங்கள் இல்லை. '+' பொத்தானை அழுத்தவும்."
            "no_docs" -> "ஆவணங்கள் எதுவும் இல்லை. காலாவதி கண்காணிக்க சேர்க்கவும்."
            "greg_bday" -> "கிரிகோரியன் சூரிய நாட்காட்டி"
            "star_bday" -> "நட்சத்திர சந்திர பிறந்த நாள்"
            "birth_month" -> "தமிழ் மாதம்"
            "star_symbol" -> "நட்சத்திர சின்னம்"
            "ruling_planet" -> "ஆளும் கிரகம்"
            "rasi" -> "ராசி (Rasi)"
            "rasi_symbol" -> "ராசி சின்னம்"
            "days_left" -> "நாட்கள் உள்ளன"
            "today" -> "இன்று! ✨"
            "tomorrow" -> "நாளை"
            "test_notify" -> "சோதனை மணி"
            "test_notify_msg" -> "இணைப்பில்லா அறிவிப்புகள் சோதனை முறையில் இயக்கப்பட்டுள்ளது."
            "noti_title" -> "அறிவிப்பு முறையின் நிலை"
            "noti_desc" -> "ஆவண காலாவதிக்கு முன்னதாக 90/30/7 நாட்களிலும், நட்சத்திர பிறந்தநாளுக்கு 2 நாட்கள் முன்னதாகவும்களைத் தானாகவே கணினியில் பதிவுசெய்கிறது."
            "predictor_title" -> "பிறந்த நட்சத்திர சுழற்சி கணிப்பான்"
            "predictor_subtitle" -> "தேர்ந்தெடுக்கும் ஆண்டிற்கான நட்சத்திர பிறந்தநாளையும், அடுத்த ஆண்டுக்கான சுழற்சி மாற்றத்தையும் கணக்கிடுங்கள்."
            "predictor_month" -> "தமிழ் சூரிய மாதம் / ராசி"
            "predictor_star" -> "பிறந்த நட்சத்திரம்"
            "predictor_year" -> "கணிக்க வேண்டிய ஆண்டு"
            "predictor_btn" -> "பிறந்த நட்சத்திர சுழற்சியைக் கணக்கிடு"
            "predictor_copy" -> "JSON நகலெடு"
            "predictor_copied" -> "JSON நகலெடுக்கப்பட்டது!"
            "cal_today" -> "இன்று"
            "cal_prev" -> "◀ முந்தைய"
            "cal_next" -> "அடுத்த ▶"
            "cal_grid_view" -> "நாற்காட்டி வடிவம் 📅"
            "cal_list_view" -> "பட்டியல் வடிவம் 🗓️"
            "cal_legend" -> "வண்ணக் குறியீடுகள் விளக்கம்"
            "cal_selected_day" -> "சாஸ்திர விவரங்கள்"
            "cal_no_events" -> "இன்று சிறப்பு நினைவூட்டல்களோ நிகழ்வுகளோ இல்லை."
            else -> key
        }
    }
}

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun MainAppScreen(
    viewModel: ReminderViewModel,
    isDarkTheme: Boolean,
    onThemeToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    var currentTab by remember { mutableStateOf(AppTab.DASHBOARD) }
    var currentLang by remember { mutableStateOf(AppLang.EN) }
    var isHighContrast by remember { mutableStateOf(false) }
    var isLargeText by remember { mutableStateOf(false) }

    val contacts by viewModel.allContacts.collectAsStateWithLifecycle()
    val documents by viewModel.allDocuments.collectAsStateWithLifecycle()
    val upcomingEvents by viewModel.upcomingEvents.collectAsStateWithLifecycle()

    val context = LocalContext.current

    // Dialog state controllers
    var showAddContactDialog by remember { mutableStateOf(false) }
    var showAddDocDialog by remember { mutableStateOf(false) }
    var showAddMilestoneDialog by remember { mutableStateOf(false) }

    var selectedContactForDetail by remember { mutableStateOf<Contact?>(null) }
    var selectedContactForEdit by remember { mutableStateOf<Contact?>(null) }
    var selectedDocForDetail by remember { mutableStateOf<Document?>(null) }

    // Today's offline calculated star for home screen decoration
    val todayActiveStar = remember {
        val today = LocalDate.now()
        val jd = AstroEngine.calculateJulianDay(today.year, today.monthValue, today.dayOfMonth, 12, 0)
        val idx = AstroEngine.getNakshatraIndex(jd)
        AstroEngine.NAKSHATRAS[idx]
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            Column {
                TopAppBar(
                    title = {
                        Column {
                            Text(
                                text = getString(currentLang, "app_title"),
                                fontWeight = FontWeight.Black,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary,
                                letterSpacing = 1.sp
                            )
                            Text(
                                text = getString(currentLang, "app_subtitle"),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    },
                    actions = {
                        // English / Tamil Toggle
                        TextButton(
                            onClick = {
                                currentLang = if (currentLang == AppLang.EN) AppLang.TA else AppLang.EN
                            },
                            modifier = Modifier.padding(end = 4.dp).testTag("lang_toggle_btn")
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Settings,
                                    contentDescription = "Language Option",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (currentLang == AppLang.EN) "தமிழ்" else "English",
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontSize = 12.sp
                                )
                            }
                        }

                        // Beautiful Theme Toggle Button (Light/Dark Mode)
                        IconButton(
                            onClick = onThemeToggle,
                            modifier = Modifier.testTag("theme_toggle_btn")
                        ) {
                            Text(
                                text = if (isDarkTheme) "☀️" else "🌙",
                                fontSize = 19.sp
                            )
                        }

                        // Assistive Accessibility Toggles (High Contrast / Accessible Display)
                        IconButton(
                            onClick = { isHighContrast = !isHighContrast },
                            modifier = Modifier.testTag("high_contrast_theme_btn")
                        ) {
                            Text(
                                text = if (isHighContrast) "👁️" else "👓",
                                fontSize = 19.sp
                            )
                        }

                        // Test Notification Button
                        IconButton(
                            onClick = {
                                Toast.makeText(
                                    context,
                                    getString(currentLang, "test_notify_msg"),
                                    Toast.LENGTH_LONG
                                ).show()
                            },
                            modifier = Modifier.testTag("test_alert_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Notifications,
                                contentDescription = "Simulate Notifications",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    )
                )
                Divider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
            }
        },
        bottomBar = {
            Column {
                Divider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.navigationBarsPadding().testTag("bottom_nav_bar")
                ) {
                    NavigationBarItem(
                        selected = currentTab == AppTab.DASHBOARD,
                        onClick = { currentTab = AppTab.DASHBOARD },
                        icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
                        label = { Text(getString(currentLang, "tab_home"), fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.primary,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
                        )
                    )
                    NavigationBarItem(
                        selected = currentTab == AppTab.CONTACTS,
                        onClick = { currentTab = AppTab.CONTACTS },
                        icon = { Icon(Icons.Default.Person, contentDescription = "Birthstars") },
                        label = { Text(getString(currentLang, "tab_contacts"), fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.primary,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
                        )
                    )
                    NavigationBarItem(
                        selected = currentTab == AppTab.DOCUMENTS,
                        onClick = { currentTab = AppTab.DOCUMENTS },
                        icon = { Icon(Icons.Default.DateRange, contentDescription = "Documents") },
                        label = { Text(getString(currentLang, "tab_documents"), fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.primary,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
                        )
                    )
                    NavigationBarItem(
                        selected = currentTab == AppTab.FAMILY_TREE,
                        onClick = { currentTab = AppTab.FAMILY_TREE },
                        icon = { Icon(Icons.Default.Share, contentDescription = "Family Circle") },
                        label = { Text(getString(currentLang, "tab_family"), fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.primary,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
                        )
                    )
                }
            }
        },
        floatingActionButton = {
            if (currentTab == AppTab.CONTACTS || currentTab == AppTab.DOCUMENTS) {
                FloatingActionButton(
                    onClick = {
                        if (currentTab == AppTab.CONTACTS) {
                            showAddContactDialog = true
                        } else {
                            showAddDocDialog = true
                        }
                    },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.testTag("floating_add_button")
                ) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = "Add Item")
                }
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    if (isHighContrast) {
                        if (isDarkTheme) {
                            androidx.compose.ui.graphics.Brush.linearGradient(
                                colors = listOf(Color(0xFF000000), Color(0xFF000000))
                            )
                        } else {
                            androidx.compose.ui.graphics.Brush.linearGradient(
                                colors = listOf(Color(0xFFFFFFFF), Color(0xFFFFFFFF))
                            )
                        }
                    } else if (isDarkTheme) {
                        androidx.compose.ui.graphics.Brush.verticalGradient(
                            colors = listOf(Color(0xFF0B0B1E), Color(0xFF131438), Color(0xFF1E1A4F))
                        )
                    } else {
                        androidx.compose.ui.graphics.Brush.verticalGradient(
                            colors = listOf(Color(0xFFF2F4F8), Color(0xFFE4E9F0))
                        )
                    }
                )
                .padding(paddingValues)
        ) {
            when (currentTab) {
                AppTab.DASHBOARD -> DashboardTab(
                    viewModel = viewModel,
                    lang = currentLang,
                    upcomingEvents = upcomingEvents,
                    todayActiveStar = todayActiveStar,
                    isDarkTheme = isDarkTheme,
                    isHighContrast = isHighContrast,
                    onHighContrastToggle = { isHighContrast = it },
                    onAddMilestoneClick = { showAddMilestoneDialog = true }
                )
                AppTab.CONTACTS -> ContactsTab(
                    contacts = contacts,
                    lang = currentLang,
                    onContactClick = { selectedContactForDetail = it }
                )
                AppTab.DOCUMENTS -> DocumentsTab(
                    documents = documents,
                    lang = currentLang,
                    onDocClick = { selectedDocForDetail = it }
                )
                AppTab.FAMILY_TREE -> FamilyTreeTab(
                    contacts = contacts,
                    lang = currentLang,
                    onContactClick = { selectedContactForDetail = it }
                )
            }
        }
    }

    // --- ADD CONTACT DIALOG ---
    if (showAddContactDialog) {
        AddContactDialog(
            lang = currentLang,
            onDismiss = { showAddContactDialog = false },
            onSave = { name, dob, time, relationship, notes ->
                viewModel.addContact(name, dob, time, relationship, notes)
                showAddContactDialog = false
            }
        )
    }

    // --- ADD DOCUMENT DIALOG ---
    if (showAddDocDialog) {
        AddDocumentDialog(
            lang = currentLang,
            onDismiss = { showAddDocDialog = false },
            onSave = { type, number, expiry, country, leadTime, notes ->
                viewModel.addDocument(type, number, expiry, country, leadTime, notes)
                showAddDocDialog = false
            }
        )
    }

    // --- ADD MILESTONE DIALOG ---
    if (showAddMilestoneDialog) {
        AddMilestoneDialog(
            lang = currentLang,
            onDismiss = { showAddMilestoneDialog = false },
            onSave = { name, date, type, notes ->
                viewModel.addMilestone(name, date, type, notes)
                showAddMilestoneDialog = false
            }
        )
    }

    // --- CONTACT DETAIL DIALOG ---
    selectedContactForDetail?.let { contact ->
        ContactDetailDialog(
            contact = contact,
            lang = currentLang,
            onDismiss = { selectedContactForDetail = null },
            onDelete = {
                viewModel.deleteContact(contact)
                selectedContactForDetail = null
            },
            onEdit = {
                selectedContactForEdit = contact
                selectedContactForDetail = null
            }
        )
    }

    // --- EDIT CONTACT DIALOG ---
    selectedContactForEdit?.let { contact ->
        EditContactDialog(
            contact = contact,
            lang = currentLang,
            onDismiss = { selectedContactForEdit = null },
            onSave = { name, dob, time, relationship, notes ->
                val updatedContact = contact.copy(
                    name = name,
                    dateOfBirth = dob,
                    timeOfBirth = if (time.isNullOrBlank()) null else time,
                    relationship = relationship,
                    notes = if (notes.isNullOrBlank()) null else notes
                )
                viewModel.updateContact(updatedContact)
                selectedContactForEdit = null
            }
        )
    }

    // --- DOCUMENT DETAIL DIALOG ---
    selectedDocForDetail?.let { doc ->
        DocDetailDialog(
            doc = doc,
            lang = currentLang,
            onDismiss = { selectedDocForDetail = null },
            onDelete = {
                viewModel.deleteDocument(doc)
                selectedDocForDetail = null
            }
        )
    }
}

@Composable
fun CosmicGlassmorphicZodiacWidget(
    lang: AppLang,
    todayActiveStar: NakshatraInfo,
    isDarkTheme: Boolean,
    isHighContrast: Boolean,
    modifier: Modifier = Modifier
) {
    val today = LocalDate.now()
    val rasiInfo = remember {
        AstroEngine.getRasiForBirth(today.toString(), null)
    }

    // Horoscope dynamic content based on the active Rasi to make it real and meaningful!
    val horoscopeText = remember(rasiInfo, lang) {
        when (rasiInfo.id) {
            1 -> if (lang == AppLang.TA) "இன்று புதிய முயற்சிகளில் வெற்றி கிட்டும். தைரியம் கூடும்." else "A day of stellar vitality and courage. Dynamic energy propels your ambitions forward."
            2 -> if (lang == AppLang.TA) "குடும்பத்தில் மகிழ்ச்சியும் அமைதியும் நிலவும். நிதானம் தேவை." else "Steady cosmic alignments bring stability. Perfect day for financial grounding and focus."
            3 -> if (lang == AppLang.TA) "நண்பர்கள் மூலம் நன்மை உண்டாகும். பணவரவு கூடும்." else "Intellectual sparks fly under today's lunar transit. Communicate your innovative ideas clearly."
            4 -> if (lang == AppLang.TA) "தாயின் ஆரோக்கியத்தில் கவனம் தேவை. பயணம் இனிதாகும்." else "Emotional clarity descends, healing old bonds. Nurture your home sanctuary today."
            5 -> if (lang == AppLang.TA) "தொழிலில் நல்ல முன்னேற்றம் ஏற்படும். புகழ் உயரும்." else "Your cosmic aura shines with radiant authority. Lead with heart and inspire those around you."
            6 -> if (lang == AppLang.TA) "திட்டமிட்ட காரியங்கள் வெற்றிகரமாக முடியும். சுப செய்தி வரும்." else "Meticulous organization unlocks deep peace. Ground your visions into reality step-by-step."
            7 -> if (lang == AppLang.TA) "கூட்டாளிகளால் ஆதாயம் உண்டு. புதிய நட்பு கிடைக்கும்." else "Harmony thrives in your relationship sector. Perfect balance between give and take is achieved."
            8 -> if (lang == AppLang.TA) "இரகசியங்களை பாதுகாக்கவும். திடீர் யோகம் உண்டு." else "Intuition runs exceptionally deep today. Mystical insights reveal hidden avenues of truth."
            9 -> if (lang == AppLang.TA) "பக்தி மார்க்கத்தில் ஈடுபாடு கூடும். நல்லோர் சேர்க்கை உண்டாகும்." else "Exquisite wisdom flows into your path. Embrace higher learning and spiritual growth."
            10 -> if (lang == AppLang.TA) "உழைப்பிற்கு தகுந்த பலன் கிடைக்கும். பெருமை சேரும்." else "Resilience rewards you handsomely. Your career horizon is aligned with stellar persistence."
            11 -> if (lang == AppLang.TA) "லாபம் அதிகரிக்கும். மனமகிழ்ச்சி தரும் சம்பவங்கள் நடக்கும்." else "Generous humanitarian flow surrounds you. Connect with your community and feel the bliss."
            12 -> if (lang == AppLang.TA) "செலவுகள் கட்டுக்குள் இருக்கும். மன அமைதி பெறலாம்." else "Dreams carry profound symbols tonight. Dive into artistic expression and meditative reflection."
            else -> "A beautiful astronomical alignment guides your day."
        }
    }

    // Dynamic Unicode Horoscope Glyph
    val zodiacGlyph = remember(rasiInfo.id) {
        when (rasiInfo.id) {
            1 -> "♈" // Aries (Mesham)
            2 -> "♉" // Taurus (Rishabham)
            3 -> "♊" // Gemini (Mithunam)
            4 -> "♋" // Cancer (Katakam)
            5 -> "♌" // Leo (Simham)
            6 -> "♍" // Virgo (Kanni)
            7 -> "♎" // Libra (Thulam)
            8 -> "♏" // Scorpio (Vrishchikam)
            9 -> "♐" // Sagittarius (Dhanusu)
            10 -> "♑" // Capricorn (Makaram)
            11 -> "♒" // Aquarius (Kumbham)
            12 -> "♓" // Pisces (Meenam)
            else -> "✨"
        }
    }

    val elementText = remember(rasiInfo.id, lang) {
        when (rasiInfo.id) {
            1, 5, 9 -> if (lang == AppLang.TA) "நெருப்பு (Fire Element)" else "FIRE ELEMENT"
            2, 6, 10 -> if (lang == AppLang.TA) "நிலம் (Earth Element)" else "EARTH ELEMENT"
            3, 7, 11 -> if (lang == AppLang.TA) "காற்று (Air Element)" else "AIR ELEMENT"
            4, 8, 12 -> if (lang == AppLang.TA) "நீர் (Water Element)" else "WATER ELEMENT"
            else -> "COSMIC"
        }
    }

    val cardBackground = if (isHighContrast) {
        if (isDarkTheme) Color(0xFF161622) else Color(0xFFF1F3F9)
    } else {
        Color(0x13FFFFFF)
    }

    val cardBorder = if (isHighContrast) {
        BorderStroke(2.5.dp, if (isDarkTheme) Color.White else Color(0xFF0F172A))
    } else {
        BorderStroke(1.dp, Color(0x2BFFFFFF))
    }

    val headerTextColor = if (isHighContrast) {
        if (isDarkTheme) Color(0xFF00E5FF) else Color(0xFF0284C7)
    } else {
        Color(0xFF4EA8DE)
    }

    val primaryTextColor = if (isHighContrast) {
        if (isDarkTheme) Color.White else Color(0xFF0F172A)
    } else {
        Color(0xFFF8F9FA)
    }

    val secondaryTextColor = if (isHighContrast) {
        if (isDarkTheme) Color(0xFFE2E8F0) else Color(0xFF334155)
    } else {
        Color(0xFF9091B0)
    }

    val badgeBackground = if (isHighContrast) {
        if (isDarkTheme) Color(0xFF0E2433) else Color(0xFFE0F2FE)
    } else {
        Color(0x264EA8DE)
    }

    val pillBackground = if (isHighContrast) {
        if (isDarkTheme) Color(0xFF1E1E26) else Color(0xFFE5E7EB)
    } else {
        Color(0x0EFFFFFF)
    }

    val pillBorder = if (isHighContrast) {
        BorderStroke(1.5.dp, if (isDarkTheme) Color.White else Color(0xFF1F2937))
    } else {
        BorderStroke(0.8.dp, Color(0x1AFFFFFF))
    }

    // Verbal summary for elderly screen readers
    val accessibilityDescription = remember(rasiInfo, todayActiveStar, lang, horoscopeText) {
        val title = if (lang == AppLang.TA) "இன்றைய ராசி பலன் விவரம்" else "Daily Horoscope Summary"
        val rasiStr = "${rasiInfo.nameTa} (${rasiInfo.nameEn})"
        val elementStr = if (lang == AppLang.TA) "பூதம்: $elementText" else "Element: $elementText"
        val starStr = if (lang == AppLang.TA) "இன்றைய நட்சத்திரம்: ${todayActiveStar.nameTa}" else "Current Star: ${todayActiveStar.nameEn}"
        "$title. $rasiStr. $elementStr. $starStr. $horoscopeText"
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .semantics(mergeDescendants = true) {
                contentDescription = accessibilityDescription
            },
        colors = CardDefaults.cardColors(containerColor = cardBackground),
        shape = RoundedCornerShape(24.dp),
        border = cardBorder
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    if (isHighContrast) {
                        androidx.compose.ui.graphics.Brush.linearGradient(
                            colors = listOf(cardBackground, cardBackground)
                        )
                    } else {
                        androidx.compose.ui.graphics.Brush.linearGradient(
                            colors = listOf(
                                Color(0x249D4EDD), // Mystic Amethyst with soft glow
                                Color(0x04151635),
                                Color(0x204EA8DE)  // Celeste highlight
                            )
                        )
                    }
                )
                .padding(20.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                // Header row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = if (isHighContrast) badgeBackground else Color(0x269D4EDD),
                            border = BorderStroke(if (isHighContrast) 2.dp else 1.dp, if (isHighContrast) primaryTextColor else Color(0x409D4EDD)),
                            modifier = Modifier.size(44.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = zodiacGlyph,
                                    fontSize = 24.sp,
                                    color = primaryTextColor
                                )
                            }
                        }
                        Column {
                            Text(
                                text = if (lang == AppLang.TA) "தினசரி ராசி பலன்" else "DAILY HOROSCOPE",
                                fontSize = if (isHighContrast) 12.sp else 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = headerTextColor,
                                letterSpacing = 1.2.sp
                            )
                            Text(
                                text = "${rasiInfo.nameTa} (${rasiInfo.nameEn})",
                                fontSize = if (isHighContrast) 20.sp else 18.sp,
                                fontWeight = FontWeight.Black,
                                color = primaryTextColor
                            )
                        }
                    }

                    // Element Badge
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(badgeBackground)
                            .border(BorderStroke(if (isHighContrast) 1.5.dp else 1.dp, headerTextColor), RoundedCornerShape(20.dp))
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Text(
                            text = elementText,
                            fontSize = if (isHighContrast) 11.sp else 9.sp,
                            fontWeight = FontWeight.Black,
                            color = if (isHighContrast) primaryTextColor else headerTextColor
                        )
                    }
                }

                Divider(
                    color = if (isHighContrast) primaryTextColor.copy(alpha = 0.5f) else Color(0x12FFFFFF),
                    thickness = if (isHighContrast) 2.dp else 1.dp
                )

                // Body text (mystical, elegant, high legibility)
                Text(
                    text = horoscopeText,
                    fontSize = if (isHighContrast) 16.sp else 14.sp,
                    fontWeight = if (isHighContrast) FontWeight.Bold else FontWeight.Normal,
                    color = primaryTextColor,
                    lineHeight = if (isHighContrast) 24.sp else 22.sp
                )

                // Today's details grid (Moon Star and planet) using Glass pills
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Nakshatra Pill
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(pillBackground)
                            .then(if (isHighContrast) Modifier.border(pillBorder) else Modifier.border(0.8.dp, Color(0x1AFFFFFF), RoundedCornerShape(12.dp)))
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text("⭐", fontSize = if (isHighContrast) 18.sp else 14.sp)
                        Column {
                            Text(
                                text = if (lang == AppLang.TA) "இன்றைய விண்மீன்" else "CURRENT STAR",
                                fontSize = if (isHighContrast) 10.sp else 9.sp,
                                fontWeight = FontWeight.Black,
                                color = secondaryTextColor
                            )
                            Text(
                                text = todayActiveStar.nameEn,
                                fontSize = if (isHighContrast) 14.sp else 12.sp,
                                fontWeight = FontWeight.Black,
                                color = primaryTextColor
                            )
                        }
                    }

                    // Planet Pill
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(pillBackground)
                            .then(if (isHighContrast) Modifier.border(pillBorder) else Modifier.border(0.8.dp, Color(0x1AFFFFFF), RoundedCornerShape(12.dp)))
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text("🪐", fontSize = if (isHighContrast) 18.sp else 14.sp)
                        Column {
                            Text(
                                text = if (lang == AppLang.TA) "ஆளும் கிரகம்" else "RULING PLANET",
                                fontSize = if (isHighContrast) 10.sp else 9.sp,
                                fontWeight = FontWeight.Black,
                                color = secondaryTextColor
                            )
                            Text(
                                text = todayActiveStar.planet,
                                fontSize = if (isHighContrast) 14.sp else 12.sp,
                                fontWeight = FontWeight.Black,
                                color = primaryTextColor
                            )
                        }
                    }
                }

                // Call to actions or active buttons with beautiful glows
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Updated: Today, ${LocalDate.now().format(DateTimeFormatter.ofPattern("dd MMM"))}",
                        fontSize = if (isHighContrast) 12.sp else 11.sp,
                        color = secondaryTextColor,
                        fontWeight = FontWeight.Bold
                    )

                    Button(
                        onClick = {
                            // Quick refresh or toggle details
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isHighContrast) (if (isDarkTheme) Color.White else Color(0xFF1E2937)) else Color(0xFF9D4EDD),
                            contentColor = if (isHighContrast) (if (isDarkTheme) Color.Black else Color.White) else Color.White
                        ),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                        modifier = Modifier.height(44.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = if (lang == AppLang.TA) "மேலும் அறிய" else "Explore",
                                fontSize = if (isHighContrast) 14.sp else 12.sp,
                                fontWeight = FontWeight.Black
                            )
                            Text("✨", fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun GoogleCalendarSyncCard(
    lang: AppLang,
    upcomingEvents: List<UpcomingEvent>,
    isDarkTheme: Boolean,
    isHighContrast: Boolean,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var isSyncing by remember { mutableStateOf(false) }
    var syncResult by remember { mutableStateOf<Int?>(null) } // null = idle, -1 / -2 / positive = outcomes

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = androidx.activity.result.contract.ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val readGranted = permissions[android.Manifest.permission.READ_CALENDAR] ?: false
        val writeGranted = permissions[android.Manifest.permission.WRITE_CALENDAR] ?: false

        if (readGranted && writeGranted) {
            isSyncing = true
            val count = com.example.util.CalendarSyncHelper.syncEventsToGoogleCalendar(context, upcomingEvents)
            isSyncing = false
            syncResult = count
        } else {
            syncResult = -2 // Permission denied
        }
    }

    val cardBackground = if (isHighContrast) {
        if (isDarkTheme) Color(0xFF161622) else Color(0xFFF1F3F9)
    } else {
        Color(0x13FFFFFF)
    }

    val cardBorder = if (isHighContrast) {
        BorderStroke(2.5.dp, if (isDarkTheme) Color.White else Color(0xFF0F172A))
    } else {
        BorderStroke(1.dp, Color(0x2BFFFFFF))
    }

    val headerTextColor = if (isHighContrast) {
        if (isDarkTheme) Color(0xFF00E5FF) else Color(0xFF0284C7)
    } else {
        Color(0xFF4EA8DE)
    }

    val primaryTextColor = if (isHighContrast) {
        if (isDarkTheme) Color.White else Color(0xFF0F172A)
    } else {
        Color(0xFFF8F9FA)
    }

    val secondaryTextColor = if (isHighContrast) {
        if (isDarkTheme) Color(0xFFE2E8F0) else Color(0xFF334155)
    } else {
        Color(0xFF9091B0)
    }

    val accessibilityDesc = remember(lang, upcomingEvents.size, syncResult) {
        val title = if (lang == AppLang.TA) "கூகுள் காலண்டர் ஒத்திசைவு அட்டை" else "Google Calendar Syncing Card"
        val state = if (syncResult != null) {
            if (syncResult!! >= 0) "Status: Successfully synchronized $syncResult birthdays." else "Status: Sync failed or permission denied."
        } else "Status: Ready to sync."
        "$title. $state. Enabled standard alarms and warnings for ${upcomingEvents.size} registered lunar birthdays."
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .semantics(mergeDescendants = true) {
                contentDescription = accessibilityDesc
            },
        colors = CardDefaults.cardColors(containerColor = cardBackground),
        shape = RoundedCornerShape(20.dp),
        border = cardBorder
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    if (isHighContrast) {
                        androidx.compose.ui.graphics.Brush.linearGradient(
                            colors = listOf(cardBackground, cardBackground)
                        )
                    } else {
                        androidx.compose.ui.graphics.Brush.linearGradient(
                            colors = listOf(
                                Color(0x124EA8DE), // Celeste Blue transparent highlight
                                Color(0x02151635),
                                Color(0x109D4EDD)  // Mystic Amethyst transparent accent
                            )
                        )
                    }
                )
                .padding(18.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = if (isHighContrast) (if (isDarkTheme) Color(0xFF1E293B) else Color(0xFFE2E8F0)) else Color(0x224EA8DE),
                            modifier = Modifier.size(38.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text("📅", fontSize = 18.sp)
                            }
                        }
                        Column {
                            Text(
                                text = if (lang == AppLang.TA) "கூகுள் காலண்டர் ஒத்திசைவு" else "GOOGLE CALENDAR SYNC",
                                fontSize = if (isHighContrast) 11.sp else 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = headerTextColor,
                                letterSpacing = 1.2.sp
                            )
                            Text(
                                text = if (lang == AppLang.TA) "புஷ் அறிவிப்புகளுடன் ஒத்திசை" else "Sync Birthday Reminders",
                                fontSize = if (isHighContrast) 17.sp else 15.sp,
                                fontWeight = FontWeight.Black,
                                color = primaryTextColor
                            )
                        }
                    }

                    // Status pill
                    if (isSyncing) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = headerTextColor,
                            strokeWidth = 2.dp
                        )
                    } else if (syncResult != null) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    when {
                                        syncResult!! >= 0 -> if (isHighContrast) (if (isDarkTheme) Color(0xFF064E3B) else Color(0xFFD1FAE5)) else Color(0x334CAF50)
                                        else -> if (isHighContrast) (if (isDarkTheme) Color(0xFF7F1D1D) else Color(0xFFFEE2E2)) else Color(0x33F44336)
                                    }
                                )
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = when {
                                    syncResult!! >= 0 -> if (lang == AppLang.TA) "வெற்றி!" else "Synced!"
                                    else -> if (lang == AppLang.TA) "தோல்வி" else "Failed"
                                },
                                fontSize = if (isHighContrast) 11.sp else 9.sp,
                                fontWeight = FontWeight.Black,
                                color = if (syncResult!! >= 0) {
                                    if (isHighContrast) (if (isDarkTheme) Color(0xFF34D399) else Color(0xFF065F46)) else Color(0xFF81C784)
                                } else {
                                    if (isHighContrast) (if (isDarkTheme) Color(0xFFF87171) else Color(0xFF991B1B)) else Color(0xFFE57373)
                                }
                            )
                        }
                    }
                }

                Text(
                    text = if (lang == AppLang.TA) 
                        "உங்கள் குடும்ப நக்ஷத்திர பிறந்தநாள்கள் மற்றும் முக்கிய மைல்கற்களை உங்கள் சாதனத்தின் கூகுள் காலண்டரில் ஒத்திசைக்கவும். இது உங்களுக்கு சரியான நேரத்தில் புஷ் அறிவிப்புகளை அனுப்பும்."
                    else 
                        "Sync calculated lunar star birthdays and milestones with your personal Google Calendar account on this device. Standard alarms and persistent push notifications are automatically configured.",
                    fontSize = if (isHighContrast) 14.sp else 12.sp,
                    fontWeight = if (isHighContrast) FontWeight.Bold else FontWeight.Normal,
                    color = secondaryTextColor,
                    lineHeight = if (isHighContrast) 20.sp else 18.sp
                )

                // Detailed Sync Status Feed
                if (syncResult != null) {
                    val statusText = when (syncResult) {
                        -1 -> if (lang == AppLang.TA) "கூகுள் காலண்டர் கணக்கு எதுவும் கண்டறியப்படவில்லை." else "No active Google Calendar accounts found on database."
                        -2 -> if (lang == AppLang.TA) "காலண்டர் அனுமதி மறுக்கப்பட்டது." else "Calendar read/write permissions were denied."
                        else -> if (lang == AppLang.TA) "வெற்றிகரமாக $syncResult பிறந்தநாட்கள் ஒத்திசைக்கப்பட்டது!" else "Successfully synchronized $syncResult events with Google Calendar alerts!"
                    }
                    Text(
                        text = "• $statusText",
                        fontSize = if (isHighContrast) 14.sp else 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (syncResult!! >= 0) {
                            if (isHighContrast) (if (isDarkTheme) Color(0xFF34D399) else Color(0xFF065F46)) else Color(0xFF81C784)
                        } else {
                            if (isHighContrast) (if (isDarkTheme) Color(0xFFF87171) else Color(0xFF991B1B)) else Color(0xFFE57373)
                        }
                    )
                }

                Button(
                    onClick = {
                        val permissions = arrayOf(
                            android.Manifest.permission.READ_CALENDAR,
                            android.Manifest.permission.WRITE_CALENDAR
                        )
                        permissionLauncher.launch(permissions)
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isHighContrast) (if (isDarkTheme) Color.White else Color(0xFF1E293B)) else Color(0xFF4EA8DE),
                        contentColor = if (isHighContrast) (if (isDarkTheme) Color.Black else Color.White) else Color.White
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Text(
                        text = if (lang == AppLang.TA) "கூகுள் காலண்டருடன் ஒத்திசைக்கவும் ✨" else "Sync with Google Calendar ✨",
                        fontSize = if (isHighContrast) 15.sp else 13.sp,
                        fontWeight = FontWeight.Black
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun DashboardTab(
    viewModel: ReminderViewModel,
    lang: AppLang,
    upcomingEvents: List<UpcomingEvent>,
    todayActiveStar: NakshatraInfo,
    isDarkTheme: Boolean,
    isHighContrast: Boolean,
    onHighContrastToggle: (Boolean) -> Unit,
    onAddMilestoneClick: () -> Unit
) {
    val contacts by viewModel.allContacts.collectAsStateWithLifecycle()
    val documents by viewModel.allDocuments.collectAsStateWithLifecycle()
    val milestones by viewModel.allMilestones.collectAsStateWithLifecycle()

    var calendarYear by remember { mutableStateOf(LocalDate.now().year) }
    var calendarMonth by remember { mutableStateOf(LocalDate.now().monthValue) } // 1-12
    var selectedDay by remember { mutableStateOf<LocalDate?>(LocalDate.now()) }
    var showAsGrid by remember { mutableStateOf(true) }

    // List of events in selected year/month dynamically
    val monthEvents = remember(contacts, documents, milestones, calendarYear, calendarMonth) {
        val eventsList = mutableListOf<UpcomingEvent>()
        val dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")

        contacts.forEach { contact ->
            try {
                val dob = LocalDate.parse(contact.dateOfBirth, dateFormatter)
                val age = calendarYear - dob.year

                // Nakshatra Birthday
                val starBday = AstroEngine.findNakshatraBirthdayForYear(
                    birthNakshatraId = contact.birthStarId,
                    birthTamilMonthId = contact.birthMonthId,
                    targetYear = calendarYear
                )
                if (starBday.monthValue == calendarMonth) {
                    val starInfo = AstroEngine.NAKSHATRAS.getOrNull(contact.birthStarId - 1) ?: AstroEngine.NAKSHATRAS[0]
                    eventsList.add(
                        UpcomingEvent(
                            id = "star_${contact.id}_$calendarYear",
                            title = if (lang == AppLang.TA) "${contact.name}-ன் நட்சத்திரப் பிறந்தநாள்" else "${contact.name}'s Star Birthday",
                            date = starBday,
                            type = EventType.STAR_BIRTHDAY,
                            subtitle = if (lang == AppLang.TA) "வயது: ${age} • ${starInfo.nameTa} (${starInfo.nameEn})" else "Celebrating ${age} Years • ${starInfo.nameTa} (${starInfo.nameEn}) • ${starBday.format(DateTimeFormatter.ofPattern("dd MMM yyyy"))}",
                            daysRemaining = ChronoUnit.DAYS.between(LocalDate.now(), starBday),
                            originName = contact.name,
                            relationship = contact.relationship
                        )
                    )
                }

                // Gregorian Birthday
                val gregBday = dob.withYear(calendarYear)
                if (gregBday.monthValue == calendarMonth) {
                    eventsList.add(
                        UpcomingEvent(
                            id = "greg_${contact.id}_$calendarYear",
                            title = if (lang == AppLang.TA) "${contact.name}-ன் சூரியப் பிறந்தநாள்" else "${contact.name}'s Birthday (Gregorian)",
                            date = gregBday,
                            type = EventType.GREGORIAN_BIRTHDAY,
                            subtitle = if (lang == AppLang.TA) "இவ்வாண்டு வயது: ${age}" else "${age}th Birthday • ${gregBday.format(DateTimeFormatter.ofPattern("dd MMM"))}",
                            daysRemaining = ChronoUnit.DAYS.between(LocalDate.now(), gregBday),
                            originName = contact.name,
                            relationship = contact.relationship
                        )
                    )
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        documents.forEach { doc ->
            try {
                val expiry = LocalDate.parse(doc.expiryDate, dateFormatter)
                if (expiry.year == calendarYear && expiry.monthValue == calendarMonth) {
                    eventsList.add(
                        UpcomingEvent(
                            id = "doc_${doc.id}",
                            title = "${doc.type} Renewal",
                            date = expiry,
                            type = EventType.DOCUMENT_EXPIRY,
                            subtitle = if (lang == AppLang.TA) "காலாவதி: ${expiry.format(DateTimeFormatter.ofPattern("dd MMM yyyy"))}" else "Expires on ${expiry.format(DateTimeFormatter.ofPattern("dd MMM yyyy"))} • Lead warnings active",
                            daysRemaining = ChronoUnit.DAYS.between(LocalDate.now(), expiry),
                            originName = doc.type
                        )
                    )
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        milestones.forEach { m ->
            try {
                val mDate = LocalDate.parse(m.date, dateFormatter)
                val anniversary = mDate.withYear(calendarYear)
                if (anniversary.monthValue == calendarMonth) {
                    val yearsElapsed = calendarYear - mDate.year
                    val label = if (yearsElapsed > 0) " (${yearsElapsed}th Anniversary)" else ""
                    eventsList.add(
                        UpcomingEvent(
                            id = "milestone_${m.id}_$calendarYear",
                            title = m.name,
                            date = anniversary,
                            type = EventType.MILESTONE,
                            subtitle = "${m.type}$label • ${anniversary.format(DateTimeFormatter.ofPattern("dd MMM yyyy"))}",
                            daysRemaining = ChronoUnit.DAYS.between(LocalDate.now(), anniversary),
                            originName = m.name
                        )
                    )
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        eventsList.sortedBy { it.date.dayOfMonth }
    }

    val daysWithEvents = remember(monthEvents) {
        monthEvents.groupBy { it.date }
    }

    val daysInMonthList = remember(calendarYear, calendarMonth) {
        val firstDayOfMonth = LocalDate.of(calendarYear, calendarMonth, 1)
        val dayOfWeekValue = firstDayOfMonth.dayOfWeek.value // 1 = Mon ... 7 = Sun
        val startOffset = if (dayOfWeekValue == 7) 0 else dayOfWeekValue
        val totalDays = firstDayOfMonth.lengthOfMonth()
        
        val list = mutableListOf<LocalDate?>()
        for (i in 0 until startOffset) {
            list.add(null)
        }
        for (dayNum in 1..totalDays) {
            list.add(LocalDate.of(calendarYear, calendarMonth, dayNum))
        }
        val mod = list.size % 7
        if (mod > 0) {
            for (i in 0 until (7 - mod)) {
                list.add(null)
            }
        }
        list
    }

    val weeks = remember(daysInMonthList) {
        daysInMonthList.chunked(7)
    }

    val monthName = remember(calendarMonth, lang) {
        when (calendarMonth) {
            1 -> if (lang == AppLang.TA) "ஜனவரி (தை - மாசி)" else "January"
            2 -> if (lang == AppLang.TA) "பிப்ரவரி (மாசி - பங்குனி)" else "February"
            3 -> if (lang == AppLang.TA) "மார்ச் (பங்குனி - சித்திரை)" else "March"
            4 -> if (lang == AppLang.TA) "ஏப்ரல் (சித்திரை - வைகாசி)" else "April"
            5 -> if (lang == AppLang.TA) "மே (வைகாசி - ஆனி)" else "May"
            6 -> if (lang == AppLang.TA) "ஜூன் (ஆனி - ஆடி)" else "June"
            7 -> if (lang == AppLang.TA) "ஜூலை (ஆடி - ஆவணி)" else "July"
            8 -> if (lang == AppLang.TA) "ஆகஸ்ட் (ஆவணி - புரட்டாசி)" else "August"
            9 -> if (lang == AppLang.TA) "செப்டம்பர் (புரட்டாசி - ஐப்பசி)" else "September"
            10 -> if (lang == AppLang.TA) "அக்டோபர் (ஐப்பசி - கார்த்திகை)" else "October"
            11 -> if (lang == AppLang.TA) "நவம்பர் (கார்த்திகை - மார்கழி)" else "November"
            12 -> if (lang == AppLang.TA) "டிசம்பர் (மார்கழி - தை)" else "December"
            else -> ""
        }
    }

    val weekdays = remember(lang) {
        if (lang == AppLang.TA) {
            listOf("ஞா", "தி", "செ", "பு", "வி", "வெ", "ச")
        } else {
            listOf("SUN", "MON", "TUE", "WED", "THU", "FRI", "SAT")
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("dashboard_scroll_column"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Accessible Elderly Assistant Toolbar card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics(mergeDescendants = true) {
                        contentDescription = if (lang == AppLang.TA) 
                            "வயதானவர்களுக்கான எளிதான வாசிப்பு அமைப்புகள். உயர் மாறுபாடு பயன்முறையை மாற்றவும்." 
                            else "Elderly easy reading controls. Toggle high contrast visual mode."
                    },
                colors = CardDefaults.cardColors(
                    containerColor = if (isHighContrast) (if (isDarkTheme) Color(0xFF1E293B) else Color(0xFFE2E8F0)) else Color(0x0CFFFFFF)
                ),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(if (isHighContrast) 2.dp else 1.dp, if (isHighContrast) (if (isDarkTheme) Color.White else Color(0xFF0F172A)) else Color(0x1BFFFFFF))
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text("👓", fontSize = 24.sp)
                        Column {
                            Text(
                                text = if (lang == AppLang.TA) "எளிதான வாசிப்பு" else "Elderly Easy Reading",
                                fontSize = if (isHighContrast) 16.sp else 14.sp,
                                fontWeight = FontWeight.Black,
                                color = if (isHighContrast) (if (isDarkTheme) Color.White else Color(0xFF0F172A)) else if (isDarkTheme) Color(0xFFF8F9FA) else Color(0xFF1F2937)
                            )
                            Text(
                                text = if (lang == AppLang.TA) "உயர் மாறுபாடு & பெரிய எழுத்துக்கள்" else "High contrast & clear text sizes",
                                fontSize = if (isHighContrast) 13.sp else 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isHighContrast) (if (isDarkTheme) Color(0xFFCBD5E1) else Color(0xFF475569)) else Color(0xFF9091B0)
                            )
                        }
                    }

                    Switch(
                        checked = isHighContrast,
                        onCheckedChange = onHighContrastToggle,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = SaffronPrimary,
                            checkedTrackColor = SaffronPrimary.copy(alpha = 0.4f)
                        ),
                        modifier = Modifier.testTag("elderly_high_contrast_switch")
                    )
                }
            }
        }

        // Premium iOS-inspired glassmorphism (water finish) Daily Zodiac Profile Widget
        item {
            CosmicGlassmorphicZodiacWidget(
                lang = lang,
                todayActiveStar = todayActiveStar,
                isDarkTheme = isDarkTheme,
                isHighContrast = isHighContrast
            )
        }

        // High-Contrast Google Calendar Header Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, CardBorderColor)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    // Previous / Month Year Display / Next Button with large click targets
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Prev month
                        Button(
                            onClick = {
                                if (calendarMonth == 1) {
                                    calendarMonth = 12
                                    calendarYear -= 1
                                } else {
                                    calendarMonth -= 1
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                                contentColor = MaterialTheme.colorScheme.primary
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .height(52.dp)
                                .testTag("btn_prev_month")
                        ) {
                            Text(getString(lang, "cal_prev"), fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        }

                        // Month Year Text Display with overlap
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "$calendarYear",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                            )
                            Text(
                                text = monthName,
                                style = MaterialTheme.typography.titleMedium.copy(fontSize = 18.sp),
                                fontWeight = FontWeight.Black,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }

                        // Next month
                        Button(
                            onClick = {
                                if (calendarMonth == 12) {
                                    calendarMonth = 1
                                    calendarYear += 1
                                } else {
                                    calendarMonth += 1
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                                contentColor = MaterialTheme.colorScheme.primary
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .height(52.dp)
                                .testTag("btn_next_month")
                        ) {
                            Text(getString(lang, "cal_next"), fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Quick snap back to today button
                        Button(
                            onClick = {
                                calendarYear = LocalDate.now().year
                                calendarMonth = LocalDate.now().monthValue
                                selectedDay = LocalDate.now()
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = SaffronPrimary,
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                        ) {
                            Text(getString(lang, "cal_today"), fontWeight = FontWeight.Black, fontSize = 14.sp)
                        }

                        // Toggle Grid vs List
                        Button(
                            onClick = { showAsGrid = !showAsGrid },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1.5f)
                                .height(48.dp)
                        ) {
                            Text(
                                text = if (showAsGrid) getString(lang, "cal_list_view") else getString(lang, "cal_grid_view"),
                                fontWeight = FontWeight.Black,
                                fontSize = 13.sp
                            )
                        }
                    }
                }
            }
        }

        // Calendar Grid / Simple List
        if (showAsGrid) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.dp, CardBorderColor)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Weekday names S M T W T F S
                        Row(modifier = Modifier.fillMaxWidth()) {
                            weekdays.forEach { wName ->
                                Text(
                                    text = wName,
                                    modifier = Modifier.weight(1f),
                                    textAlign = TextAlign.Center,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Black,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                                )
                            }
                        }

                        Divider(color = CardBorderColor.copy(alpha = 0.4f))

                        // Render weeks
                        weeks.forEach { week ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                week.forEach { cellDate ->
                                    if (cellDate == null) {
                                        Box(modifier = Modifier.weight(1f).aspectRatio(1f))
                                    } else {
                                        val isSelected = cellDate == selectedDay
                                        val isToday = cellDate == LocalDate.now()
                                        
                                        val dayEvs = daysWithEvents[cellDate] ?: emptyList()
                                        
                                        val containerColor = when {
                                            isSelected -> if (isHighContrast) {
                                                if (isDarkTheme) Color.White else Color(0xFF0F172A)
                                            } else {
                                                MaterialTheme.colorScheme.primary
                                            }
                                            isToday -> if (isHighContrast) {
                                                if (isDarkTheme) Color(0xFF1E293B) else Color(0xFFE2E8F0)
                                            } else {
                                                SaffronPrimary.copy(alpha = 0.2f)
                                            }
                                            else -> Color.Transparent
                                        }
                                        
                                        val textColor = when {
                                            isSelected -> if (isHighContrast) {
                                                if (isDarkTheme) Color.Black else Color.White
                                             } else {
                                                 Color.White
                                             }
                                             isToday -> if (isHighContrast) {
                                                 if (isDarkTheme) Color(0xFF00E5FF) else Color(0xFF0284C7)
                                             } else {
                                                 SaffronPrimary
                                             }
                                             else -> if (isHighContrast) {
                                                 if (isDarkTheme) Color.White else Color(0xFF0F172A)
                                             } else {
                                                 MaterialTheme.colorScheme.onSurface
                                             }
                                        }
                                        
                                        val borderStroke = when {
                                            isSelected -> if (isHighContrast) BorderStroke(2.dp, if (isDarkTheme) Color.Black else Color.White) else null
                                            isToday -> BorderStroke(if (isHighContrast) 3.dp else 2.dp, if (isHighContrast) (if (isDarkTheme) Color(0xFF00E5FF) else Color(0xFF0284C7)) else SaffronPrimary)
                                            dayEvs.isNotEmpty() -> BorderStroke(if (isHighContrast) 2.dp else 1.2.dp, if (isHighContrast) (if (isDarkTheme) Color.White else Color(0xFF1F2937)) else MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
                                            isHighContrast -> BorderStroke(1.dp, if (isDarkTheme) Color(0xFF334155) else Color(0xFFCBD5E1))
                                            else -> null
                                        }

                                        val cellAccessibilityDesc = remember(cellDate, isSelected, isToday, dayEvs.size, lang) {
                                            val dayStr = if (lang == AppLang.TA) "${cellDate.dayOfMonth} ஆம் தேதி." else "Day ${cellDate.dayOfMonth}."
                                            val statusStr = when {
                                                isSelected && isToday -> if (lang == AppLang.TA) "இன்றைய நாள் மற்றும் தேர்ந்தெடுக்கப்பட்டுள்ளது." else "Today and selected."
                                                isSelected -> if (lang == AppLang.TA) "தேர்ந்தெடுக்கப்பட்டுள்ளது." else "Selected."
                                                isToday -> if (lang == AppLang.TA) "இன்றைய நாள்." else "Today."
                                                else -> ""
                                            }
                                            val evsCount = if (dayEvs.isEmpty()) {
                                                if (lang == AppLang.TA) "நிகழ்வுகள் எதுவும் இல்லை." else "No events."
                                            } else {
                                                if (lang == AppLang.TA) "${dayEvs.size} பிறந்தநாள் நிகழ்வுகள் உள்ளன." else "${dayEvs.size} birthday events."
                                            }
                                            "$dayStr $statusStr $evsCount"
                                        }

                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .aspectRatio(1f)
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(containerColor)
                                                .then(if (borderStroke != null) Modifier.border(borderStroke, RoundedCornerShape(10.dp)) else Modifier)
                                                .clickable { selectedDay = cellDate }
                                                .semantics { contentDescription = cellAccessibilityDesc }
                                                .testTag("day_cell_${cellDate.dayOfMonth}"),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Column(
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                verticalArrangement = Arrangement.Center
                                            ) {
                                                Text(
                                                    text = "${cellDate.dayOfMonth}",
                                                    fontWeight = if (isSelected || isToday) FontWeight.Black else FontWeight.Bold,
                                                    fontSize = 15.sp,
                                                    color = textColor
                                                )
                                                
                                                if (dayEvs.isNotEmpty() && !isSelected) {
                                                    Spacer(modifier = Modifier.height(2.dp))
                                                    Row(
                                                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        dayEvs.take(3).forEach { ev ->
                                                            val dotC = when (ev.type) {
                                                                EventType.STAR_BIRTHDAY -> SaffronPrimary
                                                                EventType.GREGORIAN_BIRTHDAY -> DeepRedSecondary
                                                                EventType.DOCUMENT_EXPIRY -> Color(0xFFD32F2F)
                                                                EventType.MILESTONE -> BadgeBlue
                                                            }
                                                            Box(
                                                                modifier = Modifier
                                                                    .size(5.dp)
                                                                    .clip(CircleShape)
                                                                    .background(dotC)
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Active Day Astro Details and Schedule (Grid Mode)
        if (showAsGrid) {
            item {
                selectedDay?.let { selDate ->
                    val (starInfo, monthInfo) = remember(selDate) {
                        AstroEngine.calculateBirthDetails(selDate)
                    }
                    val rasiInfo = remember(selDate) {
                        AstroEngine.getRasiForBirth(selDate.toString(), null)
                    }
                    
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.25f)),
                        shape = RoundedCornerShape(20.dp),
                        border = BorderStroke(1.dp, CardBorderColor.copy(alpha = 0.6f))
                    ) {
                        Column(modifier = Modifier.padding(18.dp)) {
                            Text(
                                text = "${getString(lang, "cal_selected_day")}: ${selDate.format(DateTimeFormatter.ofPattern("dd MMMM yyyy"))}",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Black,
                                color = MaterialTheme.colorScheme.primary,
                                letterSpacing = 1.sp
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(CircleShape)
                                        .background(SaffronPrimary.copy(alpha = 0.12f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("🔮", fontSize = 22.sp)
                                }
                                Column {
                                    Text(
                                        text = "${starInfo.nameTa} (${starInfo.nameEn}) Nakshatram",
                                        style = MaterialTheme.typography.bodyLarge,
                                        fontWeight = FontWeight.Black,
                                        color = SaffronPrimary
                                    )
                                    Text(
                                        text = "${getString(lang, "birth_month")}: ${monthInfo.nameTa} (${monthInfo.nameEn}) • ${getString(lang, "rasi")}: ${rasiInfo.nameTa} (${rasiInfo.nameEn})",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.9f)
                                    )
                                    Text(
                                        text = "${getString(lang, "ruling_planet")}: ${starInfo.planet} • ${getString(lang, "star_symbol")}: ${starInfo.symbol}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                                    )
                                }
                            }
                            
                            Divider(modifier = Modifier.padding(vertical = 12.dp), color = CardBorderColor.copy(alpha = 0.5f))
                            
                            val activeEvents = monthEvents.filter { it.date == selDate }
                            if (activeEvents.isEmpty()) {
                                Text(
                                    text = getString(lang, "cal_no_events"),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                                )
                            } else {
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    activeEvents.forEach { ev ->
                                        DashboardEventCard(event = ev, lang = lang)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Entire Month Agenda Schedule (List Mode)
        if (!showAsGrid) {
            if (monthEvents.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 40.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = getString(lang, "cal_no_events"),
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            } else {
                items(monthEvents) { event ->
                    DashboardEventCard(event = event, lang = lang)
                }
            }
        }

        // Premium Google Calendar Syncing Widget
        item {
            GoogleCalendarSyncCard(
                lang = lang,
                upcomingEvents = upcomingEvents,
                isDarkTheme = isDarkTheme,
                isHighContrast = isHighContrast
            )
        }

        // Color Codes Legend for All Aged Compatibility
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, CardBorderColor)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = getString(lang, "cal_legend"),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Black,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Box(modifier = Modifier.size(12.dp).clip(CircleShape).background(SaffronPrimary))
                            Text(text = getString(lang, "star_bday") + " (Natchathiram)", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Box(modifier = Modifier.size(12.dp).clip(CircleShape).background(DeepRedSecondary))
                            Text(text = getString(lang, "greg_bday") + " (Solar Birthday)", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Box(modifier = Modifier.size(12.dp).clip(CircleShape).background(Color(0xFFD32F2F)))
                            Text(text = getString(lang, "document_renewals") + " (Alert Warnings)", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Box(modifier = Modifier.size(12.dp).clip(CircleShape).background(BadgeBlue))
                            Text(text = getString(lang, "milestones") + " (Anniversaries)", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }

        // Add Milestone Trigger Card
        item {
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .border(1.dp, CardBorderColor, RoundedCornerShape(12.dp))
                    .clickable { onAddMilestoneClick() }
                    .padding(14.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Add Icon",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Text(
                        text = getString(lang, "add_milestone"),
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = "Info Icon",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp)
                )
            }
        }

        // Lunisolar Birth Star Predictor Tool
        item {
            StarBirthdayPredictorCard(lang = lang)
        }

        // Mock Notification Warning Info Card at bottom
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, CardBorderColor.copy(alpha = 0.6f)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Notifications,
                            contentDescription = "Notification Detail",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = getString(lang, "noti_title"),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Black,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = getString(lang, "noti_desc"),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f),
                        lineHeight = 16.sp
                    )
                }
            }
        }
    }
}

@Composable
fun DashboardEventCard(
    event: UpcomingEvent,
    lang: AppLang
) {
    val cardBg = remember(event.type) {
        when (event.type) {
            EventType.STAR_BIRTHDAY -> SaffronPrimary.copy(alpha = 0.04f)
            EventType.GREGORIAN_BIRTHDAY -> DeepRedSecondary.copy(alpha = 0.03f)
            EventType.DOCUMENT_EXPIRY -> Color(0xFFD32F2F).copy(alpha = 0.04f)
            EventType.MILESTONE -> BadgeBlue.copy(alpha = 0.04f)
        }
    }

    val themeAccent = remember(event.type) {
        when (event.type) {
            EventType.STAR_BIRTHDAY -> SaffronPrimary
            EventType.GREGORIAN_BIRTHDAY -> DeepRedSecondary
            EventType.DOCUMENT_EXPIRY -> Color(0xFFD32F2F)
            EventType.MILESTONE -> BadgeBlue
        }
    }

    val iconType = remember(event.type) {
        when (event.type) {
            EventType.STAR_BIRTHDAY -> Icons.Default.Star
            EventType.GREGORIAN_BIRTHDAY -> Icons.Default.Person
            EventType.DOCUMENT_EXPIRY -> Icons.Default.Warning
            EventType.MILESTONE -> Icons.Default.Info
        }
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("event_card_${event.id}"),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.2.dp, themeAccent.copy(alpha = 0.25f)),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier
                .background(cardBg)
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Icon Badge
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(themeAccent.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = iconType,
                    contentDescription = "Event Logo",
                    tint = themeAccent,
                    modifier = Modifier.size(22.dp)
                )
            }

            // Info Column
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = event.title,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (event.relationship != null) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(themeAccent.copy(alpha = 0.08f))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = event.relationship,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = themeAccent
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = event.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                    lineHeight = 16.sp
                )
            }

            // Countdown Badge
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.Center
            ) {
                val colorScheme = MaterialTheme.colorScheme
                val days = event.daysRemaining
                val (bgC, textC, label) = remember(days, colorScheme) {
                    when {
                        days == 0L -> Triple(Color(0xFFD32F2F), Color.White, getString(lang, "today"))
                        days == 1L -> Triple(AlertOrange, Color.White, getString(lang, "tomorrow"))
                        days <= 7L -> Triple(themeAccent, Color.White, "In $days d")
                        else -> Triple(colorScheme.surfaceVariant, colorScheme.onSurfaceVariant, "In $days d")
                    }
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(bgC)
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label,
                        fontWeight = FontWeight.Black,
                        fontSize = 11.sp,
                        color = textC
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContactsTab(
    contacts: List<Contact>,
    lang: AppLang,
    onContactClick: (Contact) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var relationshipFilter by remember { mutableStateOf("All") }

    val filteredContacts = remember(contacts, searchQuery, relationshipFilter) {
        contacts.filter {
            val matchesSearch = it.name.contains(searchQuery, ignoreCase = true)
            val matchesFilter = relationshipFilter == "All" || it.relationship == relationshipFilter
            matchesSearch && matchesFilter
        }
    }

    val relationsList = listOf("All", "Self", "Father", "Mother", "Spouse", "Son", "Daughter", "Brother", "Sister", "Friend")

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("contacts_tab_column"),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                text = "${getString(lang, "tab_contacts")} (${contacts.size})",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Black,
                color = MaterialTheme.colorScheme.primary
            )
        }

        // Search bar
        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("contacts_search_bar"),
                placeholder = { Text(getString(lang, "edit") + " / Match Name...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search") },
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = CardBorderColor
                ),
                singleLine = true
            )
        }

        // Filter chips of relationships
        item {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(relationsList) { relation ->
                    val isSelected = relationshipFilter == relation
                    FilterChip(
                        selected = isSelected,
                        onClick = { relationshipFilter = relation },
                        label = { Text(relation, fontSize = 11.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                            selectedLabelColor = MaterialTheme.colorScheme.primary
                        )
                    )
                }
            }
        }

        if (filteredContacts.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 40.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = getString(lang, "no_contacts"),
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        } else {
            items(filteredContacts) { contact ->
                ContactCardItem(contact = contact, lang = lang, onClick = { onContactClick(contact) })
            }
        }
    }
}

@Composable
fun ContactCardItem(
    contact: Contact,
    lang: AppLang,
    onClick: () -> Unit
) {
    val starInfo = remember(contact.birthStarId) {
        AstroEngine.NAKSHATRAS.getOrNull(contact.birthStarId - 1) ?: AstroEngine.NAKSHATRAS[0]
    }
    val rasiInfo = remember(contact.dateOfBirth, contact.timeOfBirth) {
        AstroEngine.getRasiForBirth(contact.dateOfBirth, contact.timeOfBirth)
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .testTag("contact_card_${contact.id}"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, CardBorderColor)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Profile Icon representation
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = contact.name.take(1).uppercase(),
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            fontSize = 16.sp
                        )
                    }
                    Column {
                        Text(
                            text = contact.name,
                            fontWeight = FontWeight.Black,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.08f))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = contact.relationship,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
                
                // Icon pointing to details
                Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = "Details",
                    tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.6f)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))
            Divider(color = CardBorderColor.copy(alpha = 0.5f))
            Spacer(modifier = Modifier.height(14.dp))

            // Dual Mode Dates Side-by-Side (FLAGSHIP UX Requirement)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Gregorian Solar
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.DateRange,
                            contentDescription = "Solar Icon",
                            tint = DeepRedSecondary,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = getString(lang, "greg_bday"),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = DeepRedSecondary
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = LocalDate.parse(contact.dateOfBirth).format(DateTimeFormatter.ofPattern("dd MMM yyyy")),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                // Tamil Nakshatra Lunar
                Column(modifier = Modifier.weight(1.2f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = "Star Icon",
                            tint = SaffronPrimary,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = getString(lang, "star_bday"),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = SaffronPrimary
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "${starInfo.nameTa} (${starInfo.nameEn})",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Black,
                        color = SaffronPrimary
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "${rasiInfo.nameTa} (${rasiInfo.nameEn})",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                }
            }
        }
    }
}

@Composable
fun DocumentsTab(
    documents: List<Document>,
    lang: AppLang,
    onDocClick: (Document) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("documents_tab_column"),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                text = "${getString(lang, "document_renewals")} (${documents.size})",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Black,
                color = MaterialTheme.colorScheme.primary
            )
        }

        if (documents.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 40.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = getString(lang, "no_docs"),
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        } else {
            items(documents) { doc ->
                DocumentCardItem(doc = doc, lang = lang, onClick = { onDocClick(doc) })
            }
        }
    }
}

@Composable
fun DocumentCardItem(
    doc: Document,
    lang: AppLang,
    onClick: () -> Unit
) {
    val expiry = remember(doc.expiryDate) { LocalDate.parse(doc.expiryDate) }
    val today = remember { LocalDate.now() }
    val daysRemaining = remember(expiry) { ChronoUnit.DAYS.between(today, expiry) }

    // Warning bar status logic
    val (statusColor, statusLabel) = remember(daysRemaining) {
        when {
            daysRemaining < 0 -> Pair(Color(0xFFD32F2F), "Expired")
            daysRemaining <= 15 -> Pair(Color(0xFFD32F2F), "Urgent Renew!")
            daysRemaining <= 90 -> Pair(AlertOrange, "Expiring Soon")
            else -> Pair(Color(46, 125, 50), "Secure")
        }
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .testTag("document_card_${doc.id}"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, CardBorderColor)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(statusColor.copy(alpha = 0.1f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = "Doc",
                            tint = statusColor,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Column {
                        Text(
                            text = doc.type,
                            fontWeight = FontWeight.Black,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (!doc.number.isNullOrBlank()) {
                            Text(
                                text = doc.number,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(statusColor.copy(alpha = 0.1f))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = statusLabel,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        color = statusColor
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            Divider(color = CardBorderColor.copy(alpha = 0.5f))
            Spacer(modifier = Modifier.height(12.dp))

            // Expiry Date and countdown progress
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = getString(lang, "expiry_date"),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                    )
                    Text(
                        text = expiry.format(DateTimeFormatter.ofPattern("dd MMM yyyy")),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "Countdown",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                    )
                    Text(
                        text = if (daysRemaining >= 0) "$daysRemaining ${getString(lang, "days_left")}" else "Expired",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Black,
                        color = statusColor
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            
            // Progress Bar simulation
            val progressFraction = remember(daysRemaining) {
                ((daysRemaining.toFloat() / 365f).coerceIn(0f, 1f))
            }
            LinearProgressIndicator(
                progress = progressFraction,
                color = statusColor,
                trackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.1f),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(CircleShape)
            )
        }
    }
}

@Composable
fun FamilyTreeTab(
    contacts: List<Contact>,
    lang: AppLang,
    onContactClick: (Contact) -> Unit
) {
    val treeCategories = listOf(
        Pair("Self", listOf("Self")),
        Pair("Inner Circle (Spouses & Children)", listOf("Spouse", "Son", "Daughter")),
        Pair("Elders (Parents & Grandparents)", listOf("Father", "Mother", "Grandfather", "Grandmother")),
        Pair("Siblings & Relatives", listOf("Brother", "Sister", "Other")),
        Pair("Friends & Colleagues", listOf("Friend", "Colleague"))
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("family_tree_column"),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = getString(lang, "relationship_summary"),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Black,
                color = MaterialTheme.colorScheme.primary
            )
        }

        if (contacts.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 40.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = getString(lang, "no_contacts"),
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        } else {
            items(treeCategories) { category ->
                val matchingContacts = contacts.filter { contact ->
                    category.second.contains(contact.relationship)
                }

                if (matchingContacts.isNotEmpty()) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = category.first,
                            fontWeight = FontWeight.Black,
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.9f)
                        )
                        Divider(color = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f))
                        matchingContacts.forEach { member ->
                            FamilyTreeMemberCard(member = member, lang = lang, onClick = { onContactClick(member) })
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun FamilyTreeMemberCard(
    member: Contact,
    lang: AppLang,
    onClick: () -> Unit
) {
    val starInfo = remember(member.birthStarId) {
        AstroEngine.NAKSHATRAS.getOrNull(member.birthStarId - 1) ?: AstroEngine.NAKSHATRAS[0]
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .testTag("family_member_${member.id}"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, CardBorderColor)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = member.name.take(1).uppercase(),
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = member.name,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
                Text(
                    text = member.relationship,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Medium
                )
            }
            Text(
                text = "${starInfo.nameTa} (${starInfo.nameEn})",
                fontWeight = FontWeight.Black,
                fontSize = 13.sp,
                color = SaffronPrimary
            )
        }
    }
}

// --- DIALOG CONSTRUCTS ---

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AddContactDialog(
    lang: AppLang,
    onDismiss: () -> Unit,
    onSave: (String, String, String?, String, String?) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var dob by remember { mutableStateOf("") } // YYYY-MM-DD
    var tob by remember { mutableStateOf("") } // HH:MM
    var relationship by remember { mutableStateOf("Self") }
    var notes by remember { mutableStateOf("") }

    val relationsList = listOf("Self", "Father", "Mother", "Spouse", "Son", "Daughter", "Brother", "Sister", "Grandfather", "Grandmother", "Friend", "Colleague", "Other")

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, CardBorderColor),
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 20.dp)
        ) {
            LazyColumn(
                modifier = Modifier
                    .padding(20.dp)
                    .testTag("add_contact_dialog_form"),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    Text(
                        text = getString(lang, "add_contact"),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Black,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                item {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Name") },
                        modifier = Modifier.fillMaxWidth().testTag("add_contact_name_field"),
                        shape = RoundedCornerShape(10.dp),
                        singleLine = true
                    )
                }

                item {
                    OutlinedTextField(
                        value = dob,
                        onValueChange = { dob = it },
                        label = { Text(getString(lang, "dob")) },
                        placeholder = { Text("e.g. 1990-03-15") },
                        modifier = Modifier.fillMaxWidth().testTag("add_contact_dob_field"),
                        shape = RoundedCornerShape(10.dp),
                        singleLine = true
                    )
                }

                item {
                    OutlinedTextField(
                        value = tob,
                        onValueChange = { tob = it },
                        label = { Text(getString(lang, "tob")) },
                        placeholder = { Text("e.g. 08:30") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        singleLine = true
                    )
                }

                item {
                    Text(
                        text = getString(lang, "relationship"),
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.bodySmall
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        relationsList.forEach { relation ->
                            val isSelected = relationship == relation
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.1f))
                                    .clickable { relationship = relation }
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = relation,
                                    color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                item {
                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        label = { Text(getString(lang, "notes")) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        maxLines = 3
                    )
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(onClick = onDismiss) {
                            Text(getString(lang, "cancel"), color = MaterialTheme.colorScheme.primary)
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = {
                                if (name.isNotBlank() && dob.isNotBlank()) {
                                    onSave(name, dob, tob, relationship, notes)
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                            modifier = Modifier.testTag("add_contact_save_btn")
                        ) {
                            Text(getString(lang, "save"), color = Color.White)
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EditContactDialog(
    contact: Contact,
    lang: AppLang,
    onDismiss: () -> Unit,
    onSave: (String, String, String?, String, String?) -> Unit
) {
    var name by remember { mutableStateOf(contact.name) }
    var dob by remember { mutableStateOf(contact.dateOfBirth) } // YYYY-MM-DD
    var tob by remember { mutableStateOf(contact.timeOfBirth ?: "") } // HH:MM
    var relationship by remember { mutableStateOf(contact.relationship) }
    var notes by remember { mutableStateOf(contact.notes ?: "") }

    val relationsList = listOf("Self", "Father", "Mother", "Spouse", "Son", "Daughter", "Brother", "Sister", "Grandfather", "Grandmother", "Friend", "Colleague", "Other")

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, CardBorderColor),
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 20.dp)
        ) {
            LazyColumn(
                modifier = Modifier
                    .padding(20.dp)
                    .testTag("edit_contact_dialog_form"),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    Text(
                        text = getString(lang, "edit_contact"),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Black,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                item {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Name") },
                        modifier = Modifier.fillMaxWidth().testTag("edit_contact_name_field"),
                        shape = RoundedCornerShape(10.dp),
                        singleLine = true
                    )
                }

                item {
                    OutlinedTextField(
                        value = dob,
                        onValueChange = { dob = it },
                        label = { Text(getString(lang, "dob")) },
                        placeholder = { Text("e.g. 1990-03-15") },
                        modifier = Modifier.fillMaxWidth().testTag("edit_contact_dob_field"),
                        shape = RoundedCornerShape(10.dp),
                        singleLine = true
                    )
                }

                item {
                    OutlinedTextField(
                        value = tob,
                        onValueChange = { tob = it },
                        label = { Text(getString(lang, "tob")) },
                        placeholder = { Text("e.g. 08:30") },
                        modifier = Modifier.fillMaxWidth().testTag("edit_contact_tob_field"),
                        shape = RoundedCornerShape(10.dp),
                        singleLine = true
                    )
                }

                item {
                    Text(
                        text = getString(lang, "relationship"),
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.bodySmall
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        relationsList.forEach { relation ->
                            val isSelected = relationship == relation
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.1f))
                                    .clickable { relationship = relation }
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = relation,
                                    color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                item {
                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        label = { Text(getString(lang, "notes")) },
                        modifier = Modifier.fillMaxWidth().testTag("edit_contact_notes_field"),
                        shape = RoundedCornerShape(10.dp),
                        maxLines = 3
                    )
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(onClick = onDismiss) {
                            Text(getString(lang, "cancel"), color = MaterialTheme.colorScheme.primary)
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = {
                                if (name.isNotBlank() && dob.isNotBlank()) {
                                    onSave(name, dob, tob, relationship, notes)
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                            modifier = Modifier.testTag("edit_contact_save_btn")
                        ) {
                            Text(getString(lang, "save"), color = Color.White)
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AddDocumentDialog(
    lang: AppLang,
    onDismiss: () -> Unit,
    onSave: (String, String?, String, String?, Int, String?) -> Unit
) {
    var type by remember { mutableStateOf("Passport") }
    var customType by remember { mutableStateOf("") }
    var number by remember { mutableStateOf("") }
    var expiryDate by remember { mutableStateOf("") }
    var issuingCountry by remember { mutableStateOf("") }
    var remindDays by remember { mutableStateOf("30") }
    var notes by remember { mutableStateOf("") }

    val templates = listOf("Passport", "Driving Licence", "Vehicle Insurance", "Health Insurance", "Aadhaar", "PAN Card", "Visa", "Subscription", "Other")

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, CardBorderColor),
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp)
        ) {
            LazyColumn(
                modifier = Modifier
                    .padding(20.dp)
                    .testTag("add_document_form"),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    Text(
                        text = getString(lang, "add_document"),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Black,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                item {
                    Text(
                        text = getString(lang, "doc_type"),
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.bodySmall
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        templates.forEach { temp ->
                            val isSelected = type == temp
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.1f))
                                    .clickable { type = temp }
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = temp,
                                    color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                if (type == "Other") {
                    item {
                        OutlinedTextField(
                            value = customType,
                            onValueChange = { customType = it },
                            label = { Text("Specify Custom Type") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp),
                            singleLine = true
                        )
                    }
                }

                item {
                    OutlinedTextField(
                        value = number,
                        onValueChange = { number = it },
                        label = { Text(getString(lang, "doc_number")) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        singleLine = true
                    )
                }

                item {
                    OutlinedTextField(
                        value = expiryDate,
                        onValueChange = { expiryDate = it },
                        label = { Text(getString(lang, "expiry_date")) },
                        placeholder = { Text("e.g. 2028-06-25") },
                        modifier = Modifier.fillMaxWidth().testTag("add_doc_expiry_field"),
                        shape = RoundedCornerShape(10.dp),
                        singleLine = true
                    )
                }

                item {
                    OutlinedTextField(
                        value = issuingCountry,
                        onValueChange = { issuingCountry = it },
                        label = { Text(getString(lang, "issuing_country")) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        singleLine = true
                    )
                }

                item {
                    OutlinedTextField(
                        value = remindDays,
                        onValueChange = { remindDays = it },
                        label = { Text(getString(lang, "remind_lead")) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        singleLine = true
                    )
                }

                item {
                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        label = { Text(getString(lang, "notes")) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        maxLines = 2
                    )
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(onClick = onDismiss) {
                            Text(getString(lang, "cancel"), color = MaterialTheme.colorScheme.primary)
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = {
                                val finalType = if (type == "Other") customType else type
                                if (finalType.isNotBlank() && expiryDate.isNotBlank()) {
                                    val lead = remindDays.toIntOrNull() ?: 30
                                    onSave(finalType, number, expiryDate, issuingCountry, lead, notes)
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                            modifier = Modifier.testTag("add_doc_save_btn")
                        ) {
                            Text(getString(lang, "save"), color = Color.White)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AddMilestoneDialog(
    lang: AppLang,
    onDismiss: () -> Unit,
    onSave: (String, String, String, String?) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var date by remember { mutableStateOf("") } // YYYY-MM-DD
    var type by remember { mutableStateOf("Anniversary") }
    var notes by remember { mutableStateOf("") }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, CardBorderColor),
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .testTag("add_milestone_form"),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = getString(lang, "add_milestone"),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Black,
                    color = MaterialTheme.colorScheme.primary
                )

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(getString(lang, "milestone_name")) },
                    modifier = Modifier.fillMaxWidth().testTag("add_milestone_name_field"),
                    shape = RoundedCornerShape(10.dp),
                    singleLine = true
                )

                OutlinedTextField(
                    value = date,
                    onValueChange = { date = it },
                    label = { Text(getString(lang, "milestone_date")) },
                    placeholder = { Text("e.g. 2012-05-18") },
                    modifier = Modifier.fillMaxWidth().testTag("add_milestone_date_field"),
                    shape = RoundedCornerShape(10.dp),
                    singleLine = true
                )

                OutlinedTextField(
                    value = type,
                    onValueChange = { type = it },
                    label = { Text(getString(lang, "milestone_type")) },
                    placeholder = { Text("e.g. Anniversary, Achievement, Memorial") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    singleLine = true
                )

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text(getString(lang, "notes")) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    maxLines = 2
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDismiss) {
                        Text(getString(lang, "cancel"), color = MaterialTheme.colorScheme.primary)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            if (name.isNotBlank() && date.isNotBlank()) {
                                onSave(name, date, type, notes)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        modifier = Modifier.testTag("add_milestone_save_btn")
                    ) {
                        Text(getString(lang, "save"), color = Color.White)
                    }
                }
            }
        }
    }
}

@Composable
fun ContactDetailDialog(
    contact: Contact,
    lang: AppLang,
    onDismiss: () -> Unit,
    onDelete: () -> Unit,
    onEdit: () -> Unit
) {
    val starInfo = remember(contact.birthStarId) {
        AstroEngine.NAKSHATRAS.getOrNull(contact.birthStarId - 1) ?: AstroEngine.NAKSHATRAS[0]
    }
    val monthInfo = remember(contact.birthMonthId) {
        AstroEngine.TAMIL_MONTHS.getOrNull(contact.birthMonthId) ?: AstroEngine.TAMIL_MONTHS[0]
    }
    val rasiInfo = remember(contact.dateOfBirth, contact.timeOfBirth) {
        AstroEngine.getRasiForBirth(contact.dateOfBirth, contact.timeOfBirth)
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.2.dp, CardBorderColor),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .padding(24.dp)
                    .testTag("contact_detail_dialog"),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column {
                        Text(
                            text = contact.name,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Black,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "${getString(lang, "relationship")}: ${contact.relationship}",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "Close")
                    }
                }

                Divider(color = CardBorderColor.copy(alpha = 0.5f))

                // Sidereal Astronomy Details Panel
                Card(
                    colors = CardDefaults.cardColors(containerColor = SaffronPrimary.copy(alpha = 0.04f)),
                    border = BorderStroke(1.dp, SaffronPrimary.copy(alpha = 0.15f)),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(getString(lang, "star_bday"), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = SaffronPrimary)
                            Text("${starInfo.nameTa} (${starInfo.nameEn})", fontSize = 13.sp, fontWeight = FontWeight.Black, color = SaffronPrimary)
                        }
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(getString(lang, "rasi"), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = SaffronPrimary)
                            Text("${rasiInfo.nameTa} (${rasiInfo.nameEn})", fontSize = 13.sp, fontWeight = FontWeight.Black, color = SaffronPrimary)
                        }
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(getString(lang, "birth_month"), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                            Text("${monthInfo.nameTa} (${monthInfo.nameEn} / ${monthInfo.signEn})", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(getString(lang, "star_symbol"), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                            Text(starInfo.symbol, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(getString(lang, "rasi_symbol"), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                            Text("${rasiInfo.symbolTa} (${rasiInfo.symbolEn})", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(getString(lang, "ruling_planet"), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                            Text(starInfo.planet, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                // Solar and Metadata Fields
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "${getString(lang, "greg_bday")}: ${LocalDate.parse(contact.dateOfBirth).format(DateTimeFormatter.ofPattern("dd MMMM yyyy"))}",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium
                    )
                    contact.timeOfBirth?.let {
                        Text(
                            text = "${getString(lang, "tob")}: $it",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    if (!contact.notes.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = contact.notes,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                            lineHeight = 16.sp
                        )
                    }
                }

                // Delete and Edit Button Action
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(
                        onClick = onDelete,
                        colors = ButtonDefaults.textButtonColors(contentColor = Color(0xFFD32F2F)),
                        modifier = Modifier.testTag("delete_contact_btn")
                    ) {
                        Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete", modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(getString(lang, "delete"), fontWeight = FontWeight.Bold)
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(
                            onClick = onEdit,
                            colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.primary),
                            modifier = Modifier.testTag("edit_contact_btn")
                        ) {
                            Icon(imageVector = Icons.Default.Edit, contentDescription = "Edit", modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(getString(lang, "edit"), fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = onDismiss,
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                        ) {
                            Text("OK", color = Color.White)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DocDetailDialog(
    doc: Document,
    lang: AppLang,
    onDismiss: () -> Unit,
    onDelete: () -> Unit
) {
    val expiry = remember(doc.expiryDate) { LocalDate.parse(doc.expiryDate) }
    val today = remember { LocalDate.now() }
    val daysRemaining = remember(expiry) { ChronoUnit.DAYS.between(today, expiry) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.2.dp, CardBorderColor),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .padding(24.dp)
                    .testTag("doc_detail_dialog"),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column {
                        Text(
                            text = doc.type,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Black,
                            color = MaterialTheme.colorScheme.primary
                        )
                        doc.number?.let {
                            Text(
                                text = "Num: $it",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                            )
                        }
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "Close")
                    }
                }

                Divider(color = CardBorderColor.copy(alpha = 0.5f))

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(getString(lang, "expiry_date"), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                        Text(expiry.format(DateTimeFormatter.ofPattern("dd MMMM yyyy")), fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }
                    doc.issuingCountry?.let {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(getString(lang, "issuing_country"), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                            Text(it, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(getString(lang, "remind_lead"), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                        Text("${doc.remindDaysBefore} Days Prior", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Days Until Expiry", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                        val labelColor = if (daysRemaining <= 30) Color(0xFFD32F2F) else Color(46, 125, 50)
                        Text(if (daysRemaining >= 0) "$daysRemaining" else "Expired", fontSize = 13.sp, fontWeight = FontWeight.Black, color = labelColor)
                    }
                    if (!doc.notes.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = doc.notes,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                            lineHeight = 16.sp
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(
                        onClick = onDelete,
                        colors = ButtonDefaults.textButtonColors(contentColor = Color(0xFFD32F2F)),
                        modifier = Modifier.testTag("delete_doc_btn")
                    ) {
                        Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete", modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(getString(lang, "delete"), fontWeight = FontWeight.Bold)
                    }

                    Button(
                        onClick = onDismiss,
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                    ) {
                        Text("OK", color = Color.White)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StarBirthdayPredictorCard(
    lang: AppLang,
    modifier: Modifier = Modifier
) {
    var selectedMonthId by remember { mutableStateOf(9) } // 9 = Thai (default to user example)
    var selectedStarId by remember { mutableStateOf(22) } // 22 = Shravana (default to user example)
    var selectedYear by remember { mutableStateOf(2027) } // 2027 (default to user example)

    var monthExpanded by remember { mutableStateOf(false) }
    var starExpanded by remember { mutableStateOf(false) }
    var yearExpanded by remember { mutableStateOf(false) }

    var result by remember {
        mutableStateOf<AstroEngine.LunisolarCycleResult?>(null)
    }

    LaunchedEffect(selectedMonthId, selectedStarId, selectedYear) {
        result = AstroEngine.calculateLunisolarCycle(selectedMonthId, selectedStarId, selectedYear)
    }

    val currentClipboard = LocalClipboardManager.current
    val context = LocalContext.current

    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, CardBorderColor)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(SaffronPrimary.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text("🔮", fontSize = 18.sp)
                }
                Column {
                    Text(
                        text = getString(lang, "predictor_title"),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Black,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = getString(lang, "predictor_subtitle"),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = getString(lang, "predictor_month"),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Box(modifier = Modifier.fillMaxWidth()) {
                val currentMonthObj = AstroEngine.TAMIL_MONTHS.getOrNull(selectedMonthId) ?: AstroEngine.TAMIL_MONTHS[0]
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
                        .border(1.dp, CardBorderColor, RoundedCornerShape(10.dp))
                        .clickable { monthExpanded = true }
                        .padding(horizontal = 14.dp, vertical = 12.dp)
                        .testTag("predictor_month_select"),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${currentMonthObj.nameTa} (${currentMonthObj.nameEn} / ${currentMonthObj.signEn})",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text("▼", fontSize = 10.sp, color = MaterialTheme.colorScheme.primary)
                }
                DropdownMenu(
                    expanded = monthExpanded,
                    onDismissRequest = { monthExpanded = false },
                    modifier = Modifier.fillMaxWidth(0.85f)
                ) {
                    AstroEngine.TAMIL_MONTHS.forEach { m ->
                        DropdownMenuItem(
                            text = { Text("${m.nameTa} (${m.nameEn} / ${m.signEn})") },
                            onClick = {
                                selectedMonthId = m.id
                                monthExpanded = false
                            },
                            modifier = Modifier.testTag("month_item_${m.id}")
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = getString(lang, "predictor_star"),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Box(modifier = Modifier.fillMaxWidth()) {
                val currentStarObj = AstroEngine.NAKSHATRAS.getOrNull(selectedStarId - 1) ?: AstroEngine.NAKSHATRAS[0]
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
                        .border(1.dp, CardBorderColor, RoundedCornerShape(10.dp))
                        .clickable { starExpanded = true }
                        .padding(horizontal = 14.dp, vertical = 12.dp)
                        .testTag("predictor_star_select"),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${selectedStarId}. ${currentStarObj.nameTa} (${currentStarObj.nameEn})",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text("▼", fontSize = 10.sp, color = MaterialTheme.colorScheme.primary)
                }
                DropdownMenu(
                    expanded = starExpanded,
                    onDismissRequest = { starExpanded = false },
                    modifier = Modifier.fillMaxWidth(0.85f)
                ) {
                    AstroEngine.NAKSHATRAS.forEach { s ->
                        DropdownMenuItem(
                            text = { Text("${s.id}. ${s.nameTa} (${s.nameEn})") },
                            onClick = {
                                selectedStarId = s.id
                                starExpanded = false
                            },
                            modifier = Modifier.testTag("star_item_${s.id}")
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = getString(lang, "predictor_year"),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Box(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
                        .border(1.dp, CardBorderColor, RoundedCornerShape(10.dp))
                        .clickable { yearExpanded = true }
                        .padding(horizontal = 14.dp, vertical = 12.dp)
                        .testTag("predictor_year_select"),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "$selectedYear",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text("▼", fontSize = 10.sp, color = MaterialTheme.colorScheme.primary)
                }
                DropdownMenu(
                    expanded = yearExpanded,
                    onDismissRequest = { yearExpanded = false },
                    modifier = Modifier.fillMaxWidth(0.85f)
                ) {
                    val years = listOf(2024, 2025, 2026, 2027, 2028, 2029, 2030, 2031, 2032, 2033, 2034, 2035)
                    years.forEach { yr ->
                        DropdownMenuItem(
                            text = { Text("$yr") },
                            onClick = {
                                selectedYear = yr
                                yearExpanded = false
                            },
                            modifier = Modifier.testTag("year_item_$yr")
                        )
                    }
                }
            }

            result?.let { res ->
                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    text = if (lang == AppLang.TA) "கணிப்பு முடிவுகள் (Prediction Results)" else "Calculated Birthday Details",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Black,
                    color = SaffronPrimary
                )
                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f))
                        .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.15f), RoundedCornerShape(12.dp))
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("🎂", fontSize = 24.sp)
                    Column {
                        Text(
                            text = if (lang == AppLang.TA) "இவ்வாண்டு நட்சத்திர பிறந்தநாள் ($selectedYear)" else "$selectedYear Star Birthday",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                            fontWeight = FontWeight.Bold
                        )
                        val days = when (res.targetDate.dayOfWeek.value) {
                            1 -> "Monday"
                            2 -> "Tuesday"
                            3 -> "Wednesday"
                            4 -> "Thursday"
                            5 -> "Friday"
                            6 -> "Saturday"
                            7 -> "Sunday"
                            else -> "Day"
                        }
                        Text(
                            text = "${res.targetDate} ($days)",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Black,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(SaffronPrimary.copy(alpha = 0.06f))
                        .border(1.dp, SaffronPrimary.copy(alpha = 0.2f), RoundedCornerShape(12.dp))
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("🔮", fontSize = 24.sp)
                    Column {
                        Text(
                            text = if (lang == AppLang.TA) "அடுத்த சுழற்சி பிறந்தநாள் (${selectedYear + 1})" else "Upcoming Cycle (${selectedYear + 1})",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                            fontWeight = FontWeight.Bold
                        )
                        val days = when (res.upcomingDate.dayOfWeek.value) {
                            1 -> "Monday"
                            2 -> "Tuesday"
                            3 -> "Wednesday"
                            4 -> "Thursday"
                            5 -> "Friday"
                            6 -> "Saturday"
                            7 -> "Sunday"
                            else -> "Day"
                        }
                        Text(
                            text = "${res.upcomingDate} ($days)",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Black,
                            color = SaffronPrimary
                        )
                        Text(
                            text = if (lang == AppLang.TA) "சுழற்சி காலம்: ${res.daysDiff} நாட்கள்" else "Cycle Length: ${res.daysDiff} days",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.24f)),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, CardBorderColor.copy(alpha = 0.5f))
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("ℹ️", fontSize = 14.sp)
                        Text(
                            text = if (lang == AppLang.TA) {
                                "சந்திரனுக்கான சுழற்சி ஆண்டு (~354 நாட்கள்) சூரிய ஆண்டை விட (~365 நாட்கள்) 11 நாட்கள் குறைவாக இருப்பதால், உங்களது நட்சத்திரம் ஆண்டுதோறும் பின்னோக்கி நகர்கிறது. இந்த disparity சுழற்சியை மாற்றியமைக்கிறது."
                            } else {
                                "Because the Moon's synodic year is ~11 days shorter than the standard Gregorian solar year, your Nakshatra transit occurs ~11 days earlier each subsequent year, presenting a distinct temporal cycle drift."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.9f),
                            lineHeight = 16.sp
                        )
                    }
                }
            }
        }
    }
}
