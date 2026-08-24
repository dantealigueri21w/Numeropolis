package pe.appmobile.numeropolis.ui.theme

import androidx.annotation.DrawableRes
import pe.appmobile.numeropolis.R

/**
 * Traduce los identificadores del dominio a sus ilustraciones.
 *
 * Está centralizado a propósito: si una ilustración cambia de nombre o falta,
 * se arregla en un solo sitio y no en quince pantallas. Todas las funciones
 * devuelven un recurso por defecto en vez de fallar, para que un id inesperado
 * nunca cierre la app.
 */
object Arte {

    /** Las poses de Kilo, la paloma mensajera. */
    object Kilo {
        @DrawableRes val saluda = R.drawable.kilo_saluda
        @DrawableRes val vuela = R.drawable.kilo_vuela
        @DrawableRes val piensa = R.drawable.kilo_piensa
        @DrawableRes val celebra = R.drawable.kilo_celebra
        @DrawableRes val confundido = R.drawable.kilo_confundido
        @DrawableRes val explica = R.drawable.kilo_explica
        @DrawableRes val festeja = R.drawable.kilo_festeja
        @DrawableRes val parado = R.drawable.kilo_parado
    }

    @DrawableRes val portada = R.drawable.portada_splash

    @DrawableRes
    fun fondoDeBarrio(barrioId: String): Int = when (barrioId) {
        "mercado" -> R.drawable.fondo_mercado
        "panaderia" -> R.drawable.fondo_panaderia
        "obra" -> R.drawable.fondo_obra
        "paradero" -> R.drawable.fondo_paradero
        "feria" -> R.drawable.fondo_feria
        "almacen" -> R.drawable.fondo_almacen
        "plaza" -> R.drawable.fondo_plaza
        else -> R.drawable.fondo_radio
    }

    @DrawableRes
    fun iconoDeBarrio(barrioId: String): Int = when (barrioId) {
        "mercado" -> R.drawable.icono_mercado
        "panaderia" -> R.drawable.icono_panaderia
        "obra" -> R.drawable.icono_obra
        "paradero" -> R.drawable.icono_paradero
        "feria" -> R.drawable.icono_feria
        "almacen" -> R.drawable.icono_almacen
        "plaza" -> R.drawable.icono_plaza
        else -> R.drawable.icono_radio
    }

    @DrawableRes
    fun insignia(insigniaId: String): Int = when (insigniaId) {
        "primer_vecino" -> R.drawable.insignia_bienvenida
        "vuelto_exacto" -> R.drawable.insignia_mercado
        "buen_ojo" -> R.drawable.insignia_observador
        "manos_de_masa" -> R.drawable.insignia_panaderia
        "a_plomo" -> R.drawable.insignia_obra
        "puntual" -> R.drawable.insignia_paradero
        "corazonada" -> R.drawable.insignia_feria
        "bien_repartido" -> R.drawable.insignia_almacen
        "simetria" -> R.drawable.insignia_plaza
        else -> R.drawable.insignia_radio
    }

    @DrawableRes
    fun vecino(vecinoId: String): Int = when (vecinoId) {
        "rosa" -> R.drawable.vecino_dona_rosa
        "alberto" -> R.drawable.vecino_don_alberto
        "marcelina" -> R.drawable.vecino_dona_marcelina
        "julito" -> R.drawable.vecino_julito
        "wilfredo" -> R.drawable.vecino_maestro_wilfredo
        "edith" -> R.drawable.vecino_edith
        "saturnino" -> R.drawable.vecino_don_saturnino
        "yaquelin" -> R.drawable.vecino_yaquelin
        "epifania" -> R.drawable.vecino_dona_epifania
        "nestor" -> R.drawable.vecino_nestor
        "ruben" -> R.drawable.vecino_don_ruben
        "flor" -> R.drawable.vecino_flor
        "delia" -> R.drawable.vecino_maestra_delia
        "cirilo" -> R.drawable.vecino_cirilo
        else -> R.drawable.vecino_locutor_abel
    }

    @DrawableRes
    fun avatar(avatarId: Int): Int = when (avatarId) {
        0 -> R.drawable.avatar_constructor
        1 -> R.drawable.avatar_comerciante
        2 -> R.drawable.avatar_curioso
        3 -> R.drawable.avatar_explorador
        4 -> R.drawable.avatar_panadero
        5 -> R.drawable.avatar_chofer
        6 -> R.drawable.avatar_feriante
        else -> R.drawable.avatar_locutor
    }
}
