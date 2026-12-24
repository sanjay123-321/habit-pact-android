package com.habitpact.android

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.rememberNavController
import com.habitpact.android.ui.navigation.AppNavHost
import com.habitpact.android.ui.navigation.Routes
import com.habitpact.android.ui.theme.HabitPactTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val container = (application as HabitPactApp).container

        setContent {
            HabitPactTheme {
                Surface(Modifier.fillMaxSize()) {
                    // Decide the first screen once, from the saved session.
                    var startDestination by remember { mutableStateOf<String?>(null) }
                    LaunchedEffect(Unit) {
                        startDestination = if (container.tokenStore.load() != null) Routes.HOME else Routes.LOGIN
                    }
                    val session by container.authRepository.session.collectAsStateWithLifecycle(initialValue = null)

                    val start = startDestination
                    if (start == null) {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
                    } else {
                        AppNavHost(
                            navController = rememberNavController(),
                            container = container,
                            startDestination = start,
                            username = session?.username.orEmpty(),
                        )
                    }
                }
            }
        }
    }
}
