package pe.appmobile.numeropolis.ui.screens.perfil

import androidx.compose.ui.graphics.Color
import pe.appmobile.numeropolis.ui.theme.AmarilloArena
import pe.appmobile.numeropolis.ui.theme.AzulProfundo
import pe.appmobile.numeropolis.ui.theme.NaranjaTerracota
import pe.appmobile.numeropolis.ui.theme.VerdeAzulado

/** 8 avatares locales. Nunca se pide el nombre real ni una foto. */
data class Avatar(val id: Int, val nombre: String, val color: Color)

object Avatares {
    val lista = listOf(
        Avatar(0, "Constructor", NaranjaTerracota),
        Avatar(1, "Comerciante", VerdeAzulado),
        Avatar(2, "Vecino curioso", AmarilloArena),
        Avatar(3, "Explorador", AzulProfundo),
        Avatar(4, "Panadero", Color(0xFFD4A373)),
        Avatar(5, "Chofer", Color(0xFF6D9DC5)),
        Avatar(6, "Feriante", Color(0xFFB56576)),
        Avatar(7, "Locutor", Color(0xFF6A994E))
    )
}
