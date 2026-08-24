package pe.appmobile.numeropolis.ui.screens.radio

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import pe.appmobile.numeropolis.data.local.CodecParametros.decodificar
import pe.appmobile.numeropolis.data.local.CodecParametros.int
import pe.appmobile.numeropolis.data.local.CodecParametros.texto
import pe.appmobile.numeropolis.data.local.entity.ProblemaEntity
import pe.appmobile.numeropolis.domain.engine.MotorEstadistica
import pe.appmobile.numeropolis.domain.model.DatoBarrio
import pe.appmobile.numeropolis.domain.model.Insignia
import pe.appmobile.numeropolis.ui.components.BotonGrande
import pe.appmobile.numeropolis.ui.components.PantallaBarrio
import pe.appmobile.numeropolis.ui.theme.AzulProfundo
import pe.appmobile.numeropolis.ui.theme.NaranjaTerracota
import pe.appmobile.numeropolis.ui.theme.VerdeAzulado

/**
 * El boletín de la ciudad. Ningún número está escrito a mano: cada reto se
 * valida contra lo que el niño hizo de verdad en los otros barrios, leído de
 * Room al abrir la pantalla. Reconstruye cada cifra con un contador y la barra
 * se pinta en vivo — cuando coincide con el dato real, se pone verde.
 */
@Composable
fun RadioScreen(
    problemas: List<ProblemaEntity>,
    obtenerDatos: suspend () -> List<DatoBarrio>,
    onRegistrarIntento: suspend (ProblemaEntity, Boolean, Boolean) -> Set<Insignia>,
    onVolver: () -> Unit,
    onInsigniaGanada: (Insignia) -> Unit
) {
    var datos by remember { mutableStateOf<List<DatoBarrio>?>(null) }
    LaunchedEffect(Unit) { datos = obtenerDatos() }

    val instantanea = datos
    if (instantanea == null) {
        Column(modifier = Modifier.fillMaxWidth().padding(24.dp)) {
            Text("Reuniendo los datos de la ciudad…", color = AzulProfundo)
        }
        return
    }

    // Solo los barrios donde el niño ya hizo algo: reconstruir un cero no enseña nada.
    val conProgreso = instantanea.filter { it.problemasResueltos > 0 }

    if (conProgreso.isEmpty()) {
        Column(modifier = Modifier.fillMaxWidth().padding(24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Text(
                "Todavía no hay nada que contar. Resuelve retos en otros barrios y vuelve.",
                style = MaterialTheme.typography.bodyLarge,
                color = AzulProfundo
            )
            BotonGrande(texto = "Volver al mapa", onClick = onVolver, modifier = Modifier.fillMaxWidth())
        }
        return
    }

    PantallaBarrio(
        nombreBarrio = "La Radio Municipal",
        barrioId = "radio",
        problemas = problemas,
        onRegistrarIntento = onRegistrarIntento,
        onVolver = onVolver,
        onInsigniaGanada = onInsigniaGanada,
        fraseExplicacionCorrecta = { "Ese dato salió de lo que hiciste tú: la ciudad ya tiene su boletín." },
        fraseExplicacionError = { "Piensa en cuántos retos resolviste ahí. Sube o baja la barra hasta que cuadre." }
    ) { problema, onEnviar ->
        ReconstructorDeCifra(problema, conProgreso, onEnviar)
    }
}

@Composable
private fun ReconstructorDeCifra(
    problema: ProblemaEntity,
    conProgreso: List<DatoBarrio>,
    onEnviar: (Boolean) -> Unit
) {
    val d = decodificar(problema.parametros)
    val tipo = d.texto("tipo")
    val posicion = d.int("posicion")

    // El barrio de este reto, ciclando si hay menos barrios con progreso que retos.
    val barrio = conProgreso[posicion % conProgreso.size]

    val valorReal = when (tipo) {
        "barra" -> barrio.problemasResueltos
        "total" -> MotorEstadistica.totalProblemasResueltos(conProgreso)
        "aciertos" -> conProgreso.sumOf { it.aciertosPrimerIntento }
        else -> 0
    }

    val etiqueta = when (tipo) {
        "barra" -> nombreBonito(barrio.barrioId)
        "total" -> "Toda la ciudad"
        else -> "Acertados a la primera"
    }

    var propuesta by remember(problema.id) { mutableStateOf(0) }
    val coincide = propuesta == valorReal
    val maximoBarra = (valorReal * 2).coerceAtLeast(6)

    Column {
        Text(etiqueta, style = MaterialTheme.typography.titleLarge, color = AzulProfundo)

        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(modifier = Modifier.weight(1f).height(34.dp)) {
                Canvas(modifier = Modifier.fillMaxWidth().height(34.dp)) {
                    val proporcion = (propuesta.toFloat() / maximoBarra).coerceIn(0f, 1f)
                    drawRect(
                        color = if (coincide) VerdeAzulado else NaranjaTerracota,
                        size = Size(size.width * proporcion, size.height)
                    )
                }
            }
            Text(
                "$propuesta",
                style = MaterialTheme.typography.headlineMedium,
                color = if (coincide) VerdeAzulado else AzulProfundo,
                modifier = Modifier.padding(start = 12.dp)
            )
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
            IconButton(
                onClick = { if (propuesta > 0) propuesta-- },
                modifier = Modifier.semantics { contentDescription = "Bajar la cifra de $etiqueta" }
            ) { Icon(Icons.Default.Remove, contentDescription = null, tint = AzulProfundo) }

            IconButton(
                onClick = { propuesta++ },
                modifier = Modifier.semantics { contentDescription = "Subir la cifra de $etiqueta" }
            ) { Icon(Icons.Default.Add, contentDescription = null, tint = AzulProfundo) }
        }

        BotonGrande(
            texto = "Publicar esta cifra",
            onClick = { onEnviar(coincide) },
            modifier = Modifier.fillMaxWidth().padding(top = 16.dp)
        )
    }
}

private fun nombreBonito(barrioId: String): String = when (barrioId) {
    "mercado" -> "El Mercado"
    "panaderia" -> "La Panadería"
    "obra" -> "La Obra"
    "paradero" -> "El Paradero"
    "feria" -> "La Feria"
    "almacen" -> "El Almacén"
    "plaza" -> "La Plaza"
    else -> barrioId
}
