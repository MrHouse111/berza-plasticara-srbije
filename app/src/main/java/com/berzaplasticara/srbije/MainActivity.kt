package com.berzaplasticara.srbije

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.berzaplasticara.srbije.ui.navigation.MainScreen
import com.berzaplasticara.srbije.ui.theme.BerzaPlasticaraSrbijeTheme
import com.berzaplasticara.srbije.ui.theme.ThemeViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val themeViewModel: ThemeViewModel = viewModel()
            val userDarkThemeSetting by themeViewModel.isDarkTheme.collectAsState()
            val systemInDark = isSystemInDarkTheme()
            val useDarkTheme = userDarkThemeSetting ?: systemInDark

            BerzaPlasticaraSrbijeTheme(darkTheme = useDarkTheme) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    MainScreen(themeViewModel = themeViewModel, isDarkTheme = useDarkTheme)
                }
            }
        }
    }
}
