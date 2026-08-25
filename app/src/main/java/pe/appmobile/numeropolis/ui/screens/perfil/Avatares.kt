package pe.appmobile.numeropolis.ui.screens.perfil

import androidx.compose.ui.graphics.Color
import pe.appmobile.numeropolis.ui.theme.AmarilloArena
import pe.appmobile.numeropolis.ui.theme.AzulProfundo
import pe.appmobile.numeropolis.ui.theme.NaranjaTerracota
import pe.appmobile.numeropolis.ui.theme.VerdeAzulado

/** 24 avatares locales, todos niños. Nunca se pide el nombre real ni una foto. */
data class Avatar(val id: Int, val nombre: String, val color: Color)

object Avatares {
    private val coloresBase = listOf(NaranjaTerracota, VerdeAzulado, AmarilloArena, AzulProfundo)

    val lista = listOf(
        Avatar(0, "Constructor", coloresBase[0]),
        Avatar(1, "Comerciante", coloresBase[1]),
        Avatar(2, "Detective", coloresBase[2]),
        Avatar(3, "Explorador", coloresBase[3]),
        Avatar(4, "Exploradora", coloresBase[0]),
        Avatar(5, "Vecino Curioso", coloresBase[1]),
        Avatar(6, "Panadero", coloresBase[2]),
        Avatar(7, "Chofer", coloresBase[3]),
        Avatar(8, "Feriante", coloresBase[0]),
        Avatar(9, "Locutor", coloresBase[1]),
        Avatar(10, "Melómano", coloresBase[2]),
        Avatar(11, "Locutora", coloresBase[3]),
        Avatar(12, "Artesana", coloresBase[0]),
        Avatar(13, "Aventurera", coloresBase[1]),
        Avatar(14, "Vecina Alegre", coloresBase[2]),
        Avatar(15, "Tejedora", coloresBase[3]),
        Avatar(16, "Científico", coloresBase[0]),
        Avatar(17, "Científica", coloresBase[1]),
        Avatar(18, "Bibliotecaria", coloresBase[2]),
        Avatar(19, "Guitarrista", coloresBase[3]),
        Avatar(20, "Música", coloresBase[0]),
        Avatar(21, "Voleibolista", coloresBase[1]),
        Avatar(22, "Futbolista", coloresBase[2]),
        Avatar(23, "Ciclista", coloresBase[3])
    )
}
