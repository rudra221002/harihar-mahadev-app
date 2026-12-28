package com.example.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.ContactPhone
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.VolunteerActivism
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.data.model.AppLanguage
import com.example.ui.theme.SacredGold
import com.example.ui.theme.SacredGoldLight
import com.example.ui.theme.SacredMaroon
import com.example.ui.theme.SacredMaroonDark
import com.example.ui.viewmodel.Screen

@Composable
fun TempleBottomNavigation(
    currentScreen: Screen,
    currentLanguage: AppLanguage,
    onNavigate: (Screen) -> Unit,
    modifier: Modifier = Modifier
) {
    val items = listOf(
        NavigationItem(
            screen = Screen.Home,
            labelEn = "Home",
            labelHi = "मुख्य",
            icon = Icons.Default.Home,
            testTag = "nav_home"
        ),
        NavigationItem(
            screen = Screen.Seva,
            labelEn = "Seva",
            labelHi = "सेवा",
            icon = Icons.Default.SelfImprovement,
            testTag = "nav_seva"
        ),
        NavigationItem(
            screen = Screen.Timings,
            labelEn = "Aarti",
            labelHi = "आरती",
            icon = Icons.Default.AccessTime,
            testTag = "nav_aarti"
        ),
        NavigationItem(
            screen = Screen.Donation,
            labelEn = "Donation",
            labelHi = "दान",
            icon = Icons.Default.VolunteerActivism,
            testTag = "nav_donation"
        ),
        NavigationItem(
            screen = Screen.Gallery,
            labelEn = "Gallery",
            labelHi = "गैलरी",
            icon = Icons.Default.PhotoLibrary,
            testTag = "nav_gallery"
        ),
        NavigationItem(
            screen = Screen.Contact,
            labelEn = "Contact",
            labelHi = "संपर्क",
            icon = Icons.Default.ContactPhone,
            testTag = "nav_contact"
        )
    )

    NavigationBar(
        containerColor = SacredMaroonDark,
        contentColor = Color.White,
        modifier = modifier
    ) {
        items.forEach { item ->
            val selected = currentScreen == item.screen
            NavigationBarItem(
                selected = selected,
                onClick = { onNavigate(item.screen) },
                icon = {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = item.labelEn,
                        tint = if (selected) SacredMaroonDark else SacredGoldLight
                    )
                },
                label = {
                    Text(
                        text = if (currentLanguage == AppLanguage.HINDI) item.labelHi else item.labelEn,
                        fontSize = 10.sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                        color = if (selected) SacredGoldLight else Color.White.copy(alpha = 0.8f)
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    indicatorColor = SacredGold,
                    selectedIconColor = SacredMaroonDark,
                    unselectedIconColor = SacredGoldLight,
                    selectedTextColor = SacredGoldLight,
                    unselectedTextColor = Color.White.copy(alpha = 0.8f)
                ),
                modifier = Modifier.testTag(item.testTag)
            )
        }
    }
}

private data class NavigationItem(
    val screen: Screen,
    val labelEn: String,
    val labelHi: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val testTag: String
)
