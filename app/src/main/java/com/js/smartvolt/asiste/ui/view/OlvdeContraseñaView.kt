package com.js.smartvolt.asiste.ui.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.js.smartvolt.asiste.ui.theme.Amarillo
import com.js.smartvolt.asiste.ui.theme.AmbarClaro
import com.js.smartvolt.asiste.ui.theme.FondoAbajo
import com.js.smartvolt.asiste.ui.theme.FondoArriba
import com.js.smartvolt.asiste.ui.theme.FondoClaroArriba
import com.js.smartvolt.asiste.ui.theme.FondoClaroAbajo
import com.js.smartvolt.asiste.ui.theme.TextoClaro
import com.js.smartvolt.asiste.ui.theme.TextoOscuro
import com.js.smartvolt.asiste.ui.theme.TextoGris
import com.js.smartvolt.asiste.ui.theme.TextoOscuroGris

@Composable
fun OlvideContrasenaView(onVolver: () -> Unit = {}) {
    val dark = isSystemInDarkTheme()
    val fondoArriba = if (dark) FondoArriba else FondoClaroArriba
    val fondoAbajo = if (dark) FondoAbajo else FondoClaroAbajo
    val textoClaro = if (dark) TextoClaro else TextoOscuro
    val textoGris = if (dark) TextoGris else TextoOscuroGris
    val amarillo = if (dark) Amarillo else AmbarClaro

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(fondoArriba, fondoAbajo)))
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
            text = "Contraseña olvidada",
            color = textoClaro,
            fontSize = 24.sp,
            fontWeight = FontWeight.ExtraBold
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "En esta versión local no existe recuperación automática de contraseñas. " +
                    "Si todavía tienes acceso, cámbiala desde Configuración > Seguridad. " +
                    "Si no, contacta al responsable del sistema para que verifique tu identidad.",
            color = textoGris,
            fontSize = 14.sp,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(32.dp))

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
                text = "VOLVER AL INICIO DE SESIÓN",
                fontSize = 16.sp,
                fontWeight = FontWeight.ExtraBold
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun OlvideContrasenaViewPreview() {
    OlvideContrasenaView()
}
