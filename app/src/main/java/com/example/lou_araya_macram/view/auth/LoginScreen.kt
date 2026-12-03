package com.example.lou_araya_macram.view.auth

import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.lou_araya_macram.view.LocalAppContainer
import com.example.lou_araya_macram.viewmodel.LoginViewModel
import com.example.lou_araya_macram.view.theme.CreamBackground
import com.example.lou_araya_macram.view.theme.TerracottaPrimary
import com.example.lou_araya_macram.view.theme.TextDark
import com.example.lou_araya_macram.view.theme.TextMedium


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(
    onNavigateBack: () -> Unit,
    onNavigateToRegister: () -> Unit,
    onLoginSuccess: (String, String, String) -> Unit,
    viewModel: LoginViewModel = viewModel(
        factory = LoginViewModel.factory(LocalAppContainer.current)
    )
) {
    val scrollState = rememberScrollState()

    LaunchedEffect(viewModel.isSuccess) {
        if (viewModel.isSuccess) {
            onLoginSuccess(viewModel.loggedUserName, viewModel.loggedRole, viewModel.loggedUserEmail)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("", color = TextDark) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Text("←", fontSize = 24.sp, color = TextDark)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = CreamBackground)
            )
        },
        containerColor = CreamBackground
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .imePadding()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 24.dp)
                    .verticalScroll(scrollState),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center // Centrado vertical automático
            ) {
                Text(
                    text = "Bienvenido de nuevo",
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    color = TerracottaPrimary
                )
                Text(
                    text = "Ingresa a tu cuenta para continuar",
                    fontSize = 14.sp,
                    color = TextMedium,
                    modifier = Modifier.padding(top = 4.dp, bottom = 28.dp)
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { viewModel.selectedRole = "CLIENT" },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (viewModel.selectedRole == "CLIENT") TerracottaPrimary else Color.LightGray
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Cliente", color = Color.White)
                    }

                    Button(
                        onClick = { viewModel.selectedRole = "ADMIN" },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (viewModel.selectedRole == "ADMIN") TerracottaPrimary else Color.LightGray
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Administrador", color = Color.White)
                    }
                }

                OutlinedTextField(
                    value = viewModel.email,
                    onValueChange = {
                        viewModel.email = it
                        viewModel.emailError = null
                    },
                    label = { Text("Correo electrónico") },
                    leadingIcon = { Icon(imageVector = Icons.Default.Email, contentDescription = null, tint = TextDark) },
                    isError = viewModel.emailError != null,
                    supportingText = { viewModel.emailError?.let { com.example.lou_araya_macram.view.components.FieldError(it) } },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    shape = RoundedCornerShape(12.dp),
                colors = authFieldColors()
                )

                OutlinedTextField(
                    value = viewModel.password,
                    onValueChange = { viewModel.password = it; viewModel.passwordError = null },
                    label = { Text("Contraseña") },
                    leadingIcon = { Icon(imageVector = Icons.Default.Lock, contentDescription = null, tint = TextDark) },
                    visualTransformation = PasswordVisualTransformation(),
                    isError = viewModel.passwordError != null,
                    supportingText = { viewModel.passwordError?.let { com.example.lou_araya_macram.view.components.FieldError(it) } },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    shape = RoundedCornerShape(12.dp),
                colors = authFieldColors()
                )

                Text(
                    text = "¿Olvidaste tu contraseña?",
                    fontSize = 13.sp,
                    color = TextMedium,
                    textAlign = TextAlign.End,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp, bottom = 16.dp)
                        .clickable { }
                )

                viewModel.errorMessage?.let { mensaje ->
                    Text(
                        text = mensaje,
                        color = Color(0xFFC62828),
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp),
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = { viewModel.loginUser() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = TerracottaPrimary),
                    shape = RoundedCornerShape(25.dp)
                ) {
                    Text("Iniciar sesión", fontSize = 16.sp, color = Color.White)
                }

                Spacer(modifier = Modifier.height(28.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "¿No tienes una cuenta? ", fontSize = 14.sp, color = TextDark)
                    Text(
                        text = "Regístrate aquí",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = TerracottaPrimary,
                        modifier = Modifier.clickable { onNavigateToRegister() }
                    )
                }
            }
        }
    }
}

@androidx.compose.ui.tooling.preview.Preview(showBackground = true)
@Composable
private fun LoginScreenPreview() {
    com.example.lou_araya_macram.view.theme.Lou_Araya_MacraméTheme {
        LoginScreen(
            onNavigateBack = {},
            onNavigateToRegister = {},
            onLoginSuccess = { _, _, _ -> },
            viewModel = LoginViewModel(com.example.lou_araya_macram.data.repository.UsuarioRepository()),
        )
    }
}