package com.js.smartvolt.asiste.ui.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.js.smartvolt.asiste.security.LoginAttemptStore
import com.js.smartvolt.asiste.session.BiometricSessionManager
import com.js.smartvolt.asiste.session.LoginPreferences
import com.js.smartvolt.asiste.ui.theme.Amarillo
import com.js.smartvolt.asiste.ui.theme.AmbarClaro
import com.js.smartvolt.asiste.ui.theme.FondoAbajo
import com.js.smartvolt.asiste.ui.theme.FondoArriba
import com.js.smartvolt.asiste.ui.theme.FondoClaroAbajo
import com.js.smartvolt.asiste.ui.theme.FondoClaroArriba
import com.js.smartvolt.asiste.ui.theme.Naranja
import com.js.smartvolt.asiste.ui.theme.TextoClaro
import com.js.smartvolt.asiste.ui.theme.TextoGris
import com.js.smartvolt.asiste.ui.theme.TextoOscuro
import com.js.smartvolt.asiste.ui.theme.TextoOscuroGris
import com.js.smartvolt.asiste.viewmodel.OlvideEstado

@Composable
fun OlvideContrasenaView(
    onVolver: () -> Unit = {},
    estado: OlvideEstado = OlvideEstado.Idle,
    onBuscar: (String) -> Unit = {},
    onRestablecer: (respuesta: String, nueva: String, confirmar: String) -> Unit = { _, _, _ -> }
) {
    val context = LocalContext.current
    val dark = isSystemInDarkTheme()
    val fondoArriba = if (dark) FondoArriba else FondoClaroArriba
    val fondoAbajo = if (dark) FondoAbajo else FondoClaroAbajo
    val textoClaro = if (dark) TextoClaro else TextoOscuro
    val textoGris = if (dark) TextoGris else TextoOscuroGris
    val amarillo = if (dark) Amarillo else AmbarClaro

    LaunchedEffect(estado) {
        if (estado is OlvideEstado.Listo) {
            // Una recuperación invalida cualquier acceso rápido guardado y
            // libera el bloqueo por intentos fallidos de login.
            BiometricSessionManager.limpiar(context)
            LoginAttemptStore.limpiar(context, estado.correo)
        }
    }

    val correoRecordado = remember { LoginPreferences.correoRecordado(context).orEmpty() }
    var correo by remember(correoRecordado) { mutableStateOf(correoRecordado) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(fondoArriba, fondoAbajo)))
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(modifier = Modifier.fillMaxWidth()) {
            IconButton(onClick = onVolver) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Volver",
                    tint = textoClaro
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Recuperar contraseña",
            color = textoClaro,
            fontSize = 24.sp,
            fontWeight = FontWeight.ExtraBold
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Responde tu pregunta de seguridad para crear una nueva contraseña.",
            color = textoGris,
            fontSize = 14.sp,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(28.dp))

        when (estado) {
            is OlvideEstado.Listo -> {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.Transparent)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                color = Color(0xFF1B5E20).copy(alpha = if (dark) 0.25f else 0.10f),
                                shape = RoundedCornerShape(18.dp)
                            )
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = Color(0xFF2E7D32),
                            modifier = Modifier.height(52.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = estado.mensaje,
                            color = textoClaro,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = onVolver,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = amarillo,
                        contentColor = Color(0xFF111111)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                ) {
                    Text(
                        text = "VOLVER A INICIAR SESIÓN",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }

            is OlvideEstado.Pregunta -> {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color.White.copy(alpha = if (dark) 0.05f else 0.65f)
                    )
                ) {
                    Column(Modifier.padding(18.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Security,
                                contentDescription = null,
                                tint = amarillo
                            )
                            Spacer(modifier = Modifier.height(0.dp))
                            Text(
                                text = "  ${estado.correo}",
                                color = textoClaro,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = estado.pregunta,
                            color = textoClaro,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                var respuesta by remember(estado.correo) { mutableStateOf("") }
                var nueva by remember(estado.correo) { mutableStateOf("") }
                var confirmar by remember(estado.correo) { mutableStateOf("") }

                OutlinedTextField(
                    value = respuesta,
                    onValueChange = { respuesta = it },
                    label = { Text("Respuesta de seguridad") },
                    singleLine = true,
                    enabled = !estado.guardando,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = nueva,
                    onValueChange = { nueva = it },
                    label = { Text("Nueva contraseña") },
                    singleLine = true,
                    enabled = !estado.guardando,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    supportingText = { Text("Mínimo 8 caracteres") },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = confirmar,
                    onValueChange = { confirmar = it },
                    label = { Text("Confirmar nueva contraseña") },
                    singleLine = true,
                    enabled = !estado.guardando,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                estado.error?.let {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = it,
                        color = Naranja,
                        fontSize = 12.sp,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                Button(
                    onClick = { onRestablecer(respuesta, nueva, confirmar) },
                    enabled = !estado.guardando,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = amarillo,
                        contentColor = Color(0xFF111111)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                ) {
                    if (estado.guardando) {
                        CircularProgressIndicator(
                            modifier = Modifier.height(22.dp),
                            strokeWidth = 2.dp,
                            color = Color(0xFF111111)
                        )
                    } else {
                        Text(
                            text = "RESTABLECER CONTRASEÑA",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }

                TextButton(
                    onClick = onVolver,
                    enabled = !estado.guardando,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Volver al inicio de sesión", color = textoGris)
                }
            }

            else -> {
                OutlinedTextField(
                    value = correo,
                    onValueChange = { correo = it },
                    label = { Text("Correo electrónico") },
                    singleLine = true,
                    enabled = estado !is OlvideEstado.Cargando,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                if (estado is OlvideEstado.Error) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = estado.mensaje,
                        color = Naranja,
                        fontSize = 12.sp,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = { onBuscar(correo) },
                    enabled = estado !is OlvideEstado.Cargando,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = amarillo,
                        contentColor = Color(0xFF111111)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                ) {
                    if (estado is OlvideEstado.Cargando) {
                        CircularProgressIndicator(
                            modifier = Modifier.height(22.dp),
                            strokeWidth = 2.dp,
                            color = Color(0xFF111111)
                        )
                    } else {
                        Text(
                            text = "BUSCAR MI CUENTA",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Si no configuraste una pregunta de seguridad, pide al " +
                            "administrador que restablezca tu contraseña.",
                    color = textoGris,
                    fontSize = 12.sp,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun OlvideContrasenaViewPreview() {
    OlvideContrasenaView()
}
