package com.example.subtrack

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.example.subtrack.data.reminders.NotificationHelper
import com.example.subtrack.ui.navigation.SubTrackApp
import com.example.subtrack.ui.viewmodel.MainViewModel
import org.koin.androidx.viewmodel.ext.android.viewModel

class MainActivity : ComponentActivity() {
    private val mainViewModel: MainViewModel by viewModel()
    private var pendingDeepLinkSubscriptionId by mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)
        splashScreen.setKeepOnScreenCondition { mainViewModel.uiState.value.isLoading }
        enableEdgeToEdge()
        pendingDeepLinkSubscriptionId = intent?.getStringExtra(NotificationHelper.EXTRA_SUBSCRIPTION_ID)
        setContent {
            SubTrackApp(
                deepLinkSubscriptionId = pendingDeepLinkSubscriptionId,
                onDeepLinkConsumed = { pendingDeepLinkSubscriptionId = null },
                mainViewModel = mainViewModel,
            )
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        intent.getStringExtra(NotificationHelper.EXTRA_SUBSCRIPTION_ID)?.let { subId ->
            pendingDeepLinkSubscriptionId = subId
        }
    }
}
