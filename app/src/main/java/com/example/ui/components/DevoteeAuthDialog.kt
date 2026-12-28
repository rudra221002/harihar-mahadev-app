package com.example.ui.components

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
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
import com.example.ui.theme.SacredGoldLight
import com.example.ui.theme.TextPrimaryDark
import com.example.ui.theme.WebsiteDarkMaroon
import com.example.ui.theme.WebsiteOrange

private enum class SignUpMethod {
    MOBILE,
    EMAIL
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DevoteeAuthDialog(
    isOpen: Boolean,
    isLoggedIn: Boolean,
    devoteeName: String,
    devoteeMobile: String,
    devoteeGotra: String,
    onDismiss: () -> Unit,
    onRegister: (name: String, mobile: String, email: String, password: String, gotra: String) -> Unit,
    onLogin: (identifier: String, nameIfNew: String) -> Unit,
    onLogout: () -> Unit
) {
    if (!isOpen) return

    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedTab by remember(isLoggedIn) { mutableIntStateOf(if (isLoggedIn) 2 else 0) } // 0: Sign Up, 1: Login, 2: Profile
    var signUpMethod by remember { mutableStateOf(SignUpMethod.MOBILE) }

    // Mobile & Email Sign Up Fields
    var signUpName by remember { mutableStateOf("") }
    var signUpMobile by remember { mutableStateOf("") }
    var signUpEmail by remember { mutableStateOf("") }
    var signUpGotra by remember { mutableStateOf("") }
    var signUpPassword by remember { mutableStateOf("") }

    // Login Fields
    var loginIdentifier by remember { mutableStateOf("") }
    var loginDevoteeName by remember { mutableStateOf("") }

    // Validation Feedback
    var errorMessage by remember { mutableStateOf<String?>(null) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color(0xFFFAFAF7),
        dragHandle = null
    ) {
        val devoteeFieldColors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = Color(0xFF1E1111),
            unfocusedTextColor = Color(0xFF1E1111),
            focusedContainerColor = Color(0xFFFFFDF9),
            unfocusedContainerColor = Color(0xFFF9F6F0),
            focusedBorderColor = WebsiteOrange,
            unfocusedBorderColor = Color(0xFFBCAAA4),
            focusedLeadingIconColor = WebsiteOrange,
            unfocusedLeadingIconColor = Color(0xFFE65100),
            focusedPlaceholderColor = Color(0xFF757575),
            unfocusedPlaceholderColor = Color(0xFF757575)
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 28.dp)
        ) {
            // Header Bar
            Surface(
                color = WebsiteDarkMaroon,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = CircleShape,
                            color = WebsiteOrange,
                            modifier = Modifier.size(34.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.AccountCircle,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = if (isLoggedIn) "भक्त प्रोफ़ाइल (Devotee Profile)" else "भक्त साइन अप एवं सेवा पोर्टल",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            )
                            Text(
                                text = "Hari Har Mahadev Temple Trust • पहले साइन अप करें",
                                color = SacredGoldLight,
                                fontSize = 11.sp
                            )
                        }
                    }

