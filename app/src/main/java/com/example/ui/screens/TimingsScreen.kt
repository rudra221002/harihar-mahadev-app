package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.filled.WbTwilight
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AartiSchedule
import com.example.data.model.AppLanguage
import com.example.ui.theme.SacredGold
import com.example.ui.theme.SacredGoldDark
import com.example.ui.theme.SacredGoldLight
import com.example.ui.theme.SacredMaroon
import com.example.ui.theme.SacredMaroonDark
import com.example.ui.theme.SacredSaffron
import com.example.ui.theme.TempleCream
import com.example.ui.theme.TempleCreamDark
import com.example.ui.theme.WhatsAppGreen
import com.example.ui.viewmodel.TempleViewModel

@Composable
fun TimingsScreen(viewModel: TempleViewModel) {
    val context = LocalContext.current
    val language by viewModel.currentLanguage.collectAsState()
    val japaCount by viewModel.japaCount.collectAsState()
    val japaRounds by viewModel.japaRounds.collectAsState()
    val aartis = viewModel.aartis

    var showAartiLyrics by remember { mutableStateOf(false) }
    var selectedTab by remember { mutableStateOf(0) } // 0: Aarti Schedule, 1: Dainik Panchang & Japa Mala

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(TempleCream)
            .padding(horizontal = 16.dp)
            .testTag("timings_screen")
    ) {
        item {
            Spacer(modifier = Modifier.height(14.dp))
            Surface(
                color = SacredMaroon,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = if (language == AppLanguage.HINDI) "दर्शन एवं आरती समय सारणी" else "Sanctum Darshan & Aarti Schedule",
                        color = SacredGoldLight,
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (language == AppLanguage.HINDI) "श्री हरि हर महादेव मंदिर ट्रस्ट • नादेसर, वाराणसी" else "Hari Har Mahadev Temple Trust • Nadesar, Varanasi",
                        color = Color.White.copy(alpha = 0.9f),
                        fontSize = 12.sp
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Bell Ringer Action
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = SacredGold,
                            modifier = Modifier
                                .clickable { viewModel.ringTempleBell(context) }
                                .testTag("ring_temple_bell_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("🔔", fontSize = 14.sp)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (language == AppLanguage.HINDI) "पावन घंटा नाद" else "Ring Temple Bell",
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = SacredMaroonDark
                                )
                            }
                        }

                        // WhatsApp Inquiry Button (No phone number, official logo)
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = WhatsAppGreen,
                            modifier = Modifier
                                .clickable {
                                    viewModel.openWhatsAppDialog("Har Har Mahadev! I would like to inquire about the daily Aarti schedule and Darshan at Hari Har Mahadev Temple Trust, Nadesar, Varanasi.")
                                }
                                .testTag("timings_whatsapp_header_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Chat,
                                    contentDescription = "WhatsApp",
                                    tint = Color.White,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "WhatsApp Seva",
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
        }

        // Section Tabs: 0: Aarti Schedule | 1: Dainik Panchang & Japa
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (selectedTab == 0) SacredMaroon else Color.White,
                    border = androidx.compose.foundation.BorderStroke(1.dp, SacredGoldDark.copy(alpha = 0.4f)),
                    modifier = Modifier
                        .weight(1f)
                        .clickable { selectedTab = 0 }
                ) {
                    Text(
                        text = if (language == AppLanguage.HINDI) "आरती समय सारणी" else "Aarti Schedule",
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (selectedTab == 0) Color.White else SacredMaroon,
                        modifier = Modifier.padding(vertical = 10.dp),
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (selectedTab == 1) SacredMaroon else Color.White,
                    border = androidx.compose.foundation.BorderStroke(1.dp, SacredGoldDark.copy(alpha = 0.4f)),
                    modifier = Modifier
                        .weight(1f)
                        .clickable { selectedTab = 1 }
                ) {
                    Text(
                        text = if (language == AppLanguage.HINDI) "दैनिक पंचांग व जप" else "Panchang & Japa",
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (selectedTab == 1) Color.White else SacredMaroon,
                        modifier = Modifier.padding(vertical = 10.dp),
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }
            }
            Spacer(modifier = Modifier.height(14.dp))
        }

        if (selectedTab == 0) {
            // Daily Sanctum Darshan Hours
            item {
                Text(
                    text = if (language == AppLanguage.HINDI) "गर्भगृह दर्शन सत्र (Daily Darshan)" else "Daily Darshan Sessions",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = SacredMaroonDark,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Morning Session
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        shape = RoundedCornerShape(12.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, SacredGoldDark.copy(alpha = 0.3f)),
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.WbSunny,
                                    contentDescription = null,
                                    tint = SacredSaffron,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (language == AppLanguage.HINDI) "प्रातः कालीन" else "Morning",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = SacredMaroon
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "4:30 AM – 12:30 PM",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = SacredMaroonDark
                            )
                            Text(
                                text = if (language == AppLanguage.HINDI) "मंगला व भोग आरती" else "Mangala & Bhog Aarti",
                                fontSize = 11.sp,
                                color = Color.Gray
                            )
                        }
                    }

                    // Evening Session
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        shape = RoundedCornerShape(12.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, SacredGoldDark.copy(alpha = 0.3f)),
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.WbTwilight,
                                    contentDescription = null,
                                    tint = SacredMaroon,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (language == AppLanguage.HINDI) "सायं कालीन" else "Evening",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = SacredMaroon
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "4:00 PM – 9:30 PM",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = SacredMaroonDark
                            )
                            Text(
                                text = if (language == AppLanguage.HINDI) "संध्या व शयन आरती" else "Sandhya & Shayan Aarti",
                                fontSize = 11.sp,
                                color = Color.Gray
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }

            // Aarti List
            item {
                Text(
                    text = if (language == AppLanguage.HINDI) "दैनिक 6 पावन आरती समय (Sacred Aartis)" else "6 Sacred Daily Aartis",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = SacredMaroonDark,
                    modifier = Modifier.padding(bottom = 10.dp)
                )
            }

            items(aartis) { aarti ->
                AartiCard(
                    aarti = aarti,
                    language = language,
                    onWhatsAppInquire = {
                        val msg = "Har Har Mahadev! I would like to inquire about attending / offering Seva during ${aarti.nameEn} (${aarti.time}) at Hari Har Mahadev Temple Trust, Nadesar, Varanasi."
                        viewModel.openWhatsAppDialog(msg)
                    }
                )
                Spacer(modifier = Modifier.height(10.dp))
            }

            // Expandable Sacred Aarti Hymn ("जय शिव ओंकारा")
            item {
                Spacer(modifier = Modifier.height(8.dp))
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(14.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, SacredGoldDark.copy(alpha = 0.35f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showAartiLyrics = !showAartiLyrics }
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("🪔", fontSize = 18.sp)
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(
                                        text = if (language == AppLanguage.HINDI) "श्री शिव ओंकारा संपूर्ण आरती" else "Shri Shiva Omkara Maha Aarti",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.5.sp,
                                        color = SacredMaroon
                                    )
                                    Text(
                                        text = if (language == AppLanguage.HINDI) "दैनिक संध्या आरती में गायन हेतु" else "Full Devotional Text & Lyrics",
                                        fontSize = 11.sp,
                                        color = SacredSaffron
                                    )
                                }
                            }
                            Icon(
                                imageVector = if (showAartiLyrics) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                contentDescription = null,
                                tint = SacredMaroon
                            )
                        }

                        AnimatedVisibility(visible = showAartiLyrics) {
                            Column(modifier = Modifier.padding(top = 12.dp)) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = TempleCreamDark,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = """
                                            जय शिव ओंकारा, हर ॐ शिव ओंकारा।
                                            ब्रह्मा विष्णु सदाशिव अर्द्धांगी धारा॥ ॐ हर हर महादेव...

                                            एकानन चतुरानन पंचानन राजे।
                                            हंसासन गरुड़ासन वृषवाहन साजे॥ ॐ हर हर महादेव...

                                            दो भुज चारु चतुर्भुज दस भुज अति सोहे।
                                            त्रिगुण रूप निरखते त्रिभुवन जन मोहे॥ ॐ हर हर महादेव...

                                            अक्षमाला बनमाला रुण्डमाला धारी।
                                            चंदन मृगमद सोहै भाले शशिधारी॥ ॐ हर हर महादेव...

                                            श्वेताम्बर पीताम्बर बाघम्बर अंगे।
                                            सनकादिक गरुड़ादिक भूतादिक संगे॥ ॐ हर हर महादेव...

                                            कर के मध्य कमंडलु चक्र त्रिशूल धरता।
                                            जगकर्ता जगभर्ता जगसंहारकर्ता॥ ॐ हर हर महादेव...

                                            ब्रह्मा विष्णु सदाशिव जानत अविवेका।
                                            प्रणवाक्षर के मध्ये ये तीनों एका॥ ॐ हर हर महादेव...

                                            त्रिगुण शिवजी की आरती जो कोई नर गावे।
                                            कहत शिवानन्द स्वामी मनवांछित फल पावे॥
                                            ॐ हर हर हर महादेव!
                                        """.trimIndent(),
                                        fontSize = 12.sp,
                                        lineHeight = 18.sp,
                                        color = SacredMaroonDark,
                                        modifier = Modifier.padding(14.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        } else {
            // Tab 1: Dainik Kashi Panchang & Digital 108 Japa Mala
            item {
                // Dainik Panchang Card
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(14.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    border = androidx.compose.foundation.BorderStroke(1.2.dp, SacredGoldDark.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                shape = CircleShape,
                                color = SacredMaroon,
                                modifier = Modifier.size(32.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.AutoAwesome,
                                        contentDescription = null,
                                        tint = SacredGold,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = if (language == AppLanguage.HINDI) "दैनिक काशी पंचांग" else "Daily Kashi Panchang",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = SacredMaroon
                                )
                                Text(
                                    text = if (language == AppLanguage.HINDI) "वाराणसी क्षेत्र समय व पावन मुहूर्त" else "Varanasi Kshetra Auspicious Timings",
                                    fontSize = 11.sp,
                                    color = SacredSaffron
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        val panchangDetails = listOf(
                            ("तिथि (Tithi)" to "शुक्ल / कृष्ण पक्ष (Shukla/Krishna)"),
                            ("नक्षत्र (Nakshatra)" to "पुष्य / आद्रा नक्षत्र (Shiv Priye)"),
                            ("ब्रह्म मुहूर्त (Brahma Muhurta)" to "04:15 AM – 05:01 AM"),
                            ("अभिजित मुहूर्त (Abhijit)" to "11:45 AM – 12:35 PM"),
                            ("गोधूलि मुहूर्त (Godhuli)" to "06:15 PM – 06:40 PM"),
                            ("राहु काल (Rahu Kaal)" to "04:30 PM – 06:00 PM (अशुभ)"),
                            ("विशेष पूजन (Special Puja)" to "नित्य रुद्राभिषेक एवं सायं दीपदान")
                        )

                        panchangDetails.forEach { (key, value) ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(text = key, fontSize = 12.sp, color = Color.Gray, fontWeight = FontWeight.Medium)
                                Text(text = value, fontSize = 12.sp, color = SacredMaroonDark, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // 108 Digital Rudraksha Japa Mala Counter
                Card(
                    colors = CardDefaults.cardColors(containerColor = SacredMaroonDark),
                    shape = RoundedCornerShape(16.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                    border = androidx.compose.foundation.BorderStroke(1.2.dp, SacredGold),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "ॐ नमः शिवाय",
                            color = SacredGold,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (language == AppLanguage.HINDI) "डिजिटल 108 रुद्राक्ष जप माला" else "Digital 108 Japa Mala Counter",
                            color = Color.White.copy(alpha = 0.9f),
                            fontSize = 12.sp
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        // Large Bead Counter Button
                        Surface(
                            shape = CircleShape,
                            color = SacredMaroon,
                            shadowElevation = 6.dp,
                            border = androidx.compose.foundation.BorderStroke(3.dp, SacredGold),
                            modifier = Modifier
                                .size(110.dp)
                                .clickable { viewModel.incrementJapa(context) }
                                .testTag("japa_counter_button")
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = "$japaCount",
                                    color = SacredGoldLight,
                                    fontSize = 32.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "/ 108",
                                    color = Color.White.copy(alpha = 0.8f),
                                    fontSize = 12.sp
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = if (language == AppLanguage.HINDI) "पूर्ण माला चक्र: $japaRounds" else "Completed Mala Rounds: $japaRounds",
                            color = SacredGoldLight,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedButton(
                                onClick = { viewModel.resetJapa() },
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White)
                            ) {
                                Text("Reset / रीसेट", fontSize = 11.sp)
                            }

                            Button(
                                onClick = { viewModel.incrementJapa(context) },
                                colors = ButtonDefaults.buttonColors(containerColor = SacredGold)
                            ) {
                                Text("Tap to Chant (जपें)", fontSize = 11.sp, color = SacredMaroonDark, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        // Temple Guidelines for Devotees
        item {
            Spacer(modifier = Modifier.height(14.dp))
            Card(
                colors = CardDefaults.cardColors(containerColor = TempleCreamDark),
                shape = RoundedCornerShape(14.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, SacredGold.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = null,
                            tint = SacredMaroon,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (language == AppLanguage.HINDI) "श्रद्धालुओं हेतु आवश्यक निर्देश" else "Devotee Guidelines",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = SacredMaroon
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = if (language == AppLanguage.HINDI)
                            "• गर्भगृह में प्रवेश करते समय शुचिता व पारंपरिक भारतीय वेशभूषा का ध्यान रखें।\n• रुद्राभिषेक हेतु गंगाजल एवं बेलपत्र ट्रस्ट काउंटर पर उपलब्ध रहते हैं।\n• गर्भगृह में शांति व ध्यान का वातावरण बनाए रखें।\n• किसी भी विशेष संकल्प या अनुष्ठान हेतु पहले से ट्रस्ट कार्यालय में सूचित करें।"
                        else
                            "• Please maintain traditional modesty and sanctity within the sanctum.\n• Sacred Gangajal and Bilva leaves are available at the trust premises for Jalabhishek.\n• Maintain silence and meditative decorum during aarti.\n• For personalized family sankalpa, please inform the trust office in advance via WhatsApp.",
                        fontSize = 12.sp,
                        color = Color(0xFF3E2723),
                        lineHeight = 18.sp
                    )
                }
            }
            Spacer(modifier = Modifier.height(80.dp))
        }
    }
}

@Composable
private fun AartiCard(
    aarti: AartiSchedule,
    language: AppLanguage,
    onWhatsAppInquire: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(14.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, SacredGoldDark.copy(alpha = 0.25f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = CircleShape,
                        color = SacredMaroon,
                        modifier = Modifier.size(34.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.AccessTime,
                                contentDescription = null,
                                tint = SacredGold,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = if (language == AppLanguage.HINDI) aarti.nameHi else aarti.nameEn,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = SacredMaroon
                        )
                        Text(
                            text = if (language == AppLanguage.HINDI) "नित्य समय: ${aarti.time}" else "Time: ${aarti.time}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = SacredSaffron
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = SacredGoldLight.copy(alpha = 0.25f)
                ) {
                    Text(
                        text = aarti.time,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = SacredMaroonDark,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Surface(
                color = TempleCreamDark,
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = aarti.mantra,
                    fontSize = 11.5.sp,
                    fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
                    color = SacredMaroonDark,
                    modifier = Modifier.padding(8.dp)
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = aarti.significance,
                fontSize = 12.sp,
                color = Color.DarkGray,
                lineHeight = 17.sp
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Action Button: WhatsApp Seva (Number hidden as requested, official logo)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                Button(
                    onClick = onWhatsAppInquire,
                    colors = ButtonDefaults.buttonColors(containerColor = WhatsAppGreen),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.testTag("aarti_whatsapp_button_${aarti.id}")
                ) {
                    Icon(
                        imageVector = Icons.Default.Chat,
                        contentDescription = "WhatsApp",
                        tint = Color.White,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (language == AppLanguage.HINDI) "आरती सेवा / WhatsApp" else "Aarti Seva Desk",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
        }
    }
}
