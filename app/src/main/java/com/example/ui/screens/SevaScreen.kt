package com.example.ui.screens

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.AppLanguage
import com.example.data.model.SevaItem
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

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun SevaScreen(viewModel: TempleViewModel) {
    val context = LocalContext.current
    val language by viewModel.currentLanguage.collectAsState()
    val formState by viewModel.formState.collectAsState()
    val isDevoteeLoggedIn by viewModel.isDevoteeLoggedIn.collectAsState()
    val currentDevoteeName by viewModel.currentDevoteeName.collectAsState()
    val currentDevoteeMobile by viewModel.currentDevoteeMobile.collectAsState()
    val currentDevoteeGotra by viewModel.currentDevoteeGotra.collectAsState()
    val sevas = viewModel.sevas

    androidx.compose.runtime.LaunchedEffect(isDevoteeLoggedIn, currentDevoteeName, currentDevoteeMobile, currentDevoteeGotra) {
        if (isDevoteeLoggedIn) {
            if (formState.devoteeName.isBlank() && currentDevoteeName.isNotBlank()) {
                viewModel.updateFormName(currentDevoteeName)
            }
            if (formState.phoneNumber.isBlank() && currentDevoteeMobile.isNotBlank()) {
                viewModel.updateFormPhone(currentDevoteeMobile)
            }
            if (formState.gotra.isBlank() && currentDevoteeGotra.isNotBlank()) {
                viewModel.updateFormGotra(currentDevoteeGotra)
            }
        }
    }

    var selectedCategory by remember { mutableStateOf("All") }
    val categories = listOf("All", "Vedic Rudrabhishek", "Daily Seva", "Special Archana", "Community Seva")

    val filteredSevas = if (selectedCategory == "All") {
        sevas
    } else {
        sevas.filter { it.category == selectedCategory }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(TempleCream)
            .padding(horizontal = 16.dp)
            .testTag("seva_screen")
    ) {
        // Header
        item {
            Spacer(modifier = Modifier.height(12.dp))
            Surface(
                color = SacredMaroon,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_rudrabhishek_ritual),
                        contentDescription = "Rudrabhishek Ritual",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(72.dp)
                            .clip(RoundedCornerShape(10.dp))
                    )

                    Spacer(modifier = Modifier.width(14.dp))

                    Column {
                        Text(
                            text = if (language == AppLanguage.HINDI) "वैदिक सेवा एवं रुद्राभिषेक" else "Vedic Seva & Rudrabhishek",
                            color = SacredGoldLight,
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = if (language == AppLanguage.HINDI) "काशी के विद्वान वैदिक पुरोहितों द्वारा शास्त्रोक्त अनुष्ठान" else "Sacred rituals conducted strictly per Vedic Agamas",
                            color = Color.White.copy(alpha = 0.9f),
                            fontSize = 11.5.sp,
                            lineHeight = 15.sp
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
        }

        // Category Filter Chips
        item {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(vertical = 4.dp)
            ) {
                items(categories) { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = cat },
                        label = {
                            Text(
                                text = cat,
                                fontSize = 12.sp,
                                fontWeight = if (selectedCategory == cat) FontWeight.Bold else FontWeight.Normal
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = SacredMaroon,
                            selectedLabelColor = SacredGoldLight,
                            containerColor = Color.White,
                            labelColor = SacredMaroonDark
                        )
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
        }

        // List of Sevas
        items(filteredSevas) { seva ->
            SevaCard(
                seva = seva,
                language = language,
                onInquire = {
                    viewModel.selectSeva(seva)
                }
            )
            Spacer(modifier = Modifier.height(12.dp))
        }

        // DEDICATED RUDRABHISHEK ENQUIRY FORM SECTION
        item {
            Spacer(modifier = Modifier.height(16.dp))
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                border = androidx.compose.foundation.BorderStroke(1.5.dp, SacredGoldDark),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("rudrabhishek_enquiry_form")
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = CircleShape,
                            color = SacredMaroon,
                            modifier = Modifier.size(36.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.SelfImprovement,
                                    contentDescription = null,
                                    tint = SacredGold,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = if (language == AppLanguage.HINDI) "रुद्राभिषेक एवं सेवा पूछताछ" else "Rudrabhishek & Seva Enquiry",
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = SacredMaroon
                            )
                            Text(
                                text = if (language == AppLanguage.HINDI) "नादेसर, वाराणसी मंदिर कार्यालय से सीधा समन्वय" else "Direct coordination with Trust Seva Office",
                                fontSize = 11.sp,
                                color = Color.Gray
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    if (formState.submitSuccess) {
                        Surface(
                            color = Color(0xFFE8F5E9),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    tint = Color(0xFF2E7D32)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = if (language == AppLanguage.HINDI) "पूछताछ सफलतापूर्वक प्रेषित हुई!" else "Enquiry Submitted Successfully!",
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF1B5E20),
                                        fontSize = 13.sp
                                    )
                                    Text(
                                        text = if (language == AppLanguage.HINDI) "ट्रस्ट कार्यालय विवरण की समीक्षा करेगा।" else "Trust office has received your details.",
                                        fontSize = 11.5.sp,
                                        color = Color(0xFF2E7D32)
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedButton(
                            onClick = { viewModel.resetForm() },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Submit Another Enquiry")
                        }
                    } else {
                        // Devotee Name
                        OutlinedTextField(
                            value = formState.devoteeName,
                            onValueChange = { viewModel.updateFormName(it) },
                            label = { Text("Devotee Name / यजमान का नाम *") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("form_name_input"),
                            shape = RoundedCornerShape(10.dp),
                            singleLine = true
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        // Mobile Number
                        OutlinedTextField(
                            value = formState.phoneNumber,
                            onValueChange = { viewModel.updateFormPhone(it) },
                            label = { Text("Mobile Number (WhatsApp) *") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("form_phone_input"),
                            shape = RoundedCornerShape(10.dp),
                            singleLine = true
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        // Gotra (Optional)
                        OutlinedTextField(
                            value = formState.gotra,
                            onValueChange = { viewModel.updateFormGotra(it) },
                            label = { Text("Gotra / गोत्र (Optional)") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("form_gotra_input"),
                            shape = RoundedCornerShape(10.dp),
                            singleLine = true
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        // Preferred Date
                        OutlinedTextField(
                            value = formState.preferredDate,
                            onValueChange = { viewModel.updateFormDate(it) },
                            label = { Text("Preferred Date / इच्छित तिथि (e.g. 25-Nov or Somwar)") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("form_date_input"),
                            shape = RoundedCornerShape(10.dp),
                            singleLine = true
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        // Seva Type Selector
                        Text(
                            text = "Selected Seva / सेवा का प्रकार:",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = SacredMaroonDark
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            sevas.forEach { s ->
                                val isSelected = formState.sevaType == s.nameEn
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = if (isSelected) SacredMaroon else TempleCreamDark,
                                    border = androidx.compose.foundation.BorderStroke(1.dp, if (isSelected) SacredGold else SacredGoldDark.copy(alpha = 0.3f)),
                                    modifier = Modifier.clickable {
                                        viewModel.updateFormSevaType(s.nameEn)
                                    }
                                ) {
                                    Text(
                                        text = if (language == AppLanguage.HINDI) s.nameHi else s.nameEn,
                                        fontSize = 11.5.sp,
                                        color = if (isSelected) Color.White else SacredMaroonDark,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Number of Devotees Stepper
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Number of Devotees / भक्तों की संख्या:",
                                fontSize = 12.5.sp,
                                color = SacredMaroonDark,
                                fontWeight = FontWeight.Medium
                            )

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(
                                    onClick = { viewModel.updateFormCount(formState.numberOfDevotees - 1) },
                                    enabled = formState.numberOfDevotees > 1
                                ) {
                                    Icon(imageVector = Icons.Default.Remove, contentDescription = "Decrease")
                                }
                                Text(
                                    text = "${formState.numberOfDevotees}",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    modifier = Modifier.padding(horizontal = 6.dp)
                                )
                                IconButton(
                                    onClick = { viewModel.updateFormCount(formState.numberOfDevotees + 1) },
                                    enabled = formState.numberOfDevotees < 25
                                ) {
                                    Icon(imageVector = Icons.Default.Add, contentDescription = "Increase")
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        // Special Request / Sankalpa
                        OutlinedTextField(
                            value = formState.specialRequest,
                            onValueChange = { viewModel.updateFormSpecialRequest(it) },
                            label = { Text("Special Sankalpa / विशेष संकल्प या निवेदन (Optional)") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp),
                            maxLines = 3
                        )

                        if (formState.errorMessage != null) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = formState.errorMessage ?: "",
                                color = Color.Red,
                                fontSize = 12.sp
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Submit & Continue via WhatsApp
                        Button(
                            onClick = {
                                viewModel.submitEnquiry(context, andOpenWhatsApp = true)
                            },
                            enabled = !formState.isSubmitting,
                            colors = ButtonDefaults.buttonColors(containerColor = WhatsAppGreen),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("submit_enquiry_whatsapp_button")
                        ) {
                            if (formState.isSubmitting) {
                                CircularProgressIndicator(color = Color.White, modifier = Modifier.size(20.dp))
                            } else {
                                Icon(
                                    imageVector = Icons.Default.Chat,
                                    contentDescription = null,
                                    tint = Color.White
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (language == AppLanguage.HINDI) "प्रस्तुत करें एवं WhatsApp पर जारी रखें" else "Submit & Continue on WhatsApp",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.5.sp
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        // Note on verified trust policy
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Info,
                                contentDescription = null,
                                tint = SacredGoldDark,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Note: Date scheduling & Vedic samagri are finalized with Trust Shastri.",
                                fontSize = 10.5.sp,
                                color = Color.Gray
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(80.dp))
        }
    }
}

@Composable
private fun SevaCard(
    seva: SevaItem,
    language: AppLanguage,
    onInquire: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(14.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, SacredGoldDark.copy(alpha = 0.3f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (language == AppLanguage.HINDI) seva.nameHi else seva.nameEn,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = SacredMaroon
                    )
                    Text(
                        text = seva.category,
                        color = SacredSaffron,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = TempleCreamDark
                ) {
                    Text(
                        text = seva.duration,
                        fontSize = 11.sp,
                        color = SacredMaroonDark,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = if (language == AppLanguage.HINDI) seva.ritualDescHi else seva.ritualDescEn,
                fontSize = 12.5.sp,
                color = Color(0xFF2C1810),
                lineHeight = 18.sp
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "✨ " + if (language == AppLanguage.HINDI) seva.significanceHi else seva.significanceEn,
                fontSize = 11.5.sp,
                color = SacredGoldDark,
                lineHeight = 16.sp
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Offerings list
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "Samagri / पूजन सामग्री: ",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = SacredMaroonDark
                )
                Text(
                    text = seva.offeringItems.joinToString(", "),
                    fontSize = 11.sp,
                    color = Color.DarkGray,
                    maxLines = 1
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = onInquire,
                colors = ButtonDefaults.buttonColors(containerColor = SacredMaroon),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.align(Alignment.End)
            ) {
                Text(
                    text = if (language == AppLanguage.HINDI) "इस सेवा हेतु फॉर्म भरें" else "Inquire for this Seva",
                    color = SacredGoldLight,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
