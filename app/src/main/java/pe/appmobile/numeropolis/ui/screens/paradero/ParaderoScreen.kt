package pe.appmobile.numeropolis.ui.screens.paradero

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
import pe.appmobile.numeropolis.data.local.CodecParametros.int
import pe.appmobile.numeropolis.data.local.entity.ProblemaEntity
import pe.appmobile.numeropolis.domain.engine.MotorTiempo
import pe.appmobile.numeropolis.domain.model.Hora
import pe.appmobile.numeropolis.domain.model.Insignia
import pe.appmobile.numeropolis.ui.components.BotonGrande
import pe.appmobile.numeropolis.ui.components.PantallaBarrio
import pe.appmobile.numeropolis.ui.theme.AzulProfundo
import pe.appmobile.numeropolis.ui.theme.VerdeAzulado

/** El niño mueve horas y minutos con contadores hasta marcar la hora de llegada real. */
@Composable
fun ParaderoScreen(
    problemas: List<ProblemaEntity>,
    onRegistrarIntento: suspend (ProblemaEntity, Boolean, Boolean) -> Set<Insignia>,
    onVolver: () -> Unit,
    onInsigniaGanada: (Insignia) -> Unit
) {
    PantallaBarrio(
        nombreBarrio = "El Paradero",
        barrioId = "paradero",
        problemas = problemas,
        onRegistrarIntento = onRegistrarIntento,
        onVolver = onVolver,
        onInsigniaGanada = onInsigniaGanada,
        fraseExplicacionCorrecta = { "Suma los minutos del viaje a la hora de salida, y si pasa de las 12 sigue contando." },
        fraseExplicacionError = { "Cuenta los minutos del viaje desde la hora de salida, con cuidado si cruza la hora." }
    ) { problema, onEnviar ->
        ConstructorDeHora(problema, onEnviar)
    }
}

@Composable
private fun ConstructorDeHora(problema: ProblemaEntity, onEnviar: (Boolean) -> Unit) {
    val d = decodificar(problema.parametros)
    val salida = Hora(d.int("h"), d.int("m"))
    val minutosViaje = d.int("minutos")
    val esperada = decodificar(problema.respuesta).let { Hora(it.int("h"), it.int("m")) }

    var horaPropuesta by remember(problema.id) { mutableStateOf(0) }
    var minutoPropuesto by remember(problema.id) { mutableStateOf(0) }

    Column {
        Text(
            "El bus sale a las %02d:%02d y demora $minutosViaje minutos. ¿A qué hora llega?".format(salida.h, salida.m),
            style = MaterialTheme.typography.titleLarge,
            color = AzulProfundo
        )
        Text(
            "%02d:%02d".format(horaPropuesta, minutoPropuesto),
            style = MaterialTheme.typography.headlineMedium,
            color = VerdeAzulado,
            modifier = Modifier.padding(vertical = 16.dp)
        )

        Row(modifier = Modifier.fillMaxWidth()) {
            RuedaNumero("Hora", horaPropuesta, 0, 23, { horaPropuesta = it }, Modifier.weight(1f))
            RuedaNumero("Minuto", minutoPropuesto, 0, 59, { minutoPropuesto = it }, Modifier.weight(1f))
        }

        BotonGrande(
            texto = "El bus llega a esta hora",
            onClick = {
                onEnviar(Hora(horaPropuesta, minutoPropuesto) == esperada)
            },
            modifier = Modifier.fillMaxWidth().padding(top = 16.dp)
        )
    }
}

@Composable
private fun RuedaNumero(etiqueta: String, valor: Int, min: Int, max: Int, onCambio: (Int) -> Unit, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        Text(etiqueta, style = MaterialTheme.typography.bodyMedium, color = AzulProfundo)
        Row {
            IconButton(
                onClick = { onCambio(if (valor - 1 < min) max else valor - 1) },
                modifier = Modifier.semantics { contentDescription = "Bajar $etiqueta" }
            ) { Icon(Icons.Default.Remove, contentDescription = null, tint = AzulProfundo) }

            IconButton(
                onClick = { onCambio(if (valor + 1 > max) min else valor + 1) },
                modifier = Modifier.semantics { contentDescription = "Subir $etiqueta" }
            ) { Icon(Icons.Default.Add, contentDescription = null, tint = AzulProfundo) }
        }
    }
}
