package com.example.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.model.AnnouncementEntity
import com.example.data.model.DevoteeEnquiryEntity
import com.example.data.model.DonationEnquiryEntity
import com.example.data.model.WhatsAppEnquiryEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        AnnouncementEntity::class,
        DevoteeEnquiryEntity::class,
        WhatsAppEnquiryEntity::class,
        DonationEnquiryEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class TempleDatabase : RoomDatabase() {
    abstract fun announcementDao(): AnnouncementDao
    abstract fun enquiryDao(): EnquiryDao

    companion object {
        @Volatile
        private var INSTANCE: TempleDatabase? = null

        fun getDatabase(context: Context): TempleDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    TempleDatabase::class.java,
                    "harihar_temple_database"
                )
                    .fallbackToDestructiveMigration()
                    .addCallback(object : Callback() {
                        override fun onCreate(db: SupportSQLiteDatabase) {
                            super.onCreate(db)
                            CoroutineScope(Dispatchers.IO).launch {
                                INSTANCE?.announcementDao()?.insertAll(INITIAL_ANNOUNCEMENTS)
                            }
                        }
                    })
                    .build()
                INSTANCE = instance
                instance
            }
        }

        private val INITIAL_ANNOUNCEMENTS = listOf(
            AnnouncementEntity(
                titleEn = "Vedic Rudrabhishek Registrations Open",
                titleHi = "वैदिक रुद्राभिषेक पंजीकरण प्रारम्भ",
                messageEn = "Devotees can now submit advance booking enquiries for Vedic Rudrabhishek and Nitya Seva at Nadesar, Varanasi.",
                messageHi = "भक्तजन नादेसर, वाराणसी में वैदिक रुद्राभिषेक एवं नित्य सेवा हेतु अग्रिम पूछताछ व पंजीकरण कर सकते हैं।",
                dateText = "Varanasi Trust Notice",
                isImportant = true,
                isActive = true
            ),
            AnnouncementEntity(
                titleEn = "Nitya Annakshetra Bhandara Seva",
                titleHi = "नित्य अन्नक्षेत्र भंडारा सेवा",
                messageEn = "Daily free sacred Mahaprasad distribution for visiting pilgrims, sadhus and devotees at the temple premises.",
                messageHi = "मंदिर प्रांगण में पधारने वाले तीर्थयात्रियों, संतों एवं भक्तों हेतु प्रतिदिन निशुल्क महाप्रसाद वितरण।",
                dateText = "Daily Seva",
                isImportant = false,
                isActive = true
            ),
            AnnouncementEntity(
                titleEn = "Winter Darshan Schedule in Effect",
                titleHi = "शीतकालीन दर्शन समय प्रभावी",
                messageEn = "Sanctum open daily from 4:30 AM to 12:30 PM & 4:00 PM to 9:30 PM. Mangala Aarti at 4:30 AM.",
                messageHi = "गर्भगृह प्रातः 4:30 से 12:30 एवं सायं 4:00 से 9:30 तक दर्शन हेतु खुला रहेगा। मंगला आरती प्रातः 4:30 बजे।",
                dateText = "Sanctum Schedule",
                isImportant = false,
                isActive = true
            )
        )
    }
}
