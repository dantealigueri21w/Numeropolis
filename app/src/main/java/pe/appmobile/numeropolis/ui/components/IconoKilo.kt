package pe.appmobile.numeropolis.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.DrawScope
import pe.appmobile.numeropolis.ui.theme.AmarilloArena
import pe.appmobile.numeropolis.ui.theme.AzulProfundo
import pe.appmobile.numeropolis.ui.theme.NaranjaTerracota

/**
 * Silueta provisional de Kilo, dibujada en Canvas mientras no exista la
 * ilustración final del personaje. Nunca se carga desde Internet: esto es
 * lo que muestra la app hasta reemplazar el recurso.
 */
@Composable
fun IconoKilo(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        dibujarKilo(this)
    }
}

private fun dibujarKilo(scope: DrawScope) {
    val ancho = scope.size.width
    val alto = scope.size.height
    val centro = Offset(ancho / 2f, alto / 2f)
    val radioCuerpo = ancho * 0.32f

    // Cuerpo
    scope.drawCircle(color = AzulProfundo, radius = radioCuerpo, center = centro)
    // Pecho
    scope.drawCircle(
        color = AmarilloArena,
        radius = radioCuerpo * 0.6f,
        center = centro.copy(y = centro.y + radioCuerpo * 0.15f)
    )
    // Pico
    scope.drawCircle(
        color = NaranjaTerracota,
        radius = radioCuerpo * 0.18f,
        center = Offset(centro.x + radioCuerpo * 0.75f, centro.y - radioCuerpo * 0.1f)
    )
    // Ojo
    scope.drawCircle(
        color = AmarilloArena,
        radius = radioCuerpo * 0.12f,
        center = Offset(centro.x + radioCuerpo * 0.25f, centro.y - radioCuerpo * 0.35f)
    )
}
