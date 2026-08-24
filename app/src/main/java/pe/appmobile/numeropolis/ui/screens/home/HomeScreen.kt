package pe.appmobile.numeropolis.ui.screens.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import pe.appmobile.numeropolis.data.local.entity.BarrioEntity
import pe.appmobile.numeropolis.domain.model.EstadoBarrio
import pe.appmobile.numeropolis.ui.components.BurbujaKilo
import pe.appmobile.numeropolis.ui.theme.AzulProfundo
import pe.appmobile.numeropolis.ui.theme.CremaFondo
import pe.appmobile.numeropolis.ui.theme.EstadoBloqueado
import pe.appmobile.numeropolis.ui.theme.EstadoCompletado
import pe.appmobile.numeropolis.ui.theme.EstadoDominado
import pe.appmobile.numeropolis.ui.theme.NaranjaTerracota
import pe.appmobile.numeropolis.ui.theme.VerdeAzulado

@Composable
fun HomeScreen(
    barrios: List<BarrioEntity>,
    rachaActual: Int,
    fraseDeBienvenida: String,
    onAbrirBarrio: (String) -> Unit,
    onAbrirAlbum: () -> Unit,
    onAbrirAjustes: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize().background(CremaFondo)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("Numerópolis", style = MaterialTheme.typography.headlineMedium, color = AzulProfundo)
                if (rachaActual > 0) {
                    Text("🔥 $rachaActual días seguidos", style = MaterialTheme.typography.bodyMedium, color = NaranjaTerracota)
                }
            }
            Row {
                IconButton(onClick = onAbrirAlbum, modifier = Modifier.semantics { contentDescription = "Álbum de vecinos" }) {
                    Icon(Icons.Default.People, contentDescription = null, tint = AzulProfundo)
                }
                IconButton(onClick = onAbrirAjustes, modifier = Modifier.semantics { contentDescription = "Ajustes" }) {
                    Icon(Icons.Default.Settings, contentDescription = null, tint = AzulProfundo)
                }
            }
        }

        BurbujaKilo(mensaje = fraseDeBienvenida, modifier = Modifier.padding(horizontal = 16.dp))

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier.fillMaxSize().padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(barrios) { barrio ->
                TarjetaBarrio(barrio = barrio, onClick = { onAbrirBarrio(barrio.id) })
            }
        }
    }
}

@Composable
private fun TarjetaBarrio(barrio: BarrioEntity, onClick: () -> Unit) {
    val estado = EstadoBarrio.valueOf(barrio.estado)
    val bloqueado = estado == EstadoBarrio.BLOQUEADO
    val colorFondo = when (estado) {
        EstadoBarrio.BLOQUEADO -> EstadoBloqueado
        EstadoBarrio.DISPONIBLE -> VerdeAzulado.copy(alpha = 0.25f)
        EstadoBarrio.INICIADO -> VerdeAzulado.copy(alpha = 0.5f)
        EstadoBarrio.COMPLETADO -> EstadoCompletado
        EstadoBarrio.DOMINADO -> EstadoDominado
    }

    Surface(
        onClick = onClick,
        enabled = !bloqueado,
        modifier = Modifier
            .aspectRatio(1f)
            .semantics {
                contentDescription = "${barrio.nombre}, estado: ${descripcionEstado(estado)}"
            },
        shape = RoundedCornerShape(20.dp),
        color = colorFondo
    ) {
        Box(modifier = Modifier.fillMaxSize().padding(12.dp)) {
            Column(modifier = Modifier.align(Alignment.BottomStart)) {
                Text(barrio.nombre, style = MaterialTheme.typography.titleLarge, color = AzulProfundo)
                Text(descripcionEstado(estado), style = MaterialTheme.typography.bodyMedium, color = AzulProfundo)
            }
            if (bloqueado) {
                Icon(
                    Icons.Default.Lock,
                    contentDescription = null,
                    tint = AzulProfundo,
                    modifier = Modifier.align(Alignment.TopEnd)
                )
            }
            if (estado == EstadoBarrio.COMPLETADO || estado == EstadoBarrio.DOMINADO) {
                Icon(
                    Icons.Default.EmojiEvents,
                    contentDescription = null,
                    tint = AzulProfundo,
                    modifier = Modifier.align(Alignment.TopEnd)
                )
            }
        }
    }
}

private fun descripcionEstado(estado: EstadoBarrio): String = when (estado) {
    EstadoBarrio.BLOQUEADO -> "Bloqueado"
    EstadoBarrio.DISPONIBLE -> "Disponible"
    EstadoBarrio.INICIADO -> "En progreso"
    EstadoBarrio.COMPLETADO -> "Completado"
    EstadoBarrio.DOMINADO -> "Dominado"
}
