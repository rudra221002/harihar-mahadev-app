package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AnnouncementEntity
import com.example.data.model.DevoteeEnquiryEntity
import com.example.data.model.DonationEnquiryEntity
import com.example.data.model.WhatsAppEnquiryEntity
import com.example.ui.theme.SacredGold
import com.example.ui.theme.SacredGoldDark
import com.example.ui.theme.SacredGoldLight
import com.example.ui.theme.SacredMaroon
import com.example.ui.theme.SacredMaroonDark
import com.example.ui.theme.SacredSaffron
import com.example.ui.theme.TempleCream
import com.example.ui.theme.TempleCreamDark
import com.example.ui.theme.WhatsAppGreen
import com.example.ui.theme.WhatsAppGreenDark
import com.example.ui.viewmodel.TempleViewModel
import java.net.URLEncoder

@Composable
fun AdminScreen(viewModel: TempleViewModel) {
    val isAuthenticated by viewModel.isAdminAuthenticated.collectAsState()
    val pinInput by viewModel.adminPinInput.collectAsState()
    val pinError by viewModel.adminPinError.collectAsState()

    if (!isAuthenticated) {
        // Admin PIN Login Gate
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(TempleCream)
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                shape = CircleShape,
                color = SacredMaroon,
                modifier = Modifier.size(64.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.AdminPanelSettings,
                        contentDescription = null,
                        tint = SacredGold,
                        modifier = Modifier.size(36.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Trust Admin Portal",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = SacredMaroon
            )

            Text(
                text = "Hari Har Mahadev Temple Trust • Nadesar, Varanasi",
                fontSize = 12.sp,
                color = Color.Gray
            )

            Spacer(modifier = Modifier.height(24.dp))

            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, SacredGoldDark.copy(alpha = 0.3f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        text = "Enter 4-Digit Staff Passcode",
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.5.sp,
                        color = SacredMaroonDark
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = pinInput,
                        onValueChange = { viewModel.setAdminPin(it) },
                        label = { Text("Passcode (Default: 1008)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        visualTransformation = PasswordVisualTransformation(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_pin_input"),
                        shape = RoundedCornerShape(10.dp)
                    )

                    if (pinError) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Invalid Passcode. Enter 1008 or contact trust office.",
                            color = Color.Red,
                            fontSize = 11.5.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = { viewModel.verifyAdminPin() },
                        colors = ButtonDefaults.buttonColors(containerColor = SacredMaroon),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("admin_login_button")
                    ) {
                        Icon(imageVector = Icons.Default.Lock, contentDescription = null, tint = SacredGoldLight)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Unlock Dashboard", color = SacredGoldLight, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    } else {
        // Authenticated Dashboard
        AuthenticatedAdminDashboard(viewModel = viewModel)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AuthenticatedAdminDashboard(viewModel: TempleViewModel) {
    val context = LocalContext.current
    val enquiries by viewModel.enquiries.collectAsState()
    val whatsAppEnquiries by viewModel.whatsAppEnquiries.collectAsState()
    val donationEnquiries by viewModel.donationEnquiries.collectAsState()
    val announcements by viewModel.allAnnouncements.collectAsState()

    var searchQuery by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf("All") }
    val filterOptions = listOf("All", "WhatsApp Desk", "Rudrabhishek", "Donations", "Pending Only")

    var selectedTab by remember { mutableIntStateOf(0) }
    val totalCount = enquiries.size + whatsAppEnquiries.size + donationEnquiries.size
    val tabTitles = listOf("Enquiries ($totalCount)", "Announcements (${announcements.size})", "Supabase & AI")

    var newNoticeTitleEn by remember { mutableStateOf("") }
    var newNoticeTitleHi by remember { mutableStateOf("") }
    var newNoticeMsgEn by remember { mutableStateOf("") }
    var newNoticeMsgHi by remember { mutableStateOf("") }
    var isAddingNotice by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(TempleCream)
            .testTag("admin_dashboard")
    ) {
        // Top Header
        Surface(color = SacredMaroon, shadowElevation = 2.dp) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Trust Admin Console",
                        color = SacredGoldLight,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                    Text(
                        text = "Hari Har Mahadev Temple Trust • Nadesar",
                        color = Color.White.copy(alpha = 0.8f),
                        fontSize = 11.sp
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = {
                            // Export CSV of enquiries
                            val csvContent = buildString {
                                append("Type,Devotee Name,Mobile,Details,Status,Date\n")
                                whatsAppEnquiries.forEach {
                                    append("WhatsApp,${it.devoteeName},${it.phoneNumber},\"${it.message.replace("\"", "'")}\",${it.status},${it.timestamp}\n")
                                }
                                enquiries.forEach {
                                    append("Rudrabhishek,${it.devoteeName},${it.phoneNumber},\"${it.sevaType} (${it.preferredDate})\",${it.status},${it.timestamp}\n")
                                }
                                donationEnquiries.forEach {
                                    append("Donation,${it.devoteeName},${it.phoneNumber},\"${it.causeName} (${it.suggestedAmount})\",${it.status},${it.timestamp}\n")
                                }
                            }
                            val intent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_SUBJECT, "Hari_Har_Mahadev_Enquiries_Export.csv")
                                putExtra(Intent.EXTRA_TEXT, csvContent)
                            }
                            context.startActivity(Intent.createChooser(intent, "Share Enquiries CSV"))
                        },
                        shape = RoundedCornerShape(16.dp),
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Icon(imageVector = Icons.Default.Download, contentDescription = null, tint = SacredGoldLight, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("CSV", color = SacredGoldLight, fontSize = 11.sp)
                    }

                    OutlinedButton(
                        onClick = { viewModel.logoutAdmin() },
                        shape = RoundedCornerShape(16.dp),
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text("Logout", color = SacredGoldLight, fontSize = 11.sp)
                    }
                }
            }
        }

        // Tabs
        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = SacredMaroonDark,
            contentColor = SacredGoldLight,
            indicator = { tabPositions ->
                TabRowDefaults.SecondaryIndicator(
                    modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                    color = SacredGold
                )
            }
        ) {
            tabTitles.forEachIndexed { index, title ->
                Tab(
                    selected = selectedTab == index,
                    onClick = { selectedTab = index },
                    text = {
                        Text(
                            text = title,
                            fontSize = 12.sp,
                            fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Normal,
                            color = if (selectedTab == index) SacredGold else Color.White.copy(alpha = 0.7f)
                        )
                    }
                )
            }
        }

        // Content
        when (selectedTab) {
            0 -> {
                // Enquiries Tab with Search & Filters
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Summary Metrics Cards (Per Requirement 4)
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            MetricCard(title = "Total", value = "$totalCount", modifier = Modifier.weight(1f))
                            MetricCard(title = "WhatsApp", value = "${whatsAppEnquiries.size}", modifier = Modifier.weight(1f))
                            MetricCard(title = "Rudrabhishek", value = "${enquiries.size}", modifier = Modifier.weight(1f))
                            MetricCard(title = "Donations", value = "${donationEnquiries.size}", modifier = Modifier.weight(1f))
                        }
                    }

                    // Search by Mobile Number or Name
                    item {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = { Text("Search by mobile number or name...", fontSize = 12.5.sp) },
                            leadingIcon = {
                                Icon(imageVector = Icons.Default.Search, contentDescription = null, tint = SacredMaroon)
                            },
                            trailingIcon = {
                                if (searchQuery.isNotBlank()) {
                                    IconButton(onClick = { searchQuery = "" }) {
                                        Icon(imageVector = Icons.Default.Close, contentDescription = "Clear", tint = Color.Gray)
                                    }
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("admin_search_input"),
                            shape = RoundedCornerShape(12.dp),
                            singleLine = true
                        )
                    }

                    // Filter Chips
                    item {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            filterOptions.forEach { filter ->
                                FilterChip(
                                    selected = selectedFilter == filter,
                                    onClick = { selectedFilter = filter },
                                    label = { Text(text = filter, fontSize = 11.sp) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = SacredMaroon,
                                        selectedLabelColor = SacredGoldLight,
                                        containerColor = Color.White
                                    )
                                )
                            }
                        }
                    }

                    // 1. WhatsApp Desk Enquiries Section
                    if (selectedFilter in listOf("All", "WhatsApp Desk", "Pending Only")) {
                        val filteredWhatsApp = whatsAppEnquiries.filter {
                            (searchQuery.isBlank() || it.phoneNumber.contains(searchQuery) || it.devoteeName.contains(searchQuery, ignoreCase = true)) &&
                                    (selectedFilter != "Pending Only" || it.status.startsWith("Pending"))
                        }

                        if (filteredWhatsApp.isNotEmpty()) {
                            item {
                                Text(
                                    text = "WhatsApp Seva Desk Enquiries (${filteredWhatsApp.size})",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.5.sp,
                                    color = WhatsAppGreenDark,
                                    modifier = Modifier.padding(top = 4.dp)
                                )
                            }

                            items(filteredWhatsApp) { wEnquiry ->
                                WhatsAppEnquiryAdminCard(
                                    item = wEnquiry,
                                    onUpdateStatus = { nextStatus ->
                                        viewModel.updateWhatsAppEnquiryStatus(wEnquiry, nextStatus)
                                    },
                                    onDelete = {
                                        viewModel.deleteWhatsAppEnquiry(wEnquiry)
                                    },
                                    onWhatsApp = {
                                        val msg = "Har Har Mahadev! This is Hari Har Mahadev Temple Trust regarding your WhatsApp inquiry: ${wEnquiry.message}"
                                        val encoded = URLEncoder.encode(msg, "UTF-8")
                                        val targetPhone = wEnquiry.phoneNumber.ifBlank { "8423451320" }
                                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/91$targetPhone?text=$encoded"))
                                        context.startActivity(intent)
                                    }
                                )
                            }
                        }
                    }

                    // 2. Rudrabhishek Enquiries Section
                    if (selectedFilter in listOf("All", "Rudrabhishek", "Pending Only")) {
                        val filteredRudrabhishek = enquiries.filter {
                            (searchQuery.isBlank() || it.phoneNumber.contains(searchQuery) || it.devoteeName.contains(searchQuery, ignoreCase = true)) &&
                                    (selectedFilter != "Pending Only" || it.status == "Pending")
                        }

                        if (filteredRudrabhishek.isNotEmpty()) {
                            item {
                                Text(
                                    text = "Rudrabhishek & Seva Bookings (${filteredRudrabhishek.size})",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.5.sp,
                                    color = SacredMaroon,
                                    modifier = Modifier.padding(top = 8.dp)
                                )
                            }

                            items(filteredRudrabhishek) { item ->
                                EnquiryAdminCard(
                                    item = item,
                                    onUpdateStatus = { newStatus -> viewModel.updateEnquiryStatus(item, newStatus) },
                                    onDelete = { viewModel.deleteEnquiry(item) },
                                    onCall = {
                                        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${item.phoneNumber}"))
                                        context.startActivity(intent)
                                    },
                                    onWhatsApp = {
                                        val msg = "Har Har Mahadev! Greetings from Hari Har Mahadev Temple Trust, Nadesar regarding your inquiry for ${item.sevaType} on ${item.preferredDate}."
                                        val encoded = URLEncoder.encode(msg, "UTF-8")
                                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/91${item.phoneNumber}?text=$encoded"))
                                        context.startActivity(intent)
                                    }
                                )
                            }
                        }
                    }

                    // 3. Donation Enquiries Section
                    if (selectedFilter in listOf("All", "Donations", "Pending Only")) {
                        val filteredDonations = donationEnquiries.filter {
                            (searchQuery.isBlank() || it.phoneNumber.contains(searchQuery) || it.devoteeName.contains(searchQuery, ignoreCase = true)) &&
                                    (selectedFilter != "Pending Only" || it.status == "Pending")
                        }

                        if (filteredDonations.isNotEmpty()) {
                            item {
                                Text(
                                    text = "Donation & Seva Sponsorships (${filteredDonations.size})",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.5.sp,
                                    color = SacredGoldDark,
                                    modifier = Modifier.padding(top = 8.dp)
                                )
                            }

                            items(filteredDonations) { dEnquiry ->
                                DonationEnquiryAdminCard(
                                    item = dEnquiry,
                                    onWhatsApp = {
                                        val msg = "Har Har Mahadev! Regarding your contribution enquiry for ${dEnquiry.causeName}."
                                        val encoded = URLEncoder.encode(msg, "UTF-8")
                                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/91${dEnquiry.phoneNumber}?text=$encoded"))
                                        context.startActivity(intent)
                                    }
                                )
                            }
                        }
                    }

                    if (totalCount == 0) {
                        item {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = Color.White,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 30.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(20.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text("No records found in database.", color = Color.Gray, fontSize = 13.sp)
                                    Text("All WhatsApp clicks and Rudrabhishek forms are stored here.", color = Color.Gray, fontSize = 11.sp)
                                }
                            }
                        }
                    }

                    item {
                        Spacer(modifier = Modifier.height(70.dp))
                    }
                }
            }

            1 -> {
                // Announcements Tab
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        Button(
                            onClick = { isAddingNotice = !isAddingNotice },
                            colors = ButtonDefaults.buttonColors(containerColor = SacredMaroon),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(imageVector = if (isAddingNotice) Icons.Default.Close else Icons.Default.Add, contentDescription = null, tint = SacredGoldLight)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (isAddingNotice) "Cancel" else "Add New Notice / Announcement", color = SacredGoldLight)
                        }
                    }

                    if (isAddingNotice) {
                        item {
                            Card(
                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                shape = RoundedCornerShape(12.dp),
                                border = androidx.compose.foundation.BorderStroke(1.dp, SacredGoldDark.copy(alpha = 0.3f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Text("New Notice Details", fontWeight = FontWeight.Bold, color = SacredMaroon)
                                    Spacer(modifier = Modifier.height(8.dp))

                                    OutlinedTextField(
                                        value = newNoticeTitleHi,
                                        onValueChange = { newNoticeTitleHi = it },
                                        label = { Text("शीर्षक (Hindi Title)") },
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))

                                    OutlinedTextField(
                                        value = newNoticeTitleEn,
                                        onValueChange = { newNoticeTitleEn = it },
                                        label = { Text("English Title") },
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))

                                    OutlinedTextField(
                                        value = newNoticeMsgHi,
                                        onValueChange = { newNoticeMsgHi = it },
                                        label = { Text("संदेश (Hindi Message)") },
                                        modifier = Modifier.fillMaxWidth(),
                                        maxLines = 3
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))

                                    OutlinedTextField(
                                        value = newNoticeMsgEn,
                                        onValueChange = { newNoticeMsgEn = it },
                                        label = { Text("English Message") },
                                        modifier = Modifier.fillMaxWidth(),
                                        maxLines = 3
                                    )
                                    Spacer(modifier = Modifier.height(10.dp))

                                    Button(
                                        onClick = {
                                            if (newNoticeTitleEn.isNotBlank() || newNoticeTitleHi.isNotBlank()) {
                                                viewModel.addNewAnnouncement(
                                                    titleEn = newNoticeTitleEn.ifBlank { newNoticeTitleHi },
                                                    titleHi = newNoticeTitleHi.ifBlank { newNoticeTitleEn },
                                                    msgEn = newNoticeMsgEn.ifBlank { newNoticeMsgHi },
                                                    msgHi = newNoticeMsgHi.ifBlank { newNoticeMsgEn }
                                                )
                                                newNoticeTitleEn = ""
                                                newNoticeTitleHi = ""
                                                newNoticeMsgEn = ""
                                                newNoticeMsgHi = ""
                                                isAddingNotice = false
                                            }
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = SacredMaroon),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text("Publish Announcement", color = SacredGoldLight)
                                    }
                                }
                            }
                        }
                    }

                    items(announcements) { notice ->
                        AnnouncementAdminCard(
                            notice = notice,
                            onToggle = { viewModel.toggleAnnouncementActive(notice) },
                            onDelete = { viewModel.deleteAnnouncement(notice) }
                        )
                    }

                    item {
                        Spacer(modifier = Modifier.height(70.dp))
                    }
                }
            }

            2 -> {
                // Supabase & AI Architecture Tab
                var supabaseUrlInput by remember { mutableStateOf(viewModel.supabaseUrl) }
                var supabaseKeyInput by remember { mutableStateOf(viewModel.supabaseAnonKey) }
                var isKeyVisible by remember { mutableStateOf(false) }
                var isTestingConnection by remember { mutableStateOf(false) }
                var connectionStatusMessage by remember { mutableStateOf<String?>(null) }
                var isConnectionSuccess by remember { mutableStateOf(false) }

                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Supabase Connection & Configuration Card
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            shape = RoundedCornerShape(12.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, SacredGoldDark.copy(alpha = 0.35f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column {
                                        Text(
                                            text = "Supabase Cloud Database Settings",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 15.sp,
                                            color = SacredMaroon
                                        )
                                        Text(
                                            text = "PostgreSQL Backend & Auth Integration",
                                            fontSize = 11.sp,
                                            color = Color.Gray
                                        )
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = if (viewModel.supabaseUrl.isNotBlank() && !viewModel.supabaseUrl.contains("placeholder")) Color(0xFFE8F5E9) else Color(0xFFFFF3E0)
                                    ) {
                                        Text(
                                            text = if (viewModel.supabaseUrl.isNotBlank() && !viewModel.supabaseUrl.contains("placeholder")) "CONFIGURED" else "READY",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (viewModel.supabaseUrl.isNotBlank() && !viewModel.supabaseUrl.contains("placeholder")) Color(0xFF2E7D32) else Color(0xFFE65100),
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                Text(
                                    text = "PROJECT URL",
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.DarkGray
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                OutlinedTextField(
                                    value = supabaseUrlInput,
                                    onValueChange = { supabaseUrlInput = it },
                                    placeholder = { Text("https://<project-ref>.supabase.co", fontSize = 12.sp) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("admin_supabase_url_input"),
                                    shape = RoundedCornerShape(8.dp),
                                    singleLine = true
                                )

                                Spacer(modifier = Modifier.height(10.dp))

                                Text(
                                    text = "PUBLISHABLE / ANON API KEY",
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.DarkGray
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                OutlinedTextField(
                                    value = supabaseKeyInput,
                                    onValueChange = { supabaseKeyInput = it },
                                    placeholder = { Text("sb_publishable_...", fontSize = 12.sp) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("admin_supabase_key_input"),
                                    shape = RoundedCornerShape(8.dp),
                                    singleLine = true,
                                    visualTransformation = if (isKeyVisible) androidx.compose.ui.text.input.VisualTransformation.None else PasswordVisualTransformation(),
                                    trailingIcon = {
                                        IconButton(onClick = { isKeyVisible = !isKeyVisible }) {
                                            Icon(
                                                imageVector = if (isKeyVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                                contentDescription = "Toggle Key Visibility",
                                                tint = Color.Gray,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                )

                                Spacer(modifier = Modifier.height(14.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Button(
                                        onClick = {
                                            viewModel.supabaseUrl = supabaseUrlInput.trim()
                                            viewModel.supabaseAnonKey = supabaseKeyInput.trim()
                                            isTestingConnection = true
                                            connectionStatusMessage = null
                                            viewModel.testSupabaseConnection { success, message ->
                                                isTestingConnection = false
                                                isConnectionSuccess = success
                                                connectionStatusMessage = message
                                                Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
                                            }
                                        },
                                        enabled = !isTestingConnection,
                                        colors = ButtonDefaults.buttonColors(containerColor = SacredMaroon),
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("admin_test_supabase_button")
                                    ) {
                                        if (isTestingConnection) {
                                            androidx.compose.material3.CircularProgressIndicator(
                                                color = Color.White,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        } else {
                                            Icon(
                                                imageVector = Icons.Default.Check,
                                                contentDescription = null,
                                                tint = SacredGoldLight,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = "Save & Test",
                                                color = SacredGoldLight,
                                                fontSize = 12.5.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }

                                if (connectionStatusMessage != null) {
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Surface(
                                        color = if (isConnectionSuccess) Color(0xFFE8F5E9) else Color(0xFFFFEBEE),
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = connectionStatusMessage ?: "",
                                            color = if (isConnectionSuccess) Color(0xFF2E7D32) else Color(0xFFC62828),
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.Medium,
                                            modifier = Modifier.padding(10.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // 13 PostgreSQL Tables Summary Card
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            shape = RoundedCornerShape(12.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, SacredGoldDark.copy(alpha = 0.3f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = "13 Supabase PostgreSQL Tables Architecture",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.5.sp,
                                    color = SacredMaroon
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Dual Persistence: SQLite Room local offline cache + Supabase Cloud REST synchronization.",
                                    fontSize = 11.sp,
                                    color = Color.Gray
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                val tables = listOf(
                                    "1. devotees" to "Devotee registration, logins & Gotra",
                                    "2. whatsapp_enquiries" to "WhatsApp click status & enquiries",
                                    "3. rudrabhishek_enquiries" to "Pooja date, priest & devotee count",
                                    "4. seva_enquiries" to "Laghu / Maha Rudrabhishek & Sevas",
                                    "5. donation_enquiries" to "Annakshetra, Gau Seva & Mandir Nirman",
                                    "6. nandi_ai_conversations" to "Spiritual chat session history",
                                    "7. nandi_ai_messages" to "User question & Nandi AI answers",
                                    "8. temple_services" to "Official Vedic poojas & timings",
                                    "9. temple_events" to "Notices, Shivratri & festival alerts",
                                    "10. temple_gallery" to "Sacred photos & Shringar darshan",
                                    "11. faqs" to "Vedic rites & visitor guidelines",
                                    "12. temple_settings" to "Official contacts & Aarti timings",
                                    "13. admin_users" to "Trustees & administrative access"
                                )
                                tables.forEach { (tbl, desc) ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 2.5.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(text = tbl, fontWeight = FontWeight.SemiBold, fontSize = 11.5.sp, color = SacredMaroonDark)
                                        Text(text = desc, fontSize = 10.5.sp, color = Color.DarkGray)
                                    }
                                }

                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = "SQL Schema file: assets/supabase_schema.sql. Devotees can sign up via the Top Bar devotee icon.",
                                    fontSize = 11.sp,
                                    color = SacredGoldDark
                                )
                            }
                        }
                    }

                    // WhatsApp Business Cloud API Info
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = TempleCreamDark),
                            shape = RoundedCornerShape(12.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, SacredGold.copy(alpha = 0.3f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = "Official WhatsApp Seva Integration",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = WhatsAppGreenDark
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "• Official Number: +91 84234 51320 (Hidden behind icon)\n• Direct Link: https://wa.me/918423451320\n• Workflows: When clicked, enquiry is logged with status 'Pending WhatsApp' and WhatsApp is opened with pre-filled Vedic inquiry text.",
                                    fontSize = 11.5.sp,
                                    color = Color.DarkGray,
                                    lineHeight = 16.sp
                                )
                            }
                        }
                    }

                    item {
                        Spacer(modifier = Modifier.height(70.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun MetricCard(title: String, value: String, modifier: Modifier = Modifier) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(10.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, SacredGoldDark.copy(alpha = 0.25f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = value, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = SacredMaroon)
            Text(text = title, fontSize = 10.sp, color = Color.Gray, maxLines = 1)
        }
    }
}

@Composable
private fun WhatsAppEnquiryAdminCard(
    item: WhatsAppEnquiryEntity,
    onUpdateStatus: (String) -> Unit,
    onDelete: () -> Unit,
    onWhatsApp: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(12.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF25D366).copy(alpha = 0.4f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Default.Chat, contentDescription = null, tint = WhatsAppGreen, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = item.devoteeName, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = SacredMaroon)
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = when (item.status) {
                        "Completed" -> Color(0xFFE8F5E9)
                        "Contacted" -> Color(0xFFE3F2FD)
                        else -> Color(0xFFFFF3E0)
                    }
                ) {
                    Text(
                        text = item.status,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = when (item.status) {
                            "Completed" -> Color(0xFF2E7D32)
                            "Contacted" -> Color(0xFF1565C0)
                            else -> Color(0xFFE65100)
                        },
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                    )
                }
            }

            if (item.phoneNumber.isNotBlank()) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(text = "📞 Mobile: ${item.phoneNumber}", fontSize = 11.5.sp, color = Color.DarkGray)
            }

            Spacer(modifier = Modifier.height(4.dp))
            Text(text = "💬 \"${item.message}\"", fontSize = 12.sp, color = Color(0xFF333333))

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = onWhatsApp,
                    colors = ButtonDefaults.buttonColors(containerColor = WhatsAppGreen),
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp, vertical = 2.dp)
                ) {
                    Text("Chat on WhatsApp", fontSize = 10.5.sp, color = Color.White)
                }

                Row {
                    IconButton(
                        onClick = {
                            val next = if (item.status == "Pending WhatsApp") "Contacted" else "Completed"
                            onUpdateStatus(next)
                        }
                    ) {
                        Icon(imageVector = Icons.Default.Check, contentDescription = "Next Status", tint = Color(0xFF2E7D32), modifier = Modifier.size(18.dp))
                    }
                    IconButton(onClick = onDelete) {
                        Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete", tint = Color.Gray, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun DonationEnquiryAdminCard(
    item: DonationEnquiryEntity,
    onWhatsApp: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(12.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, SacredGoldDark.copy(alpha = 0.3f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(text = item.causeName, fontWeight = FontWeight.Bold, fontSize = 13.5.sp, color = SacredMaroon)
            Text(text = "Suggested Daan: ${item.suggestedAmount}", fontSize = 12.sp, color = SacredSaffron, fontWeight = FontWeight.SemiBold)
            if (item.phoneNumber.isNotBlank()) {
                Text(text = "📞 Phone: ${item.phoneNumber}", fontSize = 11.5.sp, color = Color.DarkGray)
            }
            Spacer(modifier = Modifier.height(6.dp))
            Button(
                onClick = onWhatsApp,
                colors = ButtonDefaults.buttonColors(containerColor = WhatsAppGreen),
                shape = RoundedCornerShape(14.dp),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp, vertical = 2.dp)
            ) {
                Text("WhatsApp Donor", fontSize = 10.5.sp, color = Color.White)
            }
        }
    }
}

@Composable
private fun EnquiryAdminCard(
    item: DevoteeEnquiryEntity,
    onUpdateStatus: (String) -> Unit,
    onDelete: () -> Unit,
    onCall: () -> Unit,
    onWhatsApp: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(12.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, SacredGoldDark.copy(alpha = 0.25f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column {
                    Text(text = item.devoteeName, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = SacredMaroon)
                    Text(text = "Seva: ${item.sevaType}", fontWeight = FontWeight.SemiBold, fontSize = 12.sp, color = SacredSaffron)
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = when (item.status) {
                        "Confirmed" -> Color(0xFFE8F5E9)
                        "Contacted" -> Color(0xFFE3F2FD)
                        else -> Color(0xFFFFF3E0)
                    }
                ) {
                    Text(
                        text = item.status,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = when (item.status) {
                            "Confirmed" -> Color(0xFF2E7D32)
                            "Contacted" -> Color(0xFF1565C0)
                            else -> Color(0xFFE65100)
                        },
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(text = "📞 Phone: ${item.phoneNumber}", fontSize = 12.sp, color = Color.DarkGray)
            if (item.gotra.isNotBlank()) Text(text = "🕉️ Gotra: ${item.gotra}", fontSize = 12.sp, color = Color.DarkGray)
            Text(text = "📅 Preferred Date: ${item.preferredDate} (${item.numberOfDevotees} devotees)", fontSize = 12.sp, color = Color.DarkGray)
            if (item.specialRequest.isNotBlank()) {
                Text(text = "✍️ Request: ${item.specialRequest}", fontSize = 12.sp, color = Color(0xFF5D4037))
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Button(
                        onClick = onWhatsApp,
                        colors = ButtonDefaults.buttonColors(containerColor = WhatsAppGreen),
                        shape = RoundedCornerShape(16.dp),
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Icon(imageVector = Icons.Default.Chat, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("WhatsApp", fontSize = 11.sp, color = Color.White)
                    }

                    OutlinedButton(
                        onClick = onCall,
                        shape = RoundedCornerShape(16.dp),
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Icon(imageVector = Icons.Default.Call, contentDescription = null, tint = SacredMaroon, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Call", fontSize = 11.sp, color = SacredMaroon)
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    IconButton(
                        onClick = {
                            val next = if (item.status == "Pending") "Contacted" else "Confirmed"
                            onUpdateStatus(next)
                        }
                    ) {
                        Icon(imageVector = Icons.Default.Check, contentDescription = "Next Status", tint = Color(0xFF2E7D32))
                    }

                    IconButton(onClick = onDelete) {
                        Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete", tint = Color.Gray)
                    }
                }
            }
        }
    }
}

@Composable
private fun AnnouncementAdminCard(
    notice: AnnouncementEntity,
    onToggle: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(12.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, SacredGoldDark.copy(alpha = 0.25f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = notice.titleHi, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = SacredMaroon)
                    Text(text = notice.titleEn, fontSize = 12.sp, color = Color.Gray)
                }

                Row {
                    IconButton(onClick = onToggle) {
                        Icon(
                            imageVector = if (notice.isActive) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                            contentDescription = "Toggle Active",
                            tint = if (notice.isActive) SacredSaffron else Color.Gray
                        )
                    }
                    IconButton(onClick = onDelete) {
                        Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete", tint = Color.Gray)
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(text = notice.messageHi, fontSize = 12.sp, color = Color.DarkGray)
            Text(text = notice.messageEn, fontSize = 11.5.sp, color = Color.Gray)
        }
    }
}
