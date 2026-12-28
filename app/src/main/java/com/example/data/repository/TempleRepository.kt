package com.example.data.repository

import android.content.Context
import com.example.R
import com.example.data.db.TempleDatabase
import com.example.data.model.AartiSchedule
import com.example.data.model.AnnouncementEntity
import com.example.data.model.DevoteeEnquiryEntity
import com.example.data.model.GalleryPhoto
import com.example.data.model.SevaItem
import com.example.data.supabase.SupabaseService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

class TempleRepository(context: Context) {
    private val db = TempleDatabase.getDatabase(context)
    private val enquiryDao = db.enquiryDao()
    private val announcementDao = db.announcementDao()
    val supabaseService = SupabaseService(context)
    private val repoScope = CoroutineScope(Dispatchers.IO)

    companion object {
        const val TRUST_NAME = "Hari Har Mahadev Temple Trust"
        const val TRUST_NAME_HI = "श्री हरि हर महादेव मंदिर ट्रस्ट"
        const val LOCATION_CITY = "Nadesar, Varanasi, Uttar Pradesh, India"
        const val LOCATION_CITY_HI = "नादेसर, वाराणसी, उत्तर प्रदेश, भारत"
        const val WHATSAPP_NUMBER = "8423451320"
        const val FORMATTED_PHONE = "+91 84234 51320"
        const val OFFICIAL_WEBSITE = "https://hariharmahadevtempletrust.com/"
        const val OFFICIAL_EMAIL = "contact@hariharmahadevtempletrust.com"
        const val WHATSAPP_BASE_URL = "https://wa.me/918423451320"
        const val GOOGLE_MAPS_SEARCH_URL = "https://www.google.com/maps/search/?api=1&query=Hari+Har+Mahadev+Temple+Nadesar+Varanasi"
    }

    fun getActiveAnnouncements(): Flow<List<AnnouncementEntity>> =
        announcementDao.getActiveAnnouncements()

    fun getAllAnnouncements(): Flow<List<AnnouncementEntity>> =
        announcementDao.getAllAnnouncements()

    suspend fun insertAnnouncement(announcement: AnnouncementEntity) =
        announcementDao.insert(announcement)

    suspend fun updateAnnouncement(announcement: AnnouncementEntity) =
        announcementDao.update(announcement)

    suspend fun deleteAnnouncement(announcement: AnnouncementEntity) =
        announcementDao.delete(announcement)

    fun getAllEnquiries(): Flow<List<DevoteeEnquiryEntity>> =
        enquiryDao.getAllEnquiries()

    fun searchEnquiries(query: String): Flow<List<DevoteeEnquiryEntity>> =
        enquiryDao.searchEnquiries(query)

    fun getEnquiryCount(): Flow<Int> =
        enquiryDao.getEnquiryCount()

    suspend fun saveEnquiry(enquiry: DevoteeEnquiryEntity): Long {
        val id = enquiryDao.insertEnquiry(enquiry)
        repoScope.launch {
            try {
                supabaseService.syncRudrabhishekEnquiry(enquiry)
            } catch (_: Exception) {}
        }
        return id
    }

    suspend fun updateEnquiry(enquiry: DevoteeEnquiryEntity) =
        enquiryDao.updateEnquiry(enquiry)

    suspend fun deleteEnquiry(enquiry: DevoteeEnquiryEntity) =
        enquiryDao.deleteEnquiry(enquiry)

    // WhatsApp Enquiries
    fun getAllWhatsAppEnquiries(): Flow<List<com.example.data.model.WhatsAppEnquiryEntity>> =
        enquiryDao.getAllWhatsAppEnquiries()

    suspend fun saveWhatsAppEnquiry(enquiry: com.example.data.model.WhatsAppEnquiryEntity): Long {
        val id = enquiryDao.insertWhatsAppEnquiry(enquiry)
        repoScope.launch {
            try {
                supabaseService.syncWhatsAppEnquiry(enquiry)
            } catch (_: Exception) {}
        }
        return id
    }

    suspend fun updateWhatsAppEnquiry(enquiry: com.example.data.model.WhatsAppEnquiryEntity) =
        enquiryDao.updateWhatsAppEnquiry(enquiry)

    suspend fun deleteWhatsAppEnquiry(enquiry: com.example.data.model.WhatsAppEnquiryEntity) =
        enquiryDao.deleteWhatsAppEnquiry(enquiry)

    // Donation Enquiries
    fun getAllDonationEnquiries(): Flow<List<com.example.data.model.DonationEnquiryEntity>> =
        enquiryDao.getAllDonationEnquiries()

