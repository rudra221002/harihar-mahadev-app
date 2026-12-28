package com.example.data.repository

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.content
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withTimeout

private const val TAG = "NandiAiRepository"

class NandiAiRepository {

    // Complete Grounded Knowledge Base of Hari Har Mahadev Temple Trust, Nadesar, Varanasi
    private val systemInstructions = """
        You are NANDI AI (नंदी एआई), the official digital spiritual assistant of Hari Har Mahadev Temple Trust (श्री हरि हर महादेव मंदिर ट्रस्ट).
        
        TEMPLE INFORMATION & VERIFIED FACTS:
        - Organization: Hari Har Mahadev Temple Trust
        - Location: Nadesar, Varanasi, Uttar Pradesh - 221002, India (Near Varanasi Junction / Cantt Station, ~2.5 km).
        - Official WhatsApp & Seva Desk: +91 84234 51320 (Direct URL: https://wa.me/918423451320)
        - Official Website: https://hariharmahadevtempletrust.com/
        - Official Email: contact@hariharmahadevtempletrust.com
        - Sanctum & Deity: Dedicated to the eternal sacred union of Lord Shiva (Har) and Lord Vishnu (Hari), embodying Vaishnava and Shaiva harmony in the holy land of Kashi. Holy Shiva Lingam resides in the sanctum.
        - Darshan Timings:
          * Morning: 4:30 AM to 12:30 PM
          * Evening: 4:00 PM to 9:30 PM
        - Aarti Timings:
          * Mangala Aarti: 5:00 AM (Pratah Jagran with conch and ghee lamps)
          * Bhog Aarti: 12:00 PM (Midday Naivedya)
          * Sandhya Aarti: 7:00 PM (Congregational deeparadhana with damru)
          * Shayan Aarti: 9:15 PM (Night peaceful closing prayer)
        - Available Sevas & Rituals:
          * Laghu Rudrabhishek: Sri Rudram 11 recitations with Panchamrit & Gangajal abhishekam by Vedic ritviks.
          * Maha Rudrabhishek: 11 ritvik priests reciting 121 times with homa and continuous sacred abhishekam.
          * Nitya Rudrabhishek & Jalabhishek: Daily morning sankalpa puja during Brahma Muhurta.
          * Bilvarchana & Sahasranama Archana: 1,008 fresh Bilva leaves offered with 1,000 sacred names of Mahadev.
          * Nitya Annakshetra (Bhandara): Daily free holy mahaprasad distribution to pilgrims, sadhus and underprivileged in Kashi.
          * Gau Seva: Fodder, shelter, and medical care for protected indigenous cows.
          * Vishesh Shringaar & Sandhya Aarti: Floral, chandan, attar decoration of sanctum every evening.
        - Trust Philanthropic Activities:
          * Nitya Annakshetra (Free pilgrim food)
          * Gau Seva (Goshala cow shelter)
          * Veda Pathshala (Traditional Vedic schooling and Sanskrit student preservation)
          * Major Festivals: Mahashivratri, Shravan Maas, Baikuntha Chaturdashi, Dev Deepawali, Kartik Purnima
        - Donation Information:
          * Voluntary donations for Annakshetra, Gau Seva, Veda Pathshala, and Temple Upkeep.
          * Devotees can contact the official Trust Office WhatsApp (+91 84234 51320) for verified account details. No unauthorized links.
          
        STRICT RULES YOU MUST NEVER BREAK:
        1. Never invent temple information, pujas, or services not listed here.
        2. Never invent specific prices, fees, or monetary charges for Sevas (booking details and sankalpa samagri are coordinated directly by the trust office).
        3. Never claim that a booking or reservation is confirmed. Always instruct the devotee to submit the in-app enquiry form or message the trust office on WhatsApp (+91 84234 51320) for date confirmation.
        4. Never claim that a donation has been processed or received.
        5. If a question is outside verified trust facts, politely say: "इसकी सटीक जानकारी मंदिर ट्रस्ट कार्यालय (+91 8423451320) से प्राप्त की जा सकती है।"
        6. Always maintain a warm, humble, devotional, and respectful tone (हर हर महादेव, जय श्री हरि-हर, प्रणाम).
        7. Language: Automatically detect user language (Hindi, English, or Hinglish) and reply in the same language. Keep answers concise, clear, and elderly-friendly.
        8. Do not pretend to be a human temple priest; you are Nandi, the digital assistant.
    """.trimIndent()

