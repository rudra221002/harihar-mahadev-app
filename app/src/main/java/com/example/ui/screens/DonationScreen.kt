package com.example.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.VolunteerActivism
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
fun DonationScreen(viewModel: TempleViewModel) {
    val context = LocalContext.current
    val language by viewModel.currentLanguage.collectAsState()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(TempleCream)
            .padding(horizontal = 16.dp)
            .testTag("donation_screen")
    ) {
        // Banner
        item {
            Spacer(modifier = Modifier.height(14.dp))
            Surface(
                color = SacredMaroon,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = CircleShape,
                            color = SacredGoldDark,
                            modifier = Modifier.size(36.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.VolunteerActivism,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = if (language == AppLanguage.HINDI) "दान एवं धर्मार्थ सहयोग" else "Donation & Charitable Seva",
                            color = SacredGoldLight,
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = if (language == AppLanguage.HINDI)
                            "\"अन्नदानं परं दानं विद्यादानमतः परम्।\"\nकाशी में श्री हरि हर महादेव मंदिर ट्रस्ट द्वारा संचालित सेवा कार्यों में आपका ऐच्छिक सहयोग सनातन धर्म की रक्षा एवं जनकल्याण में समर्पित होता है।"
                        else
                            "\"Anna Daanam Param Daanam, Vidya Daanam Atah Param.\"\nYour voluntary contribution towards Hari Har Mahadev Temple Trust supports pious pilgrim feeding, cow protection, Vedic education, and temple maintenance.",
                        color = Color.White.copy(alpha = 0.95f),
                        fontSize = 12.sp,
                        lineHeight = 17.sp
                    )
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }

        // Verified Causes List
        item {
            Text(
                text = if (language == AppLanguage.HINDI) "ट्रस्ट के सेवा प्रकल्प (Seva Causes)" else "Pious Trust Causes",
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = SacredMaroonDark,
                modifier = Modifier.padding(bottom = 10.dp)
            )

            DonationCauseCard(
                title = if (language == AppLanguage.HINDI) "वैदिक रुद्राभिषेक एवं श्रृंगार सेवा" else "Vedic Rudrabhishek & Shringar Seva",
                desc = if (language == AppLanguage.HINDI) "पवित्र शिवलिंग पर पंचामृत, गंगाजल अभिषेक एवं सायं भव्य पुष्प श्रृंगार सेवा।" else "Sacred Abhishek with Gangajal, Panchamrit, and evening floral ornamentation of the sanctum.",
                badge = if (language == AppLanguage.HINDI) "प्रस्तावित दान: ₹501" else "Suggested Daan: ₹501",
                onInquire = {
                    val msg = "Har Har Mahadev! I would like to sponsor Vedic Rudrabhishek & Shringar (Suggested Daan: ₹501) at Hari Har Mahadev Temple Trust, Nadesar, Varanasi."
                    viewModel.launchWhatsApp(context, msg)
                }
            )

            Spacer(modifier = Modifier.height(10.dp))

            DonationCauseCard(
                title = if (language == AppLanguage.HINDI) "नित्य अन्नक्षेत्र (भंडारा) सेवा" else "Nitya Annakshetra (Bhandara) Seva",
                desc = if (language == AppLanguage.HINDI) "काशी पधारने वाले श्रद्धालुओं, संतों एवं जरूरतमंदों को प्रतिदिन निशुल्क सात्विक भोजन व महाप्रसाद वितरण।" else "Daily free distribution of pure satvik mahaprasad to pilgrims, sadhus and ascetics in Varanasi.",
                badge = if (language == AppLanguage.HINDI) "प्रस्तावित दान: ₹1,100" else "Suggested Daan: ₹1,100",
                onInquire = {
                    val msg = "Har Har Mahadev! I would like to contribute to Nitya Annakshetra Bhandara Seva (Suggested Daan: ₹1,100) at Hari Har Mahadev Temple Trust, Nadesar, Varanasi."
                    viewModel.launchWhatsApp(context, msg)
                }
            )

            Spacer(modifier = Modifier.height(10.dp))

            DonationCauseCard(
                title = if (language == AppLanguage.HINDI) "गौ सेवा एवं वेद पाठशाला संवर्धन" else "Gau Seva & Veda Pathshala Support",
                desc = if (language == AppLanguage.HINDI) "संरक्षित देशी गौमाताओं का पोषण एवं प्राचीन काशी परंपरा के वैदिक बटुकों के शिक्षण में सहयोग।" else "Dedicated care for indigenous cows and assistance for students studying ancient Vedic scriptures.",
                badge = if (language == AppLanguage.HINDI) "प्रस्तावित दान: ₹2,100" else "Suggested Daan: ₹2,100",
                onInquire = {
                    val msg = "Har Har Mahadev! I would like to support Gau Seva & Veda Pathshala (Suggested Daan: ₹2,100) at Hari Har Mahadev Temple Trust, Nadesar, Varanasi."
                    viewModel.launchWhatsApp(context, msg)
                }
            )

            Spacer(modifier = Modifier.height(10.dp))

            DonationCauseCard(
                title = if (language == AppLanguage.HINDI) "मंदिर निर्माण एवं व्यवस्था निधि" else "Mandir Nirman & Maintenance Fund",
                desc = if (language == AppLanguage.HINDI) "गर्भगृह जीर्णोद्धार, दीपमालिका, नित्य पूजा सामग्री एवं परिसर स्वच्छता हेतु सामान्य ट्रस्ट सहयोग।" else "Temple construction, sanctum upkeep, daily ritual materials, and premises maintenance fund.",
                badge = if (language == AppLanguage.HINDI) "प्रस्तावित दान: ₹5,100" else "Suggested Daan: ₹5,100",
                onInquire = {
                    val msg = "Har Har Mahadev! I would like to contribute to Mandir Nirman & Maintenance Fund (Suggested Daan: ₹5,100) at Hari Har Mahadev Temple Trust, Nadesar, Varanasi."
                    viewModel.launchWhatsApp(context, msg)
                }
            )
        }

        // Transparency & Security Notice
        item {
            Spacer(modifier = Modifier.height(16.dp))
            Card(
                colors = CardDefaults.cardColors(containerColor = TempleCreamDark),
                shape = RoundedCornerShape(14.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, SacredGold.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Security,
                            contentDescription = null,
                            tint = SacredMaroon,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (language == AppLanguage.HINDI) "पारदर्शिता एवं आधिकारिक दान प्रक्रिया" else "Official Trust Donation Process",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = SacredMaroon
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = if (language == AppLanguage.HINDI)
                            "• सुरक्षा कारणों से किसी भी अनधिकृत UPI आईडी, QR कोड अथवा व्यक्तिगत खाते में राशि प्रेषित न करें।\n• दान की रसीद एवं ट्रस्ट के अधिकृत बैंक खाते के सत्यापन हेतु कृपया मंदिर कार्यालय से सीधे संपर्क करें।\n• सभी दान स्वैच्छिक एवं धर्मार्थ उद्देश्यों के लिए हैं।"
                        else
                            "• To safeguard devotees against fraud, never transfer money to unverified UPI IDs or individual accounts.\n• For official receipt and verified trust bank details, please coordinate directly with the trust office.\n• All contributions are voluntary and strictly used for charitable and religious purposes.",
                        fontSize = 12.sp,
                        color = Color(0xFF3E2723),
                        lineHeight = 18.sp
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = {
                                val msg = "Har Har Mahadev! I would like to get verified donation details for Hari Har Mahadev Temple Trust, Nadesar, Varanasi."
                                viewModel.launchWhatsApp(context, msg)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = WhatsAppGreen),
                            shape = RoundedCornerShape(20.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("donation_whatsapp_button")
                        ) {
                            Icon(imageVector = Icons.Default.Chat, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("WhatsApp Seva", fontSize = 12.sp, color = Color.White)
                        }

                        OutlinedButton(
                            onClick = { viewModel.dialTemplePhone(context) },
                            shape = RoundedCornerShape(20.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(imageVector = Icons.Default.Call, contentDescription = null, tint = SacredMaroon, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Call Office", fontSize = 12.sp, color = SacredMaroon)
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(80.dp))
        }
    }
}

@Composable
private fun DonationCauseCard(
    title: String,
    desc: String,
    badge: String,
    onInquire: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(12.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, SacredGoldDark.copy(alpha = 0.25f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = SacredMaroon,
                    modifier = Modifier.weight(1f)
                )

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = SacredSaffron.copy(alpha = 0.15f)
                ) {
                    Text(
                        text = badge,
                        color = SacredSaffron,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.5.sp,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = desc,
                fontSize = 12.sp,
                color = Color.DarkGray,
                lineHeight = 17.sp
            )

            Spacer(modifier = Modifier.height(10.dp))

            Button(
                onClick = onInquire,
                colors = ButtonDefaults.buttonColors(containerColor = SacredMaroon),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.align(Alignment.End)
            ) {
                Text(
                    text = "Inquire on WhatsApp",
                    color = SacredGoldLight,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}
