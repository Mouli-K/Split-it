package com.mouli.splitit

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mouli.splitit.data.GoogleCredentialClient
import com.mouli.splitit.ui.screens.SplitItApp
import com.mouli.splitit.ui.theme.SplitItTheme
import com.mouli.splitit.ui.viewmodel.SplitItViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: SplitItViewModel by viewModels {
        SplitItViewModel.Factory((application as SplitItApplication).appContainer)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val uiState = viewModel.uiState.collectAsStateWithLifecycle().value
            SplitItTheme(
                themeMode = uiState.themeMode,
                uiScale = uiState.uiScale
            ) {
                SplitItApp(
                    viewModel = viewModel,
                    googleCredentialClient = GoogleCredentialClient(),
                )
            }
        }
    }
}
