package pe.appmobile.numeropolis.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import pe.appmobile.numeropolis.data.local.entity.ProblemaEntity
import pe.appmobile.numeropolis.domain.model.Insignia
import pe.appmobile.numeropolis.ui.theme.AzulProfundo
import pe.appmobile.numeropolis.ui.theme.CremaFondo
import pe.appmobile.numeropolis.ui.theme.VerdeAzulado

/**
 * Envoltorio común de los 8 barrios: avanza problema por problema, registra
 * cada intento de verdad en Room, y muestra la retroalimentación con pista
 * antes de dejar reintentar. Cada barrio solo aporta su propia manipulación.
 */
@Composable
fun PantallaBarrio(
    nombreBarrio: String,
    problemas: List<ProblemaEntity>,
    onRegistrarIntento: suspend (ProblemaEntity, Boolean, Boolean) -> Set<Insignia>,
    onVolver: () -> Unit,
    onInsigniaGanada: (Insignia) -> Unit,
    fraseExplicacionCorrecta: (ProblemaEntity) -> String,
    fraseExplicacionError: (ProblemaEntity) -> String,
    contenidoInteractivo: @Composable (problema: ProblemaEntity, onEnviar: (Boolean) -> Unit) -> Unit
) {
    var indice by remember { mutableStateOf(0) }
    var mostrarFeedback by remember { mutableStateOf(false) }
    var ultimaFueCorrecta by remember { mutableStateOf(false) }
    var usoPistaEnEsteProblema by remember { mutableStateOf(false) }
    var terminado by remember { mutableStateOf(false) }
    val alcance = rememberCoroutineScope()

    if (terminado || problemas.isEmpty()) {
        Column(
            modifier = Modifier.fillMaxSize().background(CremaFondo).padding(24.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Text("¡Terminaste $nombreBarrio por ahora!", style = MaterialTheme.typography.headlineMedium, color = AzulProfundo)
            BotonGrande(texto = "Volver al mapa", onClick = onVolver, modifier = Modifier.fillMaxWidth().padding(top = 16.dp))
        }
        return
    }

    val problemaActual = problemas[indice]

    Column(modifier = Modifier.fillMaxSize().background(CremaFondo)) {
        Column(modifier = Modifier.padding(16.dp)) {
            IconButton(onClick = onVolver, modifier = Modifier.semantics { contentDescription = "Volver al mapa de la ciudad" }) {
                Icon(Icons.Default.ArrowBack, contentDescription = null, tint = AzulProfundo)
            }
            Text(nombreBarrio, style = MaterialTheme.typography.headlineMedium, color = AzulProfundo)
            LinearProgressIndicator(
                progress = { (indice.toFloat()) / problemas.size },
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                color = VerdeAzulado
            )
        }

        BurbujaKilo(mensaje = problemaActual.enunciado, modifier = Modifier.padding(horizontal = 16.dp))

        Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
            if (!mostrarFeedback) {
                contenidoInteractivo(problemaActual) { correcto ->
                    ultimaFueCorrecta = correcto
                    if (!correcto) usoPistaEnEsteProblema = true
                    mostrarFeedback = true

                    if (correcto) {
                        alcance.launch {
                            val ganadas = onRegistrarIntento(problemaActual, !usoPistaEnEsteProblema, usoPistaEnEsteProblema)
                            ganadas.forEach { onInsigniaGanada(it) }
                        }
                    }
                }
            }

            RespuestaFeedback(
                visible = mostrarFeedback,
                esCorrecta = ultimaFueCorrecta,
                fraseKilo = if (ultimaFueCorrecta) "¡Eso es! El barrio ya respira distinto." else "Casi. Fíjate bien antes de volver a intentar.",
                explicacionEducativa = if (ultimaFueCorrecta) fraseExplicacionCorrecta(problemaActual) else fraseExplicacionError(problemaActual),
                onContinuar = {
                    mostrarFeedback = false
                    usoPistaEnEsteProblema = false
                    if (indice + 1 < problemas.size) indice++ else terminado = true
                },
                onReintentar = { mostrarFeedback = false }
            )
        }
    }
}
