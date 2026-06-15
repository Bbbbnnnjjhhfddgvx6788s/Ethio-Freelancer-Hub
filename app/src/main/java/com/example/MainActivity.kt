package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import com.example.data.AppDatabase
import com.example.data.ProjectRepository
import com.example.ui.FreelancerHubViewModel
import com.example.ui.FreelancerHubViewModelFactory
import com.example.ui.screens.FreelancerHubAppContent
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Initialize Room Database and Repository
        val database = AppDatabase.getDatabase(applicationContext)
        val repository = ProjectRepository(database)
        
        // Instantiate the ViewModel using our custom Factory
        val viewModel: FreelancerHubViewModel by viewModels {
            FreelancerHubViewModelFactory(repository)
        }
        
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                Scaffold(
                    modifier = Modifier.fillMaxSize()
                ) { innerPadding ->
                    // Wrap with safe drawing insets padding if needed, but since our composites handles edge-to-edge
                    // we can pass container directly.
                    Box(modifier = Modifier.padding(innerPadding)) {
                        FreelancerHubAppContent(viewModel = viewModel)
                    }
                }
            }
        }
    }
}
