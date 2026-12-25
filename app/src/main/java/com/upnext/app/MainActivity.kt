package com.upnext.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.upnext.app.ui.UpNextApp
import com.upnext.app.ui.theme.UpNextTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val vm: SchoolViewModel = viewModel()
            val profile by vm.profile.collectAsStateWithLifecycle()
            UpNextTheme(dark = profile.darkMode) {
                UpNextApp(vm = vm)
            }
        }
    }
}
