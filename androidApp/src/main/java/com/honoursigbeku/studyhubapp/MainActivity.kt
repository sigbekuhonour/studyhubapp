package com.honoursigbeku.studyhubapp

import android.animation.ObjectAnimator
import android.os.Bundle
import android.view.View
import android.view.animation.DecelerateInterpolator
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.core.animation.doOnEnd
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.honoursigbeku.studyhubapp.di.AppContainer
import com.honoursigbeku.studyhubapp.domain.common.DomainError
import com.honoursigbeku.studyhubapp.navigation.StudyHubNavHost
import com.honoursigbeku.studyhubapp.presentation.app.AppEntryUiState
import com.honoursigbeku.studyhubapp.presentation.app.AppEntryViewModel
import com.honoursigbeku.studyhubapp.presentation.onboarding.OnboardingViewModel
import com.honoursigbeku.studyhubapp.ui.mapper.toUserMessage
import com.honoursigbeku.studyhubapp.ui.screen.onboarding.OnboardingScreen
import com.honoursigbeku.studyhubapp.ui.theme.StudyHubAppTheme
import com.honoursigbeku.studyhubapp.ui.theme.StudyHubTheme

class MainActivity : ComponentActivity() {

    private var activeEntryViewModelState by mutableStateOf<AppEntryViewModel?>(null)
    private var retryGeneration by mutableIntStateOf(0)

    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        retryGeneration = savedInstanceState?.getInt(KEY_RETRY_GENERATION, 0) ?: 0
        val appContainer = (application as StudyHubApplication).appContainer
        val initialEntryViewModel = obtainEntryViewModel(appContainer, generation = retryGeneration)
        activeEntryViewModelState = initialEntryViewModel

        splashScreen.setKeepOnScreenCondition {
            val entryState = activeEntryViewModelState?.uiState?.value ?: AppEntryUiState.Loading
            entryState is AppEntryUiState.Loading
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
            val entryViewModel = activeEntryViewModelState ?: initialEntryViewModel
            val entryState by entryViewModel.uiState.collectAsStateWithLifecycle()
            val themePreference by entryViewModel.themePreference.collectAsStateWithLifecycle()

            StudyHubAppTheme(themePreference = themePreference) {
                when (val currentEntryState = entryState) {
                    AppEntryUiState.Loading -> Surface(
                        modifier = Modifier.fillMaxSize(),
                        color = MaterialTheme.colorScheme.background,
                    ) {
                        Box(modifier = Modifier.fillMaxSize())
                    }

                    AppEntryUiState.NeedsOnboarding -> OnboardingEntryHost(
                        appContainer = appContainer,
                    )

                    AppEntryUiState.Ready -> StudyHubNavHost(
                        appContainer = appContainer,
                    )

                    is AppEntryUiState.Failed -> AppEntryErrorContent(
                        error = currentEntryState.error,
                        onRetryClick = {
                            retryGeneration += 1
                            activeEntryViewModelState = obtainEntryViewModel(
                                appContainer = appContainer,
                                generation = retryGeneration,
                            )
                        },
                    )
                }
            }
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putInt(KEY_RETRY_GENERATION, retryGeneration)
    }

    private fun obtainEntryViewModel(
        appContainer: AppContainer,
        generation: Int,
    ): AppEntryViewModel {
        val factory = viewModelFactory {
            initializer { appContainer.createAppEntryViewModel() }
        }
        return ViewModelProvider(this, factory)["app_entry_$generation", AppEntryViewModel::class.java]
    }

    private companion object {
        const val KEY_RETRY_GENERATION = "retry_generation"
        const val SPLASH_EXIT_FADE_DURATION_MILLIS = 220L
    }
}

@Composable
private fun OnboardingEntryHost(
    appContainer: AppContainer,
) {
    val onboardingViewModel: OnboardingViewModel = viewModel(
        factory = viewModelFactory {
            initializer { appContainer.createOnboardingViewModel() }
        },
    )
    val onboardingState by onboardingViewModel.uiState.collectAsStateWithLifecycle()

    StudyHubAppTheme(themePreference = onboardingState.themePreference) {
        OnboardingScreen(
            uiState = onboardingState,
            onSelectStep = onboardingViewModel::selectStep,
            onToggleStarterFolder = onboardingViewModel::toggleStarterFolder,
            onCustomFolderInputChange = onboardingViewModel::updateCustomFolderInput,
            onAddCustomFolder = onboardingViewModel::addCustomFolder,
            onSelectThemePreference = onboardingViewModel::selectThemePreference,
            onSkipClick = onboardingViewModel::skip,
            onCompleteClick = onboardingViewModel::completeOnboarding,
            onDismissError = onboardingViewModel::dismissError,
        )
    }
}

@Composable
private fun AppEntryErrorContent(
    error: DomainError,
    onRetryClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val dimensions = StudyHubTheme.dimensions

    Surface(
        modifier = modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(dimensions.spacingXxl),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(dimensions.spacingMd, Alignment.CenterVertically),
        ) {
            Text(
                text = stringResource(R.string.entry_error_title),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center,
            )
            Text(
                text = stringResource(R.string.entry_error_subtitle),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            Text(
                text = error.toUserMessage(),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error,
                textAlign = TextAlign.Center,
            )
            Button(
                onClick = onRetryClick,
                shape = RoundedCornerShape(dimensions.radiusMd),
                modifier = Modifier.defaultMinSize(minHeight = dimensions.minTouchTarget),
            ) {
                Text(
                    text = stringResource(R.string.common_retry),
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        }
    }
}
