package pe.appmobile.numeropolis.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import pe.appmobile.numeropolis.ui.theme.Arte

/** Las poses de Kilo según lo que esté pasando en pantalla. */
enum class PoseKilo(@DrawableRes val recurso: Int) {
    SALUDA(Arte.Kilo.saluda),
    VUELA(Arte.Kilo.vuela),
    PIENSA(Arte.Kilo.piensa),
    CELEBRA(Arte.Kilo.celebra),
    CONFUNDIDO(Arte.Kilo.confundido),
    EXPLICA(Arte.Kilo.explica),
    FESTEJA(Arte.Kilo.festeja),
    PARADO(Arte.Kilo.parado)
}

/**
 * Kilo, la paloma mensajera. Es decorativo: quien lo describe para el lector
 * de pantalla es el mensaje que lo acompaña, no la imagen — por eso va con
 * `contentDescription = null` de forma explícita, no por olvido.
 */
@Composable
fun IconoKilo(modifier: Modifier = Modifier, pose: PoseKilo = PoseKilo.SALUDA) {
    Image(
        painter = painterResource(pose.recurso),
        contentDescription = null,
        contentScale = ContentScale.Fit,
        modifier = modifier
    )
}
