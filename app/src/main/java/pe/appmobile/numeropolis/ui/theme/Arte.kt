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
        "vuelto_exacto" -> R.drawable.insignia_vuelto_exacto
        "buen_ojo" -> R.drawable.insignia_buen_ojo
        "manos_de_masa" -> R.drawable.insignia_manos_de_masa
        "a_plomo" -> R.drawable.insignia_a_plomo
        "puntual" -> R.drawable.insignia_puntual
        "corazonada" -> R.drawable.insignia_corazonada
        "bien_repartido" -> R.drawable.insignia_bien_repartido
        "simetria" -> R.drawable.insignia_simetria
        else -> R.drawable.insignia_voz_de_la_ciudad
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
        0 -> R.drawable.avatar_01
        1 -> R.drawable.avatar_02
        2 -> R.drawable.avatar_03
        3 -> R.drawable.avatar_04
        4 -> R.drawable.avatar_05
        5 -> R.drawable.avatar_06
        6 -> R.drawable.avatar_07
        7 -> R.drawable.avatar_08
        8 -> R.drawable.avatar_09
        9 -> R.drawable.avatar_10
        10 -> R.drawable.avatar_11
        11 -> R.drawable.avatar_12
        12 -> R.drawable.avatar_13
        13 -> R.drawable.avatar_14
        14 -> R.drawable.avatar_15
        15 -> R.drawable.avatar_16
        16 -> R.drawable.avatar_17
        17 -> R.drawable.avatar_18
        18 -> R.drawable.avatar_19
        19 -> R.drawable.avatar_20
        20 -> R.drawable.avatar_21
        21 -> R.drawable.avatar_22
        22 -> R.drawable.avatar_23
        else -> R.drawable.avatar_24
    }

    @DrawableRes
    val objetoCaja = R.drawable.objeto_caja_almacen

    /**
     * Las baldosas de La Plaza distinguen el patrón ya dado de la baldosa que
     * el niño está construyendo — antes eran dos colores planos de Compose
     * (naranja para el patrón, verde para la respuesta); esto conserva esa
     * misma señal con ilustraciones reales. No cicla por posición: el color
     * es intencional, no decorativo.
     */
    @DrawableRes val objetoBaldosaPatron = R.drawable.objeto_baldosa_naranja
    @DrawableRes val objetoBaldosaRespuesta = R.drawable.objeto_baldosa_verde
}
