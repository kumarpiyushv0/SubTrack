package com.example.subtrack

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.example.subtrack.data.reminders.NotificationHelper
import com.example.subtrack.ui.navigation.SubTrackApp
import com.example.subtrack.ui.viewmodel.MainViewModel
import org.koin.androidx.viewmodel.ext.android.viewModel

class MainActivity : ComponentActivity() {
    private val mainViewModel: MainViewModel by viewModel()

    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)
        splashScreen.setKeepOnScreenCondition { mainViewModel.uiState.value.isLoading }
        enableEdgeToEdge()
        val initialSubId = intent?.getStringExtra(NotificationHelper.EXTRA_SUBSCRIPTION_ID)
        setContent {
            SubTrackApp(
                initialSubscriptionId = initialSubId,
                mainViewModel = mainViewModel,
            )
        }
    }
}
