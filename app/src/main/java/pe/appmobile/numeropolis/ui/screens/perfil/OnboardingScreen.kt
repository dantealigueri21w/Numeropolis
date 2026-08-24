package pe.appmobile.numeropolis.ui.screens.perfil

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import pe.appmobile.numeropolis.ui.components.BotonGrande
import pe.appmobile.numeropolis.ui.theme.AzulProfundo
import pe.appmobile.numeropolis.ui.theme.CremaFondo

/** Primer arranque: elegir avatar y un alias. Nunca un nombre real. Una sola vez. */
@Composable
fun OnboardingScreen(onListo: (alias: String, avatarId: Int) -> Unit) {
    var avatarElegido by remember { mutableStateOf<Int?>(null) }
    var alias by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CremaFondo)
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("¡Bienvenido a Numerópolis!", style = MaterialTheme.typography.headlineMedium, color = AzulProfundo)
        Text(
            "Elige quién vas a ser en la ciudad. No hace falta tu nombre real, solo un apodo.",
            style = MaterialTheme.typography.bodyLarge,
            color = AzulProfundo
        )

        LazyVerticalGrid(
            columns = GridCells.Fixed(4),
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(Avatares.lista) { avatar ->
                CirculoAvatar(
                    color = avatar.color,
                    seleccionado = avatarElegido == avatar.id,
                    onClick = { avatarElegido = avatar.id }
                )
            }
        }

        OutlinedTextField(
            value = alias,
            onValueChange = { if (it.length <= 16) alias = it },
            label = { Text("Tu apodo en la ciudad") },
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
private fun CirculoAvatar(color: Color, seleccionado: Boolean, onClick: () -> Unit) {
    val grosorBorde = if (seleccionado) 4.dp else 0.dp
    androidx.compose.material3.Surface(
        onClick = onClick,
        modifier = Modifier
            .aspectRatio(1f)
            .semantics { contentDescription = if (seleccionado) "Avatar elegido" else "Elegir este avatar" },
        shape = CircleShape,
        color = color,
        border = if (seleccionado) androidx.compose.foundation.BorderStroke(grosorBorde, AzulProfundo) else null
    ) {}
}
