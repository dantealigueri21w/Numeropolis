package pe.appmobile.numeropolis.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import pe.appmobile.numeropolis.data.local.entity.ProblemaEntity
import pe.appmobile.numeropolis.data.seed.FrasesKilo
import pe.appmobile.numeropolis.domain.model.Insignia
import pe.appmobile.numeropolis.ui.theme.Arte
import pe.appmobile.numeropolis.ui.theme.AzulProfundo
import pe.appmobile.numeropolis.ui.theme.CremaFondo
import pe.appmobile.numeropolis.ui.theme.VerdeAzulado

/**
 * Envoltorio común de los ocho barrios: avanza reto por reto, registra cada
 * acierto de verdad en Room, y muestra la respuesta con explicación antes de
 * dejar reintentar. Cada barrio solo aporta su propia manipulación.
 *
 * Toda la pantalla hace scroll: con objetivos táctiles de 120 dp, en un
 * teléfono chico el botón de acción quedaba fuera de la pantalla y el reto
 * era imposible de terminar.
 */
@Composable
fun PantallaBarrio(
    nombreBarrio: String,
    barrioId: String,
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
    var fraseActual by remember { mutableStateOf("") }
    var insigniasNuevas by remember { mutableStateOf<List<Insignia>>(emptyList()) }

    val alcance = rememberCoroutineScope()
    val haptica = LocalHapticFeedback.current
    val scroll = rememberScrollState()

    if (terminado || problemas.isEmpty()) {
        BarrioTerminado(nombreBarrio, barrioId, onVolver)
        return
    }

    val problemaActual = problemas[indice]
    val avance by animateFloatAsState(
        targetValue = indice.toFloat() / problemas.size,
        animationSpec = tween(400),
        label = "avance"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CremaFondo)
            .verticalScroll(scroll)
            .padding(bottom = 32.dp)
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onVolver,
                    modifier = Modifier.semantics { contentDescription = "Volver al mapa de la ciudad" }
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, tint = AzulProfundo)
                }
                Text(nombreBarrio, style = MaterialTheme.typography.headlineMedium, color = AzulProfundo)
            }
            Text(
                "Reto ${indice + 1} de ${problemas.size}",
                style = MaterialTheme.typography.bodyMedium,
                color = AzulProfundo,
                modifier = Modifier.semantics {
                    contentDescription = "Vas por el reto ${indice + 1} de ${problemas.size}"
                }
            )
            LinearProgressIndicator(
                progress = { avance },
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                color = VerdeAzulado
            )
        }

        // El escenario del barrio, con el enunciado de Kilo encima.
        Box(modifier = Modifier.fillMaxWidth().height(220.dp)) {
            Image(
                painter = painterResource(Arte.fondoDeBarrio(barrioId)),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            BurbujaKilo(
                mensaje = problemaActual.enunciado,
                pose = if (mostrarFeedback && !ultimaFueCorrecta) PoseKilo.CONFUNDIDO else PoseKilo.VUELA,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(12.dp)
            )
        }

        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
            if (!mostrarFeedback) {
                contenidoInteractivo(problemaActual) { correcto ->
                    ultimaFueCorrecta = correcto
                    if (!correcto) usoPistaEnEsteProblema = true

                    if (correcto) {
                        // Hit-stop: una pausa breve justo al acertar, antes de revelar
                        // la recompensa. Da sensación de peso al logro — sin esto, el
                        // acierto y el festejo se sienten como el mismo instante plano.
                        alcance.launch {
                            haptica.performHapticFeedback(HapticFeedbackType.LongPress)
                            kotlinx.coroutines.delay(110)
                            fraseActual = FrasesKilo.celebraciones.random()
                            mostrarFeedback = true

                            val ganadas = onRegistrarIntento(
                                problemaActual,
                                !usoPistaEnEsteProblema,
                                usoPistaEnEsteProblema
                            )
                            insigniasNuevas = ganadas.toList()
                            ganadas.forEach { onInsigniaGanada(it) }
                        }
                    } else {
                        // Al fallar, la explicación llega de inmediato: la sección 10
                        // pide pista y posibilidad de reintentar sin castigo, no un
                        // suspenso antes de decir qué pasó.
                        fraseActual = FrasesKilo.pistasError.random()
                        haptica.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        mostrarFeedback = true
                    }
                }
            }

            RespuestaFeedback(
                visible = mostrarFeedback,
                esCorrecta = ultimaFueCorrecta,
                fraseKilo = fraseActual,
                explicacionEducativa = if (ultimaFueCorrecta) {
                    fraseExplicacionCorrecta(problemaActual)
                } else {
                    fraseExplicacionError(problemaActual)
                },
                insigniasGanadas = insigniasNuevas,
                onContinuar = {
                    mostrarFeedback = false
                    usoPistaEnEsteProblema = false
                    insigniasNuevas = emptyList()
                    if (indice + 1 < problemas.size) indice++ else terminado = true
                },
                onReintentar = {
                    mostrarFeedback = false
                    insigniasNuevas = emptyList()
                }
            )
        }
    }
}

@Composable
private fun BarrioTerminado(nombreBarrio: String, barrioId: String, onVolver: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CremaFondo)
            .verticalScroll(rememberScrollState())
    ) {
        Box(modifier = Modifier.fillMaxWidth().height(260.dp)) {
            Image(
                painter = painterResource(Arte.fondoDeBarrio(barrioId)),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
        Column(
            modifier = Modifier.padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            BurbujaKilo(
                mensaje = "¡$nombreBarrio ya respira distinto! Mira el mapa, se nota.",
                pose = PoseKilo.FESTEJA
            )
            Text(
                "Terminaste todos los retos de aquí por ahora.",
                style = MaterialTheme.typography.bodyLarge,
                color = AzulProfundo
            )
            BotonGrande(texto = "Volver al mapa", onClick = onVolver, modifier = Modifier.fillMaxWidth())
        }
    }
}
