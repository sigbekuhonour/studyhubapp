package com.honoursigbeku.studyhubapp

import android.animation.ObjectAnimator
import android.os.Bundle
import android.view.View
import android.view.animation.DecelerateInterpolator
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.animation.doOnEnd
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.honoursigbeku.studyhubapp.navigation.StudyHubApp
import com.honoursigbeku.studyhubapp.presentation.app.AppEntryUiState
import com.honoursigbeku.studyhubapp.presentation.app.AppEntryViewModel
import org.koin.androidx.viewmodel.ext.android.viewModel

class MainActivity : ComponentActivity() {

    private val entryViewModel: AppEntryViewModel by viewModel()

    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        splashScreen.setKeepOnScreenCondition {
            entryViewModel.uiState.value is AppEntryUiState.Loading
        }
        splashScreen.setOnExitAnimationListener { splashScreenViewProvider ->
            ObjectAnimator.ofFloat(
                splashScreenViewProvider.view,
                View.ALPHA,
                1f,
                0f,
            ).apply {
                duration = SPLASH_EXIT_FADE_DURATION_MILLIS
                interpolator = DecelerateInterpolator()
                doOnEnd { splashScreenViewProvider.remove() }
                start()
            }
        }

        setContent {
            StudyHubApp(entryViewModel = entryViewModel)
        }
    }

    private companion object {
        const val SPLASH_EXIT_FADE_DURATION_MILLIS = 220L
    }
}
