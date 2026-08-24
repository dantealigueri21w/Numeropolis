package pe.appmobile.numeropolis.ui.screens.repaso

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import pe.appmobile.numeropolis.ui.components.BurbujaKilo
import pe.appmobile.numeropolis.ui.theme.AmarilloArena
import pe.appmobile.numeropolis.ui.theme.AzulProfundo
import pe.appmobile.numeropolis.ui.theme.CremaFondo

/**
 * "Practicar otra vez": los retos que el niño falló alguna vez, agrupados por
 * barrio. Se practican con la misma mecánica donde se fallaron, no con una
 * lista de preguntas aparte. Sin diagnósticos ni etiquetas sobre el niño:
 * solo cuántos quedan por repasar y dónde.
 */
@Composable
fun RepasoScreen(
    cargarResumen: suspend () -> List<Pair<String, Int>>,
    nombreDeBarrio: (String) -> String,
    onRepasarBarrio: (String) -> Unit,
    onVolver: () -> Unit
) {
    var resumen by remember { mutableStateOf<List<Pair<String, Int>>?>(null) }
    LaunchedEffect(Unit) { resumen = cargarResumen() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CremaFondo)
            .verticalScroll(rememberScrollState())
            .padding(bottom = 32.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = 16.dp)) {
            IconButton(
                onClick = onVolver,
                modifier = Modifier.semantics { contentDescription = "Volver al mapa" }
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, tint = AzulProfundo)
            }
            Text("Practicar otra vez", style = MaterialTheme.typography.headlineMedium, color = AzulProfundo)
        }

        val datos = resumen
        when {
            datos == null -> Text(
                "Buscando qué repasar…",
                modifier = Modifier.padding(16.dp),
                color = AzulProfundo
            )

            datos.isEmpty() -> BurbujaKilo(
                mensaje = "No hay nada pendiente por repasar. ¡Vas muy bien!",
                modifier = Modifier.padding(16.dp)
            )

            else -> {
                BurbujaKilo(
                    mensaje = "Estos retos se te cruzaron la primera vez. ¿Los intentamos de nuevo?",
                    modifier = Modifier.padding(16.dp)
                )
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    datos.forEach { (barrioId, cuantos) ->
                        FilaRepaso(
                            nombre = nombreDeBarrio(barrioId),
                            cuantos = cuantos,
                            onClick = { onRepasarBarrio(barrioId) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FilaRepaso(nombre: String, cuantos: Int, onClick: () -> Unit) {
    val texto = if (cuantos == 1) "1 reto por repasar" else "$cuantos retos por repasar"
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = AmarilloArena,
        modifier = Modifier
            .fillMaxWidth()
            .semantics { contentDescription = "$nombre, $texto" }
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(20.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(nombre, style = MaterialTheme.typography.titleLarge, color = AzulProfundo)
                Text(texto, style = MaterialTheme.typography.bodyMedium, color = AzulProfundo)
            }
            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = AzulProfundo)
        }
    }
}