    // Devotee Session & Supabase Auth
    fun isDevoteeLoggedIn(): Boolean = supabaseService.isDevoteeLoggedIn
    fun getDevoteeName(): String = supabaseService.currentDevoteeName
    fun getDevoteeMobile(): String = supabaseService.currentDevoteeMobile
    fun getDevoteeEmail(): String = supabaseService.currentDevoteeEmail
    fun getDevoteeGotra(): String = supabaseService.currentDevoteeGotra

    suspend fun registerDevotee(name: String, mobile: String, email: String, password: String, gotra: String) =
        supabaseService.registerDevotee(name, mobile, email, password, gotra)

    suspend fun registerDevoteeWithGoogle(name: String, email: String, idToken: String) =
        supabaseService.registerDevoteeWithGoogle(name, email, idToken)

    suspend fun registerDevoteeWithOtp(name: String, mobile: String) =
        supabaseService.registerDevoteeWithOtp(name, mobile)

    suspend fun loginDevotee(identifier: String, nameIfNew: String = "Devotee") =
        supabaseService.loginDevotee(identifier, nameIfNew)

    fun logoutDevotee() = supabaseService.logoutDevotee()

    suspend fun testSupabaseConnection() = supabaseService.testSupabaseConnection()

    var supabaseUrl: String
        get() = supabaseService.supabaseUrl
        set(value) { supabaseService.supabaseUrl = value }

    var supabaseAnonKey: String
        get() = supabaseService.supabaseAnonKey
        set(value) { supabaseService.supabaseAnonKey = value }

    suspend fun saveDonationEnquiry(enquiry: com.example.data.model.DonationEnquiryEntity): Long {
        val id = enquiryDao.insertDonationEnquiry(enquiry)
        repoScope.launch {
            try {
                supabaseService.syncDonationEnquiry(enquiry)
            } catch (_: Exception) {}
        }
        return id
    }

    suspend fun updateDonationEnquiry(enquiry: com.example.data.model.DonationEnquiryEntity) =
        enquiryDao.updateDonationEnquiry(enquiry)

    suspend fun deleteDonationEnquiry(enquiry: com.example.data.model.DonationEnquiryEntity) =
        enquiryDao.deleteDonationEnquiry(enquiry)

