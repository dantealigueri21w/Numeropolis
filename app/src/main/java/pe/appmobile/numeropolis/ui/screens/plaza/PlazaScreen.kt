package pe.appmobile.numeropolis.ui.screens.plaza

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import pe.appmobile.numeropolis.data.local.CodecParametros.decodificar
import pe.appmobile.numeropolis.data.local.CodecParametros.texto
import pe.appmobile.numeropolis.data.local.entity.ProblemaEntity
import pe.appmobile.numeropolis.domain.model.Insignia
import pe.appmobile.numeropolis.ui.components.BotonGrande
import pe.appmobile.numeropolis.ui.components.PantallaBarrio
import pe.appmobile.numeropolis.ui.theme.AzulProfundo
import pe.appmobile.numeropolis.ui.theme.NaranjaTerracota
import pe.appmobile.numeropolis.ui.theme.VerdeAzulado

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

    Column {
        Text(
            "Las baldosas siguen este patrón: ${secuencia.joinToString(", ")}, ...  ¿Cuál sigue?",
            style = MaterialTheme.typography.titleLarge,
            color = AzulProfundo
        )

        Row(modifier = Modifier.padding(vertical = 16.dp)) {
            secuencia.forEach { numero ->
                Baldosa(texto = "$numero", color = NaranjaTerracota)
            }
            Baldosa(texto = "$propuesta", color = VerdeAzulado)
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
private fun Baldosa(texto: String, color: androidx.compose.ui.graphics.Color) {
    androidx.compose.material3.Surface(
        color = color,
        modifier = Modifier.padding(4.dp)
    ) {
        Text(texto, modifier = Modifier.padding(16.dp), color = AzulProfundo, style = MaterialTheme.typography.titleLarge)
    }
}
