package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.example.ui.ClipSparkApp
import com.example.ui.ClipSparkViewModel
import com.example.ui.theme.ClipSparkTheme

class MainActivity : ComponentActivity() {
    private val viewModel: ClipSparkViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ClipSparkTheme {
                ClipSparkApp(viewModel = viewModel)
            }
        }
    }
}
