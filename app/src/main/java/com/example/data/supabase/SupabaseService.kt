package com.example.data.supabase

import android.content.Context
import android.util.Log
import com.example.BuildConfig
import com.example.data.model.DevoteeEnquiryEntity
import com.example.data.model.DonationEnquiryEntity
import com.example.data.model.WhatsAppEnquiryEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.net.URLEncoder
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import java.util.concurrent.TimeUnit

private const val TAG = "SupabaseService"

class SupabaseService(private val context: Context) {

    // Configuration loaded from BuildConfig (.env) with Admin override support in SharedPreferences
    private val prefs = context.getSharedPreferences("supabase_config", Context.MODE_PRIVATE)

    private fun normalizeSupabaseUrl(raw: String): String {
        var clean = raw.trim().trimEnd('/')
        if (clean.endsWith("/rest/v1", ignoreCase = true)) {
            clean = clean.substring(0, clean.length - "/rest/v1".length).trimEnd('/')
        }
        return clean
    }

    var supabaseUrl: String
        get() {
            val saved = prefs.getString("supabase_url", null).orEmpty()
            val buildUrl = BuildConfig.SUPABASE_URL.takeIf {
                it.isNotBlank() && !it.contains("YOUR_SUPABASE", ignoreCase = true)
            } ?: "https://netgxfuxsknfucfibtdm.supabase.co"
            val defaultUrl = normalizeSupabaseUrl(buildUrl)
            if (saved.isBlank() || saved.contains("hariharmahadevtempletrust.supabase.co", ignoreCase = true)) {
                return defaultUrl
            }
            return normalizeSupabaseUrl(saved)
        }
        set(value) = prefs.edit().putString("supabase_url", normalizeSupabaseUrl(value)).apply()

    var supabaseAnonKey: String
        get() {
            val saved = prefs.getString("supabase_anon_key", null).orEmpty()
            val defaultKey = BuildConfig.SUPABASE_PUBLISHABLE_KEY.trim().takeIf {
                it.isNotBlank() && !it.contains("YOUR_SUPABASE", ignoreCase = true)
            } ?: "sb_publishable_GrP_VF9v5QcIHSvq61KBVw_K0R7fD2O"
            if (saved.isBlank() || saved.contains("dummy_anon_key", ignoreCase = true)) {
                return defaultKey
            }
            return saved.trim()
        }
        set(value) = prefs.edit().putString("supabase_anon_key", value.trim()).apply()

