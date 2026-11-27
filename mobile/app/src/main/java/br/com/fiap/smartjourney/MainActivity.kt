package br.com.fiap.smartjourney

import android.graphics.Color
import android.os.Bundle
import androidx.activity.SystemBarStyle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import br.com.fiap.smartjourney.data.Session
import br.com.fiap.smartjourney.ui.screens.JourneyScreen
import br.com.fiap.smartjourney.ui.screens.LoginScreen
import br.com.fiap.smartjourney.ui.screens.OperatorScreen
import br.com.fiap.smartjourney.ui.theme.SmartJourneyTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Ícones claros na barra de status, porque o app é escuro
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )
        setContent {
            SmartJourneyTheme {
                Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    Box(Modifier.safeDrawingPadding()) {
                        AppNavigation()
                    }
                }
            }
        }
    }
}

@Composable
fun AppNavigation() {
    val nav = rememberNavController()

    NavHost(navController = nav, startDestination = "login") {
        composable("login") {
            // Passageiro vai para a jornada; operador, para o painel do terminal
            LoginScreen(onLoggedIn = { role ->
                val target = if (role == "OPERATOR") "operator" else "journey"
                nav.navigate(target) { popUpTo("login") { inclusive = true } }
            })
        }
        composable("journey") {
            JourneyScreen(onLogout = { logout(nav, "journey") })
        }
        composable("operator") {
            OperatorScreen(onLogout = { logout(nav, "operator") })
        }
    }
}

private fun logout(nav: NavController, from: String) {
    Session.logout()
    nav.navigate("login") { popUpTo(from) { inclusive = true } }
}
