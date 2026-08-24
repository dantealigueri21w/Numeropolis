package pe.appmobile.numeropolis.ui.screens.mercado

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
import pe.appmobile.numeropolis.data.local.CodecParametros.int
import pe.appmobile.numeropolis.data.local.CodecParametros.decodificar
import pe.appmobile.numeropolis.data.local.entity.ProblemaEntity
import pe.appmobile.numeropolis.domain.engine.MotorMonedas
import pe.appmobile.numeropolis.domain.model.Insignia
import pe.appmobile.numeropolis.ui.components.BotonGrande
import pe.appmobile.numeropolis.ui.components.PantallaBarrio
import pe.appmobile.numeropolis.ui.theme.AmarilloArena
import pe.appmobile.numeropolis.ui.theme.AzulProfundo
import pe.appmobile.numeropolis.ui.theme.CremaFondo
import pe.appmobile.numeropolis.ui.theme.VerdeAzulado

/**
 * El niño TOCA monedas de la bandeja para IR ARMANDO el vuelto: ve el total
 * subir en vivo y decide cuándo está listo. Nunca elige entre 4 respuestas.
 */
@Composable
fun MercadoScreen(
    problemas: List<ProblemaEntity>,
    onRegistrarIntento: suspend (ProblemaEntity, Boolean, Boolean) -> Set<Insignia>,
    onVolver: () -> Unit,
    onInsigniaGanada: (Insignia) -> Unit
) {
    PantallaBarrio(
        nombreBarrio = "El Mercado",
        barrioId = "mercado",
        problemas = problemas,
        onRegistrarIntento = onRegistrarIntento,
        onVolver = onVolver,
        onInsigniaGanada = onInsigniaGanada,
        fraseExplicacionCorrecta = { p ->
            val datos = decodificar(p.parametros)
            "Pagaron ${formatoSoles(datos.int("pago"))} por algo de ${formatoSoles(datos.int("precio"))}: el vuelto es la diferencia."
        },
        fraseExplicacionError = { p ->
            val datos = decodificar(p.parametros)
            "Resta el precio (${formatoSoles(datos.int("precio"))}) de lo que pagaron (${formatoSoles(datos.int("pago"))})."
        }
    ) { problema, onEnviar ->
        ConstructorDeVuelto(problema, onEnviar)
    }
}

@Composable
private fun ConstructorDeVuelto(problema: ProblemaEntity, onEnviar: (Boolean) -> Unit) {
    val datos = decodificar(problema.parametros)
    val precio = datos.int("precio")
    val pago = datos.int("pago")
    val vueltoObjetivo = pago - precio

    var monedasElegidas by remember(problema.id) { mutableStateOf(listOf<Int>()) }
    val total = monedasElegidas.sum()

    Column {
        Text(
            "Precio: ${formatoSoles(precio)}   ·   Pago: ${formatoSoles(pago)}",
            style = MaterialTheme.typography.titleLarge,
            color = AzulProfundo
        )
        Text(
            "Vuelto que llevas armado: ${formatoSoles(total)}",
            style = MaterialTheme.typography.headlineMedium,
            color = VerdeAzulado,
            modifier = Modifier.padding(vertical = 12.dp)
        )

        // Grilla no perezosa: PantallaBarrio ya hace scroll vertical, y anidar
        // un LazyVerticalGrid dentro de otro contenedor con scroll en el mismo
        // eje revienta la app apenas se mide la pantalla (10 monedas fijas,
        // no hace falta lazy loading para eso).
        MotorMonedas.DENOMINACIONES_CENTIMOS.chunked(4).forEach { fila ->
            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                fila.forEach { denominacion ->
                    Surface(
                        onClick = { monedasElegidas = monedasElegidas + denominacion },
                        shape = CircleShape,
                        color = AmarilloArena,
                        modifier = Modifier
                            .weight(1f)
                            .semantics { contentDescription = "Agregar moneda de ${formatoSoles(denominacion)}" }
                    ) {
                        Text(
                            formatoSoles(denominacion),
                            modifier = Modifier.padding(16.dp),
                            color = AzulProfundo,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }
        }

        Column(modifier = Modifier.padding(top = 16.dp)) {
            BotonGrande(
                texto = "Quitar la última moneda",
                habilitado = monedasElegidas.isNotEmpty(),
                onClick = { monedasElegidas = monedasElegidas.dropLast(1) },
                colores = androidx.compose.material3.ButtonDefaults.buttonColors(containerColor = CremaFondo, contentColor = AzulProfundo),
                modifier = Modifier.fillMaxWidth()
            )
            BotonGrande(
                texto = "Entregar vuelto",
                habilitado = monedasElegidas.isNotEmpty(),
                onClick = { onEnviar(MotorMonedas.validarCombinacion(monedasElegidas, vueltoObjetivo)) },
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
            )
        }
    }
}

private fun formatoSoles(centimos: Int): String {
    val soles = centimos / 100
    val cent = centimos % 100
    return "S/ %d.%02d".format(soles, cent)
}