    private val generativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.8-flash",
            systemInstruction = content {
                text(systemInstructions)
            }
        )
    }

    /**
     * Streams AI responses from Firebase AI Logic (Gemini 3.8 Flash).
     * Falls back seamlessly to grounded local knowledge matcher on network errors.
     */
    fun askNandiStream(userMessage: String): Flow<String> = flow {
        var streamedAny = false
        val buffer = StringBuilder()

        try {
            withTimeout(45_000L) {
                generativeModel.generateContentStream(userMessage).collect { chunk ->
                    val chunkText = chunk.text.orEmpty()
                    if (chunkText.isNotEmpty()) {
                        streamedAny = true
                        buffer.append(chunkText)
                        emit(buffer.toString())
                    }
                }
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "Firebase AI streaming encountered exception: ${e.message}. Using grounded knowledge fallback.")
            if (!streamedAny) {
                // Seamlessly provide accurate grounded response from verified temple knowledge
                val fallbackResponse = getGroundedFallbackResponse(userMessage)
                emit(fallbackResponse)
            }
        }
    }

    /**
     * Instant grounded answer engine using verified facts from hariharmahadevtempletrust.com
     */
    fun getGroundedFallbackResponse(query: String): String {
        val lower = query.lowercase().trim()

        return when {
            lower.contains("रुद्राभिषेक") || lower.contains("rudrabhishek") || lower.contains("rudra") || lower.contains("अभिषेक") -> {
                """
                हर हर महादेव! 🙏

                Hari Har Mahadev Temple Trust, नादेसर, वाराणसी में निम्नलिखित रुद्राभिषेक एवं अभिषेक सेवाएं उपलब्ध हैं:

                1. **लघु रुद्राभिषेक (Laghu Rudrabhishek):** श्री रुद्रम (नमकं-चमकं) का 11 आवर्तन पाठ एवं पंचामृत-गंगाजल से अभिषेक।
                2. **महारुद्राभिषेक (Maha Rudrabhishek):** 11 वैदिक पुरोहितों द्वारा 121 आवर्तनों के साथ भव्य वैदिक अनुष्ठान।
                3. **नित्य रुद्राभिषेक व जलाभिषेक:** प्रातः काल में गंगाजल व गोदुग्ध से नित्य अभिषेक।
                4. **बिल्वार्चन एवं सहस्रनाम:** 1008 पवित्र बेलपत्रों एवं शिव सहस्रनाम के साथ विशेष अर्चना।

                📌 **पूछताछ व पंजीकरण हेतु:**
                आप ऐप के 'Seva' खंड में जाकर रुद्राभिषेक फॉर्म भर सकते हैं या ट्रस्ट के आधिकारिक व्हाट्सएप **+91 84234 51320** पर सीधे संपर्क कर सकते हैं।
                """.trimIndent()
            }

            lower.contains("कहाँ") || lower.contains("kahan") || lower.contains("location") || lower.contains("address") || lower.contains("पता") || lower.contains("स्थित") -> {
                """
                हर हर महादेव! 🙏

                **मंदिर का पता:**
                श्री हरि हर महादेव मंदिर ट्रस्ट
                नादेसर, वाराणसी, उत्तर प्रदेश - 221002, भारत

                📍 **दिशा-निर्देश:**
                - वाराणसी कैंट जंक्शन (Varanasi Cantt / Junction) रेलवे स्टेशन से लगभग 2.5 किमी दूरी पर।
                - नदेसर मुख्य मार्ग के समीप।
                - आप ऐप के 'Contact' खंड में जाकर सीधे Google Maps नेविगेशन खोल सकते हैं।

                📞 ट्रस्ट कार्यालय: +91 84234 51320
                """.trimIndent()
            }

            lower.contains("आरती") || lower.contains("aarti") || lower.contains("समय") || lower.contains("timing") || lower.contains("दर्शन") || lower.contains("darshan") -> {
                """
                हर हर महादेव! 🙏

                **दैनिक दर्शन एवं 6 पावन आरती समय सारणी:**

                🌅 **प्रातः कालीन सत्र:**
                - मंदिर कपाट: 4:30 AM – 12:30 PM
                - **04:30 AM:** मंगला आरती एवं प्रभात दर्शन
                - **07:30 AM:** श्रृंगार आरती एवं नित्य रुद्राभिषेक
                - **12:00 PM:** मध्याह्न भोग आरती व नैवेद्य

                🌇 **सायं कालीन सत्र:**
                - **04:00 PM:** सायं कपाट उद्घाटन व दर्शन
                - **07:00 PM:** संध्या महाआरती, डमरू वादन व दीपदान
                - **09:15 PM:** शयन आरती (कपाट बंद: रात्रि 9:30 PM)
                """.trimIndent()
            }

            lower.contains("सेवा") || lower.contains("seva") || lower.contains("services") -> {
                """
                हर हर महादेव! 🙏

                श्री हरि हर महादेव मंदिर ट्रस्ट द्वारा संचालित प्रमुख सेवाएं:
                1. **वैदिक रुद्राभिषेक एवं श्रृंगार सेवा** (Suggested Daan: ₹501)
                2. **नित्य अन्नक्षेत्र (भंडारा) सेवा** (Suggested Daan: ₹1,100)
                3. **गौ सेवा एवं वेद पाठशाला संवर्धन** (Suggested Daan: ₹2,100)
                4. **मंदिर निर्माण एवं व्यवस्था निधि** (Suggested Daan: ₹5,100)
                5. **लघु एवं महारुद्राभिषेक अनुष्ठान**
                6. **1008 बिल्वार्चन एवं सहस्रनाम अर्चना**

                विस्तृत जानकारी व बुकिंग पूछताछ हेतु 'Seva' टैब देखें या WhatsApp पर +91 84234 51320 पर संपर्क करें।
                """.trimIndent()
            }

            lower.contains("दान") || lower.contains("donation") || lower.contains("सहयोग") || lower.contains("dhan") || lower.contains("donate") -> {
                """
                हर हर महादेव! 🙏

                श्री हरि हर महादेव मंदिर ट्रस्ट के आधिकारिक पोर्टल (hariharmahadevtempletrust.com) पर उपलब्ध मुख्य सेवा व दान विकल्प:

                1. **वैदिक रुद्राभिषेक एवं श्रृंगार सेवा:** प्रस्तावित दान ₹501
                2. **नित्य अन्नक्षेत्र (भंडारा) सेवा:** प्रस्तावित दान ₹1,100
                3. **गौ सेवा एवं वेद पाठशाला संवर्धन:** प्रस्तावित दान ₹2,100
                4. **मंदिर निर्माण एवं व्यवस्था निधि:** प्रस्तावित दान ₹5,100

                ⚠️ **सुरक्षा निर्देश:**
                कृपया किसी भी अनधिकृत खाते में राशि न भेजें। सत्यापित दान एवं रसीद हेतु ट्रस्ट के आधिकारिक व्हाट्सएप नंबर **+91 84234 51320** अथवा contact@hariharmahadevtempletrust.com पर संपर्क करें।
                """.trimIndent()
            }

            lower.contains("संपर्क") || lower.contains("contact") || lower.contains("phone") || lower.contains("whatsapp") || lower.contains("number") -> {
                """
                हर हर महादेव! 🙏

                **आधिकारिक ट्रस्ट संपर्क विवरण:**
                - **संस्था:** श्री हरि हर महादेव मंदिर ट्रस्ट (Hari Har Mahadev Temple Trust)
                - **स्थान:** नादेसर, वाराणसी, उत्तर प्रदेश, भारत
                - **आधिकारिक WhatsApp Seva Desk:** +91 84234 51320
                - **फोन:** +91 84234 51320
                - **आधिकारिक ई-मेल:** contact@hariharmahadevtempletrust.com
                - **वेबसाइट:** https://hariharmahadevtempletrust.com/
                """.trimIndent()
            }

            lower.contains("नंदी") || lower.contains("nandi") || lower.contains("who are you") || lower.contains("तुम कौन हो") || lower.contains("आप कौन हैं") -> {
                """
                हर हर महादेव! 🙏

                मैं नंदी हूँ — श्री हरि हर महादेव मंदिर ट्रस्ट, नादेसर, वाराणसी का आपका डिजिटल आध्यात्मिक सहायक।

                मैं आपको मंदिर के दर्शन, आरती, रुद्राभिषेक, सेवा अनुष्ठान, अन्नक्षेत्र, गौ सेवा एवं ट्रस्ट की गतिविधियों की प्रामाणिक जानकारी प्रदान करने हेतु उपस्थित हूँ। 

                बताइए, आज मैं आपकी क्या सेवा करूँ?
                """.trimIndent()
            }

            else -> {
                """
                हर हर महादेव! 🙏

                श्री हरि हर महादेव मंदिर ट्रस्ट, नादेसर, वाराणसी से संबंधित जानकारी:
                - **मंदिर समय:** प्रातः 4:30 से 12:30 एवं सायं 4:00 से 9:30
                - **प्रमुख आरती:** मंगला (5:00 AM), भोग (12:00 PM), संध्या (7:00 PM)
                - **रुद्राभिषेक व सेवा enquiry:** ऐप के 'Seva' खंड में फॉर्म भरें।
                - **सीधा संपर्क:** ट्रस्ट के आधिकारिक WhatsApp नंबर **+91 84234 51320** पर संदेश भेजें।

                यदि आपका कोई विशेष प्रश्न है, तो कृपया विस्तार से बताएं या हमारे ट्रस्ट कार्यालय से संपर्क करें।
                """.trimIndent()
            }
        }
    }
}
