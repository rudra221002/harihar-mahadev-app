package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.AppLanguage
import com.example.ui.theme.SacredGold
import com.example.ui.theme.SacredGoldLight
import com.example.ui.theme.TextPrimaryDark
import com.example.ui.theme.WebsiteDarkMaroon
import com.example.ui.theme.WebsiteOrange
import com.example.ui.viewmodel.Screen

@Composable
fun TempleTopBar(
    currentLanguage: AppLanguage,
    isDevoteeLoggedIn: Boolean = false,
    devoteeName: String = "",
    onToggleLanguage: () -> Unit,
    onAdminClick: () -> Unit,
    onDevoteeAuthClick: () -> Unit,
    onNavigateSection: ((Screen) -> Unit)? = null
) {
    var isMenuOpen by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxWidth()) {
        // 1. Top Notice Strip matching website screenshot exactly (Dark Maroon bar)
        Surface(
            color = WebsiteDarkMaroon,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (currentLanguage == AppLanguage.HINDI)
                            "ॐ नमः शिवाय | श्री हरि हर महादेव मंदिर ट्रस्ट, नादेसर, वाराणसी"
                        else
                            "ॐ Namah Shivaya | Hari Har Mahadev Temple Trust, Nadesar, Varanasi",
                        color = Color.White.copy(alpha = 0.95f),
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1
                    )
                }

                Spacer(modifier = Modifier.height(2.dp))

                Text(
                    text = "📞 +91 94510 30546, +91 78387 69271, +91 98686 03190",
                    color = SacredGoldLight,
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        // 2. Main Website Header Bar (White background matching screenshot)
        Surface(
            color = Color.White,
            shadowElevation = 3.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Left: Temple Logo (Uploaded Image) + Typography
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.clickable { onNavigateSection?.invoke(Screen.Home) }
                ) {
                    Surface(
                        shape = CircleShape,
                        color = Color.White,
                        border = BorderStroke(1.5.dp, SacredGold),
                        shadowElevation = 2.dp,
                        modifier = Modifier.size(42.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_temple_logo),
                            contentDescription = "Temple Official Logo",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(CircleShape)
                        )
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    Column {
                        Text(
                            text = if (currentLanguage == AppLanguage.HINDI) "श्री हरि हर महादेव" else "HARI HAR MAHADEV",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 15.sp,
                            letterSpacing = 0.5.sp,
                            color = TextPrimaryDark
                        )
                        Text(
                            text = if (currentLanguage == AppLanguage.HINDI) "मंदिर ट्रस्ट • नादेसर, वाराणसी" else "TEMPLE TRUST • NADESAR, VARANASI",
                            fontWeight = FontWeight.Bold,
                            fontSize = 9.5.sp,
                            letterSpacing = 0.8.sp,
                            color = WebsiteOrange
                        )
                    }
                }

                // Right Actions: Language Switcher + Admin + Hamburger Menu
                Row(verticalAlignment = Alignment.CenterVertically) {
                    // Language Switcher Badge
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFFF5EBE1))
                            .clickable { onToggleLanguage() }
                            .padding(horizontal = 8.dp, vertical = 5.dp)
                            .testTag("topbar_language_toggle")
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Language,
                                contentDescription = "Language",
                                tint = WebsiteOrange,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = if (currentLanguage == AppLanguage.HINDI) "EN" else "हिंदी",
                                color = TextPrimaryDark,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    // Devotee Account / Supabase Profile Button
                    IconButton(
                        onClick = onDevoteeAuthClick,
                        modifier = Modifier
                            .size(34.dp)
                            .padding(start = 2.dp)
                            .testTag("topbar_devotee_auth_button")
                    ) {
                        Icon(
                            imageVector = if (isDevoteeLoggedIn) Icons.Default.CheckCircle else Icons.Default.AccountCircle,
                            contentDescription = if (isDevoteeLoggedIn) "Devotee Profile ($devoteeName)" else "Devotee Sign In",
                            tint = if (isDevoteeLoggedIn) Color(0xFF2E7D32) else WebsiteOrange,
                            modifier = Modifier.size(21.dp)
                        )
                    }

                    // Admin Button
                    IconButton(
                        onClick = onAdminClick,
                        modifier = Modifier
                            .size(34.dp)
                            .padding(start = 2.dp)
                            .testTag("topbar_admin_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.AdminPanelSettings,
                            contentDescription = "Admin",
                            tint = TextPrimaryDark,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    // Hamburger Menu Icon (matching screenshot)
                    Box {
                        IconButton(
                            onClick = { isMenuOpen = true },
                            modifier = Modifier
                                .size(36.dp)
                                .testTag("topbar_menu_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Menu,
                                contentDescription = "Menu",
                                tint = TextPrimaryDark,
                                modifier = Modifier.size(24.dp)
                            )
                        }

                        DropdownMenu(
                            expanded = isMenuOpen,
                            onDismissRequest = { isMenuOpen = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("Home / मुख्य पृष्ठ", fontWeight = FontWeight.Medium) },
                                onClick = {
                                    isMenuOpen = false
                                    onNavigateSection?.invoke(Screen.Home)
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Aarti Timings / आरती समय", fontWeight = FontWeight.Medium) },
                                onClick = {
                                    isMenuOpen = false
                                    onNavigateSection?.invoke(Screen.Timings)
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Temple Seva / वैदिक सेवा", fontWeight = FontWeight.Medium) },
                                onClick = {
                                    isMenuOpen = false
                                    onNavigateSection?.invoke(Screen.Seva)
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Donation / दान व सहयोग", fontWeight = FontWeight.Medium) },
                                onClick = {
                                    isMenuOpen = false
                                    onNavigateSection?.invoke(Screen.Donation)
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Darshan Gallery / पावन गैलरी", fontWeight = FontWeight.Medium) },
                                onClick = {
                                    isMenuOpen = false
                                    onNavigateSection?.invoke(Screen.Gallery)
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Contact Trust / संपर्क", fontWeight = FontWeight.Medium) },
                                onClick = {
                                    isMenuOpen = false
                                    onNavigateSection?.invoke(Screen.Contact)
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Trust Admin Portal / प्रबंधक", fontWeight = FontWeight.Bold, color = WebsiteOrange) },
                                onClick = {
                                    isMenuOpen = false
                                    onAdminClick()
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
