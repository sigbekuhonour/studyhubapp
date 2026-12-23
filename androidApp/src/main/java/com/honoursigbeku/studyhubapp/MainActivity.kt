package com.honoursigbeku.studyhubapp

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
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.honoursigbeku.studyhubapp.di.AndroidAppContainer
import com.honoursigbeku.studyhubapp.ui.screens.smoketest.SmokeTestScreen
import com.honoursigbeku.studyhubapp.ui.screens.smoketest.SmokeTestUiState
import com.honoursigbeku.studyhubapp.ui.theme.StudyHubAppTheme
import kotlinx.coroutines.CancellationException

class MainActivity : ComponentActivity() {
    private lateinit var appContainer: AndroidAppContainer

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        installSplashScreen()
        enableEdgeToEdge()
        appContainer = AndroidAppContainer(applicationContext)

        setContent {
            StudyHubAppTheme {
                var uiState by remember { mutableStateOf<SmokeTestUiState>(SmokeTestUiState.Loading) }

                LaunchedEffect(Unit) {
                    uiState = try {
                        val result = appContainer.verifyBootstrapStatus()
                        SmokeTestUiState.Success(result)
                    } catch (cancellation: CancellationException) {
                        throw cancellation
                    } catch (exception: Exception) {
                        SmokeTestUiState.Error(exception.message ?: exception::class.simpleName.orEmpty())
                    }
                }

                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    SmokeTestScreen(
                        uiState = uiState,
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }

    override fun onDestroy() {
        if (::appContainer.isInitialized) {
            appContainer.close()
        }
        super.onDestroy()
    }
}
