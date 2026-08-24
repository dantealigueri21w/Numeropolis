package pe.appmobile.numeropolis.ui.screens.perfil

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import pe.appmobile.numeropolis.ui.components.BotonGrande
import pe.appmobile.numeropolis.ui.components.BurbujaKilo
import pe.appmobile.numeropolis.ui.theme.AzulProfundo
import pe.appmobile.numeropolis.ui.theme.CremaFondo

/**
 * Primer arranque, una sola vez: elegir avatar y un apodo. Nunca el nombre real.
 *
 * Toda la pantalla hace scroll y los avatares se dibujan en filas normales
 * (no en una grilla perezosa): dentro de un contenedor desplazable, una grilla
 * de altura indefinida deja el botón de entrar fuera de la pantalla, y sin ese
 * botón no se puede empezar a jugar.
 */
@Composable
fun OnboardingScreen(onListo: (alias: String, avatarId: Int) -> Unit) {
    var avatarElegido by remember { mutableStateOf<Int?>(null) }
    var alias by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CremaFondo)
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            "Bienvenido a Numerópolis",
            style = MaterialTheme.typography.headlineMedium,
            color = AzulProfundo
        )

        BurbujaKilo(
            mensaje = "¡Hola! Soy Kilo. La ciudad necesita ayuda y tú vas a resolver sus líos."
        )

        Text(
            "Elige quién vas a ser. No hace falta tu nombre real, solo un apodo.",
            style = MaterialTheme.typography.bodyLarge,
            color = AzulProfundo
        )

        Avatares.lista.chunked(4).forEach { fila ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                fila.forEach { avatar ->
                    CirculoAvatar(
                        nombre = avatar.nombre,
                        avatarId = avatar.id,
                        color = avatar.color,
                        seleccionado = avatarElegido == avatar.id,
                        onClick = { avatarElegido = avatar.id },
                        modifier = Modifier.weight(1f)
                    )
                }
                repeat(4 - fila.size) { Box(modifier = Modifier.weight(1f)) }
            }
        }

        avatarElegido?.let { id ->
            Text(
                "Elegiste: ${Avatares.lista.first { it.id == id }.nombre}",
                style = MaterialTheme.typography.bodyMedium,
                color = AzulProfundo
            )
        }

        OutlinedTextField(
            value = alias,
            onValueChange = { if (it.length <= 16) alias = it },
            label = { Text("Tu apodo en la ciudad") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        BotonGrande(
            texto = "Entrar a Numerópolis",
            habilitado = avatarElegido != null && alias.isNotBlank(),
            onClick = { avatarElegido?.let { onListo(alias.trim(), it) } },
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun CirculoAvatar(
    nombre: String,
    avatarId: Int,
    color: Color,
    seleccionado: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        modifier = modifier
            .aspectRatio(1f)
            .semantics {
                contentDescription = if (seleccionado) "$nombre, elegido" else "Elegir $nombre"
            },
        shape = CircleShape,
        color = color,
        border = if (seleccionado) BorderStroke(4.dp, AzulProfundo) else null
    ) {
        androidx.compose.foundation.Image(
            painter = androidx.compose.ui.res.painterResource(
                pe.appmobile.numeropolis.ui.theme.Arte.avatar(avatarId)
            ),
            contentDescription = null,
            contentScale = androidx.compose.ui.layout.ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
    }
}
