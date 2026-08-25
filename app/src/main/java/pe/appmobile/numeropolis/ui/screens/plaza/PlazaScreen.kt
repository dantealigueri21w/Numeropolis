package pe.appmobile.numeropolis.ui.screens.plaza

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.IconButton
import androidx.compose.material3.Icon
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import pe.appmobile.numeropolis.data.local.CodecParametros.decodificar
import pe.appmobile.numeropolis.data.local.CodecParametros.texto
import pe.appmobile.numeropolis.data.local.entity.ProblemaEntity
import pe.appmobile.numeropolis.domain.model.Insignia
import pe.appmobile.numeropolis.ui.components.BotonGrande
import pe.appmobile.numeropolis.ui.components.PantallaBarrio
import pe.appmobile.numeropolis.ui.theme.Arte
import pe.appmobile.numeropolis.ui.theme.AzulProfundo
import pe.appmobile.numeropolis.ui.theme.CremaFondo

/** El niño mueve un contador hasta colocar la baldosa que continúa el patrón. */
@Composable
fun PlazaScreen(
    problemas: List<ProblemaEntity>,
    onRegistrarIntento: suspend (ProblemaEntity, Boolean, Boolean) -> Set<Insignia>,
    onVolver: () -> Unit,
    onInsigniaGanada: (Insignia) -> Unit
) {
    PantallaBarrio(
        nombreBarrio = "La Plaza",
        barrioId = "plaza",
        problemas = problemas,
        onRegistrarIntento = onRegistrarIntento,
        onVolver = onVolver,
        onInsigniaGanada = onInsigniaGanada,
        fraseExplicacionCorrecta = { "Busca cuánto sube o baja cada baldosa respecto a la anterior, y sigue esa misma diferencia." },
        fraseExplicacionError = { "Resta dos baldosas seguidas para encontrar la diferencia, y repítela." }
    ) { problema, onEnviar ->
        ConstructorDePatron(problema, onEnviar)
    }
}

@Composable
private fun ConstructorDePatron(problema: ProblemaEntity, onEnviar: (Boolean) -> Unit) {
    val secuencia = decodificar(problema.parametros).texto("secuencia").split(",").map { it.trim().toInt() }
    val esperado = decodificar(problema.respuesta).texto("resultado").toInt()

    var propuesta by remember(problema.id) { mutableStateOf(secuencia.last()) }
    val painterPatron = painterResource(Arte.objetoBaldosaPatron)
    val painterRespuesta = painterResource(Arte.objetoBaldosaRespuesta)

    Column {
        Text(
            "Las baldosas siguen este patrón: ${secuencia.joinToString(", ")}, ...  ¿Cuál sigue?",
            style = MaterialTheme.typography.titleLarge,
            color = AzulProfundo
        )

        Row(modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp)) {
            secuencia.forEach { numero ->
                Baldosa(
                    texto = "$numero",
                    painter = painterPatron,
                    colorTexto = AzulProfundo,
                    modifier = Modifier.weight(1f)
                )
            }
            Baldosa(
                texto = "$propuesta",
                painter = painterRespuesta,
                colorTexto = CremaFondo,
                modifier = Modifier.weight(1f)
            )
        }

        Row {
            IconButton(onClick = { propuesta-- }, modifier = Modifier.semantics { contentDescription = "Bajar el número de la baldosa" }) {
                Icon(Icons.Default.Remove, contentDescription = null, tint = AzulProfundo)
            }
            IconButton(onClick = { propuesta++ }, modifier = Modifier.semantics { contentDescription = "Subir el número de la baldosa" }) {
                Icon(Icons.Default.Add, contentDescription = null, tint = AzulProfundo)
            }
        }

        BotonGrande(
            texto = "Colocar esta baldosa",
            onClick = { onEnviar(propuesta == esperado) },
            modifier = Modifier.fillMaxWidth().padding(top = 16.dp)
        )
    }
}

@Composable
private fun Baldosa(texto: String, painter: Painter, colorTexto: Color, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.aspectRatio(1f).padding(4.dp),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painter,
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = Modifier.fillMaxSize()
        )
        Text(texto, color = colorTexto, style = MaterialTheme.typography.titleLarge, maxLines = 1)
    }
}
