package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.example.ui.ParthApp
import com.example.ui.ParthViewModel
import com.example.ui.theme.ParthTheme

class MainActivity : ComponentActivity() {

    private val viewModel: ParthViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ParthTheme {
                ParthApp(viewModel = viewModel)
            }
        }
    }

    override fun onStop() {
        super.onStop()
        viewModel.stopAllPlayback()
    }
}
