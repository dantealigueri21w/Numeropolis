package pe.appmobile.numeropolis.ui.screens.feria

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import kotlin.random.Random
import pe.appmobile.numeropolis.data.local.CodecParametros.decodificar
import pe.appmobile.numeropolis.data.local.CodecParametros.int
import pe.appmobile.numeropolis.data.local.CodecParametros.texto
import pe.appmobile.numeropolis.data.local.entity.ProblemaEntity
import pe.appmobile.numeropolis.domain.model.Insignia
import pe.appmobile.numeropolis.ui.components.BotonGrande
import pe.appmobile.numeropolis.ui.components.PantallaBarrio
import pe.appmobile.numeropolis.ui.theme.AmarilloArena
import pe.appmobile.numeropolis.ui.theme.AzulProfundo
import pe.appmobile.numeropolis.ui.theme.NaranjaTerracota
import pe.appmobile.numeropolis.ui.theme.VerdeAzulado

/**
 * El niño PREDICE cuál de las dos opciones es más probable, y solo entonces
 * la ruleta gira de verdad con un resultado aleatorio real. Predecir antes
 * de ver el resultado es la mecánica; no es elegir una respuesta ya sabida.
 */
@Composable
fun FeriaScreen(
    problemas: List<ProblemaEntity>,
    onRegistrarIntento: suspend (ProblemaEntity, Boolean, Boolean) -> Set<Insignia>,
    onVolver: () -> Unit,
    onInsigniaGanada: (Insignia) -> Unit
) {
    PantallaBarrio(
        nombreBarrio = "La Feria",
        problemas = problemas,
        onRegistrarIntento = onRegistrarIntento,
        onVolver = onVolver,
        onInsigniaGanada = onInsigniaGanada,
        fraseExplicacionCorrecta = { "Lo que tiene más espacios en la ruleta es lo más probable que salga." },
        fraseExplicacionError = { "Cuenta los espacios de cada opción: el que tiene más, es el más probable." }
    ) { problema, onEnviar ->
        RuletaDePredicciones(problema, onEnviar)
    }
}

@Composable
private fun RuletaDePredicciones(problema: ProblemaEntity, onEnviar: (Boolean) -> Unit) {
    val d = decodificar(problema.parametros)
    val opcionA = d.texto("opcionA")
    val cantidadA = d.int("cantidadA")
    val opcionB = d.texto("opcionB")
    val cantidadB = d.int("cantidadB")
    val esperado = decodificar(problema.respuesta).texto("resultado")

    var prediccion by remember(problema.id) { mutableStateOf<String?>(null) }
    var girando by remember(problema.id) { mutableStateOf(false) }
    var resultadoGiro by remember(problema.id) { mutableStateOf<String?>(null) }
    val rotacion = remember(problema.id) { Animatable(0f) }
    val alcance = rememberCoroutineScope()

    Column {
        Text(
            "La ruleta tiene $cantidadA espacios de $opcionA y $cantidadB de $opcionB. ¿Cuál crees que es más probable que salga?",
            style = MaterialTheme.typography.titleLarge,
            color = AzulProfundo
        )

        RuedaFeria(rotacionGrados = rotacion.value, modifier = Modifier.padding(vertical = 16.dp).size(180.dp))
        resultadoGiro?.let {
            Text("Salió: $it", style = MaterialTheme.typography.bodyLarge, color = VerdeAzulado)
        }

        Row(modifier = Modifier.fillMaxWidth()) {
            OpcionPrediccion(opcionA, prediccion == opcionA, habilitado = !girando) { prediccion = opcionA }
            OpcionPrediccion(opcionB, prediccion == opcionB, habilitado = !girando) { prediccion = opcionB }
        }

        BotonGrande(
            texto = if (girando) "Girando..." else "Predecir y girar",
            habilitado = prediccion != null && !girando,
            onClick = {
                girando = true
                alcance.launch {
                    rotacion.animateTo(360f * 4, animationSpec = tween(1200))
                    resultadoGiro = if (Random.nextInt(cantidadA + cantidadB) < cantidadA) opcionA else opcionB
                    // La prueba real de la sección 1 es "cuál es más probable", no el azar de un giro:
                    // se evalúa contra el razonamiento correcto, no contra el resultado del giro.
                    onEnviar(prediccion == esperado)
                    girando = false
                    rotacion.snapTo(0f)
                }
            },
            modifier = Modifier.fillMaxWidth().padding(top = 16.dp)
        )
    }
}

@Composable
private fun OpcionPrediccion(nombre: String, elegido: Boolean, habilitado: Boolean, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        enabled = habilitado,
        color = if (elegido) VerdeAzulado else AmarilloArena,
        modifier = Modifier
            .padding(4.dp)
            .semantics { contentDescription = "Predecir $nombre" }
    ) {
        Text(nombre, modifier = Modifier.padding(20.dp), color = AzulProfundo, style = MaterialTheme.typography.bodyLarge)
    }
}

@Composable
private fun RuedaFeria(rotacionGrados: Float, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val radio = size.minDimension / 2f
        val centro = Offset(size.width / 2f, size.height / 2f)
        rotate(degrees = rotacionGrados, pivot = centro) {
            drawCircle(color = NaranjaTerracota, radius = radio, center = centro)
            drawCircle(color = AzulProfundo, radius = radio, center = centro, style = Stroke(width = 6f))
        }
    }
}
