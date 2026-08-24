package pe.appmobile.numeropolis.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import pe.appmobile.numeropolis.ui.theme.AzulProfundo
import pe.appmobile.numeropolis.ui.theme.CremaFondo
import pe.appmobile.numeropolis.ui.theme.VerdeAzulado

/**
 * Respuesta a cada intento. Nunca solo "Correcto"/"Incorrecto": siempre una
 * frase de Kilo (pista o celebración) y, si falló, la posibilidad de reintentar
 * sin castigo. Sección 5 y 10 del prompt maestro.
 */
@Composable
fun RespuestaFeedback(
    visible: Boolean,
    esCorrecta: Boolean,
    fraseKilo: String,
    explicacionEducativa: String,
    onContinuar: () -> Unit,
    onReintentar: () -> Unit,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(visible = visible, enter = fadeIn(), exit = fadeOut(), modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(if (esCorrecta) VerdeAzulado.copy(alpha = 0.15f) else CremaFondo)
                .padding(20.dp)
        ) {
            BurbujaKilo(mensaje = fraseKilo)
            Text(
                text = explicacionEducativa,
                modifier = Modifier.padding(top = 12.dp),
                style = MaterialTheme.typography.bodyMedium,
                color = AzulProfundo
            )
            BotonGrande(
                texto = if (esCorrecta) "Continuar" else "Intentar de nuevo",
                onClick = if (esCorrecta) onContinuar else onReintentar,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp)
            )
        }
    }
}
