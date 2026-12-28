package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.ViewModelProvider
import com.example.data.local.MoneyTrackerDatabase
import com.example.data.repository.RoomTransferRepository
import com.example.ui.screen.MoneyTrackerScreen
import com.example.ui.theme.MoneyTrackerTheme
import com.example.ui.viewmodel.MoneyTrackerViewModel
import com.example.ui.viewmodel.MoneyTrackerViewModelFactory

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        ReminderScheduler.scheduleDaily(this, hour = 20, minute = 0)
        
    val database = MoneyTrackerDatabase.getInstance(applicationContext)
    val repository = RoomTransferRepository(database.transferDao())
    val factory = MoneyTrackerViewModelFactory(repository)
    val viewModel = ViewModelProvider(this, factory)[MoneyTrackerViewModel::class.java]

    setContent { MoneyTrackerTheme { MoneyTrackerScreen(viewModel = viewModel) } }
  }
}
