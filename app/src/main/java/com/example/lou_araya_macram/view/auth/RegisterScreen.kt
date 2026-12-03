package com.example.lou_araya_macram.view.auth

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.lou_araya_macram.view.components.FieldError
import com.example.lou_araya_macram.view.LocalAppContainer
import com.example.lou_araya_macram.viewmodel.RegisterViewModel
import com.example.lou_araya_macram.view.theme.CreamBackground
import com.example.lou_araya_macram.view.theme.TerracottaPrimary
import com.example.lou_araya_macram.view.theme.TextDark
import com.example.lou_araya_macram.view.theme.TextMedium
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterScreen(
    onNavigateBack: () -> Unit,
    onNavigateToLogin: () -> Unit,
    onRegisterSuccess: () -> Unit,
    viewModel: RegisterViewModel = viewModel(
        factory = RegisterViewModel.factory(LocalAppContainer.current)
    )
) {
    val scrollState = rememberScrollState()

    LaunchedEffect(viewModel.isSuccess) {
        if (viewModel.isSuccess) {
            onRegisterSuccess()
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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .imePadding() // Ajusta el espacio con el teclado
                .padding(horizontal = 24.dp)
                .verticalScroll(scrollState),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Crear cuenta",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = TerracottaPrimary
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Únete a Lou Araya Macramé y sé parte de nuestra comunidad",
                fontSize = 14.sp,
                color = TextMedium,
                modifier = Modifier.padding(bottom = 6.dp)
            )

            OutlinedTextField(
                value = viewModel.name,
                onValueChange = {
                    viewModel.name = it
                    viewModel.nameError = null
                },
                label = { Text("Nombre completo") },
                leadingIcon = { Icon(imageVector = Icons.Default.Person, contentDescription = null, tint = TextDark) },
                isError = viewModel.nameError != null,
                supportingText = { viewModel.nameError?.let { FieldError(it) } },
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                shape = RoundedCornerShape(12.dp),
                colors = authFieldColors()
            )

            OutlinedTextField(
                value = viewModel.email,
                onValueChange = {
                    viewModel.email = it
                    viewModel.emailError = null
                },
                label = { Text("Correo electrónico") },
                leadingIcon = { Icon(imageVector = Icons.Default.Email, contentDescription = null, tint = TextDark) },
                isError = viewModel.emailError != null,
                supportingText = { viewModel.emailError?.let { FieldError(it) } },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                shape = RoundedCornerShape(12.dp),
                colors = authFieldColors()
            )

            OutlinedTextField(
                value = viewModel.phone,
                onValueChange = {
                    viewModel.phone = it
                    viewModel.phoneError = null
                },
                label = { Text("Teléfono") },
                leadingIcon = { Icon(imageVector = Icons.Default.Phone, contentDescription = null, tint = TextDark) },
                isError = viewModel.phoneError != null,
                supportingText = { viewModel.phoneError?.let { FieldError(it) } },
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                shape = RoundedCornerShape(12.dp),
                colors = authFieldColors()
            )

            OutlinedTextField(
                value = viewModel.password,
                onValueChange = {
                    viewModel.password = it
                    viewModel.passwordError = null
                    viewModel.confirmPasswordError = null
                },
                label = { Text("Contraseña") },
                leadingIcon = { Icon(imageVector = Icons.Default.Lock, contentDescription = null, tint = TextDark) },
                visualTransformation = PasswordVisualTransformation(),
                isError = viewModel.passwordError != null,
                supportingText = { viewModel.passwordError?.let { FieldError(it) } },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                shape = RoundedCornerShape(12.dp),
                colors = authFieldColors()
            )

            OutlinedTextField(
                value = viewModel.confirmPassword,
                onValueChange = {
                    viewModel.confirmPassword = it
                    viewModel.confirmPasswordError = null
                },
                label = { Text("Repetir contraseña") },
                leadingIcon = { Icon(imageVector = Icons.Default.Lock, contentDescription = null, tint = TextDark) },
                visualTransformation = PasswordVisualTransformation(),
                isError = viewModel.confirmPasswordError != null,
                supportingText = { viewModel.confirmPasswordError?.let { FieldError(it) } },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                shape = RoundedCornerShape(12.dp),
                colors = authFieldColors()
            )

            OutlinedTextField(
                value = viewModel.address,
                onValueChange = { viewModel.address = it },
                label = { Text("Dirección (opcional)") },
                leadingIcon = { Icon(imageVector = Icons.Default.LocationOn, contentDescription = null, tint = TextDark) },
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                shape = RoundedCornerShape(12.dp),
                colors = authFieldColors()
            )

            viewModel.errorMessage?.let { mensaje ->
                Text(
                    text = mensaje,
                    color = Color(0xFFC62828),
                    fontSize = 13.sp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            Button(
                onClick = { viewModel.registerUser() },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                colors = ButtonDefaults.buttonColors(containerColor = TerracottaPrimary),
                shape = RoundedCornerShape(25.dp)
            ) {
                Text("Crear cuenta", fontSize = 16.sp, color = Color.White)
            }

            Spacer(modifier = Modifier.height(20.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(bottom = 24.dp)
            ) {
                Text(
                    text = "¿Ya tienes una cuenta? ",
                    fontSize = 14.sp,
                    color = TextDark
                )
                Text(
                    text = "Inicia sesión aquí",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = TerracottaPrimary,
                    modifier = Modifier.clickable { onNavigateToLogin() }
                )
            }
        }
    }
}

@androidx.compose.ui.tooling.preview.Preview(showBackground = true, heightDp = 900)
@Composable
private fun RegisterScreenPreview() {
    com.example.lou_araya_macram.view.theme.Lou_Araya_MacraméTheme {
        RegisterScreen(
            onNavigateBack = {},
            onNavigateToLogin = {},
            onRegisterSuccess = {},
            viewModel = RegisterViewModel(com.example.lou_araya_macram.data.repository.UsuarioRepository()),
        )
    }
}