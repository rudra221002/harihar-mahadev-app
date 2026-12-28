package com.example.ui.viewmodel

import android.app.Application
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.util.Log
import android.widget.Toast
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.AnnouncementEntity
import com.example.data.model.AppLanguage
import com.example.data.model.ChatMessage
import com.example.data.model.DevoteeEnquiryEntity
import com.example.data.model.SevaItem
import com.example.data.repository.NandiAiRepository
import com.example.data.repository.TempleRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

sealed class Screen(val titleEn: String, val titleHi: String) {
    data object Home : Screen("Home", "मुख्य")
    data object Seva : Screen("Seva & Rudrabhishek", "सेवा व रुद्राभिषेक")
    data object Timings : Screen("Darshan & Aarti", "दर्शन व आरती")
    data object Donation : Screen("Donation", "दान व सहयोग")
    data object Gallery : Screen("Gallery", "दिव्य गैलरी")
    data object Contact : Screen("Contact Us", "संपर्क")
    data object Admin : Screen("Trust Admin", "प्रबंधक")
}

data class RudrabhishekFormState(
    val devoteeName: String = "",
    val phoneNumber: String = "",
    val gotra: String = "",
    val preferredDate: String = "",
    val numberOfDevotees: Int = 1,
    val sevaType: String = "Laghu Rudrabhishek",
    val specialRequest: String = "",
    val isSubmitting: Boolean = false,
    val submitSuccess: Boolean = false,
    val errorMessage: String? = null
)

class TempleViewModel(application: Application) : AndroidViewModel(application) {
    private val templeRepository = TempleRepository(application)
    private val nandiAiRepository = NandiAiRepository()

    // Google Apps Script Web App URL (Direct to Google Sheets Logs)
    private val googleSheetScriptUrl =
        "https://script.google.com/macros/s/AKfycbyqtiIvv0fYuOf5KYmXMrT7OVkQ2XdNiGmaq693NBp4tkk9KXG6AK_ef1m9TKSuTorw/exec"

    private suspend fun postToGoogleSheetNow(
        event: String,
        name: String,
        mobile: String,
        bookingItem: String = "",
        bookingDate: String = "",
        bookingTime: String = "",
        details: String = ""
    ) {
        withContext(Dispatchers.IO) {
            try {
                val payload = JSONObject().apply {
                    put("event", event)
                    put("name", name.ifBlank { "Devotee" })
                    put("phone", mobile)
                    put("booking_item", bookingItem)
                    put("booking_date", bookingDate)
                    put("booking_time", bookingTime)
                    put("message", details)
                }

                val url = URL(googleSheetScriptUrl)
                val conn = (url.openConnection() as HttpURLConnection).apply {
                    requestMethod = "POST"
                    doOutput = true
                    connectTimeout = 12000
                    readTimeout = 12000
                    instanceFollowRedirects = true
                    setRequestProperty("Content-Type", "application/json; charset=UTF-8")
                }

                OutputStreamWriter(conn.outputStream, StandardCharsets.UTF_8).use { writer ->
                    writer.write(payload.toString())
                    writer.flush()
                }

                val code = conn.responseCode
                val responseBody = try {
                    conn.inputStream.bufferedReader().use { it.readText() }
                } catch (_: Exception) {
                    conn.errorStream?.bufferedReader()?.use { it.readText() } ?: ""
                }
                Log.d("SheetLogger", "[$event] code=$code | body=$responseBody")
                conn.disconnect()
            } catch (e: Exception) {
                Log.e("SheetLogger", "Error sending [$event] to Google Sheet", e)
            }
        }
    }

    private fun sendToGoogleSheet(
        event: String,
        name: String,
        mobile: String,
        bookingItem: String = "",
        bookingDate: String = "",
        bookingTime: String = "",
        details: String = ""
    ) {
        viewModelScope.launch {
            postToGoogleSheetNow(event, name, mobile, bookingItem, bookingDate, bookingTime, details)
        }
    }

