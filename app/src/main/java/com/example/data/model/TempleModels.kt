package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

data class SevaItem(
    val id: String,
    val nameEn: String,
    val nameHi: String,
    val category: String,
    val ritualDescEn: String,
    val ritualDescHi: String,
    val significanceEn: String,
    val significanceHi: String,
    val duration: String,
    val offeringItems: List<String>,
    val verifiedNote: String,
    val suggestedDaan: String = "₹501",
    val isRudrabhishek: Boolean = false,
    val drawableResName: String? = null
)

data class AartiSchedule(
    val id: String,
    val nameEn: String,
    val nameHi: String,
    val time: String,
    val mantra: String,
    val significance: String
)

@Entity(tableName = "temple_events")
data class AnnouncementEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val titleEn: String,
    val titleHi: String,
    val messageEn: String,
    val messageHi: String,
    val dateText: String,
    val isImportant: Boolean = true,
    val isActive: Boolean = true
)

// Represents Rudrabhishek & Seva bookings
@Entity(tableName = "rudrabhishek_enquiries")
data class DevoteeEnquiryEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val devoteeName: String,
    val phoneNumber: String,
    val gotra: String = "",
    val preferredDate: String,
    val numberOfDevotees: Int = 1,
    val sevaType: String,
    val specialRequest: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val status: String = "Pending", // Pending, Contacted, Confirmed
    val internalNotes: String = ""
)

// Represents WhatsApp floating click & quick enquiries
@Entity(tableName = "whatsapp_enquiries")
data class WhatsAppEnquiryEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val devoteeName: String = "Devotee",
    val phoneNumber: String = "",
    val enquiryType: String = "General Seva",
    val message: String,
    val status: String = "Pending WhatsApp", // Pending WhatsApp, Contacted, Completed
    val whatsappClicked: Boolean = true,
    val internalNotes: String = "",
    val timestamp: Long = System.currentTimeMillis()
)

// Represents Donation contributions
@Entity(tableName = "donation_enquiries")
data class DonationEnquiryEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val devoteeName: String,
    val phoneNumber: String,
    val causeName: String,
    val suggestedAmount: String,
    val status: String = "Pending",
    val internalNotes: String = "",
    val timestamp: Long = System.currentTimeMillis()
)

// Represents Nandi AI Conversation sessions
@Entity(tableName = "nandi_ai_conversations")
data class NandiAiConversationEntity(
    @PrimaryKey
    val id: String = java.util.UUID.randomUUID().toString(),
    val sessionToken: String,
    val startTime: Long = System.currentTimeMillis(),
    val lastActivity: Long = System.currentTimeMillis(),
    val consentGiven: Boolean = true
)

// Represents Nandi AI individual messages
@Entity(tableName = "nandi_ai_messages")
data class NandiAiMessageEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val conversationId: String,
    val sender: String, // 'user' or 'nandi'
    val text: String,
    val timestamp: Long = System.currentTimeMillis()
)

// Represents Devotee master directory
@Entity(tableName = "devotees")
data class DevoteeEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val mobile: String,
    val email: String = "",
    val gotra: String = "",
    val city: String = "Varanasi",
    val createdAt: Long = System.currentTimeMillis()
)

data class GalleryPhoto(
    val id: String,
    val titleEn: String,
    val titleHi: String,
    val category: String, // Darshan, Ritual, Temple, Festivals
    val drawableRes: Int,
    val description: String
)

data class ChatMessage(
    val id: String = java.util.UUID.randomUUID().toString(),
    val sender: String, // "user", "nandi"
    val text: String,
    val timestamp: Long = System.currentTimeMillis(),
    val isAction: Boolean = false,
    val isError: Boolean = false
)

enum class AppLanguage {
    HINDI, ENGLISH
}
