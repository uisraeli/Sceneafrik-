package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.ViewModelProvider
import com.example.ui.LoanViewModel
import com.example.ui.screens.MainAppUI
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Instantiate the centralized view model
        val viewModel = ViewModelProvider(this)[LoanViewModel::class.java]

        setContent {
            MainAppUI(viewModel = viewModel)
        }
    }
}
