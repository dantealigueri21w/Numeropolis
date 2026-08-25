package pe.appmobile.numeropolis.ui.screens.perfil

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AvataresTest {

    @Test
    fun `hay 24 avatares`() {
        assertEquals(24, Avatares.lista.size)
    }

    @Test
    fun `los ids van de 0 a 23 sin huecos ni repetidos`() {
        val ids = Avatares.lista.map { it.id }.sorted()
        assertEquals((0..23).toList(), ids)
    }

    @Test
    fun `ningun avatar tiene el nombre vacio`() {
        assertTrue(Avatares.lista.all { it.nombre.isNotBlank() })
    }
}
