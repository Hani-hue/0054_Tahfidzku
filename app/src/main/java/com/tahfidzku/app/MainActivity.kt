package com.tahfidzku.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import com.tahfidzku.app.ui.navigation.TahfidzkuNavHost
import com.tahfidzku.app.ui.theme.TahfidzkuTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val app = application as TahfidzkuApp
        setContent {
            val isDarkMode by app.container.tokenDataStore.isDarkModeFlow.collectAsState(initial = false)
            TahfidzkuTheme(darkTheme = isDarkMode) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    TahfidzkuNavHost()
                }
            }
        }
    }
}
