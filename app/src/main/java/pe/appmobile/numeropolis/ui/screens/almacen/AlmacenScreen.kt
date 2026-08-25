package pe.appmobile.numeropolis.ui.screens.almacen

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import pe.appmobile.numeropolis.data.local.CodecParametros.decodificar
import pe.appmobile.numeropolis.data.local.CodecParametros.int
import pe.appmobile.numeropolis.data.local.entity.ProblemaEntity
import pe.appmobile.numeropolis.domain.model.Insignia
import pe.appmobile.numeropolis.ui.components.BotonGrande
import pe.appmobile.numeropolis.ui.components.PantallaBarrio
import pe.appmobile.numeropolis.ui.theme.Arte
import pe.appmobile.numeropolis.ui.theme.AzulProfundo
import pe.appmobile.numeropolis.ui.theme.VerdeAzulado

/** El niño toca cajas una por una para asignarlas a un camión, y ve el reparto crecer en vivo. */
@Composable
fun AlmacenScreen(
    problemas: List<ProblemaEntity>,
    onRegistrarIntento: suspend (ProblemaEntity, Boolean, Boolean) -> Set<Insignia>,
    onVolver: () -> Unit,
    onInsigniaGanada: (Insignia) -> Unit
) {
    PantallaBarrio(
        nombreBarrio = "El Almacén",
        barrioId = "almacen",
        problemas = problemas,
        onRegistrarIntento = onRegistrarIntento,
        onVolver = onVolver,
        onInsigniaGanada = onInsigniaGanada,
        fraseExplicacionCorrecta = { "Repartir en partes iguales es dividir el total entre los grupos." },
        fraseExplicacionError = { "Reparte una caja a la vez, por turnos, hasta que todas tengan la misma cantidad." }
    ) { problema, onEnviar ->
        ConstructorDeReparto(problema, onEnviar)
    }
}

@Composable
private fun ConstructorDeReparto(problema: ProblemaEntity, onEnviar: (Boolean) -> Unit) {
    val d = decodificar(problema.parametros)
    val total = d.int("total")
    val grupos = d.int("grupos")
    val esperado = decodificar(problema.respuesta).int("resultado")

    var cajasAsignadas by remember(problema.id) { mutableStateOf(IntArray(grupos)) }
    var siguienteCamion by remember(problema.id) { mutableStateOf(0) }
    val totalAsignado = cajasAsignadas.sum()
    val painterCaja = painterResource(Arte.objetoCaja)

    Column {
        Text(
            "Hay $total cajas y $grupos camiones. Toca las cajas para repartirlas en partes iguales.",
            style = MaterialTheme.typography.titleLarge,
            color = AzulProfundo
        )

        Row(modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp)) {
            cajasAsignadas.forEachIndexed { indice, cantidad ->
                Column(modifier = Modifier.weight(1f).padding(4.dp)) {
                    Text("Camión ${indice + 1}", style = MaterialTheme.typography.bodyMedium, color = AzulProfundo)
                    Text("$cantidad", style = MaterialTheme.typography.headlineMedium, color = VerdeAzulado)
                }
            }
        }

        Text("Cajas por repartir: ${total - totalAsignado}", style = MaterialTheme.typography.bodyLarge, color = AzulProfundo)

        // Grilla no perezosa: PantallaBarrio ya hace scroll vertical, y anidar
        // un LazyVerticalGrid dentro de otro contenedor con scroll en el mismo
        // eje revienta la app apenas se mide la pantalla. Máximo 42 cajas en
        // el contenido sembrado, un rango chunked no necesita lazy loading.
        (0 until (total - totalAsignado)).chunked(6).forEach { fila ->
            Row(modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp)) {
                fila.forEach { _ ->
                    Surface(
                        onClick = {
                            val nuevas = cajasAsignadas.copyOf()
                            nuevas[siguienteCamion] = nuevas[siguienteCamion] + 1
                            cajasAsignadas = nuevas
                            siguienteCamion = (siguienteCamion + 1) % grupos
                        },
                        color = Color.Transparent,
                        modifier = Modifier.weight(1f).aspectRatio(1f).semantics { contentDescription = "Caja: enviar al camión ${siguienteCamion + 1}" }
                    ) {
                        // El padding va en la imagen, no en el Surface: si encogiera el
                        // Surface (que es el área táctil), la caja quedaba en 46.5dp,
                        // por debajo del mínimo de 48dp recomendado para Android — más
                        // grave todavía en una app para niños de 8 a 12 años.
                        Image(
                            painter = painterCaja,
                            contentDescription = null,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.fillMaxSize().padding(4.dp)
                        )
                    }
                }
                repeat(6 - fila.size) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }

        BotonGrande(
            texto = "Así quedó el reparto",
            habilitado = totalAsignado == total,
            onClick = { onEnviar(cajasAsignadas.all { it == esperado }) },
            modifier = Modifier.fillMaxWidth().padding(top = 16.dp)
        )
    }
}