                    IconButton(onClick = onDismiss, modifier = Modifier.size(32.dp)) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "Close", tint = Color.White)
                    }
                }
            }

            if (!isLoggedIn) {
                // Tabs: Sign Up vs Login
                TabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = Color.White,
                    contentColor = WebsiteOrange,
                    indicator = { tabPositions ->
                        TabRowDefaults.SecondaryIndicator(
                            modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                            color = WebsiteOrange
                        )
                    }
                ) {
                    Tab(
                        selected = selectedTab == 0,
                        onClick = {
                            selectedTab = 0
                            errorMessage = null
                        },
                        text = {
                            Text(
                                text = "साइन अप (Sign Up)",
                                fontWeight = if (selectedTab == 0) FontWeight.Bold else FontWeight.Normal,
                                color = if (selectedTab == 0) WebsiteOrange else TextPrimaryDark
                            )
                        }
                    )
                    Tab(
                        selected = selectedTab == 1,
                        onClick = {
                            selectedTab = 1
                            errorMessage = null
                        },
                        text = {
                            Text(
                                text = "लॉगिन (Sign In)",
                                fontWeight = if (selectedTab == 1) FontWeight.Bold else FontWeight.Normal,
                                color = if (selectedTab == 1) WebsiteOrange else TextPrimaryDark
                            )
                        }
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Trust Privacy & Security Notice
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Color(0xFFE8F5E9),
                    border = BorderStroke(1.dp, Color(0xFFC8E6C9)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = null,
                            tint = Color(0xFF2E7D32),
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "पूजा एवं सेवा बुकिंग के लिए कृपया साइन अप करें। आपका विवरण मंदिर ट्रस्ट के पास सुरक्षित रहेगा।",
                            fontSize = 11.sp,
                            color = Color(0xFF1B5E20),
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                if (selectedTab == 0) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // 1. Mobile Sign Up vs Email Sign Up Selector Pills
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (signUpMethod == SignUpMethod.MOBILE) WebsiteDarkMaroon else Color.White,
                                border = BorderStroke(
                                    1.dp,
                                    if (signUpMethod == SignUpMethod.MOBILE) WebsiteDarkMaroon else Color(0xFFD7CCC8)
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable {
                                        signUpMethod = SignUpMethod.MOBILE
                                        errorMessage = null
                                    }
                                    .testTag("signup_method_mobile")
                            ) {
                                Row(
                                    modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Phone,
                                        contentDescription = null,
                                        tint = if (signUpMethod == SignUpMethod.MOBILE) SacredGoldLight else WebsiteOrange,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "मोबाइल नंबर से",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (signUpMethod == SignUpMethod.MOBILE) Color.White else TextPrimaryDark
                                    )
                                }
                            }

                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (signUpMethod == SignUpMethod.EMAIL) WebsiteDarkMaroon else Color.White,
                                border = BorderStroke(
                                    1.dp,
                                    if (signUpMethod == SignUpMethod.EMAIL) WebsiteDarkMaroon else Color(0xFFD7CCC8)
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable {
                                        signUpMethod = SignUpMethod.EMAIL
                                        errorMessage = null
                                    }
                                    .testTag("signup_method_email")
                            ) {
                                Row(
                                    modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Email,
                                        contentDescription = null,
                                        tint = if (signUpMethod == SignUpMethod.EMAIL) SacredGoldLight else WebsiteOrange,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "ईमेल आईडी से",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (signUpMethod == SignUpMethod.EMAIL) Color.White else TextPrimaryDark
                                    )
                                }
                            }
                        }

                        // 2. Full Name Field (Common for Mobile & Email Sign Up)
                        Column {
                            Text(
                                text = "१. भक्त का पूरा नाम (Full Name) *",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF1E1111)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            OutlinedTextField(
                                value = signUpName,
                                onValueChange = {
                                    signUpName = it
                                    errorMessage = null
                                },
                                placeholder = { Text("उदा. रमेश कुमार शर्मा", fontSize = 12.5.sp, color = Color(0xFF757575)) },
                                leadingIcon = { Icon(Icons.Default.Person, contentDescription = "Name", tint = WebsiteOrange) },
                                colors = devoteeFieldColors,
                                modifier = Modifier.fillMaxWidth().testTag("auth_signup_name"),
                                shape = RoundedCornerShape(10.dp),
                                singleLine = true
                            )
                        }

                        if (signUpMethod == SignUpMethod.MOBILE) {
                            // Mobile Number Sign Up Fields
                            Column {
                                Text(
                                    text = "२. मोबाइल नंबर (10-Digit Mobile Number) *",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF1E1111)
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                OutlinedTextField(
                                    value = signUpMobile,
                                    onValueChange = { input ->
                                        if (input.length <= 10 && input.all { it.isDigit() }) {
                                            signUpMobile = input
                                            errorMessage = null
                                        }
                                    },
                                    placeholder = { Text("१० अंकों का मोबाइल (उदा. 9876543210)", fontSize = 12.5.sp, color = Color(0xFF757575)) },
                                    leadingIcon = { Icon(Icons.Default.Phone, contentDescription = "Mobile", tint = WebsiteOrange) },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                    colors = devoteeFieldColors,
                                    modifier = Modifier.fillMaxWidth().testTag("auth_signup_mobile"),
                                    shape = RoundedCornerShape(10.dp),
                                    singleLine = true
                                )
                            }

                            Column {
                                Text(
                                    text = "३. गोत्र (Gotra - कुल/वंश) [संकल्प हेतु ऐच्छिक]",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF1E1111)
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                OutlinedTextField(
                                    value = signUpGotra,
                                    onValueChange = { signUpGotra = it },
                                    placeholder = { Text("अपना गोत्र लिखें (उदा. कश्यप, भारद्वाज)", fontSize = 12.5.sp, color = Color(0xFF757575)) },
                                    leadingIcon = { Icon(Icons.Default.Groups, contentDescription = "Gotra", tint = WebsiteOrange) },
                                    colors = devoteeFieldColors,
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(10.dp),
                                    singleLine = true
                                )
                            }
                        } else {
                            // Email ID Sign Up Fields
                            Column {
                                Text(
                                    text = "२. ईमेल आईडी (Email Address) *",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF1E1111)
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                OutlinedTextField(
                                    value = signUpEmail,
                                    onValueChange = {
                                        signUpEmail = it
                                        errorMessage = null
                                    },
                                    placeholder = { Text("अपना ईमेल लिखें (उदा. name@gmail.com)", fontSize = 12.5.sp, color = Color(0xFF757575)) },
                                    leadingIcon = { Icon(Icons.Default.Email, contentDescription = "Email", tint = WebsiteOrange) },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                                    colors = devoteeFieldColors,
                                    modifier = Modifier.fillMaxWidth().testTag("auth_signup_email"),
                                    shape = RoundedCornerShape(10.dp),
                                    singleLine = true
                                )
                            }

                            Column {
                                Text(
                                    text = "३. पासवर्ड बनाएं (Create Password) *",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF1E1111)
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                OutlinedTextField(
                                    value = signUpPassword,
                                    onValueChange = {
                                        signUpPassword = it
                                        errorMessage = null
                                    },
                                    placeholder = { Text("कम से कम ६ अक्षरों का सुरक्षित पासवर्ड", fontSize = 12.5.sp, color = Color(0xFF757575)) },
                                    leadingIcon = { Icon(Icons.Default.Lock, contentDescription = "Password", tint = WebsiteOrange) },
                                    visualTransformation = PasswordVisualTransformation(),
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                                    colors = devoteeFieldColors,
                                    modifier = Modifier.fillMaxWidth().testTag("auth_signup_password"),
                                    shape = RoundedCornerShape(10.dp),
                                    singleLine = true
                                )
                            }
                        }

                        if (errorMessage != null) {
                            Text(
                                text = errorMessage.orEmpty(),
                                color = Color(0xFFC62828),
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }

                        // Primary Submit Button (Mobile or Email Sign Up)
                        Button(
                            onClick = {
                                if (signUpName.trim().length < 2) {
                                    errorMessage = "कृपया भक्त का पूरा नाम दर्ज करें।"
                                    return@Button
                                }
                                if (signUpMethod == SignUpMethod.MOBILE) {
                                    if (signUpMobile.length != 10) {
                                        errorMessage = "कृपया सही १० अंकों का मोबाइल नंबर लिखें।"
                                        return@Button
                                    }
                                    onRegister(signUpName, signUpMobile, signUpEmail, signUpPassword, signUpGotra)
                                } else {
                                    if (!signUpEmail.contains("@") || !signUpEmail.contains(".")) {
                                        errorMessage = "कृपया मान्य ईमेल आईडी लिखें।"
                                        return@Button
                                    }
                                    if (signUpPassword.length < 6) {
                                        errorMessage = "कम से कम ६ अक्षरों का पासवर्ड बनाएं।"
                                        return@Button
                                    }
                                    onRegister(signUpName, signUpMobile, signUpEmail, signUpPassword, signUpGotra)
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = WebsiteOrange),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("auth_signup_submit_button")
                        ) {
                            Icon(imageVector = Icons.Default.CheckCircle, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (signUpMethod == SignUpMethod.MOBILE)
                                    "मोबाइल से साइन अप करें"
                                else
                                    "ईमेल से साइन अप करें",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }

                        TextButton(
                            onClick = onDismiss,
                            modifier = Modifier.align(Alignment.CenterHorizontally)
                        ) {
                            Text(
                                text = "अभी छोड़ें / बाद में साइन अप करें (Skip for now)",
                                fontSize = 12.sp,
                                color = Color.Gray
                            )
                        }
                    }
                } else {
                    // Sign In Form
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Column {
                            Text(
                                text = "१. पंजीकृत मोबाइल या ईमेल (Mobile or Email) *",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF1E1111)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            OutlinedTextField(
                                value = loginIdentifier,
                                onValueChange = { loginIdentifier = it },
                                placeholder = { Text("१० अंकों का मोबाइल या ईमेल दर्ज करें", fontSize = 12.5.sp, color = Color(0xFF757575)) },
                                leadingIcon = { Icon(Icons.Default.Phone, contentDescription = "Mobile or Email", tint = WebsiteOrange) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                                colors = devoteeFieldColors,
                                modifier = Modifier.fillMaxWidth().testTag("auth_login_identifier"),
                                shape = RoundedCornerShape(10.dp),
                                singleLine = true
                            )
                        }

                        Column {
                            Text(
                                text = "२. भक्त का नाम (Devotee Name) [स्वागत हेतु]",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF1E1111)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            OutlinedTextField(
                                value = loginDevoteeName,
                                onValueChange = { loginDevoteeName = it },
                                placeholder = { Text("अपना नाम लिखें (उदा. रमेश शर्मा)", fontSize = 12.5.sp, color = Color(0xFF757575)) },
                                leadingIcon = { Icon(Icons.Default.Person, contentDescription = "Name", tint = WebsiteOrange) },
                                colors = devoteeFieldColors,
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(10.dp),
                                singleLine = true
                            )
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        Button(
                            onClick = {
                                if (loginIdentifier.isNotBlank()) {
                                    onLogin(loginIdentifier, loginDevoteeName.ifBlank { "Devotee" })
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = WebsiteOrange),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("auth_login_submit_button")
                        ) {
                            Icon(imageVector = Icons.Default.CheckCircle, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("लॉगिन करें (Sign In)", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        }
                    }
                }
            } else {
                // Devotee Logged In Profile Card
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 14.dp)
                ) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, Color(0xFFEAE2D5)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(18.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(
                                    shape = CircleShape,
                                    color = Color(0xFFE8F5E9),
                                    modifier = Modifier.size(46.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Default.CheckCircle,
                                            contentDescription = null,
                                            tint = Color(0xFF2E7D32),
                                            modifier = Modifier.size(24.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = "स्वागतम्, $devoteeName",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 17.sp,
                                        color = TextPrimaryDark
                                    )
                                    Text(
                                        text = "प्रमाणित भक्त खाता • Verified Member",
                                        color = Color(0xFF2E7D32),
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            if (devoteeMobile.isNotBlank()) {
                                Text("• मोबाइल: $devoteeMobile", fontSize = 13.sp, color = TextPrimaryDark)
                            }
                            if (devoteeGotra.isNotBlank()) {
                                Text("• गोत्र: $devoteeGotra", fontSize = 13.sp, color = TextPrimaryDark)
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            Text(
                                text = "आपके सभी रुद्राभिषेक, सेवा बुकिंग और दान सीधे आपके इस खाते में दर्ज रहेंगे।",
                                fontSize = 12.sp,
                                color = Color.Gray,
                                lineHeight = 17.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    OutlinedButton(
                        onClick = onLogout,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("खाते से लॉगआउट करें (Logout)", color = WebsiteOrange)
                    }
                }
            }
        }
    }
}
