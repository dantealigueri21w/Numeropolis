package pe.appmobile.numeropolis.ui.screens.album

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import pe.appmobile.numeropolis.data.local.entity.VecinoEntity
import pe.appmobile.numeropolis.ui.theme.AzulProfundo
import pe.appmobile.numeropolis.ui.theme.CremaFondo
import pe.appmobile.numeropolis.ui.theme.EstadoBloqueado
import pe.appmobile.numeropolis.ui.theme.VerdeAzulado

/** El Álbum de Vecinos. Cada vecino desbloqueado muestra QUÉ hizo el niño para ganarlo. */
@Composable
fun AlbumScreen(vecinos: List<VecinoEntity>, onVolver: () -> Unit) {
    Column(modifier = Modifier.fillMaxSize().background(CremaFondo)) {
        IconButton(onClick = onVolver, modifier = Modifier.padding(16.dp).semantics { contentDescription = "Volver al mapa" }) {
            Icon(Icons.Default.ArrowBack, contentDescription = null, tint = AzulProfundo)
        }
        Text("Álbum de Vecinos", style = MaterialTheme.typography.headlineMedium, color = AzulProfundo, modifier = Modifier.padding(horizontal = 16.dp))
        Text(
            "${vecinos.count { it.desbloqueado }} de ${vecinos.size} vecinos",
            style = MaterialTheme.typography.bodyMedium,
            color = AzulProfundo,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
        )

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier.fillMaxSize().padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(vecinos) { vecino -> TarjetaVecino(vecino) }
        }
    }
}

@Composable
private fun TarjetaVecino(vecino: VecinoEntity) {
    Surface(
        modifier = Modifier
            .aspectRatio(0.9f)
            .semantics {
                contentDescription = if (vecino.desbloqueado) {
                    "${vecino.nombre}, ${vecino.oficio}. ${vecino.descripcionDesbloqueo}"
                } else "Vecino todavía no descubierto"
            },
        shape = RoundedCornerShape(16.dp),
        color = if (vecino.desbloqueado) VerdeAzulado.copy(alpha = 0.2f) else EstadoBloqueado
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            androidx.compose.foundation.Image(
                painter = androidx.compose.ui.res.painterResource(
                    pe.appmobile.numeropolis.ui.theme.Arte.vecino(vecino.id)
                ),
                contentDescription = null,
                contentScale = androidx.compose.ui.layout.ContentScale.Fit,
                // Silueta apagada mientras no se descubre: se ve que hay alguien ahí,
                // pero no quién — así el álbum invita a completarlo.
                alpha = if (vecino.desbloqueado) 1f else 0.18f,
                modifier = Modifier.align(Alignment.TopCenter).fillMaxSize(0.65f)
            )

            Column(
                modifier = Modifier.align(Alignment.BottomStart).padding(10.dp),
                verticalArrangement = Arrangement.Bottom
            ) {
                if (vecino.desbloqueado) {
                    Text(vecino.nombre, style = MaterialTheme.typography.titleLarge, color = AzulProfundo)
                    Text(vecino.oficio, style = MaterialTheme.typography.bodyMedium, color = AzulProfundo)
                    vecino.descripcionDesbloqueo?.let {
                        Text(it, style = MaterialTheme.typography.bodyMedium, color = AzulProfundo)
                    }
                } else {
                    Text("Por descubrir", style = MaterialTheme.typography.bodyLarge, color = AzulProfundo)
                }
            }
        }
    }
}
