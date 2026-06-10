package com.example.guru.ui.login

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.ClickableText
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.text.SpanStyle
import android.widget.Toast
import androidx.compose.ui.platform.LocalContext

@Composable
fun TelaLogin(
    onGoToRegister: () -> Unit,
    onLoginSuccess: () -> Unit  // ← ADICIONE ESTE PARÂMETRO
) {
    var email by remember { mutableStateOf("") }
    var senha by remember { mutableStateOf("") }
    val context = LocalContext.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5FBF9))
    ) {
        // 🔝 TOPO VERDE
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(260.dp)
                .background(
                    Color(0xFF1FA79D),
                    shape = RoundedCornerShape(
                        bottomStart = 40.dp,
                        bottomEnd = 40.dp
                    )
                )
        ) {
            Text(
                text = "Login",
                color = Color.White,
                fontSize = 22.sp,
                modifier = Modifier.align(Alignment.Center)
            )
        }

        // 🧾 CARD
        Card(
            modifier = Modifier
                .align(Alignment.Center)
                .padding(horizontal = 24.dp),
            shape = RoundedCornerShape(28.dp),
            elevation = CardDefaults.cardElevation(12.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                // EMAIL
                Text("E-mail", fontWeight = FontWeight.Medium)

                TextField(
                    value = email,
                    onValueChange = { email = it },
                    placeholder = { Text("Ex: joao@email.com") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color(0xFFF1F1F1),
                        unfocusedContainerColor = Color(0xFFF1F1F1),
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent
                    )
                )

                Spacer(modifier = Modifier.height(14.dp))

                // SENHA
                Text("Senha", fontWeight = FontWeight.Medium)

                TextField(
                    value = senha,
                    onValueChange = { senha = it },
                    placeholder = { Text("Sua senha") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color(0xFFF1F1F1),
                        unfocusedContainerColor = Color(0xFFF1F1F1),
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent
                    )
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "Esqueceu a senha?",
                    fontSize = 12.sp,
                    color = Color(0xFF1FA79D),
                    modifier = Modifier.align(Alignment.End)
                )

                Spacer(modifier = Modifier.height(18.dp))

                // BOTÃO LOGIN - MODIFICADO AQUI
                Button(
                    onClick = {
                        // Validação básica (opcional)
                        if (email.isNotEmpty() && senha.isNotEmpty()) {
                            onLoginSuccess()  // ← NAVEGA PARA DASHBOARD
                        } else {
                            Toast.makeText(context, "Preencha email e senha", Toast.LENGTH_SHORT).show()
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF1FA79D)
                    )
                ) {
                    Text("Fazer login", fontSize = 16.sp)
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "Ou",
                    modifier = Modifier.align(Alignment.CenterHorizontally),
                    color = Color.Gray
                )

                Spacer(modifier = Modifier.height(14.dp))

                // GOOGLE
                Button(
                    onClick = {
                        // Login com Google - também navega direto
                        onLoginSuccess()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFE0E0E0)
                    )
                ) {
                    Text("Faça login com o Google", color = Color.Black)
                }
            }
        }

        val annotatedText = buildAnnotatedString {
            append("Ainda não tem conta? ")

            pushStringAnnotation(tag = "cadastro", annotation = "cadastro")
            withStyle(
                SpanStyle(
                    color = Color(0xFF1FA79D),
                    fontWeight = FontWeight.Medium
                )
            ) {
                append("Cadastre-se aqui!")
            }
            pop()
        }

        ClickableText(
            text = annotatedText,
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 100.dp),
            onClick = { offset ->
                annotatedText.getStringAnnotations(
                    tag = "cadastro",
                    start = offset,
                    end = offset
                ).firstOrNull()?.let {
                    onGoToRegister()
                }
            }
        )
    }
}