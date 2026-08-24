package pe.appmobile.numeropolis.ui.screens.ajustes

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import pe.appmobile.numeropolis.data.local.entity.InsigniaEntity
import pe.appmobile.numeropolis.ui.theme.AmarilloArena
import pe.appmobile.numeropolis.ui.theme.AzulProfundo
import pe.appmobile.numeropolis.ui.theme.CremaFondo
import pe.appmobile.numeropolis.ui.theme.EstadoBloqueado

/** Sonido y vibración silenciables, y las insignias ganadas. Nada obligatorio. */
@Composable
fun AjustesScreen(
    insignias: List<InsigniaEntity>,
    sonidoActivo: Boolean,
    hapticaActiva: Boolean,
    onCambiarSonido: (Boolean) -> Unit,
    onCambiarHaptica: (Boolean) -> Unit,
    onVolver: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize().background(CremaFondo)) {
        IconButton(onClick = onVolver, modifier = Modifier.padding(16.dp).semantics { contentDescription = "Volver al mapa" }) {
            Icon(Icons.Default.ArrowBack, contentDescription = null, tint = AzulProfundo)
        }
        Text("Ajustes", style = MaterialTheme.typography.headlineMedium, color = AzulProfundo, modifier = Modifier.padding(horizontal = 16.dp))

        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Sonido", style = MaterialTheme.typography.bodyLarge, color = AzulProfundo)
            Switch(checked = sonidoActivo, onCheckedChange = onCambiarSonido)
        }
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Vibración", style = MaterialTheme.typography.bodyLarge, color = AzulProfundo)
            Switch(checked = hapticaActiva, onCheckedChange = onCambiarHaptica)
        }

        Text(
            "Tus insignias (${insignias.count { it.obtenida }} de ${insignias.size})",
            style = MaterialTheme.typography.titleLarge,
            color = AzulProfundo,
            modifier = Modifier.padding(16.dp)
        )

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(insignias) { insignia -> TarjetaInsignia(insignia) }
        }
    }
}

@Composable
private fun TarjetaInsignia(insignia: InsigniaEntity) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (insignia.obtenida) AmarilloArena else EstadoBloqueado,
        modifier = Modifier
            .fillMaxWidth()
            .semantics {
                contentDescription = if (insignia.obtenida) "${insignia.nombre}: ${insignia.descripcion}"
                else "Insignia todavía no obtenida"
            }
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                if (insignia.obtenida) insignia.nombre else "???",
                style = MaterialTheme.typography.bodyLarge,
                color = AzulProfundo
            )
            if (insignia.obtenida) {
                Text(insignia.descripcion, style = MaterialTheme.typography.bodyMedium, color = AzulProfundo)
            }
        }
    }
}
