package pe.appmobile.numeropolis.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import pe.appmobile.numeropolis.data.seed.SemillaInsignias
import pe.appmobile.numeropolis.domain.model.Insignia
import pe.appmobile.numeropolis.ui.theme.AmarilloArena
import pe.appmobile.numeropolis.ui.theme.Arte
import pe.appmobile.numeropolis.ui.theme.AzulProfundo
import pe.appmobile.numeropolis.ui.theme.CremaFondo
import pe.appmobile.numeropolis.ui.theme.VerdeAzulado

/**
 * Respuesta a cada intento. Nunca solo "Correcto"/"Incorrecto": siempre una
 * frase de Kilo, una explicación de por qué, y la posibilidad de reintentar
 * sin castigo. Si la jugada ganó una insignia, se anuncia aquí mismo — antes
 * se otorgaban en silencio y el niño nunca se enteraba.
 */
@Composable
fun RespuestaFeedback(
    visible: Boolean,
    esCorrecta: Boolean,
    fraseKilo: String,
    explicacionEducativa: String,
    insigniasGanadas: List<Insignia>,
    onContinuar: () -> Unit,
    onReintentar: () -> Unit,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn() + expandVertically(),
        exit = fadeOut(),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(if (esCorrecta) VerdeAzulado.copy(alpha = 0.18f) else CremaFondo)
                .padding(20.dp)
        ) {
            BurbujaKilo(mensaje = fraseKilo)

            Text(
                text = explicacionEducativa,
                modifier = Modifier.padding(top = 12.dp),
                style = MaterialTheme.typography.bodyMedium,
                color = AzulProfundo
            )

            insigniasGanadas.forEach { insignia ->
                AvisoInsignia(insignia)
            }

            BotonGrande(
                texto = if (esCorrecta) "Continuar" else "Intentar de nuevo",
                onClick = if (esCorrecta) onContinuar else onReintentar,
                modifier = Modifier.fillMaxWidth().padding(top = 16.dp)
            )
        }
    }
}

@Composable
private fun AvisoInsignia(insignia: Insignia) {
    val definicion = SemillaInsignias.insignias.firstOrNull { it.id == insignia.id } ?: return

    // Squash & stretch: la insignia "aterriza" con un rebote breve en vez de
    // aparecer ya en su tamaño final. Sección 5 del prompt maestro — da peso
    // al logro sin necesitar una animación larga.
    val escala = remember(insignia.id) { Animatable(0f) }
    LaunchedEffect(insignia.id) {
        escala.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessLow
            )
        )
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 12.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(AmarilloArena)
            .padding(16.dp)
            .semantics {
                contentDescription = "Ganaste la insignia ${definicion.nombre}: ${definicion.descripcion}"
            },
        verticalAlignment = Alignment.CenterVertically
    ) {
        androidx.compose.foundation.Image(
            painter = androidx.compose.ui.res.painterResource(Arte.insignia(insignia.id)),
            contentDescription = null,
            modifier = Modifier
                .size(64.dp)
                .graphicsLayer {
                    scaleX = escala.value
                    scaleY = escala.value
                }
        )
        Column(modifier = Modifier.padding(start = 12.dp)) {
            Text(
                "¡Nueva insignia: ${definicion.nombre}!",
                style = MaterialTheme.typography.labelLarge,
                color = AzulProfundo
            )
            Text(
                definicion.descripcion,
                style = MaterialTheme.typography.bodyMedium,
                color = AzulProfundo
            )
        }
    }
}
