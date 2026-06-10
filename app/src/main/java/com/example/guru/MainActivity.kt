package com.example.guru

import androidx.compose.material3.Text
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.guru.ui.login.TelaLogin
import com.example.guru.ui.theme.GuruTheme
import com.example.guru.ui.onboarding.TelaOnboarding
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.example.guru.home.DashboardScreen
import com.example.guru.ui.login.TelaCadastro

class MainActivity : ComponentActivity() {

    enum class Screen {
        ONBOARDING,
        LOGIN,
        CADASTRO,
        DASHBOARD
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)

        WindowInsetsControllerCompat(window, window.decorView).let { controller ->
            controller.hide(
                WindowInsetsCompat.Type.navigationBars()
            )

        enableEdgeToEdge()
        actionBar?.hide()

        setContent {
            GuruTheme {

                var currentScreen by remember { mutableStateOf(Screen.ONBOARDING) }

                when (currentScreen) {

                    Screen.ONBOARDING -> {
                        TelaOnboarding(
                            onFinish = { currentScreen = Screen.LOGIN }
                        )
                    }

                    Screen.LOGIN -> {
                        TelaLogin(
                            onGoToRegister = { currentScreen = Screen.CADASTRO },
                            onLoginSuccess = { currentScreen = Screen.DASHBOARD }
                        )
                    }

                    Screen.DASHBOARD -> {
                        DashboardScreen(
                            onLogout = { currentScreen = Screen.LOGIN }
                        )
                    }

                    Screen.CADASTRO -> {
                        TelaCadastro(
                            onLoginClick = { currentScreen = Screen.LOGIN }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!",
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    GuruTheme {
        Greeting("Android")
    }
}
    }