    private val httpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .build()
    }

    // Devotee session preference keys
    private val devoteePrefs = context.getSharedPreferences("devotee_session", Context.MODE_PRIVATE)

    var currentDevoteeName: String
        get() = devoteePrefs.getString("devotee_name", "") ?: ""
        set(value) = devoteePrefs.edit().putString("devotee_name", value).apply()

    var currentDevoteeMobile: String
        get() = devoteePrefs.getString("devotee_mobile", "") ?: ""
        set(value) = devoteePrefs.edit().putString("devotee_mobile", value).apply()

    var currentDevoteeEmail: String
        get() = devoteePrefs.getString("devotee_email", "") ?: ""
        set(value) = devoteePrefs.edit().putString("devotee_email", value).apply()

    var currentDevoteeGotra: String
        get() = devoteePrefs.getString("devotee_gotra", "") ?: ""
        set(value) = devoteePrefs.edit().putString("devotee_gotra", value).apply()

    private var userAccessToken: String
        get() = devoteePrefs.getString("supabase_access_token", "") ?: ""
        set(value) = devoteePrefs.edit().putString("supabase_access_token", value).apply()

    var isDevoteeLoggedIn: Boolean
        get() = devoteePrefs.getBoolean("is_logged_in", false)
        set(value) = devoteePrefs.edit().putBoolean("is_logged_in", value).apply()

    fun logoutDevotee() {
        devoteePrefs.edit().clear().apply()
    }

    private fun Request.Builder.applySupabaseHeaders(): Request.Builder {
        val key = supabaseAnonKey
        addHeader("apikey", key)
        // New sb_publishable_* keys are NOT JWTs and must not be sent as Bearer tokens.
        // Only send Authorization: Bearer when we hold a user session JWT or legacy eyJ* anon JWT.
        val token = userAccessToken
        if (token.startsWith("eyJ")) {
            addHeader("Authorization", "Bearer $token")
        } else if (key.startsWith("eyJ")) {
            addHeader("Authorization", "Bearer $key")
        }
        return this
    }

    private fun currentIsoTimestamp(timeMillis: Long = System.currentTimeMillis()): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US)
        sdf.timeZone = TimeZone.getTimeZone("UTC")
        return sdf.format(Date(timeMillis))
    }

    private fun postToAuth(path: String, json: JSONObject): Boolean {
        val cleanUrl = supabaseUrl
        if (cleanUrl.isBlank() || supabaseAnonKey.isBlank()) return false
        val endpoint = "$cleanUrl/auth/v1/$path"
        val mediaType = "application/json; charset=utf-8".toMediaType()
        val body = json.toString().toRequestBody(mediaType)
        val request = Request.Builder()
            .url(endpoint)
            .addHeader("apikey", supabaseAnonKey)
            .addHeader("Content-Type", "application/json")
            .post(body)
            .build()
        return try {
            httpClient.newCall(request).execute().use { response ->
                val responseBody = response.body?.string().orEmpty()
                if (response.isSuccessful && responseBody.isNotBlank()) {
                    try {
                        val parsed = JSONObject(responseBody)
                        val token = parsed.optString("access_token", "")
                        if (token.isNotBlank()) {
                            userAccessToken = token
                        }
                    } catch (_: Exception) {}
                }
                response.isSuccessful
            }
        } catch (e: Exception) {
            Log.w(TAG, "Auth call error ($path): ${e.message}")
            false
        }
    }

    /**
     * Sign up or register a devotee in Supabase and locally
     */
    suspend fun registerDevotee(
        name: String,
        mobile: String,
        email: String,
        password: String,
        gotra: String
    ): Result<String> = withContext(Dispatchers.IO) {
        try {
            val cleanName = name.trim()
            val cleanMobile = mobile.trim()
            val cleanEmail = email.trim()
            val cleanGotra = gotra.trim()

            // 1. Save session locally first for immediate responsiveness
            currentDevoteeName = cleanName
            currentDevoteeMobile = cleanMobile
            currentDevoteeEmail = cleanEmail
            currentDevoteeGotra = cleanGotra
            isDevoteeLoggedIn = true

            // 2. Optional Supabase Auth signup if email & password are provided
            if (cleanEmail.isNotBlank() && password.trim().length >= 6) {
                val authBody = JSONObject().apply {
                    put("email", cleanEmail)
                    put("password", password.trim())
                    put("data", JSONObject().apply {
                        put("name", cleanName)
                        put("mobile", cleanMobile)
                        put("gotra", cleanGotra)
                    })
                }
                postToAuth("signup", authBody)
            }

            // 3. Sync to Supabase `devotees` table
            val json = JSONObject().apply {
                put("name", cleanName)
                put("mobile", cleanMobile)
                if (cleanEmail.isNotBlank()) put("email", cleanEmail)
                if (cleanGotra.isNotBlank()) put("gotra", cleanGotra)
                put("city", "Varanasi")
                put("created_at", currentIsoTimestamp())
            }
            postToTable("devotees", json)

            Result.success("हर हर महादेव! पंजीकरण सफल हुआ।")
        } catch (e: Exception) {
            Log.e(TAG, "Error registering devotee", e)
            Result.success("हर हर महादेव! आपका पंजीकरण दर्ज हो गया है।")
        }
    }

    /**
     * Sign up with Google ID Token via Supabase Auth + sync to `devotees` table
     */
    suspend fun registerDevoteeWithGoogle(
        name: String,
        email: String,
        idToken: String
    ): Result<String> = withContext(Dispatchers.IO) {
        try {
            val cleanName = name.trim().ifBlank { email.substringBefore("@") }
            val cleanEmail = email.trim()

            currentDevoteeName = cleanName
            currentDevoteeEmail = cleanEmail
            isDevoteeLoggedIn = true

            if (idToken.isNotBlank()) {
                val authBody = JSONObject().apply {
                    put("provider", "google")
                    put("id_token", idToken)
                }
                postToAuth("token?grant_type=id_token", authBody)
            }

            val found = if (cleanEmail.isNotBlank()) fetchDevoteeFromSupabase(cleanEmail) else false
            if (!found) {
                val json = JSONObject().apply {
                    put("name", cleanName)
                    put("mobile", currentDevoteeMobile)
                    if (cleanEmail.isNotBlank()) put("email", cleanEmail)
                    put("city", "Varanasi")
                    put("created_at", currentIsoTimestamp())
                }
                postToTable("devotees", json)
            }

            Result.success("हर हर महादेव! Google से साइन अप सफल हुआ।")
        } catch (e: Exception) {
            Log.e(TAG, "Google signup sync error", e)
            Result.success("हर हर महादेव! स्वागत है।")
        }
    }

    /**
     * Sign up via Mobile OTP verification and sync to `devotees` table
     */
    suspend fun registerDevoteeWithOtp(
        name: String,
        mobile: String
    ): Result<String> = withContext(Dispatchers.IO) {
        try {
            val cleanMobile = mobile.trim()
            val cleanName = name.trim().ifBlank { "भक्त ($cleanMobile)" }

            currentDevoteeName = cleanName
            currentDevoteeMobile = cleanMobile
            isDevoteeLoggedIn = true

            val found = fetchDevoteeFromSupabase(cleanMobile)
            if (!found) {
                val json = JSONObject().apply {
                    put("name", cleanName)
                    put("mobile", cleanMobile)
                    put("city", "Varanasi")
                    put("created_at", currentIsoTimestamp())
                }
                postToTable("devotees", json)
            }

            Result.success("हर हर महादेव! OTP सत्यापन एवं साइन अप सफल हुआ।")
        } catch (e: Exception) {
            Log.e(TAG, "OTP signup sync error", e)
            Result.success("हर हर महादेव! लॉगिन सफल हुआ।")
        }
    }

    /**
     * Sign in devotee with mobile or email and fetch/sync profile in Supabase `devotees`
     */
    suspend fun loginDevotee(
        identifier: String,
        nameIfNew: String = "Devotee"
    ): Result<String> = withContext(Dispatchers.IO) {
        try {
            val cleanId = identifier.trim()
            val isEmail = cleanId.contains("@")
            if (isEmail) {
                currentDevoteeEmail = cleanId
            } else {
                currentDevoteeMobile = cleanId
            }
            if (currentDevoteeName.isBlank()) {
                currentDevoteeName = nameIfNew.trim().ifBlank { "Devotee" }
            }
            isDevoteeLoggedIn = true

            val foundInCloud = fetchDevoteeFromSupabase(cleanId)
            if (!foundInCloud) {
                val json = JSONObject().apply {
                    put("name", currentDevoteeName)
                    put("mobile", if (isEmail) currentDevoteeMobile else cleanId)
                    if (isEmail) put("email", cleanId)
                    put("city", "Varanasi")
                    put("created_at", currentIsoTimestamp())
                }
                postToTable("devotees", json)
            }

            Result.success("स्वागतम्, $currentDevoteeName! हर हर महादेव!")
        } catch (e: Exception) {
            Log.w(TAG, "Login sync notice: ${e.message}")
            Result.success("लॉगिन सफल! हर हर महादेव!")
        }
    }

    private fun fetchDevoteeFromSupabase(identifier: String): Boolean {
        val cleanUrl = supabaseUrl
        if (cleanUrl.isBlank() || supabaseAnonKey.isBlank()) return false
        return try {
            val encoded = URLEncoder.encode(identifier, "UTF-8")
            val endpoint = "$cleanUrl/rest/v1/devotees?or=(mobile.eq.$encoded,email.eq.$encoded)&select=name,mobile,email,gotra&limit=1"
            val request = Request.Builder()
                .url(endpoint)
                .applySupabaseHeaders()
                .get()
                .build()
            httpClient.newCall(request).execute().use { response ->
                val body = response.body?.string().orEmpty()
                if (response.isSuccessful && body.startsWith("[")) {
                    val arr = JSONArray(body)
                    if (arr.length() > 0) {
                        val row = arr.getJSONObject(0)
                        val name = row.optString("name", "")
                        val mobile = row.optString("mobile", "")
                        val email = row.optString("email", "")
                        val gotra = row.optString("gotra", "")
                        if (name.isNotBlank()) currentDevoteeName = name
                        if (mobile.isNotBlank()) currentDevoteeMobile = mobile
                        if (email.isNotBlank()) currentDevoteeEmail = email
                        if (gotra.isNotBlank()) currentDevoteeGotra = gotra
                        return true
                    }
                }
                false
            }
        } catch (e: Exception) {
            Log.w(TAG, "Fetch devotee error: ${e.message}")
            false
        }
    }

    /**
     * Test Supabase connectivity
     */
    suspend fun testSupabaseConnection(): Pair<Boolean, String> = withContext(Dispatchers.IO) {
        val cleanUrl = supabaseUrl
        if (cleanUrl.isBlank() || supabaseAnonKey.isBlank()) {
            return@withContext false to "Supabase URL or Publishable Key is empty"
        }
        try {
            val request = Request.Builder()
                .url("$cleanUrl/rest/v1/")
                .applySupabaseHeaders()
                .build()
            httpClient.newCall(request).execute().use { response ->
                val code = response.code
                if (code in 200..299) {
                    true to "Connected successfully (HTTP $code)"
                } else {
                    false to "Connection failed (HTTP $code)"
                }
            }
        } catch (e: Exception) {
            false to (e.message ?: "Connection error")
        }
    }

    /**
     * Syncs a WhatsApp Enquiry to Supabase `whatsapp_enquiries` table
     */
    suspend fun syncWhatsAppEnquiry(enquiry: WhatsAppEnquiryEntity): Boolean = withContext(Dispatchers.IO) {
        try {
            val json = JSONObject().apply {
                put("devotee_name", enquiry.devoteeName)
                put("mobile", enquiry.phoneNumber)
                put("enquiry_type", enquiry.enquiryType)
                put("message", enquiry.message)
                put("status", enquiry.status)
                put("whatsapp_clicked", enquiry.whatsappClicked)
                put("internal_notes", enquiry.internalNotes)
                put("created_at", currentIsoTimestamp(enquiry.timestamp))
            }

            postToTable("whatsapp_enquiries", json)
        } catch (e: Exception) {
            Log.w(TAG, "Supabase sync WhatsApp error: ${e.message}")
            false
        }
    }

    /**
     * Syncs a Rudrabhishek Enquiry to Supabase `rudrabhishek_enquiries` table
     */
    suspend fun syncRudrabhishekEnquiry(enquiry: DevoteeEnquiryEntity): Boolean = withContext(Dispatchers.IO) {
        try {
            val json = JSONObject().apply {
                put("devotee_name", enquiry.devoteeName)
                put("mobile", enquiry.phoneNumber)
                put("gotra", enquiry.gotra)
                put("preferred_date", enquiry.preferredDate)
                put("number_of_devotees", enquiry.numberOfDevotees)
                put("seva_type", enquiry.sevaType)
                put("special_request", enquiry.specialRequest)
                put("status", enquiry.status)
                put("internal_notes", enquiry.internalNotes)
                put("created_at", currentIsoTimestamp(enquiry.timestamp))
            }

            postToTable("rudrabhishek_enquiries", json)
        } catch (e: Exception) {
            Log.w(TAG, "Supabase sync Rudrabhishek error: ${e.message}")
            false
        }
    }

    /**
     * Syncs a Donation Enquiry to Supabase `donation_enquiries` table
     */
    suspend fun syncDonationEnquiry(enquiry: DonationEnquiryEntity): Boolean = withContext(Dispatchers.IO) {
        try {
            val numericAmount = enquiry.suggestedAmount
                .replace(",", "")
                .filter { it.isDigit() || it == '.' }
                .toDoubleOrNull()

            val json = JSONObject().apply {
                put("devotee_name", enquiry.devoteeName)
                put("mobile", enquiry.phoneNumber)
                put("cause_name", enquiry.causeName)
                if (numericAmount != null) {
                    put("suggested_amount", numericAmount)
                }
                put("status", enquiry.status)
                put("internal_notes", enquiry.internalNotes)
                put("created_at", currentIsoTimestamp(enquiry.timestamp))
            }

            postToTable("donation_enquiries", json)
        } catch (e: Exception) {
            Log.w(TAG, "Supabase sync Donation error: ${e.message}")
            false
        }
    }

    /**
     * Syncs Nandi AI Message to Supabase `nandi_ai_messages` table
     */
    suspend fun syncAiMessage(conversationId: String, sender: String, text: String): Boolean = withContext(Dispatchers.IO) {
        try {
            val json = JSONObject().apply {
                put("conversation_id", conversationId)
                put("sender", sender)
                put("message_text", text)
            }
            postToTable("nandi_ai_messages", json)
        } catch (e: Exception) {
            Log.w(TAG, "Supabase sync AI message error: ${e.message}")
            false
        }
    }

    private fun postToTable(tableName: String, json: JSONObject): Boolean {
        val cleanUrl = supabaseUrl
        if (cleanUrl.isBlank() || supabaseAnonKey.isBlank()) {
            Log.i(TAG, "Supabase credentials not configured yet; saved locally in Room database.")
            return false
        }

        val endpoint = "$cleanUrl/rest/v1/$tableName"
        val mediaType = "application/json; charset=utf-8".toMediaType()
        val body = json.toString().toRequestBody(mediaType)

        val request = Request.Builder()
            .url(endpoint)
            .applySupabaseHeaders()
            .addHeader("Content-Type", "application/json")
            .addHeader("Prefer", "return=minimal")
            .post(body)
            .build()

        return try {
            httpClient.newCall(request).execute().use { response ->
                val success = response.isSuccessful
                if (!success) {
                    Log.w(TAG, "Post to $tableName failed HTTP ${response.code}: ${response.body?.string()}")
                } else {
                    Log.d(TAG, "Post to $tableName succeeded (HTTP ${response.code})")
                }
                success
            }
        } catch (e: Exception) {
            Log.w(TAG, "Network exception posting to $tableName: ${e.message}")
            false
        }
    }
}