    fun getSevaList(): List<SevaItem> = listOf(
        SevaItem(
            id = "rudra_laghu",
            nameEn = "Laghu Rudrabhishek",
            nameHi = "लघु रुद्राभिषेक",
            category = "Vedic Rudrabhishek",
            ritualDescEn = "Sacred recitation of Sri Rudram (Namakam and Chamakam) 11 times by learned Vedic priests with holy Panchamrit and Gangajal abhishekam upon Shiva Lingam.",
            ritualDescHi = "विद्वान वैदिक पुरोहितों द्वारा श्री रुद्रम (नमकं एवं चमकं) का 11 आवर्तन पाठ, पंचामृत एवं गंगाजल से पवित्र शिवलिंग पर अभिषेक।",
            significanceEn = "Removes obstacles, brings health, inner peace and spiritual upliftment in the holy land of Kashi.",
            significanceHi = "काशी की पावन भूमि पर समस्त विघ्नों का नाश, आरोग्य, आध्यात्मिक उन्नति एवं मानसिक शांति की प्राप्ति।",
            duration = "Approx. 2 Hours",
            offeringItems = listOf("Gangajal", "Panchamrit (Milk, Curd, Ghee, Honey, Sugar)", "Bilva Patra", "Bhasma", "Dhatura & Flowers"),
            verifiedNote = "Official enquiry via Temple Trust office; ritual conducted per Vedic tradition.",
            isRudrabhishek = true
        ),
        SevaItem(
            id = "rudra_maha",
            nameEn = "Maha Rudrabhishek",
            nameHi = "महारुद्राभिषेक",
            category = "Vedic Rudrabhishek",
            ritualDescEn = "Grand Vedic ritual performed by 11 consecrated ritvik priests reciting Sri Rudram 121 times accompanied by homa and continuous sacred abhishekam.",
            ritualDescHi = "11 वैदिक ऋत्विकों द्वारा 121 आवर्तनों के साथ संपन्न होने वाला परम कल्याणकारी महायज्ञ एवं निरंतर दुग्धाभिषेक।",
            significanceEn = "Bestows supreme protection, planetary peace (Graha Shanti), prosperity and family welfare.",
            significanceHi = "ग्रह शांति, सर्वतोमुखी कल्याण, कुल वृद्धि एवं भगवान शिव का अक्षय अनुग्रह।",
            duration = "Approx. 4 Hours",
            offeringItems = listOf("Holy Ganga Jal", "Panchagavya & Sugarcane Juice", "1008 Bilva Leaves", "Chandan & Kesar", "Vedic Havan Samagri"),
            verifiedNote = "Advance booking enquiry required for ritual arrangement and priest samagri.",
            isRudrabhishek = true
        ),
        SevaItem(
            id = "rudra_nitya",
            nameEn = "Nitya Rudrabhishek & Jalabhishek",
            nameHi = "नित्य रुद्राभिषेक एवं जलाभिषेक",
            category = "Daily Seva",
            ritualDescEn = "Daily morning Vedic abhishekam performed during Brahma Muhurta with holy Gangajal, raw cow milk, chandan and bilva leaves with personal sankalpa.",
            ritualDescHi = "प्रतिदिन ब्रह्म मुहूर्त में गंगाजल, गोदुग्ध, चंदन एवं बेलपत्र के साथ आपके नाम-गोत्र के संकल्प सहित नित्य पूजा।",
            significanceEn = "Invokes daily divine blessings and protection for devotee family.",
            significanceHi = "दैनिक जीवन में सकारात्मक ऊर्जा एवं महादेव का नित्य संरक्षण।",
            duration = "Approx. 45 Minutes",
            offeringItems = listOf("Gangajal", "Raw Cow Milk", "Bilva Patra", "Attar & Flowers"),
            verifiedNote = "Available daily during morning sanctum timings (4:30 AM - 12:30 PM).",
            isRudrabhishek = true
        ),
        SevaItem(
            id = "bilvarchana",
            nameEn = "Bilvarchana & Sahasranama Archana",
            nameHi = "बिल्वार्चन एवं सहस्रनाम अर्चना",
            category = "Special Archana",
            ritualDescEn = "Consecrated offering of 1,008 fresh sacred Bilva leaves accompanied by chanting of Shiva Sahasranamavali (1,000 sacred names of Mahadev).",
            ritualDescHi = "शिव सहस्रनामावली के प्रत्येक पावन नाम के उच्चारण के साथ 1008 पवित्र त्रिनेत्र स्वरूप बेलपत्रों का समर्पण।",
            significanceEn = "Pleases Mahadev profoundly as Bilva patra is considered equivalent to thousands of yajnas.",
            significanceHi = "भगवान शिव को अति प्रिय बेलपत्र अर्पण से सहस्र यज्ञों के फल की प्राप्ति मानी जाती है।",
            duration = "Approx. 1.5 Hours",
            offeringItems = listOf("1008 Bilva Patra", "Rakt Chandan", "Bhasma", "Janeu & Naivedya"),
            verifiedNote = "Organized on Somwar (Mondays), Pradosh, and special festive occasions.",
            isRudrabhishek = false
        ),
        SevaItem(
            id = "annakshetra",
            nameEn = "Nitya Annakshetra (Bhandara) Seva",
            nameHi = "नित्य अन्नक्षेत्र (भंडारा) सेवा",
            category = "Community Seva",
            ritualDescEn = "Sponsorship of daily pious Mahaprasad distribution to visiting pilgrims, sadhus, ascetics and underprivileged individuals in Varanasi.",
            ritualDescHi = "काशी में पधारने वाले साधु-संतों, तीर्थयात्रियों एवं असहाय जनों हेतु प्रतिदिन शुद्ध सात्विक महाप्रसाद वितरण सेवा।",
            significanceEn = "In Kashi, 'Annadanam Samam Danam Na Bhutam Na Bhavishyati' — Anna Daan is considered supreme charity.",
            significanceHi = "अन्नदान को महादान कहा गया है। यह पितृ तृप्ति एवं आत्मिक संतोष प्रदान करता है।",
            duration = "Daily Service",
            offeringItems = listOf("Grains, Rice, Pulses, Pure Desi Ghee", "Vegetables & Seasonal Fruits", "Mahaprasad Distribution"),
            verifiedNote = "100% voluntary charitable seva run by Hari Har Mahadev Temple Trust.",
            isRudrabhishek = false
        ),
        SevaItem(
            id = "gau_seva",
            nameEn = "Gau Seva (Cow Protection & Care)",
            nameHi = "गौ सेवा एवं संवर्धन",
            category = "Sacred Seva",
            ritualDescEn = "Daily care, green grass, fodder, medical assistance and shelter for indigenous cows protected under the trust's compassionate care.",
            ritualDescHi = "ट्रस्ट द्वारा संरक्षित देशी गौमाताओं के नित्य पोषण, हरा चारा, गुड़ एवं स्वास्थ्य सुरक्षा की पावन सेवा।",
            significanceEn = "Gau Seva is dear to both Hari (Lord Krishna) and Har (Lord Shiva, Nandiswar).",
            significanceHi = "गौमाता में 33 कोटि देवी-देवताओं का वास है; इनकी सेवा से समस्त पापों का शमन होता है।",
            duration = "Daily / Monthly Seva",
            offeringItems = listOf("Green Grass & Fodder", "Gur (Jaggery) & Grains", "Cow Shelter Maintenance"),
            verifiedNote = "Devotees can participate in regular fodder distribution and care.",
            isRudrabhishek = false
        ),
        SevaItem(
            id = "shringaar",
            nameEn = "Vishesh Shringaar & Sandhya Aarti Seva",
            nameHi = "विशेष श्रृंगार एवं संध्या आरती सेवा",
            category = "Sanctum Seva",
            ritualDescEn = "Grand evening floral ornamentation of the sanctum with exotic fragrant flowers, natural attar, chandan, dry fruits and deepa offering.",
            ritualDescHi = "सायं काल में गर्भगृह का सुगंधित पुष्पों, चंदन, इत्र, सूखे मेवों एवं दीपकों से मनोहारी दिव्य श्रृंगार।",
            significanceEn = "Witnessing the divine Shringaar grants peace of mind and spiritual ecstasy.",
            significanceHi = "महादेव के दिव्य रूप का दर्शन एवं संध्या आरती में सम्मिलित होने का पावन अवसर।",
            duration = "Evening 6:00 PM - 7:30 PM",
            offeringItems = listOf("Exotic Flower Garlands", "Kashi Gulab & Genda", "Natural Chandan & Attar", "Deepam Ghee"),
            verifiedNote = "Conducted every evening before the Sandhya Aarti.",
            isRudrabhishek = false
        )
    )

