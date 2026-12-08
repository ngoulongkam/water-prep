package com.example.water_prep

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.water_prep.reminder.NotificationHelper
import com.example.water_prep.ui.MainScreen
import com.example.water_prep.ui.MainViewModel
import com.example.water_prep.ui.theme.WaterprepTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        NotificationHelper.ensureChannel(this)
        setContent {
            WaterprepTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    MainScreen(
                        vm = viewModel<MainViewModel>(),
                        modifier = Modifier.padding(innerPadding),
                    )
                }
            }
        }
    }
}
