package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.components.DevoteeAuthDialog
import com.example.ui.components.FloatingTempleActions
import com.example.ui.components.NandiAiDialog
import com.example.ui.components.TempleBottomNavigation
import com.example.ui.components.TempleTopBar
import com.example.ui.components.WhatsAppInquiryDialog
import com.example.ui.screens.AdminScreen
import com.example.ui.screens.ContactScreen
import com.example.ui.screens.DonationScreen
import com.example.ui.screens.GalleryScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.SevaScreen
import com.example.ui.screens.TimingsScreen
import com.example.ui.theme.HariHarMahadevTheme
import com.example.ui.viewmodel.Screen
import com.example.ui.viewmodel.TempleViewModel
import com.example.util.configureAppCheck

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Mandatory App Check configuration with launch intent before any UI or Firebase operations
        configureAppCheck(this, intent)

        enableEdgeToEdge()

        setContent {
            HariHarMahadevTheme {
                TempleApp(activity = this)
            }
        }
    }
}

@Composable
fun TempleApp(activity: ComponentActivity) {
    val viewModel = viewModel<TempleViewModel>()
    val currentScreen by viewModel.currentScreen.collectAsState()
    val currentLanguage by viewModel.currentLanguage.collectAsState()
    val isNandiOpen by viewModel.isNandiOpen.collectAsState()
    val isWhatsAppDialogOpen by viewModel.isWhatsAppDialogOpen.collectAsState()
    val whatsAppPrefillMessage by viewModel.whatsAppPrefillMessage.collectAsState()
    val chatMessages by viewModel.chatMessages.collectAsState()
    val isAiTyping by viewModel.isAiTyping.collectAsState()

    // Devotee Supabase Auth State
    val isDevoteeLoggedIn by viewModel.isDevoteeLoggedIn.collectAsState()
    val currentDevoteeName by viewModel.currentDevoteeName.collectAsState()
    val currentDevoteeMobile by viewModel.currentDevoteeMobile.collectAsState()
    val currentDevoteeGotra by viewModel.currentDevoteeGotra.collectAsState()
    val isDevoteeAuthModalOpen by viewModel.isDevoteeAuthModalOpen.collectAsState()

    // Handle Back Press Gracefully
    BackHandler(enabled = isDevoteeAuthModalOpen || isWhatsAppDialogOpen || isNandiOpen || currentScreen != Screen.Home) {
        if (isDevoteeAuthModalOpen) {
            viewModel.closeDevoteeAuthModal()
        } else if (isWhatsAppDialogOpen) {
            viewModel.closeWhatsAppDialog()
        } else if (isNandiOpen) {
            viewModel.closeNandi()
        } else if (currentScreen != Screen.Home) {
            viewModel.navigateTo(Screen.Home)
        }
    }

    Scaffold(
        topBar = {
            TempleTopBar(
                currentLanguage = currentLanguage,
                isDevoteeLoggedIn = isDevoteeLoggedIn,
                devoteeName = currentDevoteeName,
                onToggleLanguage = { viewModel.toggleLanguage() },
                onAdminClick = { viewModel.navigateTo(Screen.Admin) },
                onDevoteeAuthClick = { viewModel.openDevoteeAuthModal() },
                onNavigateSection = { viewModel.navigateTo(it) }
            )
        },
        bottomBar = {
            TempleBottomNavigation(
                currentScreen = currentScreen,
                currentLanguage = currentLanguage,
                onNavigate = { viewModel.navigateTo(it) }
            )
        },
        floatingActionButtonPosition = androidx.compose.material3.FabPosition.End,
        floatingActionButton = {
            FloatingTempleActions(
                onWhatsAppClick = { viewModel.openWhatsAppDialog() },
                onNandiAiClick = { viewModel.openNandi() }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Main Screen Container
            when (currentScreen) {
                Screen.Home -> HomeScreen(viewModel = viewModel, onNavigate = { viewModel.navigateTo(it) })
                Screen.Seva -> SevaScreen(viewModel = viewModel)
                Screen.Timings -> TimingsScreen(viewModel = viewModel)
                Screen.Donation -> DonationScreen(viewModel = viewModel)
                Screen.Gallery -> GalleryScreen(viewModel = viewModel)
                Screen.Contact -> ContactScreen(viewModel = viewModel)
                Screen.Admin -> AdminScreen(viewModel = viewModel)
            }

            // WhatsApp Inquiry Dialog matching User Screenshot exactly
            WhatsAppInquiryDialog(
                isOpen = isWhatsAppDialogOpen,
                initialMessage = whatsAppPrefillMessage,
                onDismiss = { viewModel.closeWhatsAppDialog() },
                onSendToWhatsApp = { devoteeName, mobileNumber, messageText ->
                    viewModel.submitWhatsAppEnquiryAndLaunch(
                        activity,
                        devoteeName,
                        mobileNumber,
                        messageText
                    )
                }
            )

            // Nandi AI Assistant Modal Dialog
            NandiAiDialog(
                isOpen = isNandiOpen,
                messages = chatMessages,
                isAiTyping = isAiTyping,
                onClose = { viewModel.closeNandi() },
                onSendMessage = { viewModel.sendNandiMessage(it) },
                onWhatsAppClick = { viewModel.openWhatsAppDialog() }
            )

            // Devotee Supabase Sign Up & Login Dialog
            DevoteeAuthDialog(
                isOpen = isDevoteeAuthModalOpen,
                isLoggedIn = isDevoteeLoggedIn,
                devoteeName = currentDevoteeName,
                devoteeMobile = currentDevoteeMobile,
                devoteeGotra = currentDevoteeGotra,
                onDismiss = { viewModel.closeDevoteeAuthModal() },
                onRegister = { name, mobile, email, password, gotra ->
                    viewModel.registerDevotee(name, mobile, email, password, gotra, activity)
                },
                onLogin = { identifier, nameIfNew ->
                    viewModel.loginDevotee(identifier, nameIfNew, activity)
                },
                onLogout = {
                    viewModel.logoutDevotee()
                }
            )
        }
    }
}
