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
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.QuestionAnswer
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
import com.example.data.model.AppLanguage
import com.example.data.repository.TempleRepository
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
fun ContactScreen(viewModel: TempleViewModel) {
    val context = LocalContext.current
    val language by viewModel.currentLanguage.collectAsState()
    val faqs = viewModel.faqs

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(TempleCream)
            .padding(horizontal = 16.dp)
            .testTag("contact_screen")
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
                        text = if (language == AppLanguage.HINDI) "संपर्क एवं मंदिर स्थान" else "Contact & Temple Location",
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
                }
            }
            Spacer(modifier = Modifier.height(14.dp))
        }

        // Verified Details Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, SacredGoldDark.copy(alpha = 0.3f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    // Address
                    ContactRow(
                        icon = Icons.Default.LocationOn,
                        title = if (language == AppLanguage.HINDI) "मंदिर का पता (Temple Address)" else "Temple Address",
                        value = "Hari Har Mahadev Temple Trust\nNadesar, Varanasi, Uttar Pradesh - 221002, India",
                        actionLabel = "Open Maps",
                        onAction = { viewModel.openGoogleMaps(context) }
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // WhatsApp Seva (Phone number hidden per requirement, official WhatsApp logo and dialog launcher)
                    ContactRow(
                        icon = Icons.Default.Chat,
                        iconTint = WhatsAppGreen,
                        title = if (language == AppLanguage.HINDI) "आधिकारिक व्हाट्सएप सेवा" else "Official WhatsApp Seva Desk",
                        value = if (language == AppLanguage.HINDI) "ट्रस्ट सेवा डेस्क • चैट शुरू करने के लिए क्लिक करें" else "Trust Seva Desk • Click logo to open official chat",
                        actionLabel = "WhatsApp Seva",
                        onAction = { viewModel.openWhatsAppDialog() }
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Phone
                    ContactRow(
                        icon = Icons.Default.Call,
                        title = "Trust Office Phone",
                        value = "+91 84234 51320",
                        actionLabel = "Call Now",
                        onAction = { viewModel.dialTemplePhone(context) }
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Email
                    ContactRow(
                        icon = Icons.Default.Email,
                        title = "Official Email",
                        value = TempleRepository.OFFICIAL_EMAIL,
                        actionLabel = null,
                        onAction = null
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Website
                    ContactRow(
                        icon = Icons.Default.Language,
                        title = "Official Portal",
                        value = "https://hariharmahadevtempletrust.com/",
                        actionLabel = "Visit Web",
                        onAction = { viewModel.openWebsite(context) }
                    )
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }

        // Interactive Location CTA
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = TempleCreamDark),
                shape = RoundedCornerShape(14.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, SacredGoldDark.copy(alpha = 0.3f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = if (language == AppLanguage.HINDI) "मंदिर तक कैसे पहुंचें? (Directions)" else "How to Reach the Temple",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.5.sp,
                        color = SacredMaroon
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = if (language == AppLanguage.HINDI)
                            "• रेलवे: वाराणसी जंक्शन (कैंट) रेलवे स्टेशन से केवल 2.5 किमी दूरी पर नादेसर में स्थित।\n• वायुमार्ग: लाल बहादुर शास्त्री अंतर्राष्ट्रीय हवाई अड्डा (बाबतपुर) से लगभग 22 किमी।\n• स्थानीय साधन: कैंट स्टेशन अथवा गोदौलिया से ऑटो/ई-रिक्शा सीधे नादेसर हेतु उपलब्ध हैं।"
                        else
                            "• By Rail: Approx. 2.5 km from Varanasi Junction (Cantt) Railway Station in Nadesar.\n• By Air: Approx. 22 km from Lal Bahadur Shastri International Airport (VNS).\n• Local Transit: Taxis, autos, and e-rickshaws connect directly to Nadesar.",
                        fontSize = 12.sp,
                        color = Color(0xFF3E2723),
                        lineHeight = 18.sp
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = { viewModel.openGoogleMaps(context) },
                        colors = ButtonDefaults.buttonColors(containerColor = SacredMaroon),
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(imageVector = Icons.Default.LocationOn, contentDescription = null, tint = SacredGoldLight)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Get Google Maps Navigation", color = SacredGoldLight, fontSize = 13.sp)
                    }
                }
            }
            Spacer(modifier = Modifier.height(20.dp))
        }

        // FAQs Section
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.QuestionAnswer,
                    contentDescription = null,
                    tint = SacredSaffron,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (language == AppLanguage.HINDI) "अक्सर पूछे जाने वाले प्रश्न (FAQs)" else "Frequently Asked Questions (FAQs)",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = SacredMaroonDark
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
        }

        items(faqs) { (question, answer) ->
            FaqItem(question = question, answer = answer)
            Spacer(modifier = Modifier.height(8.dp))
        }

        item {
            Spacer(modifier = Modifier.height(80.dp))
        }
    }
}

@Composable
private fun ContactRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconTint: Color = SacredMaroon,
    title: String,
    value: String,
    actionLabel: String?,
    onAction: (() -> Unit)?
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.Top
        ) {
            Surface(
                shape = CircleShape,
                color = iconTint.copy(alpha = 0.12f),
                modifier = Modifier.size(36.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(imageVector = icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(18.dp))
                }
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(text = title, fontSize = 11.5.sp, color = Color.Gray, fontWeight = FontWeight.Medium)
                Text(text = value, fontSize = 13.sp, color = SacredMaroonDark, fontWeight = FontWeight.SemiBold, lineHeight = 17.sp)
            }
        }

        if (actionLabel != null && onAction != null) {
            Spacer(modifier = Modifier.width(8.dp))
            OutlinedButton(
                onClick = onAction,
                shape = RoundedCornerShape(16.dp),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text(text = actionLabel, fontSize = 11.sp, color = SacredMaroon)
            }
        }
    }
}

@Composable
private fun FaqItem(question: String, answer: String) {
    var expanded by remember { mutableStateOf(false) }

    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(12.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, SacredGoldDark.copy(alpha = 0.2f)),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { expanded = !expanded }
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = question,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.5.sp,
                    color = SacredMaroon,
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = null,
                    tint = SacredGoldDark
                )
            }

            AnimatedVisibility(visible = expanded) {
                Column(modifier = Modifier.padding(top = 8.dp)) {
                    Text(
                        text = answer,
                        fontSize = 12.5.sp,
                        color = Color(0xFF2C1810),
                        lineHeight = 18.sp
                    )
                }
            }
        }
    }
}
