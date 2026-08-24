package pe.appmobile.numeropolis.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import pe.appmobile.numeropolis.ui.theme.AzulProfundo
import pe.appmobile.numeropolis.ui.theme.CremaFondo

/** El mensaje de Kilo. Una frase corta, nunca un diálogo largo. */
@Composable
fun BurbujaKilo(mensaje: String, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(CremaFondo)
            .padding(16.dp)
            .semantics { contentDescription = "Kilo dice: $mensaje" },
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconoKilo(modifier = Modifier.size(48.dp))
        Text(
            text = mensaje,
            modifier = Modifier.padding(start = 12.dp),
            style = MaterialTheme.typography.bodyLarge,
            color = AzulProfundo
        )
    }
}
