package pe.appmobile.numeropolis.ui.screens.obra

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
import pe.appmobile.numeropolis.domain.engine.MotorGeometria
import pe.appmobile.numeropolis.domain.model.Insignia
import pe.appmobile.numeropolis.ui.components.BotonGrande
import pe.appmobile.numeropolis.ui.components.CuadriculaLadrillos
import pe.appmobile.numeropolis.ui.components.PantallaBarrio
import pe.appmobile.numeropolis.ui.theme.AzulProfundo
import pe.appmobile.numeropolis.ui.theme.VerdeAzulado

/** El niño agranda/achica un rectángulo de ladrillos hasta cumplir la medida pedida. */
@Composable
fun ObraScreen(
    problemas: List<ProblemaEntity>,
    onRegistrarIntento: suspend (ProblemaEntity, Boolean, Boolean) -> Set<Insignia>,
    onVolver: () -> Unit,
    onInsigniaGanada: (Insignia) -> Unit
) {
    PantallaBarrio(
        nombreBarrio = "La Obra",
        barrioId = "obra",
        problemas = problemas,
        onRegistrarIntento = onRegistrarIntento,
        onVolver = onVolver,
        onInsigniaGanada = onInsigniaGanada,
        fraseExplicacionCorrecta = { p ->
            val d = decodificar(p.parametros)
            if (d.texto("tipo") == "perimetro") "El perímetro es la suma de los cuatro lados: 2 × (largo + ancho)."
            else "El área es largo × ancho."
        },
        fraseExplicacionError = { p ->
            val d = decodificar(p.parametros)
            if (d.texto("tipo") == "perimetro") "Cuenta el contorno completo del rectángulo, los cuatro lados."
            else "Cuenta cuántos cuadraditos caben adentro del rectángulo."
        }
    ) { problema, onEnviar ->
        ConstructorDeMedida(problema, onEnviar)
    }
}

@Composable
private fun ConstructorDeMedida(problema: ProblemaEntity, onEnviar: (Boolean) -> Unit) {
    val d = decodificar(problema.parametros)
    val tipo = d.texto("tipo")
    val valorObjetivo = decodificar(problema.respuesta).texto("valor").toInt()

    var largo by remember(problema.id) { mutableStateOf(1) }
    var ancho by remember(problema.id) { mutableStateOf(1) }

    val valorActual = if (tipo == "perimetro") MotorGeometria.calcularPerimetro(largo, ancho)
                       else MotorGeometria.calcularArea(largo, ancho)

    Column {
        Text(
            if (tipo == "perimetro") "Construye un rectángulo con este perímetro: $valorObjetivo m"
            else "Construye un rectángulo con esta área: $valorObjetivo m²",
            style = MaterialTheme.typography.titleLarge,
            color = AzulProfundo
        )

        CuadriculaLadrillos(largo = largo, ancho = ancho, modifier = Modifier.padding(vertical = 16.dp))

        Text(
            "Tu construcción: largo $largo, ancho $ancho  →  ${if (tipo == "perimetro") "perímetro" else "área"} = $valorActual",
            style = MaterialTheme.typography.bodyLarge,
            color = VerdeAzulado
        )

        Row(modifier = Modifier.fillMaxWidth().padding(top = 12.dp)) {
            ControlDimension("Largo", largo, onSubir = { largo++ }, onBajar = { if (largo > 1) largo-- }, modifier = Modifier.weight(1f))
            ControlDimension("Ancho", ancho, onSubir = { ancho++ }, onBajar = { if (ancho > 1) ancho-- }, modifier = Modifier.weight(1f))
        }

        BotonGrande(
            texto = "Esta es mi construcción",
            onClick = {
                onEnviar(
                    MotorGeometria.cumpleMedidaObjetivo(
                        largo, ancho,
                        perimetroObjetivo = if (tipo == "perimetro") valorObjetivo else null,
                        areaObjetivo = if (tipo == "area") valorObjetivo else null
                    )
                )
            },
            modifier = Modifier.fillMaxWidth().padding(top = 16.dp)
        )
    }
}

@Composable
private fun ControlDimension(etiqueta: String, valor: Int, onSubir: () -> Unit, onBajar: () -> Unit, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        Text(etiqueta, style = MaterialTheme.typography.bodyMedium, color = AzulProfundo)
        Row {
            IconButton(onClick = onBajar, modifier = Modifier.semantics { contentDescription = "Bajar $etiqueta" }) {
                Icon(Icons.Default.Remove, contentDescription = null, tint = AzulProfundo)
            }
            Text("$valor", style = MaterialTheme.typography.titleLarge, color = AzulProfundo, modifier = Modifier.padding(top = 12.dp))
            IconButton(onClick = onSubir, modifier = Modifier.semantics { contentDescription = "Subir $etiqueta" }) {
                Icon(Icons.Default.Add, contentDescription = null, tint = AzulProfundo)
            }
        }
    }
}
