package pe.appmobile.numeropolis.data.seed

import pe.appmobile.numeropolis.data.local.entity.BarrioEntity
import pe.appmobile.numeropolis.domain.model.EstadoBarrio

object SemillaBarrios {

    /** Mercado y Panadería empiezan abiertos; el resto se desbloquea jugando. */
    val barrios = listOf(
        BarrioEntity("mercado", "El Mercado", EstadoBarrio.DISPONIBLE.name, orden = 1),
        BarrioEntity("panaderia", "La Panadería", EstadoBarrio.DISPONIBLE.name, orden = 2),
        BarrioEntity("obra", "La Obra", EstadoBarrio.BLOQUEADO.name, orden = 3),
        BarrioEntity("paradero", "El Paradero", EstadoBarrio.BLOQUEADO.name, orden = 4),
        BarrioEntity("feria", "La Feria", EstadoBarrio.BLOQUEADO.name, orden = 5),
        BarrioEntity("almacen", "El Almacén", EstadoBarrio.BLOQUEADO.name, orden = 6),
        BarrioEntity("plaza", "La Plaza", EstadoBarrio.BLOQUEADO.name, orden = 7),
        BarrioEntity("radio", "La Radio Municipal", EstadoBarrio.BLOQUEADO.name, orden = 8)
    )

    /** A qué barrios hay que completar antes de que se abra este. La Radio no usa este mapa: se abre sola al llegar a 4 barrios completados. */
    val prerequisitos: Map<String, List<String>> = mapOf(
        "obra" to listOf("mercado"),
        "paradero" to listOf("panaderia"),
        "feria" to listOf("obra"),
        "almacen" to listOf("paradero"),
        "plaza" to listOf("feria", "almacen")
    )
}
