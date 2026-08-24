package pe.appmobile.numeropolis.ui.screens.radio

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import pe.appmobile.numeropolis.domain.model.DatoBarrio
import pe.appmobile.numeropolis.ui.components.BotonGrande
import pe.appmobile.numeropolis.ui.components.BurbujaKilo
import pe.appmobile.numeropolis.ui.theme.AzulProfundo
import pe.appmobile.numeropolis.ui.theme.CremaFondo
import pe.appmobile.numeropolis.ui.theme.NaranjaTerracota
import pe.appmobile.numeropolis.ui.theme.VerdeAzulado

/**
 * La Radio no inventa preguntas: lee de Room cuántos retos resolvió el niño
 * en cada barrio y le pide reconstruir esa barra con un contador, comparando
 * contra el dato real. Publicar solo se habilita cuando el gráfico coincide.
 */
@Composable
fun RadioScreen(
    obtenerDatos: suspend () -> List<DatoBarrio>,
    onPublicar: suspend () -> Unit,
    onVolver: () -> Unit
) {
    var datosReales by remember { mutableStateOf<List<DatoBarrio>?>(null) }
    var barrasConstruidas by remember { mutableStateOf<Map<String, Int>>(emptyMap()) }
    var publicado by remember { mutableStateOf(false) }
    val alcance = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        val datos = obtenerDatos()
        datosReales = datos
        barrasConstruidas = datos.associate { it.barrioId to 0 }
    }

    val datos = datosReales

    Column(modifier = Modifier.fillMaxSize().background(CremaFondo)) {
        IconButton(onClick = onVolver, modifier = Modifier.padding(16.dp).semantics { contentDescription = "Volver al mapa" }) {
            Icon(Icons.Default.ArrowBack, contentDescription = null, tint = AzulProfundo)
        }
        Text("La Radio Municipal", style = MaterialTheme.typography.headlineMedium, color = AzulProfundo, modifier = Modifier.padding(horizontal = 16.dp))

        if (datos == null) {
            Text("Reuniendo los datos de la ciudad...", modifier = Modifier.padding(16.dp), color = AzulProfundo)
            return@Column
        }
        if (datos.all { it.problemasResueltos == 0 }) {
            BurbujaKilo(
                mensaje = "Todavía no hay nada que contar. Resuelve retos en otros barrios y vuelve.",
                modifier = Modifier.padding(16.dp)
            )
            return@Column
        }

        BurbujaKilo(
            mensaje = "Reconstruye con los contadores cuántos retos resolviste en cada barrio. ¡Usa tu memoria!",
            modifier = Modifier.padding(16.dp)
        )

        Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
            datos.forEach { dato ->
                FilaBarra(
                    nombre = dato.barrioId,
                    valorReal = dato.problemasResueltos,
                    valorConstruido = barrasConstruidas[dato.barrioId] ?: 0,
                    revelado = publicado,
                    onCambiar = { nuevo ->
                        barrasConstruidas = barrasConstruidas.toMutableMap().apply { this[dato.barrioId] = nuevo }
                    }
                )
            }
        }

        val coincideTodo = datos.all { (barrasConstruidas[it.barrioId] ?: -1) == it.problemasResueltos }

        BotonGrande(
            texto = if (publicado) "¡Publicado!" else "Publicar gráfico de la ciudad",
            habilitado = coincideTodo && !publicado,
            onClick = {
                alcance.launch {
                    onPublicar()
                    publicado = true
                }
            },
            modifier = Modifier.fillMaxWidth().padding(16.dp)
        )
    }
}

@Composable
private fun FilaBarra(nombre: String, valorReal: Int, valorConstruido: Int, revelado: Boolean, onCambiar: (Int) -> Unit) {
    val coincide = valorConstruido == valorReal
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
        Text(nombre.replaceFirstChar { it.uppercase() }, modifier = Modifier.width(100.dp), color = AzulProfundo, style = MaterialTheme.typography.bodyMedium)

        androidx.compose.foundation.layout.Box(modifier = Modifier.weight(1f).height(28.dp)) {
            androidx.compose.foundation.Canvas(modifier = Modifier.fillMaxSize()) {
                val anchoMax = size.width
                val proporcion = (valorConstruido.coerceAtLeast(0).toFloat() / (valorReal.coerceAtLeast(1) * 2)).coerceIn(0f, 1f)
                drawRect(
                    color = if (coincide) VerdeAzulado else NaranjaTerracota,
                    size = androidx.compose.ui.geometry.Size(anchoMax * proporcion, size.height)
                )
            }
        }

        IconButton(onClick = { if (valorConstruido > 0) onCambiar(valorConstruido - 1) }, modifier = Modifier.semantics { contentDescription = "Bajar $nombre" }) {
            Icon(Icons.Default.Remove, contentDescription = null, tint = AzulProfundo)
        }
        Text("$valorConstruido", color = AzulProfundo, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.padding(top = 12.dp))
        IconButton(onClick = { onCambiar(valorConstruido + 1) }, modifier = Modifier.semantics { contentDescription = "Subir $nombre" }) {
            Icon(Icons.Default.Add, contentDescription = null, tint = AzulProfundo)
        }
    }
}
