package com.example.data.db

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.DevoteeEnquiryEntity
import com.example.data.model.DonationEnquiryEntity
import com.example.data.model.WhatsAppEnquiryEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface EnquiryDao {
    // Rudrabhishek Enquiries
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEnquiry(enquiry: DevoteeEnquiryEntity): Long

    @Query("SELECT * FROM rudrabhishek_enquiries ORDER BY timestamp DESC")
    fun getAllEnquiries(): Flow<List<DevoteeEnquiryEntity>>

    @Query("SELECT * FROM rudrabhishek_enquiries WHERE phoneNumber LIKE '%' || :query || '%' OR devoteeName LIKE '%' || :query || '%' ORDER BY timestamp DESC")
    fun searchEnquiries(query: String): Flow<List<DevoteeEnquiryEntity>>

    @Query("SELECT COUNT(*) FROM rudrabhishek_enquiries")
    fun getEnquiryCount(): Flow<Int>

    @Update
    suspend fun updateEnquiry(enquiry: DevoteeEnquiryEntity)

    @Delete
    suspend fun deleteEnquiry(enquiry: DevoteeEnquiryEntity)

    // WhatsApp Enquiries
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWhatsAppEnquiry(enquiry: WhatsAppEnquiryEntity): Long

    @Query("SELECT * FROM whatsapp_enquiries ORDER BY timestamp DESC")
    fun getAllWhatsAppEnquiries(): Flow<List<WhatsAppEnquiryEntity>>

    @Update
    suspend fun updateWhatsAppEnquiry(enquiry: WhatsAppEnquiryEntity)

    @Delete
    suspend fun deleteWhatsAppEnquiry(enquiry: WhatsAppEnquiryEntity)

    // Donation Enquiries
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDonationEnquiry(enquiry: DonationEnquiryEntity): Long

    @Query("SELECT * FROM donation_enquiries ORDER BY timestamp DESC")
    fun getAllDonationEnquiries(): Flow<List<DonationEnquiryEntity>>

    @Update
    suspend fun updateDonationEnquiry(enquiry: DonationEnquiryEntity)

    @Delete
    suspend fun deleteDonationEnquiry(enquiry: DonationEnquiryEntity)
}
