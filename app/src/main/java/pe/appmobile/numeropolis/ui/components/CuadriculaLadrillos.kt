package pe.appmobile.numeropolis.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.unit.dp
import pe.appmobile.numeropolis.ui.theme.AzulProfundo
import pe.appmobile.numeropolis.ui.theme.NaranjaTerracota

/** Dibuja una cuadrícula de largo × ancho ladrillos, actualizada en vivo. */
@Composable
fun CuadriculaLadrillos(largo: Int, ancho: Int, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.fillMaxWidth().height(160.dp)) {
        val maxCeldas = 12
        val celda = (size.width / maxCeldas).coerceAtMost(size.height / maxCeldas)
        val anchoTotal = celda * largo
        val altoTotal = celda * ancho
        val offsetX = (size.width - anchoTotal) / 2f
        val offsetY = (size.height - altoTotal) / 2f

        for (fila in 0 until ancho) {
            for (columna in 0 until largo) {
                drawRect(
                    color = NaranjaTerracota,
                    topLeft = Offset(offsetX + columna * celda, offsetY + fila * celda),
                    size = Size(celda * 0.92f, celda * 0.92f)
                )
            }
        }
        drawRect(
            color = AzulProfundo,
            topLeft = Offset(offsetX, offsetY),
            size = Size(anchoTotal, altoTotal),
            style = androidx.compose.ui.graphics.drawscope.Stroke(width = 3f)
        )
    }
}
