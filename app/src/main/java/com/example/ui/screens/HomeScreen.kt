package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.AppLanguage
import com.example.ui.theme.SacredGold
import com.example.ui.theme.SacredGoldDark
import com.example.ui.theme.SacredGoldLight
import com.example.ui.theme.TextPrimaryDark
import com.example.ui.theme.WebsiteBeige
import com.example.ui.theme.WebsiteBorder
import com.example.ui.theme.WebsiteDarkMaroon
import com.example.ui.theme.WebsiteOrange
import com.example.ui.theme.WebsiteStatRed
import com.example.ui.theme.WhatsAppGreen
import com.example.ui.viewmodel.Screen
import com.example.ui.viewmodel.TempleViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: TempleViewModel,
    onNavigate: (Screen) -> Unit
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val listState = rememberLazyListState()
    val language by viewModel.currentLanguage.collectAsState()
    val isDevoteeLoggedIn by viewModel.isDevoteeLoggedIn.collectAsState()
    val devoteeName by viewModel.currentDevoteeName.collectAsState()
    val devoteeMobile by viewModel.currentDevoteeMobile.collectAsState()
    val devoteeGotra by viewModel.currentDevoteeGotra.collectAsState()

    // Donation Form Interactive State
    var selectedAmount by remember { mutableStateOf("501") }
    var customAmount by remember { mutableStateOf("501") }
    var selectedSevaPurpose by remember { mutableStateOf("Annakshetra (Bhandara Seva)") }
    var devoteeFullName by remember { mutableStateOf("") }
    var mobileNumber by remember { mutableStateOf("") }
    var emailAddress by remember { mutableStateOf("") }
    var gotra by remember { mutableStateOf("") }
    var panNumber by remember { mutableStateOf("") }
    var isSevaDropdownExpanded by remember { mutableStateOf(false) }
    var showPaymentSuccessDialog by remember { mutableStateOf(false) }

    // Pooja & Seva Inquiry Form Interactive State
    var inquiryDevoteeName by remember { mutableStateOf("") }
    var inquiryMobile by remember { mutableStateOf("") }
    var inquiryType by remember { mutableStateOf("Rudrabhishek Booking") }
    var isTypeDropdownExpanded by remember { mutableStateOf(false) }
    var inquiryMessage by remember { mutableStateOf("") }

    androidx.compose.runtime.LaunchedEffect(isDevoteeLoggedIn, devoteeName, devoteeMobile, devoteeGotra) {
        if (isDevoteeLoggedIn) {
            if (devoteeFullName.isBlank() && devoteeName.isNotBlank()) devoteeFullName = devoteeName
            if (mobileNumber.isBlank() && devoteeMobile.isNotBlank()) mobileNumber = devoteeMobile
            if (gotra.isBlank() && devoteeGotra.isNotBlank()) gotra = devoteeGotra
            if (inquiryDevoteeName.isBlank() && devoteeName.isNotBlank()) inquiryDevoteeName = devoteeName
            if (inquiryMobile.isBlank() && devoteeMobile.isNotBlank()) inquiryMobile = devoteeMobile
        }
    }

    val sevaPurposes = listOf(
        "Annakshetra (Bhandara Seva)",
        "Vedic Rudrabhishek & Shringar",
        "Gau Seva & Veda Pathshala",
        "Mandir Nirman & Maintenance Fund",
        "General Temple Seva"
    )

    val inquiryTypes = listOf(
        "Rudrabhishek Booking",
        "Annakshetra Seva",
        "Gau Seva & Veda Pathshala",
        "Sanctum Shringar Seva",
        "General Darshan Inquiry"
    )

    LazyColumn(
        state = listState,
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFFAFAF7))
            .testTag("home_screen")
    ) {
        // ==========================================
        // 1. HERO SECTION (1:1 with Website Screenshot)
        // ==========================================
        item(key = "hero_section") {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(440.dp)
            ) {
                // Background Divine Lord Shiva / Hari-Har artwork
                Image(
                    painter = painterResource(id = R.drawable.img_temple_hero),
                    contentDescription = "Hari Har Mahadev Temple",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )

                // Warm Spiritual Gradient Overlay (matching screenshot's rich amber/brown tone)
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color(0xCC260C0C),
                                    Color(0xBB3B160C),
                                    Color(0xEE1A0707)
                                )
                            )
                        )
                )

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 20.dp, vertical = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    // Pill Badge at Top of Hero
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = Color(0x77000000),
                        border = BorderStroke(1.dp, SacredGold.copy(alpha = 0.8f)),
                        modifier = Modifier.padding(bottom = 14.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = null,
                                tint = SacredGoldLight,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "SACRED ABODE IN KASHI • NADESAR, VARANASI",
                                color = SacredGoldLight,
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.8.sp
                            )
                        }
                    }

                    // Main Title
                    Text(
                        text = "Hari Har Mahadev",
                        color = Color.White,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.ExtraBold,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "Temple Trust",
                        color = Color(0xFFFFB300), // Rich Golden Yellow tone from screenshot
                        fontSize = 28.sp,
                        fontWeight = FontWeight.ExtraBold,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Subtitle / Description
                    Text(
                        text = "Dedicated to the eternal union of Lord Vishnu (Hari) and Lord Shiva (Har) in the holy land of Varanasi. Participate in daily Vedic Rudrabhishek, Annakshetra Bhandara, and Sanatan Dharma Seva.",
                        color = Color.White.copy(alpha = 0.95f),
                        fontSize = 12.5.sp,
                        lineHeight = 18.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 8.dp)
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    // Primary CTA: Donate Now (Vibrant Orange Button with Heart Icon)
                    Button(
                        onClick = {
                            coroutineScope.launch {
                                // Scroll to donation section index
                                listState.animateScrollToItem(index = 5)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = WebsiteOrange),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth(0.72f)
                            .height(46.dp)
                            .testTag("hero_donate_now_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Favorite,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Donate Now  ➔",
                            color = Color.White,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Secondary CTA: View Aarti Timings
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0x66000000),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.4f)),
                        modifier = Modifier
                            .fillMaxWidth(0.72f)
                            .height(44.dp)
                            .clickable {
                                coroutineScope.launch {
                                    listState.animateScrollToItem(index = 3)
                                }
                            }
                            .testTag("hero_view_timings_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = "View Aarti Timings",
                                color = Color.White,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }

        // ==========================================
        // 2. OUR SPIRITUAL HERITAGE SECTION
        // ==========================================
        item(key = "spiritual_heritage") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 24.dp)
            ) {
                Text(
                    text = "OUR SPIRITUAL HERITAGE",
                    color = WebsiteOrange,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )

                Spacer(modifier = Modifier.height(6.dp))

                // Title with "Hari & Har" in Orange (Matching screenshot exactly)
                val heritageTitle = buildAnnotatedString {
                    append("The Sacred Confluence of ")
                    withStyle(style = SpanStyle(color = WebsiteOrange, fontWeight = FontWeight.Bold)) {
                        append("Hari & Har")
                    }
                    append(" in Nadesar")
                }

                Text(
                    text = heritageTitle,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    lineHeight = 28.sp,
                    color = TextPrimaryDark
                )

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "Located in the serene neighborhood of Nadesar in Varanasi, Hari Har Mahadev Temple Trust embodies the spiritual harmony of Shaiva and Vaishnava traditions. Our temple serves as a center for daily Vedic worship, Rudrabhishek, spiritual discourses, and selfless community upliftment.",
                    fontSize = 13.sp,
                    lineHeight = 20.sp,
                    color = Color(0xFF4A3B32)
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "Beyond daily sanctum rituals, the Trust actively conducts Nitya Annakshetra (free food distribution to pilgrims and the underprivileged), festival celebrations on Mahashivratri, Shravan Maas, and Baikuntha Chaturdashi, and preserves traditional Kashi Sanskrit heritage.",
                    fontSize = 13.sp,
                    lineHeight = 20.sp,
                    color = Color(0xFF4A3B32)
                )

                Spacer(modifier = Modifier.height(18.dp))

                // 3 Stat Cards from Screenshot (365 Days, 100%, Kashi)
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatCard(stat = "365 Days", label = "Nitya Aarti & Pooja")
                    StatCard(stat = "100%", label = "Transparent Trust Seva")
                    StatCard(stat = "Kashi", label = "Vedic Acharyas")
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Official Trust Information Card (Warm Beige Card from Screenshot)
                Card(
                    colors = CardDefaults.cardColors(containerColor = WebsiteBeige),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, WebsiteBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.LocationOn,
                                contentDescription = null,
                                tint = WebsiteOrange,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Official Trust Information",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimaryDark
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        TrustInfoField(label = "TRUST NAME", value = "Hari Har Mahadev Temple Trust")
                        Spacer(modifier = Modifier.height(10.dp))
                        TrustInfoField(label = "TEMPLE ADDRESS", value = "Nadesar, Varanasi, Uttar Pradesh, India")
                        Spacer(modifier = Modifier.height(10.dp))
                        TrustInfoField(
                            label = "HELPLINE / WHATSAPP",
                            value = "+91 94510 30546",
                            isHighlight = true,
                            onClick = { viewModel.openWhatsAppDialog() }
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        TrustInfoField(
                            label = "OFFICIAL EMAIL",
                            value = "contact@hariharmahadevtempletrust.com",
                            isHighlight = true
                        )
                    }
                }
            }
        }

        // ==========================================
        // 3. DAILY SANCTUM TIMINGS - DARSHAN & AARTI
        // ==========================================
        item(key = "aarti_timings_section") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 14.dp)
            ) {
                Text(
                    text = "DAILY SANCTUM TIMINGS",
                    color = WebsiteOrange,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "Darshan & Aarti Schedule",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimaryDark,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "Open daily for devotees from 4:30 AM to 12:30 PM and 4:00 PM to 9:30 PM.",
                    fontSize = 12.sp,
                    color = Color.Gray,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(16.dp))

                // 6 Aarti Cards from Website Screenshot
                val aartisList = listOf(
                    Triple("04:30 AM", "Mangala Aarti & Prabhat Darshan", "Sacred morning awakening of Lord Hari Har Mahadev with Vedic chants."),
                    Triple("07:30 AM", "Shringar Aarti & Rudrabhishek", "Abhishek with Gangajal, Panchamrit, Bilvapatra, and floral adornment."),
                    Triple("12:00 PM", "Madhyahna Bhog Aarti", "Sacred offering of Sattvik Maha-Prasad followed by afternoon rest."),
                    Triple("04:00 PM", "Temple Reopens for Evening Darshan", "Devotees may offer Bilvapatra, Tulsi, and lamp offerings."),
                    Triple("07:00 PM", "Sandhya Maha Aarti", "Grand evening Aarti with conch, damru, bells, and deepdaan."),
                    Triple("09:30 PM", "Shayan Aarti", "Concluding night prayers before closing the sanctum sanctorum.")
                )

                aartisList.forEach { (time, title, desc) ->
                    WebsiteAartiCard(time = time, title = title, desc = desc)
                    Spacer(modifier = Modifier.height(10.dp))
                }
            }
        }

        // ==========================================
        // 4. SACRED OFFERINGS - PARTICIPATE IN SEVA
        // ==========================================
        item(key = "sacred_offerings") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 20.dp)
            ) {
                Text(
                    text = "SACRED OFFERINGS",
                    color = WebsiteOrange,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "Participate in Temple Seva",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimaryDark,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "Select any Seva below to pre-fill your Sankalp contribution in the Razorpay donation portal.",
                    fontSize = 12.sp,
                    color = Color.Gray,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Card 1: Nitya Annakshetra
                WebsiteSevaCard(
                    icon = Icons.Default.LocalFireDepartment,
                    title = "Nitya Annakshetra (Bhandara Seva)",
                    desc = "Sponsor daily Sattvik Prasad and meals for saints, pilgrims, and the needy in Varanasi.",
                    amount = "1100",
                    onSelect = {
                        selectedAmount = "1100"
                        customAmount = "1100"
                        selectedSevaPurpose = "Annakshetra (Bhandara Seva)"
                        coroutineScope.launch {
                            listState.animateScrollToItem(index = 5)
                        }
                    }
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Card 2: Vedic Rudrabhishek & Shringar
                WebsiteSevaCard(
                    icon = Icons.Default.AutoAwesome,
                    title = "Vedic Rudrabhishek & Shringar",
                    desc = "Perform sankalp-based Rudrabhishek by Kashi pandits for family peace and prosperity.",
                    amount = "501",
                    onSelect = {
                        selectedAmount = "501"
                        customAmount = "501"
                        selectedSevaPurpose = "Vedic Rudrabhishek & Shringar"
                        coroutineScope.launch {
                            listState.animateScrollToItem(index = 5)
                        }
                    }
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Card 3: Gau Seva & Veda Pathshala
                WebsiteSevaCard(
                    icon = Icons.Default.MenuBook,
                    title = "Gau Seva & Veda Pathshala",
                    desc = "Support indigenous cow care and traditional Vedic education for young Batuks.",
                    amount = "2100",
                    onSelect = {
                        selectedAmount = "2100"
                        customAmount = "2100"
                        selectedSevaPurpose = "Gau Seva & Veda Pathshala"
                        coroutineScope.launch {
                            listState.animateScrollToItem(index = 5)
                        }
                    }
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Card 4: Mandir Nirman & Maintenance Fund
                WebsiteSevaCard(
                    icon = Icons.Default.Groups,
                    title = "Mandir Nirman & Maintenance Fund",
                    desc = "Contribute directly toward temple upkeep, sanctum illumination, and devotee facilities.",
                    amount = "5100",
                    onSelect = {
                        selectedAmount = "5100"
                        customAmount = "5100"
                        selectedSevaPurpose = "Mandir Nirman & Maintenance Fund"
                        coroutineScope.launch {
                            listState.animateScrollToItem(index = 5)
                        }
                    }
                )
            }
        }

        // ==========================================
        // 5. RAZORPAY SECURED GATEWAY DONATION CARD
        // ==========================================
        item(key = "donation_gateway_section") {
            Card(
                colors = CardDefaults.cardColors(containerColor = WebsiteDarkMaroon),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 14.dp)
                    .testTag("razorpay_donation_card")
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Badge: Razorpay Secured Gateway
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Color(0x33000000),
                        border = BorderStroke(1.dp, SacredGoldLight.copy(alpha = 0.5f))
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Security,
                                contentDescription = null,
                                tint = SacredGoldLight,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "RAZORPAY SECURED GATEWAY",
                                color = SacredGoldLight,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.8.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "Online Seva & Temple Donation",
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = "Supports UPI (GPay, PhonePe, Paytm), Cards, and NetBanking with instant receipt generation.",
                        color = Color.White.copy(alpha = 0.85f),
                        fontSize = 11.5.sp,
                        lineHeight = 16.sp,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // White Inner Form Card
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Color.White,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "SELECT SACRED AMOUNT (₹)",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF6B584E),
                                letterSpacing = 0.5.sp
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            // Sacred Amount Grid Buttons
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                AmountSelectorButton(
                                    amount = "101",
                                    isSelected = selectedAmount == "101",
                                    onClick = {
                                        selectedAmount = "101"
                                        customAmount = "101"
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                                AmountSelectorButton(
                                    amount = "501",
                                    isSelected = selectedAmount == "501",
                                    onClick = {
                                        selectedAmount = "501"
                                        customAmount = "501"
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                AmountSelectorButton(
                                    amount = "1100",
                                    isSelected = selectedAmount == "1100",
                                    onClick = {
                                        selectedAmount = "1100"
                                        customAmount = "1100"
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                                AmountSelectorButton(
                                    amount = "2100",
                                    isSelected = selectedAmount == "2100",
                                    onClick = {
                                        selectedAmount = "2100"
                                        customAmount = "2100"
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            AmountSelectorButton(
                                amount = "5100",
                                isSelected = selectedAmount == "5100",
                                onClick = {
                                    selectedAmount = "5100"
                                    customAmount = "5100"
                                },
                                modifier = Modifier.fillMaxWidth()
                            )

                            Spacer(modifier = Modifier.height(14.dp))

                            // Custom Amount Field
                            Text("CUSTOM AMOUNT (₹) *", fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = TextPrimaryDark)
                            Spacer(modifier = Modifier.height(4.dp))
                            OutlinedTextField(
                                value = customAmount,
                                onValueChange = {
                                    customAmount = it
                                    selectedAmount = if (it in listOf("101", "501", "1100", "2100", "5100")) it else ""
                                },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(8.dp),
                                singleLine = true
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            // Seva Purpose Dropdown
                            Text("SEVA PURPOSE *", fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = TextPrimaryDark)
                            Spacer(modifier = Modifier.height(4.dp))
                            ExposedDropdownMenuBox(
                                expanded = isSevaDropdownExpanded,
                                onExpandedChange = { isSevaDropdownExpanded = it }
                            ) {
                                OutlinedTextField(
                                    value = selectedSevaPurpose,
                                    onValueChange = {},
                                    readOnly = true,
                                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = isSevaDropdownExpanded) },
                                    modifier = Modifier
                                        .menuAnchor()
                                        .fillMaxWidth(),
                                    shape = RoundedCornerShape(8.dp)
                                )
                                ExposedDropdownMenu(
                                    expanded = isSevaDropdownExpanded,
                                    onDismissRequest = { isSevaDropdownExpanded = false }
                                ) {
                                    sevaPurposes.forEach { purpose ->
                                        DropdownMenuItem(
                                            text = { Text(purpose, fontSize = 13.sp) },
                                            onClick = {
                                                selectedSevaPurpose = purpose
                                                isSevaDropdownExpanded = false
                                            }
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            // Devotee Full Name
                            Text("DEVOTEE FULL NAME *", fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = TextPrimaryDark)
                            Spacer(modifier = Modifier.height(4.dp))
                            OutlinedTextField(
                                value = devoteeFullName,
                                onValueChange = { devoteeFullName = it },
                                placeholder = { Text("Enter full name for Sankalp", fontSize = 12.5.sp, color = Color.Gray) },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(8.dp),
                                singleLine = true
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            // Mobile / WhatsApp Number
                            Text("MOBILE / WHATSAPP NUMBER *", fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = TextPrimaryDark)
                            Spacer(modifier = Modifier.height(4.dp))
                            OutlinedTextField(
                                value = mobileNumber,
                                onValueChange = { mobileNumber = it },
                                placeholder = { Text("10-digit mobile number", fontSize = 12.5.sp, color = Color.Gray) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(8.dp),
                                singleLine = true
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            // Email Address
                            Text("EMAIL ADDRESS", fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = TextPrimaryDark)
                            Spacer(modifier = Modifier.height(4.dp))
                            OutlinedTextField(
                                value = emailAddress,
                                onValueChange = { emailAddress = it },
                                placeholder = { Text("Optional for e-receipt", fontSize = 12.5.sp, color = Color.Gray) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(8.dp),
                                singleLine = true
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            // Gotra
                            Text("GOTRA (FOR SANKALP)", fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = TextPrimaryDark)
                            Spacer(modifier = Modifier.height(4.dp))
                            OutlinedTextField(
                                value = gotra,
                                onValueChange = { gotra = it },
                                placeholder = { Text("e.g., Kashyap, Bharadwaj", fontSize = 12.5.sp, color = Color.Gray) },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(8.dp),
                                singleLine = true
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            // PAN Number (Optional)
                            Text("PAN NUMBER (OPTIONAL)", fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = TextPrimaryDark)
                            Spacer(modifier = Modifier.height(4.dp))
                            OutlinedTextField(
                                value = panNumber,
                                onValueChange = { panNumber = it.uppercase() },
                                placeholder = { Text("ABCDE1234F", fontSize = 12.5.sp, color = Color.Gray) },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(8.dp),
                                singleLine = true
                            )

                            Spacer(modifier = Modifier.height(18.dp))

                            // Submit Button
                            val currentAmtDisplay = customAmount.ifBlank { "501" }
                            Button(
                                onClick = {
                                    if (devoteeFullName.isBlank() || mobileNumber.isBlank()) {
                                        Toast.makeText(context, "Please enter Devotee Name and Mobile Number", Toast.LENGTH_SHORT).show()
                                    } else {
                                        viewModel.recordDonationEnquiry(
                                            devoteeName = devoteeFullName,
                                            mobile = mobileNumber,
                                            causeName = selectedSevaPurpose,
                                            amount = "₹$currentAmtDisplay"
                                        )
                                        showPaymentSuccessDialog = true
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = WebsiteOrange),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .testTag("proceed_donate_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CreditCard,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Proceed to Donate ₹$currentAmtDisplay via Razorpay",
                                    color = Color.White,
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }

        // ==========================================
        // 6. REACH THE TEMPLE OFFICE
        // ==========================================
        item(key = "reach_temple_office") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 20.dp)
            ) {
                Text(
                    text = "REACH THE TEMPLE OFFICE",
                    color = WebsiteOrange,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "Visit Us in Nadesar, Varanasi",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimaryDark
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "Have questions about Rudrabhishek booking, Annakshetra sponsorship dates, or trust activities? Contact our office directly via phone, WhatsApp, or email.",
                    fontSize = 12.5.sp,
                    lineHeight = 18.sp,
                    color = Color(0xFF4A3B32)
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Card 1: Temple Location
                ContactBoxItem(
                    icon = Icons.Default.LocationOn,
                    title = "Temple Location",
                    value = "Hari Har Mahadev Temple Trust, Nadesar, Varanasi, Uttar Pradesh"
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Card 2: Phone & WhatsApp Seva Desk
                ContactBoxItem(
                    icon = Icons.Default.Phone,
                    title = "Phone & WhatsApp Seva Desk",
                    value = "+91 98686 03190",
                    isClickable = true,
                    onClick = { viewModel.openWhatsAppDialog() }
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Card 3: Official Email
                ContactBoxItem(
                    icon = Icons.Default.Email,
                    title = "Official Email",
                    value = "contact@hariharmahadevtempletrust.com",
                    isOrangeValue = true
                )

                Spacer(modifier = Modifier.height(20.dp))

                // Pooja & Seva Inquiry Form Card
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, WebsiteBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.CalendarMonth,
                                contentDescription = null,
                                tint = WebsiteOrange,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Pooja & Seva Inquiry Form",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimaryDark
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Text("YOUR NAME *", fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = TextPrimaryDark)
                        Spacer(modifier = Modifier.height(4.dp))
                        OutlinedTextField(
                            value = inquiryDevoteeName,
                            onValueChange = { inquiryDevoteeName = it },
                            placeholder = { Text("Enter your full name", fontSize = 12.5.sp, color = Color.Gray) },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp),
                            singleLine = true
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Text("MOBILE NUMBER *", fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = TextPrimaryDark)
                        Spacer(modifier = Modifier.height(4.dp))
                        OutlinedTextField(
                            value = inquiryMobile,
                            onValueChange = { inquiryMobile = it },
                            placeholder = { Text("+91 XXXXX XXXXX", fontSize = 12.5.sp, color = Color.Gray) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp),
                            singleLine = true
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Text("INQUIRY TYPE", fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = TextPrimaryDark)
                        Spacer(modifier = Modifier.height(4.dp))
                        ExposedDropdownMenuBox(
                            expanded = isTypeDropdownExpanded,
                            onExpandedChange = { isTypeDropdownExpanded = it }
                        ) {
                            OutlinedTextField(
                                value = inquiryType,
                                onValueChange = {},
                                readOnly = true,
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = isTypeDropdownExpanded) },
                                modifier = Modifier
                                    .menuAnchor()
                                    .fillMaxWidth(),
                                shape = RoundedCornerShape(8.dp)
                            )
                            ExposedDropdownMenu(
                                expanded = isTypeDropdownExpanded,
                                onDismissRequest = { isTypeDropdownExpanded = false }
                            ) {
                                inquiryTypes.forEach { type ->
                                    DropdownMenuItem(
                                        text = { Text(type, fontSize = 13.sp) },
                                        onClick = {
                                            inquiryType = type
                                            isTypeDropdownExpanded = false
                                        }
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Text("PREFERRED DATE / MESSAGE", fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = TextPrimaryDark)
                        Spacer(modifier = Modifier.height(4.dp))
                        OutlinedTextField(
                            value = inquiryMessage,
                            onValueChange = { inquiryMessage = it },
                            placeholder = { Text("Share your preferred Pooja date or message...", fontSize = 12.5.sp, color = Color.Gray) },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp),
                            minLines = 3,
                            maxLines = 4
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        // Submit via WhatsApp
                        Button(
                            onClick = {
                                val msg = buildString {
                                    append("Har Har Mahadev! 🙏\n")
                                    append("Inquiry for $inquiryType at Hari Har Mahadev Temple Trust, Nadesar, Varanasi.\n")
                                    if (inquiryDevoteeName.isNotBlank()) append("• Devotee Name: ${inquiryDevoteeName.trim()}\n")
                                    if (inquiryMobile.isNotBlank()) append("• Mobile: ${inquiryMobile.trim()}\n")
                                    if (inquiryMessage.isNotBlank()) append("• Message: ${inquiryMessage.trim()}\n")
                                }
                                if (inquiryDevoteeName.isNotBlank() || inquiryMobile.isNotBlank()) {
                                    viewModel.submitWhatsAppEnquiryAndLaunch(
                                        context,
                                        inquiryDevoteeName.ifBlank { "Devotee" },
                                        inquiryMobile,
                                        msg
                                    )
                                } else {
                                    viewModel.openWhatsAppDialog(msg)
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E1111)),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("inquiry_send_whatsapp_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Send,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Send Inquiry via WhatsApp",
                                color = Color.White,
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        // ==========================================
        // 7. WEBSITE FOOTER
        // ==========================================
        item(key = "footer_section") {
            Surface(
                color = WebsiteDarkMaroon,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp)
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Hari Har Mahadev Temple Trust",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = "Nadesar, Varanasi, Uttar Pradesh | +91 94510 30546, +91 78387 69271, +91 98686 03190",
                        color = Color.White.copy(alpha = 0.8f),
                        fontSize = 11.sp,
                        lineHeight = 16.sp,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = "Email: contact@hariharmahadevtempletrust.com",
                        color = Color.White.copy(alpha = 0.8f),
                        fontSize = 11.sp,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "© 2026 Hari Har Mahadev Temple Trust. All Rights Reserved.",
                        color = Color.White.copy(alpha = 0.55f),
                        fontSize = 10.sp,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(55.dp)) // Clearance for persistent floating WhatsApp button
                }
            }
        }
    }

    // Payment Gateway Simulated Success Dialog
    if (showPaymentSuccessDialog) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { showPaymentSuccessDialog = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = Color(0xFF2E7D32),
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Payment Receipt Generated", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
            },
            text = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "हर हर महादेव! 🙏\nThank you, $devoteeFullName. Your contribution of ₹${customAmount.ifBlank { "501" }} for $selectedSevaPurpose has been recorded.",
                        fontSize = 13.sp,
                        lineHeight = 18.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "• Trust: Hari Har Mahadev Temple Trust\n• Location: Nadesar, Varanasi\n• Status: Secured via Razorpay\n• Mobile: $mobileNumber",
                        fontSize = 11.5.sp,
                        color = Color.DarkGray
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = { showPaymentSuccessDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = WebsiteOrange)
                ) {
                    Text("Done / पूर्ण", color = Color.White)
                }
            }
        )
    }
}

// -------------------------------------------------------------
// HELPER COMPOSABLES MATCHING WEBSITE SCREENSHOT COMPONENTS
// -------------------------------------------------------------

@Composable
private fun StatCard(stat: String, label: String) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, WebsiteBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
            Text(
                text = stat,
                color = WebsiteStatRed,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 20.sp
            )
            Text(
                text = label,
                color = Color.Gray,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
private fun TrustInfoField(
    label: String,
    value: String,
    isHighlight: Boolean = false,
    onClick: (() -> Unit)? = null
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = Color.White,
        border = BorderStroke(1.dp, WebsiteBorder.copy(alpha = 0.7f)),
        modifier = Modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable { onClick() } else Modifier)
    ) {
        Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
            Text(
                text = label,
                fontSize = 9.5.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Gray,
                letterSpacing = 0.5.sp
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = value,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = if (isHighlight) WebsiteOrange else TextPrimaryDark
            )
        }
    }
}

@Composable
private fun WebsiteAartiCard(time: String, title: String, desc: String) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, WebsiteBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            // Orange Time Badge
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = WebsiteOrange
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.AccessTime,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(12.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = time,
                        color = Color.White,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = title,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimaryDark
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = desc,
                fontSize = 12.sp,
                color = Color.Gray,
                lineHeight = 17.sp
            )
        }
    }
}

@Composable
private fun WebsiteSevaCard(
    icon: ImageVector,
    title: String,
    desc: String,
    amount: String,
    onSelect: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, WebsiteBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Icon in soft peach container
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = Color(0xFFFFE8D6),
                modifier = Modifier.size(42.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = WebsiteOrange,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = title,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimaryDark
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = desc,
                fontSize = 12.sp,
                color = Color.Gray,
                lineHeight = 17.sp
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Suggested Daan",
                        fontSize = 10.sp,
                        color = Color.Gray
                    )
                    Text(
                        text = "₹$amount",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimaryDark
                    )
                }

                Button(
                    onClick = onSelect,
                    colors = ButtonDefaults.buttonColors(containerColor = WebsiteOrange),
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = "Select Seva",
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun ContactBoxItem(
    icon: ImageVector,
    title: String,
    value: String,
    isOrangeValue: Boolean = false,
    isClickable: Boolean = false,
    onClick: (() -> Unit)? = null
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, WebsiteBorder),
        modifier = Modifier
            .fillMaxWidth()
            .then(if (isClickable && onClick != null) Modifier.clickable { onClick() } else Modifier)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = Color(0xFFFFE8D6),
                modifier = Modifier.size(42.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = WebsiteOrange,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column {
                Text(
                    text = title,
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimaryDark
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = value,
                    fontSize = 12.sp,
                    color = if (isOrangeValue) WebsiteOrange else Color(0xFF5A483E),
                    fontWeight = if (isOrangeValue) FontWeight.Bold else FontWeight.Normal
                )
            }
        }
    }
}

@Composable
private fun AmountSelectorButton(
    amount: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = if (isSelected) WebsiteOrange else Color(0xFFFBF6EE),
        border = BorderStroke(1.dp, if (isSelected) WebsiteOrange else WebsiteBorder),
        modifier = modifier
            .height(42.dp)
            .clickable { onClick() }
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = "₹$amount",
                color = if (isSelected) Color.White else TextPrimaryDark,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp
            )
        }
    }
}