    fun getAartiSchedule(): List<AartiSchedule> = listOf(
        AartiSchedule(
            id = "mangala",
            nameEn = "Mangala Aarti & Prabhat Darshan",
            nameHi = "मंगला आरती एवं प्रभात दर्शन",
            time = "4:30 AM",
            mantra = "कर्पूरगौरं करुणावतारं संसारसारम् भुजगेन्द्रहारम्...",
            significance = "Sacred morning awakening of Lord Hari Har Mahadev accompanied by Vedic chants."
        ),
        AartiSchedule(
            id = "shringar_rudra",
            nameEn = "Shringar Aarti & Rudrabhishek",
            nameHi = "श्रृंगार आरती एवं नित्य रुद्राभिषेक",
            time = "7:30 AM",
            mantra = "नमस्ते अस्तु भगवन् विश्वेश्वराय महादेवाय त्र्यम्बकाय...",
            significance = "Ritualistic bathing with Gangajal, Panchamrit, Bilvapatra, followed by grand floral adornments."
        ),
        AartiSchedule(
            id = "bhog",
            nameEn = "Madhyahna Bhog Aarti",
            nameHi = "मध्याह्न भोग आरती व नैवेद्य",
            time = "12:00 PM",
            mantra = "त्वमेव माता च पिता त्वमेव त्वमेव बन्धुश्च सखा त्वमेव...",
            significance = "Offering of sacred Sattvik Maha-Prasad before afternoon sanctum rest."
        ),
        AartiSchedule(
            id = "reopening",
            nameEn = "Evening Reopening & Darshan",
            nameHi = "सायं कपाट उद्घाटन व दर्शन",
            time = "4:00 PM",
            mantra = "ॐ तत्पुरुषाय विद्महे महादेवाय धीमहि तन्नो रुद्रः प्रचोदयात्...",
            significance = "Temple reopens for afternoon/evening darshan and personal Bilvapatra and deepam offerings."
        ),
        AartiSchedule(
            id = "sandhya",
            nameEn = "Sandhya Maha Aarti & Deeparadhana",
            nameHi = "संध्या महाआरती एवं दीपदान",
            time = "7:00 PM",
            mantra = "जय शिव ओंकारा, हर ॐ शिवा ओंकारा, ब्रह्मा विष्णु सदाशिव अर्द्धांगी धारा...",
            significance = "Grand congregational evening aarti with conches, damrus, brass lamps, and devotional hymns."
        ),
        AartiSchedule(
            id = "shayan",
            nameEn = "Shayan Aarti",
            nameHi = "शयन आरती",
            time = "9:15 PM",
            mantra = "शान्ताकारं भुजगशयनं पद्मनाभं सुरेशम्...",
            significance = "Sacred night prayer of peace before the temple sanctum closes at 9:30 PM."
        )
    )

