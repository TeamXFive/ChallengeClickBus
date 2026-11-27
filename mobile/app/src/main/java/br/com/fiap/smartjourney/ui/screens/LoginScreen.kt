package br.com.fiap.smartjourney.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.com.fiap.smartjourney.data.LoginRequest
import br.com.fiap.smartjourney.data.RetrofitClient
import br.com.fiap.smartjourney.data.Session
import br.com.fiap.smartjourney.data.errorMessage
import br.com.fiap.smartjourney.ui.components.Eyebrow
import br.com.fiap.smartjourney.ui.theme.Accent
import br.com.fiap.smartjourney.ui.theme.Muted
import kotlinx.coroutines.launch

@Composable
fun LoginScreen(onLoggedIn: (role: String) -> Unit) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    var loading by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    fun login() {
        if (email.isBlank() || password.isBlank()) {
            error = "Informe email e senha"
            return
        }
        loading = true
        error = null
        scope.launch {
            try {
                val response = RetrofitClient.api.login(LoginRequest(email.trim(), password))
                Session.token = response.token
                Session.user = response.user
                onLoggedIn(response.user.role)
            } catch (e: Exception) {
                error = errorMessage(e)
            } finally {
                loading = false
            }
        }
    }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(28.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Eyebrow("ClickBus · Challenge 2026", Accent)
        Spacer(Modifier.height(10.dp))
        Text(
            buildAnnotatedString {
                append("Smart\n")
                withStyle(SpanStyle(color = Accent)) { append("Journey") }
            },
            fontSize = 44.sp, lineHeight = 46.sp, fontWeight = FontWeight.ExtraBold
        )
        Spacer(Modifier.height(12.dp))
        Text("A jornada não termina na compra.", color = Muted, style = MaterialTheme.typography.bodyLarge)
        Spacer(Modifier.height(32.dp))

        OutlinedTextField(
            value = email, onValueChange = { email = it }, label = { Text("Email") }, singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(
            value = password, onValueChange = { password = it }, label = { Text("Senha") }, singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = { login() }),
            modifier = Modifier.fillMaxWidth()
        )
        error?.let {
            Spacer(Modifier.height(8.dp))
            Text(it, color = MaterialTheme.colorScheme.error)
        }
        Spacer(Modifier.height(20.dp))
        Button(onClick = { login() }, enabled = !loading, modifier = Modifier.fillMaxWidth().height(52.dp)) {
            if (loading) CircularProgressIndicator(Modifier.size(22.dp), strokeWidth = 2.dp)
            else Text("Entrar", fontWeight = FontWeight.Bold)
        }

        // Atalhos para a demonstração (usuários de teste do README)
        Spacer(Modifier.height(24.dp))
        Text("Contas de demonstração", color = Muted, fontSize = 12.sp)
        Row {
            AssistChip(onClick = { email = "ana@email.com"; password = "Senha@123" }, label = { Text("Passageira") })
            Spacer(Modifier.width(8.dp))
            AssistChip(onClick = { email = "operador@smartjourney.com"; password = "Senha@123" }, label = { Text("Operação do terminal") })
        }
    }
}
