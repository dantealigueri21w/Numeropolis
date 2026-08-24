package pe.appmobile.numeropolis.ui.screens.feria

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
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
import pe.appmobile.numeropolis.ui.theme.CremaFondo
import pe.appmobile.numeropolis.ui.theme.NaranjaTerracota
import pe.appmobile.numeropolis.ui.theme.VerdeAzulado

/**
 * El niño PREDICE cuál saldrá más veces y recién entonces la ruleta gira de
 * verdad, tantas veces como diga el problema, registrando cada resultado.
 * Ve el conteo real subir giro a giro y lo compara con lo que había predicho:
 * el experimento es la demostración, no una pregunta con respuesta guardada.
 *
 * "Van iguales" es una tercera opción real — sin ella, los problemas de
 * ruleta equilibrada eran imposibles de resolver.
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
        barrioId = "feria",
        problemas = problemas,
        onRegistrarIntento = onRegistrarIntento,
        onVolver = onVolver,
        onInsigniaGanada = onInsigniaGanada,
        fraseExplicacionCorrecta = { p ->
            val d = decodificar(p.parametros)
            val a = d.int("cantidadA"); val b = d.int("cantidadB")
            if (a == b) "Con la misma cantidad de espacios, ninguno tiene ventaja: a la larga salen parecidos."
            else "El que tiene más espacios en la ruleta tiene más oportunidades de salir."
        },
        fraseExplicacionError = { p ->
            val d = decodificar(p.parametros)
            "Cuenta los espacios: ${d.int("cantidadA")} de ${d.texto("opcionA")} contra ${d.int("cantidadB")} de ${d.texto("opcionB")}."
        }
    ) { problema, onEnviar ->
        RuletaDePredicciones(problema, onEnviar)
    }
}

private const val EMPATE = "empate"

@Composable
private fun RuletaDePredicciones(problema: ProblemaEntity, onEnviar: (Boolean) -> Unit) {
    val d = decodificar(problema.parametros)
    val opcionA = d.texto("opcionA")
    val cantidadA = d.int("cantidadA")
    val opcionB = d.texto("opcionB")
    val cantidadB = d.int("cantidadB")
    val totalGiros = d.int("giros")
    val esperado = decodificar(problema.respuesta).texto("resultado")

    var prediccion by remember(problema.id) { mutableStateOf<String?>(null) }
    var girando by remember(problema.id) { mutableStateOf(false) }
    var salieronA by remember(problema.id) { mutableStateOf(0) }
    var salieronB by remember(problema.id) { mutableStateOf(0) }
    var girosHechos by remember(problema.id) { mutableStateOf(0) }
    val rotacion = remember(problema.id) { Animatable(0f) }
    val alcance = rememberCoroutineScope()

    Column {
        Text(
            "$cantidadA espacios de $opcionA · $cantidadB de $opcionB",
            style = MaterialTheme.typography.titleLarge,
            color = AzulProfundo
        )

        RuedaFeria(
            rotacionGrados = rotacion.value,
            espaciosA = cantidadA,
            espaciosB = cantidadB,
            modifier = Modifier
                .padding(vertical = 12.dp)
                .size(160.dp)
                .semantics { contentDescription = "Ruleta con $cantidadA espacios de $opcionA y $cantidadB de $opcionB" }
        )

        if (girosHechos > 0) {
            Text(
                "Giro $girosHechos de $totalGiros",
                style = MaterialTheme.typography.bodyMedium,
                color = AzulProfundo
            )
            ContadorResultado(opcionA, salieronA, totalGiros, NaranjaTerracota)
            ContadorResultado(opcionB, salieronB, totalGiros, VerdeAzulado)
        }

        Text(
            if (girosHechos == 0) "¿Cuál crees que saldrá más veces?" else "Tu predicción fue: ${prediccion ?: ""}",
            style = MaterialTheme.typography.bodyLarge,
            color = AzulProfundo,
            modifier = Modifier.padding(top = 12.dp)
        )

        Row(modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) {
            OpcionPrediccion(opcionA, prediccion == opcionA, !girando && girosHechos == 0, Modifier.weight(1f)) { prediccion = opcionA }
            OpcionPrediccion(opcionB, prediccion == opcionB, !girando && girosHechos == 0, Modifier.weight(1f)) { prediccion = opcionB }
        }
        OpcionPrediccion(
            "Van iguales", prediccion == EMPATE, !girando && girosHechos == 0,
            Modifier.fillMaxWidth().padding(top = 8.dp)
        ) { prediccion = EMPATE }

        BotonGrande(
            texto = when {
                girando -> "Girando…"
                girosHechos > 0 -> "Ver si acerté"
                else -> "Girar $totalGiros veces"
            },
            habilitado = prediccion != null && !girando,
            onClick = {
                if (girosHechos > 0) {
                    onEnviar(prediccion == esperado)
                } else {
                    girando = true
                    alcance.launch {
                        repeat(totalGiros) {
                            rotacion.animateTo(
                                rotacion.value + 360f + Random.nextInt(180).toFloat(),
                                animationSpec = tween(220, easing = FastOutSlowInEasing)
                            )
                            if (Random.nextInt(cantidadA + cantidadB) < cantidadA) salieronA++ else salieronB++
                            girosHechos++
                        }
                        girando = false
                    }
                }
            },
            modifier = Modifier.fillMaxWidth().padding(top = 16.dp)
        )
    }
}

@Composable
private fun ContadorResultado(nombre: String, veces: Int, total: Int, color: Color) {
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(
            "$nombre: $veces",
            style = MaterialTheme.typography.bodyLarge,
            color = AzulProfundo,
            modifier = Modifier.padding(end = 8.dp)
        )
        Box(modifier = Modifier.weight(1f).height(18.dp)) {
            Canvas(modifier = Modifier.fillMaxWidth().height(18.dp)) {
                val proporcion = if (total == 0) 0f else veces.toFloat() / total
                drawRect(color = color, size = Size(size.width * proporcion, size.height))
            }
        }
    }
}

@Composable
private fun OpcionPrediccion(
    nombre: String,
    elegido: Boolean,
    habilitado: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        enabled = habilitado,
        color = if (elegido) VerdeAzulado else AmarilloArena,
        modifier = modifier
            .padding(horizontal = 4.dp)
            .semantics { contentDescription = if (elegido) "$nombre, elegido" else "Predecir $nombre" }
    ) {
        Text(
            nombre,
            modifier = Modifier.padding(vertical = 20.dp, horizontal = 12.dp),
            color = AzulProfundo,
            style = MaterialTheme.typography.labelLarge
        )
    }
}

/** Ruleta dibujada con los sectores reales del problema, no un círculo genérico. */
@Composable
private fun RuedaFeria(rotacionGrados: Float, espaciosA: Int, espaciosB: Int, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val radio = size.minDimension / 2f
        val centro = Offset(size.width / 2f, size.height / 2f)
        val totalEspacios = espaciosA + espaciosB
        val gradosPorEspacio = 360f / totalEspacios

        rotate(degrees = rotacionGrados, pivot = centro) {
            repeat(totalEspacios) { indice ->
                drawArc(
                    color = if (indice < espaciosA) NaranjaTerracota else VerdeAzulado,
                    startAngle = indice * gradosPorEspacio - 90f,
                    sweepAngle = gradosPorEspacio,
                    useCenter = true,
                    topLeft = Offset(centro.x - radio, centro.y - radio),
                    size = Size(radio * 2, radio * 2)
                )
            }
            drawCircle(color = AzulProfundo, radius = radio, center = centro, style = Stroke(width = 5f))
        }
        drawCircle(color = CremaFondo, radius = radio * 0.18f, center = centro)
        drawCircle(color = AzulProfundo, radius = radio * 0.18f, center = centro, style = Stroke(width = 4f))
    }
}
