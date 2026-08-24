package pe.appmobile.numeropolis.ui.screens.panaderia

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
import pe.appmobile.numeropolis.data.local.CodecParametros.double
import pe.appmobile.numeropolis.data.local.CodecParametros.int
import pe.appmobile.numeropolis.data.local.entity.ProblemaEntity
import pe.appmobile.numeropolis.domain.engine.MotorProporciones
import pe.appmobile.numeropolis.domain.model.Insignia
import pe.appmobile.numeropolis.ui.components.BotonGrande
import pe.appmobile.numeropolis.ui.components.PantallaBarrio
import pe.appmobile.numeropolis.ui.theme.AzulProfundo
import pe.appmobile.numeropolis.ui.theme.VerdeAzulado

/** El niño mueve un contador +/- hasta que la cantidad escalada de la receta cuadra. */
@Composable
fun PanaderiaScreen(
    problemas: List<ProblemaEntity>,
    onRegistrarIntento: suspend (ProblemaEntity, Boolean, Boolean) -> Set<Insignia>,
    onVolver: () -> Unit,
    onInsigniaGanada: (Insignia) -> Unit
) {
    PantallaBarrio(
        nombreBarrio = "La Panadería",
        barrioId = "panaderia",
        problemas = problemas,
        onRegistrarIntento = onRegistrarIntento,
        onVolver = onVolver,
        onInsigniaGanada = onInsigniaGanada,
        fraseExplicacionCorrecta = { p ->
            val d = decodificar(p.parametros)
            "De ${d.int("personasBase")} a ${d.int("personasObjetivo")} personas: multiplica en la misma proporción."
        },
        fraseExplicacionError = { p ->
            "Piensa: si más personas comen, la cantidad también debe crecer en la misma proporción."
        }
    ) { problema, onEnviar ->
        ConstructorDeReceta(problema, onEnviar)
    }
}

@Composable
private fun ConstructorDeReceta(problema: ProblemaEntity, onEnviar: (Boolean) -> Unit) {
    val d = decodificar(problema.parametros)
    val base = d.double("cantidadBase")
    val personasBase = d.int("personasBase")
    val personasObjetivo = d.int("personasObjetivo")
    val esperada = decodificar(problema.respuesta).double("cantidad")

    var pasos by remember(problema.id) { mutableStateOf(0) }
    val propuesta = base + (pasos * 0.25)

    Column {
        Text(
            "Receta base: $base para $personasBase personas. Hoy son $personasObjetivo.",
            style = MaterialTheme.typography.titleLarge,
            color = AzulProfundo
        )
        Text(
            "Tu cantidad ajustada: %.2f".format(propuesta),
            style = MaterialTheme.typography.headlineMedium,
            color = VerdeAzulado,
            modifier = Modifier.padding(vertical = 16.dp)
        )

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = androidx.compose.foundation.layout.Arrangement.Center) {
            IconButton(
                onClick = { if (pasos > -20) pasos-- },
                modifier = Modifier.semantics { contentDescription = "Bajar la cantidad" }
            ) { Icon(Icons.Default.Remove, contentDescription = null, tint = AzulProfundo) }

            IconButton(
                onClick = { pasos++ },
                modifier = Modifier.semantics { contentDescription = "Subir la cantidad" }
            ) { Icon(Icons.Default.Add, contentDescription = null, tint = AzulProfundo) }
        }

        BotonGrande(
            texto = "Así está la receta",
            onClick = { onEnviar(MotorProporciones.validarAjuste(propuesta, esperada)) },
            modifier = Modifier.fillMaxWidth().padding(top = 16.dp)
        )
    }
}
