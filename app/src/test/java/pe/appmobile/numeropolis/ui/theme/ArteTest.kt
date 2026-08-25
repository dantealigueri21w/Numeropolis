package pe.appmobile.numeropolis.ui.theme

import org.junit.Assert.assertEquals
import org.junit.Test
import pe.appmobile.numeropolis.domain.model.Insignia
import pe.appmobile.numeropolis.ui.screens.perfil.Avatares

/**
 * Arte.insignia() y Arte.avatar() usan un `else` como último caso — eso evita
 * que un id inesperado cierre la app, pero también significa que agregar un
 * id nuevo sin agregar su rama no falla al compilar, solo se ve mal en
 * pantalla. Estas pruebas atrapan eso: si dos ids distintos devuelven la
 * misma imagen, algo quedó sin mapear.
 */
class ArteTest {

    @Test
    fun `cada insignia tiene su propia ilustracion`() {
        val recursos = Insignia.entries.map { Arte.insignia(it.id) }
        assertEquals(Insignia.entries.size, recursos.toSet().size)
    }

    @Test
    fun `cada avatar de la lista tiene su propia ilustracion`() {
        val recursos = Avatares.lista.map { Arte.avatar(it.id) }
        assertEquals(Avatares.lista.size, recursos.toSet().size)
    }
}
