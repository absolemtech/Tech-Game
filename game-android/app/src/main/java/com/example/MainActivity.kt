package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.AppPreferencesManager
import com.example.ui.screens.MainDashboard
import com.example.ui.sound.SoundManager
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.GameViewModel

class MainActivity : ComponentActivity() {
  private val preferencesManager by lazy { AppPreferencesManager(applicationContext) }
  private lateinit var soundManager: SoundManager

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    soundManager = SoundManager.getInstance(applicationContext)
    setContent {
      var appPreferences by remember { mutableStateOf(preferencesManager.load()) }
      // Única puerta para que el audio se entere de cambios de preferencias.
      LaunchedEffect(appPreferences) { soundManager.applyPreferences(appPreferences) }

      MyApplicationTheme(
        textScale = appPreferences.textScale,
        fontChoice = appPreferences.fontChoice
      ) {
        val gameViewModel: GameViewModel = viewModel()
        Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
          MainDashboard(
            viewModel = gameViewModel,
            appPreferences = appPreferences,
            onUpdatePreferences = { updated ->
              appPreferences = preferencesManager.save(updated)
            },
            onResetPreferences = {
              appPreferences = preferencesManager.reset()
            },
            modifier = Modifier.padding(innerPadding)
          )
        }
      }
    }
  }

  override fun onPause() {
    super.onPause()
    soundManager.onAppBackground()
  }

  override fun onResume() {
    super.onResume()
    soundManager.onAppForeground()
  }

  override fun onDestroy() {
    super.onDestroy()
    soundManager.release()
  }
}
