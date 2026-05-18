package com.example.matru_snehhealth

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModelProvider
import com.example.matru_snehhealth.ui.MaternalAppScreen
import com.example.matru_snehhealth.ui.theme.MatruSnehHealthTheme
import com.example.matru_snehhealth.viewmodel.MaternalViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        
        // Initialize MaternalViewModel in a simple and robust way without complex dependency injections
        val viewModel = ViewModelProvider(this)[MaternalViewModel::class.java]
        
        setContent {
            MatruSnehHealthTheme {
                MaternalAppScreen(viewModel = viewModel)
            }
        }
    }
}