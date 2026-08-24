package pe.appmobile.numeropolis.ui.screens.home

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.unit.dp
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import pe.appmobile.numeropolis.data.local.entity.BarrioEntity
import pe.appmobile.numeropolis.domain.model.EstadoBarrio
import pe.appmobile.numeropolis.ui.components.BurbujaKilo
import pe.appmobile.numeropolis.ui.theme.AmarilloArena
import pe.appmobile.numeropolis.ui.theme.Arte
import pe.appmobile.numeropolis.ui.theme.AzulProfundo
import pe.appmobile.numeropolis.ui.theme.CremaFondo
import pe.appmobile.numeropolis.ui.theme.EstadoBloqueado
import pe.appmobile.numeropolis.ui.theme.NaranjaTerracota
import pe.appmobile.numeropolis.ui.theme.VerdeAzulado

/**
 * El mapa de Numerópolis. No es una lista de botones: cada barrio es una casa
 * dibujada que cambia de aspecto según su estado real — gris con andamios si
 * está bloqueada, con color y tejado cuando ya se resolvió. La ciudad de arriba
 * crece de verdad con el progreso guardado.
 */
@Composable
fun HomeScreen(
    barrios: List<BarrioEntity>,
    alias: String,
    vecinosDescubiertos: Int,
    vecinosTotales: Int,
    rachaActual: Int,
    fraseDeBienvenida: String,
    onAbrirBarrio: (String) -> Unit,
    onAbrirAlbum: () -> Unit,
    onAbrirRepaso: () -> Unit,
    onAbrirAjustes: () -> Unit
) {
    val completados = barrios.count {
        it.estado == EstadoBarrio.COMPLETADO.name || it.estado == EstadoBarrio.DOMINADO.name
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CremaFondo)
            .verticalScroll(rememberScrollState())
            .padding(bottom = 32.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("Numerópolis", style = MaterialTheme.typography.headlineMedium, color = AzulProfundo)
                Text(
                    if (rachaActual > 1) "$alias · $rachaActual días seguidos" else alias,
                    style = MaterialTheme.typography.bodyMedium,
                    color = NaranjaTerracota
                )
            }
            Row {
                IconButton(onClick = onAbrirRepaso, modifier = Modifier.semantics { contentDescription = "Practicar otra vez" }) {
                    Icon(Icons.Default.Refresh, contentDescription = null, tint = AzulProfundo)
                }
                IconButton(onClick = onAbrirAlbum, modifier = Modifier.semantics { contentDescription = "Álbum de vecinos, $vecinosDescubiertos de $vecinosTotales" }) {
                    Icon(Icons.Default.People, contentDescription = null, tint = AzulProfundo)
                }
                IconButton(onClick = onAbrirAjustes, modifier = Modifier.semantics { contentDescription = "Ajustes" }) {
                    Icon(Icons.Default.Settings, contentDescription = null, tint = AzulProfundo)
                }
            }
        }

        // La portada de la ciudad, con su perfil de casas dibujado encima:
        // el arte fija el mundo, y la silueta se pinta en vivo según el progreso.
        Box(modifier = Modifier.fillMaxWidth().height(200.dp)) {
            Image(
                painter = painterResource(Arte.portada),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            SiluetaCiudad(
                barriosCompletados = completados,
                barriosTotales = barrios.size,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .height(76.dp)
                    .padding(horizontal = 16.dp)
            )
        }

        Text(
            "$completados de ${barrios.size} barrios reviviendo · $vecinosDescubiertos de $vecinosTotales vecinos",
            style = MaterialTheme.typography.bodyMedium,
            color = AzulProfundo,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
        )

        BurbujaKilo(mensaje = fraseDeBienvenida, modifier = Modifier.padding(horizontal = 16.dp))

        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            barrios.chunked(2).forEach { fila ->
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    fila.forEach { barrio ->
                        TarjetaBarrio(
                            barrio = barrio,
                            onClick = { onAbrirBarrio(barrio.id) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (fila.size == 1) Box(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

/** Perfil de la ciudad: una casa por barrio, coloreada según cuántos ya reviven. */
@Composable
private fun SiluetaCiudad(barriosCompletados: Int, barriosTotales: Int, modifier: Modifier = Modifier) {
    Canvas(
        modifier = modifier.semantics {
            contentDescription = "La ciudad: $barriosCompletados de $barriosTotales barrios ya tienen color"
        }
    ) {
        val anchoCasa = size.width / barriosTotales
        repeat(barriosTotales) { indice ->
            val revivida = indice < barriosCompletados
            val alturaCasa = size.height * (0.45f + (indice % 3) * 0.16f)
            val x = indice * anchoCasa
            val y = size.height - alturaCasa

            drawRect(
                color = if (revivida) AmarilloArena else EstadoBloqueado,
                topLeft = Offset(x + anchoCasa * 0.12f, y),
                size = Size(anchoCasa * 0.76f, alturaCasa)
            )
            val puntaTejado = Offset(x + anchoCasa * 0.5f, y - size.height * 0.12f)
            drawPath(
                path = androidx.compose.ui.graphics.Path().apply {
                    moveTo(x + anchoCasa * 0.06f, y)
                    lineTo(puntaTejado.x, puntaTejado.y)
                    lineTo(x + anchoCasa * 0.94f, y)
                    close()
                },
                color = if (revivida) NaranjaTerracota else EstadoBloqueado
            )
            if (revivida) {
                drawRect(
                    color = VerdeAzulado,
                    topLeft = Offset(x + anchoCasa * 0.36f, y + alturaCasa * 0.45f),
                    size = Size(anchoCasa * 0.28f, alturaCasa * 0.55f)
                )
            }
        }
    }
}

@Composable
private fun TarjetaBarrio(barrio: BarrioEntity, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val estado = EstadoBarrio.valueOf(barrio.estado)
    val bloqueado = estado == EstadoBarrio.BLOQUEADO
    val colorFondo = when (estado) {
        EstadoBarrio.BLOQUEADO -> EstadoBloqueado
        EstadoBarrio.DISPONIBLE -> AmarilloArena
        EstadoBarrio.INICIADO -> VerdeAzulado.copy(alpha = 0.55f)
        EstadoBarrio.COMPLETADO, EstadoBarrio.DOMINADO -> VerdeAzulado
    }

    Surface(
        onClick = onClick,
        enabled = !bloqueado,
        modifier = modifier
            .aspectRatio(1f)
            .semantics {
                contentDescription = if (bloqueado) {
                    "${barrio.nombre}, bloqueado. Completa el barrio anterior para abrirlo"
                } else {
                    "${barrio.nombre}, ${descripcionEstado(estado)}, ${barrio.problemasResueltos} retos resueltos"
                }
            },
        shape = RoundedCornerShape(20.dp),
        color = colorFondo
    ) {
        Box(modifier = Modifier.fillMaxSize().padding(12.dp)) {
            Image(
                painter = painterResource(Arte.iconoDeBarrio(barrio.id)),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                alpha = if (bloqueado) 0.35f else 1f,
                modifier = Modifier.align(Alignment.Center).fillMaxSize(0.6f)
            )

            if (bloqueado) {
                Icon(Icons.Default.Lock, contentDescription = null, tint = AzulProfundo, modifier = Modifier.align(Alignment.TopEnd))
            } else if (estado == EstadoBarrio.COMPLETADO || estado == EstadoBarrio.DOMINADO) {
                Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = AzulProfundo, modifier = Modifier.align(Alignment.TopEnd))
            }

            Column(modifier = Modifier.align(Alignment.BottomStart)) {
                Text(barrio.nombre, style = MaterialTheme.typography.titleLarge, color = AzulProfundo)
                Text(descripcionEstado(estado), style = MaterialTheme.typography.bodyMedium, color = AzulProfundo)
            }
        }
    }
}

private fun descripcionEstado(estado: EstadoBarrio): String = when (estado) {
    EstadoBarrio.BLOQUEADO -> "Bloqueado"
    EstadoBarrio.DISPONIBLE -> "Toca para entrar"
    EstadoBarrio.INICIADO -> "En progreso"
    EstadoBarrio.COMPLETADO -> "Completado"
    EstadoBarrio.DOMINADO -> "Dominado"
}
