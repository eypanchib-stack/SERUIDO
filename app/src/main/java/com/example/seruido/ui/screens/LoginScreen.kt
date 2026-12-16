package com.example.seruido.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.seruido.ui.components.LogoSeruido
import com.example.seruido.ui.components.TarjetaSeruido
import com.example.seruido.ui.theme.SeruidoColores

/** [alIniciar] devuelve un mensaje de error o null si el acceso fue correcto. */
@Composable
fun LoginScreen(alIniciar: (String, String) -> String?) {
    var usuario by remember { mutableStateOf("") }
    var clave by remember { mutableStateOf("") }
    var verClave by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    fun intentar() {
        error = alIniciar(usuario, clave)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SeruidoColores.Fondo)
            .systemBarsPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Spacer(Modifier.height(16.dp))
        LogoSeruido(tamano = 96.dp)
        Spacer(Modifier.height(12.dp))
        Text(
            "SERUIDO",
            color = SeruidoColores.Azul,
            fontSize = 32.sp,
            fontWeight = FontWeight.ExtraBold
        )
        Text("Monitoreo del ruido ambiental", color = SeruidoColores.Gris, fontSize = 14.sp)
        Spacer(Modifier.height(28.dp))

        OutlinedTextField(
            value = usuario,
            onValueChange = { usuario = it; error = null },
            label = { Text("Usuario o correo") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Email,
                imeAction = ImeAction.Next
            )
        )
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(
            value = clave,
            onValueChange = { clave = it; error = null },
            label = { Text("Contraseña") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            visualTransformation = if (verClave) VisualTransformation.None else PasswordVisualTransformation(),
            trailingIcon = {
                IconButton(onClick = { verClave = !verClave }) {
                    Icon(
                        imageVector = if (verClave) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                        contentDescription = if (verClave) "Ocultar contraseña" else "Mostrar contraseña"
                    )
                }
            },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Password,
                imeAction = ImeAction.Done
            ),
            keyboardActions = KeyboardActions(onDone = { intentar() })
        )

        error?.let {
            Spacer(Modifier.height(8.dp))
            Text(
                it,
                color = SeruidoColores.Rojo,
                fontSize = 13.sp,
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(Modifier.height(20.dp))
        Button(onClick = { intentar() }, modifier = Modifier.fillMaxWidth().height(50.dp)) {
            Text("Iniciar sesión", fontWeight = FontWeight.Bold)
        }

        Spacer(Modifier.height(24.dp))
        TarjetaSeruido {
            Text("Acceso de demostración", color = SeruidoColores.Blanco, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(6.dp))
            Text(
                "Esta versión no tiene servidor: la sesión es local y NO es autenticación real de producción.",
                color = SeruidoColores.Gris,
                fontSize = 12.sp
            )
            Spacer(Modifier.height(8.dp))
            Text(
                "Usuario: demo\nContraseña: seruido123",
                color = SeruidoColores.Azul,
                fontSize = 13.sp,
                textAlign = TextAlign.Start
            )
        }
    }
}
