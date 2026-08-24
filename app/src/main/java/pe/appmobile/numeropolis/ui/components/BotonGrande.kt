package pe.appmobile.numeropolis.ui.components

import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import pe.appmobile.numeropolis.ui.theme.AzulProfundo
import pe.appmobile.numeropolis.ui.theme.CremaFondo

/** Botón para acciones de juego. 120 dp de alto: el objetivo táctil principal (sección 6). */
@Composable
fun BotonGrande(
    texto: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    habilitado: Boolean = true,
    colores: ButtonColors = ButtonDefaults.buttonColors(containerColor = AzulProfundo, contentColor = CremaFondo)
) {
    Button(
        onClick = onClick,
        enabled = habilitado,
        colors = colores,
        modifier = modifier.defaultMinSize(minHeight = 120.dp)
    ) {
        Text(text = texto, style = MaterialTheme.typography.labelLarge)
    }
}