    // One-Tap UPI Donation Launcher (Zero-form)
    fun openDirectDonationUpi(
        context: Context,
        upiId: String,
        payeeName: String = "Hari Har Mahadev Temple Trust",
        presetAmount: String? = null,
        onFallbackShowQr: (() -> Unit)? = null
    ) {
        val cleanUpiId = upiId.trim()
        sendToGoogleSheet(
            event = "donation_tap",
            name = _currentDevoteeName.value.ifBlank { "Devotee" },
            mobile = _currentDevoteeMobile.value,
            bookingItem = "One-Tap UPI QR",
            details = "UPI ID: $cleanUpiId"
        )

        val uriBuilder = Uri.parse("upi://pay").buildUpon()
            .appendQueryParameter("pa", cleanUpiId)
            .appendQueryParameter("pn", payeeName)
            .appendQueryParameter("tn", "Temple Seva / Donation")
            .appendQueryParameter("cu", "INR")

        if (!presetAmount.isNullOrBlank()) {
            uriBuilder.appendQueryParameter("am", presetAmount.trim())
        }

        val intent = Intent(Intent.ACTION_VIEW, uriBuilder.build()).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }

        try {
            context.startActivity(intent)
        } catch (_: Exception) {
            copyUpiToClipboard(context, cleanUpiId)
            Toast.makeText(
                context,
                "UPI ऐप नहीं खुला। UPI ID कॉपी हो गई है, QR स्कैन करें।",
                Toast.LENGTH_LONG
            ).show()
            onFallbackShowQr?.invoke()
        }
    }

    fun handleScannedQrValue(
        context: Context,
        rawValue: String,
        fallbackUpiId: String,
        onFallbackShowQr: (() -> Unit)? = null
    ) {
        val value = rawValue.trim()
        sendToGoogleSheet(
            event = "qr_scan",
            name = _currentDevoteeName.value.ifBlank { "Devotee" },
            mobile = _currentDevoteeMobile.value,
            bookingItem = "QR Scanner",
            details = value
        )

        if (value.startsWith("upi://", ignoreCase = true)) {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(value)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            try {
                context.startActivity(intent)
                return
            } catch (_: Exception) {
                copyUpiToClipboard(context, fallbackUpiId)
                onFallbackShowQr?.invoke()
                return
            }
        }

        val extractedUpi = if (value.contains("@")) value else fallbackUpiId
        openDirectDonationUpi(
            context = context,
            upiId = extractedUpi,
            onFallbackShowQr = onFallbackShowQr
        )
    }

    fun copyUpiToClipboard(context: Context, upiId: String) {
        try {
            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            clipboard.setPrimaryClip(ClipData.newPlainText("UPI ID", upiId.trim()))
            Toast.makeText(context, "UPI ID कॉपी हो गई: ${upiId.trim()}", Toast.LENGTH_SHORT).show()
        } catch (_: Exception) {}
    }

    // Language State
    private val _currentLanguage = MutableStateFlow(AppLanguage.HINDI)
    val currentLanguage: StateFlow<AppLanguage> = _currentLanguage.asStateFlow()

    fun toggleLanguage() {
        _currentLanguage.value = if (_currentLanguage.value == AppLanguage.HINDI) {
            AppLanguage.ENGLISH
        } else {
            AppLanguage.HINDI
        }
    }

    // Navigation State
    private val _currentScreen = MutableStateFlow<Screen>(Screen.Home)
    val currentScreen: StateFlow<Screen> = _currentScreen.asStateFlow()

    fun navigateTo(screen: Screen) {
        _currentScreen.value = screen
    }

    // Selected Seva for Detail / Form Auto-fill
    private val _selectedSeva = MutableStateFlow<SevaItem?>(null)
    val selectedSeva: StateFlow<SevaItem?> = _selectedSeva.asStateFlow()

    fun selectSeva(seva: SevaItem) {
        _selectedSeva.value = seva
        _formState.value = _formState.value.copy(
            sevaType = seva.nameEn
        )
    }

    // Static & Flow Data from Repository
    val sevas: List<SevaItem> = templeRepository.getSevaList()
    val aartis = templeRepository.getAartiSchedule()
    val galleryPhotos = templeRepository.getGalleryPhotos()
    val faqs = templeRepository.getFaqList()

    val announcements: StateFlow<List<AnnouncementEntity>> =
        templeRepository.getActiveAnnouncements()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allAnnouncements: StateFlow<List<AnnouncementEntity>> =
        templeRepository.getAllAnnouncements()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val enquiries: StateFlow<List<DevoteeEnquiryEntity>> =
        templeRepository.getAllEnquiries()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val whatsAppEnquiries: StateFlow<List<com.example.data.model.WhatsAppEnquiryEntity>> =
        templeRepository.getAllWhatsAppEnquiries()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val donationEnquiries: StateFlow<List<com.example.data.model.DonationEnquiryEntity>> =
        templeRepository.getAllDonationEnquiries()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // WhatsApp Dialog State
    private val _isWhatsAppDialogOpen = MutableStateFlow(false)
    val isWhatsAppDialogOpen: StateFlow<Boolean> = _isWhatsAppDialogOpen.asStateFlow()

    private val _whatsAppPrefillMessage = MutableStateFlow(
        "Har Har Mahadev! I would like to inquire about Rudrabhishek / Seva at Hari Har Mahadev Temple Trust, Nadesar, Varanasi."
    )
    val whatsAppPrefillMessage: StateFlow<String> = _whatsAppPrefillMessage.asStateFlow()

    fun openWhatsAppDialog(customMessage: String? = null) {
        if (!customMessage.isNullOrBlank()) {
            _whatsAppPrefillMessage.value = customMessage
        } else {
            _whatsAppPrefillMessage.value =
                "Har Har Mahadev! I would like to inquire about Rudrabhishek / Seva at Hari Har Mahadev Temple Trust, Nadesar, Varanasi."
        }
        _isWhatsAppDialogOpen.value = true
    }

    fun closeWhatsAppDialog() {
        _isWhatsAppDialogOpen.value = false
    }

    fun submitWhatsAppEnquiryAndLaunch(
        context: Context,
        devoteeName: String,
        mobileNumber: String,
        messageText: String
    ) {
        viewModelScope.launch {
            templeRepository.saveWhatsAppEnquiry(
                com.example.data.model.WhatsAppEnquiryEntity(
                    devoteeName = devoteeName.ifBlank { "Devotee" },
                    phoneNumber = mobileNumber,
                    message = messageText,
                    status = "Pending WhatsApp",
                    whatsappClicked = true
                )
            )
            postToGoogleSheetNow(
                event = "whatsapp_enquiry",
                name = devoteeName,
                mobile = mobileNumber,
                bookingItem = "WhatsApp Enquiry",
                details = messageText
            )
            _isWhatsAppDialogOpen.value = false
            launchWhatsApp(context, messageText)
        }
    }

    // Devotional Features: Japa Mala & Virtual Puja State
    private val _japaCount = MutableStateFlow(0)
    val japaCount: StateFlow<Int> = _japaCount.asStateFlow()

    private val _japaRounds = MutableStateFlow(0)
    val japaRounds: StateFlow<Int> = _japaRounds.asStateFlow()

    fun incrementJapa(context: Context) {
        val next = _japaCount.value + 1
        if (next >= 108) {
            _japaCount.value = 0
            _japaRounds.value += 1
            Toast.makeText(context, "108 ॐ नमः शिवाय जप पूर्ण! हर हर महादेव!", Toast.LENGTH_SHORT).show()
        } else {
            _japaCount.value = next
        }
        triggerHapticFeedback(context)
    }

    fun resetJapa() {
        _japaCount.value = 0
    }

    private val _bilvaCount = MutableStateFlow(0)
    val bilvaCount: StateFlow<Int> = _bilvaCount.asStateFlow()

    fun offerBilva(context: Context) {
        _bilvaCount.value += 1
        triggerHapticFeedback(context)
    }

    private val _isDiyaLit = MutableStateFlow(true)
    val isDiyaLit: StateFlow<Boolean> = _isDiyaLit.asStateFlow()

    fun toggleDiya() {
        _isDiyaLit.value = !_isDiyaLit.value
    }

    fun ringTempleBell(context: Context) {
        triggerHapticFeedback(context)
        Toast.makeText(context, "🔔 हर हर महादेव! पावन घंटा नाद...", Toast.LENGTH_SHORT).show()
    }

    private fun triggerHapticFeedback(context: Context) {
        try {
            val vibrator = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
                val vibratorManager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? android.os.VibratorManager
                vibratorManager?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                context.getSystemService(Context.VIBRATOR_SERVICE) as? android.os.Vibrator
            }
            if (vibrator != null && vibrator.hasVibrator()) {
                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                    vibrator.vibrate(android.os.VibrationEffect.createOneShot(45, android.os.VibrationEffect.DEFAULT_AMPLITUDE))
                } else {
                    @Suppress("DEPRECATION")
                    vibrator.vibrate(45)
                }
            }
        } catch (_: Exception) {}
    }

    // Rudrabhishek Enquiry Form State
    private val _formState = MutableStateFlow(RudrabhishekFormState())
    val formState: StateFlow<RudrabhishekFormState> = _formState.asStateFlow()

    fun updateFormName(name: String) {
        _formState.value = _formState.value.copy(devoteeName = name, errorMessage = null)
    }

    fun updateFormPhone(phone: String) {
        _formState.value = _formState.value.copy(phoneNumber = phone, errorMessage = null)
    }

    fun updateFormGotra(gotra: String) {
        _formState.value = _formState.value.copy(gotra = gotra)
    }

    fun updateFormDate(date: String) {
        _formState.value = _formState.value.copy(preferredDate = date, errorMessage = null)
    }

    fun updateFormCount(count: Int) {
        if (count in 1..50) {
            _formState.value = _formState.value.copy(numberOfDevotees = count)
        }
    }

    fun updateFormSevaType(type: String) {
        _formState.value = _formState.value.copy(sevaType = type)
    }

    fun updateFormSpecialRequest(request: String) {
        _formState.value = _formState.value.copy(specialRequest = request)
    }

    fun submitEnquiry(context: Context, andOpenWhatsApp: Boolean) {
        val state = _formState.value
        if (state.devoteeName.trim().length < 2) {
            _formState.value = state.copy(errorMessage = "Please enter devotee name / कृपया भक्त का नाम लिखें")
            return
        }
        if (state.phoneNumber.trim().length < 10) {
            _formState.value = state.copy(errorMessage = "Please enter valid 10-digit mobile number / मान्य मोबाइल नंबर लिखें")
            return
        }

        viewModelScope.launch {
            _formState.value = state.copy(isSubmitting = true, errorMessage = null)
            val entity = DevoteeEnquiryEntity(
                devoteeName = state.devoteeName.trim(),
                phoneNumber = state.phoneNumber.trim(),
                gotra = state.gotra.trim(),
                preferredDate = if (state.preferredDate.isBlank()) "Earliest Auspicious Date" else state.preferredDate.trim(),
                numberOfDevotees = state.numberOfDevotees,
                sevaType = state.sevaType,
                specialRequest = state.specialRequest.trim()
            )
            templeRepository.saveEnquiry(entity)

            val sheetDetails = "Gotra: ${entity.gotra} | Devotees: ${entity.numberOfDevotees} | Request: ${entity.specialRequest}"
            postToGoogleSheetNow(
                event = "booking",
                name = entity.devoteeName,
                mobile = entity.phoneNumber,
                bookingItem = entity.sevaType,
                bookingDate = entity.preferredDate,
                details = sheetDetails
            )

            _formState.value = state.copy(
                isSubmitting = false,
                submitSuccess = true,
                errorMessage = null
            )

            if (andOpenWhatsApp) {
                val message = buildString {
                    append("Har Har Mahadev! 🙏\n")
                    append("I would like to inquire about ${state.sevaType} at Hari Har Mahadev Temple Trust, Nadesar, Varanasi.\n\n")
                    append("• Devotee Name: ${state.devoteeName.trim()}\n")
                    append("• Mobile: ${state.phoneNumber.trim()}\n")
                    if (state.gotra.isNotBlank()) append("• Gotra: ${state.gotra.trim()}\n")
                    append("• Preferred Date: ${entity.preferredDate}\n")
                    append("• Number of Devotees: ${state.numberOfDevotees}\n")
                    if (state.specialRequest.isNotBlank()) {
                        append("• Sankalpa / Request: ${state.specialRequest.trim()}\n")
                    }
                }
                launchWhatsApp(context, message)
            } else {
                Toast.makeText(context, "Enquiry submitted successfully! / पूछताछ दर्ज हुई", Toast.LENGTH_SHORT).show()
            }
        }
    }

    fun resetForm() {
        _formState.value = RudrabhishekFormState()
    }

    // WhatsApp Direct Launcher
    fun launchWhatsApp(context: Context, customMessage: String? = null) {
        val defaultText = "Har Har Mahadev! I would like to inquire about Rudrabhishek / Seva at Hari Har Mahadev Temple Trust, Nadesar, Varanasi."
        val textToUse = customMessage ?: defaultText
        val encodedText = try {
            URLEncoder.encode(textToUse, StandardCharsets.UTF_8.toString())
        } catch (e: Exception) {
            "Har%20Har%20Mahadev"
        }

        val url = "${TempleRepository.WHATSAPP_BASE_URL}?text=$encodedText"
        try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            context.startActivity(intent)
        } catch (e: Exception) {
            Log.e("TempleViewModel", "Error opening WhatsApp", e)
            Toast.makeText(context, "WhatsApp not available, dialling trust office...", Toast.LENGTH_SHORT).show()
            dialTemplePhone(context)
        }
    }

    fun dialTemplePhone(context: Context) {
        try {
            val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:+91${TempleRepository.WHATSAPP_NUMBER}")).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            context.startActivity(intent)
        } catch (e: Exception) {
            Log.e("TempleViewModel", "Error opening dialer", e)
        }
    }

    fun openWebsite(context: Context) {
        try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(TempleRepository.OFFICIAL_WEBSITE)).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            context.startActivity(intent)
        } catch (e: Exception) {
            Log.e("TempleViewModel", "Error opening website", e)
        }
    }

    fun openGoogleMaps(context: Context) {
        try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(TempleRepository.GOOGLE_MAPS_SEARCH_URL)).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            context.startActivity(intent)
        } catch (e: Exception) {
            Log.e("TempleViewModel", "Error opening maps", e)
        }
    }

    // NANDI AI CHAT STATE
    private val _isNandiOpen = MutableStateFlow(false)
    val isNandiOpen: StateFlow<Boolean> = _isNandiOpen.asStateFlow()

    private val _chatMessages = MutableStateFlow<List<ChatMessage>>(listOf(
        ChatMessage(
            sender = "nandi",
            text = """
                हर हर महादेव! 🙏

                मैं नंदी हूँ, Hari Har Mahadev Temple Trust का आपका डिजिटल सहायक।

                मैं आपकी रुद्राभिषेक, पूजा, सेवा, मंदिर और ट्रस्ट से जुड़ी जानकारी में सहायता कर सकता हूँ।

                बताइए, मैं आपकी क्या सहायता करूँ?
            """.trimIndent()
        )
    ))
    val chatMessages: StateFlow<List<ChatMessage>> = _chatMessages.asStateFlow()

    private val _isAiTyping = MutableStateFlow(false)
    val isAiTyping: StateFlow<Boolean> = _isAiTyping.asStateFlow()

    fun openNandi() {
        _isNandiOpen.value = true
    }

    fun closeNandi() {
        _isNandiOpen.value = false
    }

    fun sendNandiMessage(userText: String) {
        val trimmed = userText.trim()
        if (trimmed.isBlank() || _isAiTyping.value) return

        val userMsg = ChatMessage(sender = "user", text = trimmed)
        _chatMessages.value = _chatMessages.value + userMsg

        val aiPlaceholder = ChatMessage(sender = "nandi", text = "नंदी विचार कर रहे हैं... (Connecting...)")
        _chatMessages.value = _chatMessages.value + aiPlaceholder

        viewModelScope.launch {
            _isAiTyping.value = true
            try {
                nandiAiRepository.askNandiStream(trimmed).collect { partialResponse ->
                    val list = _chatMessages.value.toMutableList()
                    if (list.isNotEmpty() && list.last().sender == "nandi") {
                        list[list.lastIndex] = list.last().copy(text = partialResponse)
                        _chatMessages.value = list
                    }
                }
            } catch (e: Exception) {
                Log.e("TempleViewModel", "Error calling Nandi AI", e)
                val fallback = nandiAiRepository.getGroundedFallbackResponse(trimmed)
                val list = _chatMessages.value.toMutableList()
                if (list.isNotEmpty() && list.last().sender == "nandi") {
                    list[list.lastIndex] = list.last().copy(text = fallback)
                    _chatMessages.value = list
                }
            } finally {
                _isAiTyping.value = false
            }
        }
    }

    // ADMIN DASHBOARD STATE
    private val _isAdminAuthenticated = MutableStateFlow(false)
    val isAdminAuthenticated: StateFlow<Boolean> = _isAdminAuthenticated.asStateFlow()

    private val _adminPinInput = MutableStateFlow("")
    val adminPinInput: StateFlow<String> = _adminPinInput.asStateFlow()

    private val _adminPinError = MutableStateFlow(false)
    val adminPinError: StateFlow<Boolean> = _adminPinError.asStateFlow()

    fun setAdminPin(pin: String) {
        if (pin.length <= 4) {
            _adminPinInput.value = pin
            _adminPinError.value = false
        }
    }

    fun verifyAdminPin(): Boolean {
        if (_adminPinInput.value == "1008" || _adminPinInput.value == "8423") {
            _isAdminAuthenticated.value = true
            _adminPinError.value = false
            return true
        } else {
            _adminPinError.value = true
            return false
        }
    }

    fun logoutAdmin() {
        _isAdminAuthenticated.value = false
        _adminPinInput.value = ""
    }

    fun updateEnquiryStatus(enquiry: DevoteeEnquiryEntity, newStatus: String) {
        viewModelScope.launch {
            templeRepository.updateEnquiry(enquiry.copy(status = newStatus))
        }
    }

    fun deleteEnquiry(enquiry: DevoteeEnquiryEntity) {
        viewModelScope.launch {
            templeRepository.deleteEnquiry(enquiry)
        }
    }

    fun addNewAnnouncement(titleEn: String, titleHi: String, msgEn: String, msgHi: String) {
        viewModelScope.launch {
            templeRepository.insertAnnouncement(
                AnnouncementEntity(
                    titleEn = titleEn,
                    titleHi = titleHi,
                    messageEn = msgEn,
                    messageHi = msgHi,
                    dateText = "Trust Notice",
                    isImportant = true,
                    isActive = true
                )
            )
        }
    }

    fun toggleAnnouncementActive(announcement: AnnouncementEntity) {
        viewModelScope.launch {
            templeRepository.updateAnnouncement(
                announcement.copy(isActive = !announcement.isActive)
            )
        }
    }

    fun deleteAnnouncement(announcement: AnnouncementEntity) {
        viewModelScope.launch {
            templeRepository.deleteAnnouncement(announcement)
        }
    }

    fun updateWhatsAppEnquiryStatus(enquiry: com.example.data.model.WhatsAppEnquiryEntity, newStatus: String) {
        viewModelScope.launch {
            templeRepository.updateWhatsAppEnquiry(enquiry.copy(status = newStatus))
        }
    }

    fun deleteWhatsAppEnquiry(enquiry: com.example.data.model.WhatsAppEnquiryEntity) {
        viewModelScope.launch {
            templeRepository.deleteWhatsAppEnquiry(enquiry)
        }
    }

    fun recordDonationEnquiry(devoteeName: String, mobile: String, causeName: String, amount: String) {
        viewModelScope.launch {
            templeRepository.saveDonationEnquiry(
                com.example.data.model.DonationEnquiryEntity(
                    devoteeName = devoteeName,
                    phoneNumber = mobile,
                    causeName = causeName,
                    suggestedAmount = amount,
                    status = "Pending"
                )
            )
            postToGoogleSheetNow(
                event = "donation_enquiry",
                name = devoteeName,
                mobile = mobile,
                bookingItem = causeName,
                details = "Amount: $amount"
            )
        }
    }

    // DEVOTEE AUTHENTICATION & SUPABASE SESSION STATE
    private val _isDevoteeLoggedIn = MutableStateFlow(templeRepository.isDevoteeLoggedIn())
    val isDevoteeLoggedIn: StateFlow<Boolean> = _isDevoteeLoggedIn.asStateFlow()

    private val _currentDevoteeName = MutableStateFlow(templeRepository.getDevoteeName())
    val currentDevoteeName: StateFlow<String> = _currentDevoteeName.asStateFlow()

    private val _currentDevoteeMobile = MutableStateFlow(templeRepository.getDevoteeMobile())
    val currentDevoteeMobile: StateFlow<String> = _currentDevoteeMobile.asStateFlow()

    private val _currentDevoteeGotra = MutableStateFlow(templeRepository.getDevoteeGotra())
    val currentDevoteeGotra: StateFlow<String> = _currentDevoteeGotra.asStateFlow()

    private val _isDevoteeAuthModalOpen = MutableStateFlow(!templeRepository.isDevoteeLoggedIn())
    val isDevoteeAuthModalOpen: StateFlow<Boolean> = _isDevoteeAuthModalOpen.asStateFlow()

    fun openDevoteeAuthModal() {
        _isDevoteeAuthModalOpen.value = true
    }

    fun closeDevoteeAuthModal() {
        _isDevoteeAuthModalOpen.value = false
    }

    fun registerDevotee(
        name: String,
        mobile: String,
        email: String,
        password: String,
        gotra: String,
        context: Context
    ) {
        viewModelScope.launch {
            val result = templeRepository.registerDevotee(name, mobile, email, password, gotra)
            val resolvedName = name.trim().ifBlank { email.substringBefore("@") }
            val resolvedMobile = mobile.trim()
            val resolvedGotra = gotra.trim()

            _isDevoteeLoggedIn.value = true
            _currentDevoteeName.value = resolvedName
            _currentDevoteeMobile.value = resolvedMobile
            _currentDevoteeGotra.value = resolvedGotra
            _isDevoteeAuthModalOpen.value = false

            postToGoogleSheetNow(
                event = "register",
                name = resolvedName,
                mobile = resolvedMobile,
                bookingItem = "Devotee Sign Up",
                details = "Email: ${email.trim()} | Gotra: $resolvedGotra"
            )
            Toast.makeText(context, result.getOrDefault("हर हर महादेव! आपका पंजीकरण सफल हुआ।"), Toast.LENGTH_SHORT).show()
        }
    }

    fun loginDevotee(
        identifier: String,
        nameIfNew: String,
        context: Context
    ) {
        viewModelScope.launch {
            val result = templeRepository.loginDevotee(identifier, nameIfNew)
            val resolvedName = templeRepository.getDevoteeName()
            val resolvedMobile = templeRepository.getDevoteeMobile()
            val resolvedGotra = templeRepository.getDevoteeGotra()

            _isDevoteeLoggedIn.value = true
            _currentDevoteeName.value = resolvedName
            _currentDevoteeMobile.value = resolvedMobile
            _currentDevoteeGotra.value = resolvedGotra
            _isDevoteeAuthModalOpen.value = false

            postToGoogleSheetNow(
                event = "login",
                name = resolvedName.ifBlank { nameIfNew.ifBlank { "Devotee" } },
                mobile = resolvedMobile.ifBlank { identifier.trim() },
                bookingItem = "Devotee Login",
                details = "Identifier: ${identifier.trim()} | Gotra: $resolvedGotra"
            )
            Toast.makeText(context, result.getOrDefault("लॉगिन सफल! हर हर महादेव!"), Toast.LENGTH_SHORT).show()
        }
    }

    fun logoutDevotee() {
        templeRepository.logoutDevotee()
        _isDevoteeLoggedIn.value = false
        _currentDevoteeName.value = ""
        _currentDevoteeMobile.value = ""
        _currentDevoteeGotra.value = ""
    }

    // SUPABASE CONFIGURATION STATE (For Trust Admin)
    var supabaseUrl: String
        get() = templeRepository.supabaseUrl
        set(value) { templeRepository.supabaseUrl = value }

    var supabaseAnonKey: String
        get() = templeRepository.supabaseAnonKey
        set(value) { templeRepository.supabaseAnonKey = value }

    fun testSupabaseConnection(onResult: (Boolean, String) -> Unit) {
        viewModelScope.launch {
            val result = templeRepository.testSupabaseConnection()
            onResult(result.first, result.second)
        }
    }
}