    fun getGalleryPhotos(): List<GalleryPhoto> = listOf(
        GalleryPhoto(
            id = "photo_shiva",
            titleEn = "Divine Meditative Darshan of Mahadev",
            titleHi = "महादेव का दिव्य ध्यानमग्न स्वरूप",
            category = "Darshan",
            drawableRes = R.drawable.img_shiva_darshan,
            description = "Sacred meditative form of Lord Shiva with holy crescent moon and sacred tripundra."
        ),
        GalleryPhoto(
            id = "photo_temple",
            titleEn = "Temple Sanctum along Holy Ganga, Varanasi",
            titleHi = "पवित्र गंगा तट पर दिव्य मंदिर प्रांगण",
            category = "Temple",
            drawableRes = R.drawable.img_temple_hero,
            description = "Majestic temple towers with traditional stone craftsmanship in holy Kashi."
        ),
        GalleryPhoto(
            id = "photo_rudra",
            titleEn = "Vedic Rudrabhishek Ritual with Bilva Patra",
            titleHi = "वैदिक रुद्राभिषेक एवं दुग्धाभिषेक अनुष्ठान",
            category = "Ritual",
            drawableRes = R.drawable.img_rudrabhishek_ritual,
            description = "Vedic priests performing continuous sacred abhishekam on holy Shiva Lingam."
        ),
        GalleryPhoto(
            id = "photo_nandi",
            titleEn = "Sacred Nandi Maharaj - Guardian of Sanctum",
            titleHi = "श्री नंदी महाराज - गर्भगृह के पावन रक्षक",
            category = "Darshan",
            drawableRes = R.drawable.img_nandi_avatar,
            description = "Sacred Nandi adorned with brass bells and marigold garlands in deep devotion."
        ),
        GalleryPhoto(
            id = "photo_emblem",
            titleEn = "Official Seal of Hari Har Mahadev Temple Trust",
            titleHi = "हरि हर महादेव मंदिर ट्रस्ट की आधिकारिक पावन मुद्रा",
            category = "Temple",
            drawableRes = R.drawable.ic_temple_logo,
            description = "Golden Trishul, Damru, Bilva leaves and Shiva Lingam emblem of the Trust."
        )
    )

    fun getFaqList(): List<Pair<String, String>> = listOf(
        "मंदिर कहां स्थित है? (Where is the temple located?)" to
                "Hari Har Mahadev Temple Trust नादेसर, वाराणसी, उत्तर प्रदेश - 221002 में स्थित है। यह वाराणसी जंक्शन रेलवे स्टेशन से लगभग 2.5 किमी दूर है।",

        "रुद्राभिषेक हेतु बुकिंग या पूछताछ कैसे करें?" to
                "आप ऐप में 'Seva' खंड में जाकर रुद्राभिषेक पूछताछ फॉर्म भर सकते हैं या हमारे आधिकारिक व्हाट्सएप +91 8423451320 पर सीधे संपर्क कर सकते हैं।",

        "दर्शन एवं आरती का समय क्या है?" to
                "प्रातः 4:30 AM से दोपहर 12:30 PM तक और सायं 4:00 PM से रात्रि 9:30 PM तक। मंगला आरती प्रातः 5:00 बजे एवं संध्या आरती सायं 7:00 बजे होती है।",

        "ट्रस्ट के प्रमुख सेवा कार्य क्या हैं?" to
                "ट्रस्ट द्वारा नित्य वैदिक पूजन व रुद्राभिषेक, नित्य अन्नक्षेत्र (भंडारा), गौ सेवा, वेद पाठशाला सहयोग और प्रमुख धार्मिक उत्सवों का आयोजन किया जाता है।",

        "दान देने की क्या प्रक्रिया है?" to
                "ट्रस्ट के बैंक विवरण अथवा अन्नक्षेत्र/गौ सेवा सहयोग के लिए आधिकारिक ट्रस्ट कार्यालय (+91 8423451320) से सीधे संपर्क किया जा सकता है। हम अनधिकृत माध्यमों से भुगतान स्वीकार नहीं करते।"
    )
}
