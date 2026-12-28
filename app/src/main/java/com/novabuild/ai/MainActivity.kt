package com.novabuild.ai

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import com.novabuild.ai.ui.theme.NovaBuildAITheme
import com.novabuild.ai.viewmodel.NovaBuildViewModel

class MainActivity : ComponentActivity() {
    private val viewModel: NovaBuildViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            NovaBuildAITheme {
                NovaBuildApp(viewModel = viewModel)
            }
        }
    }
}
