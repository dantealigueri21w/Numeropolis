package pe.appmobile.numeropolis.data.seed

import pe.appmobile.numeropolis.data.local.entity.VecinoEntity

/** 15 vecinos, repartidos entre los 8 barrios. Se desbloquean resolviendo retos de verdad. */
object SemillaVecinos {
    val vecinos = listOf(
        VecinoEntity("rosa", "Doña Rosa", "vendedora de queso", "mercado"),
        VecinoEntity("alberto", "Don Alberto", "vendedor de papa", "mercado"),
        VecinoEntity("marcelina", "Doña Marcelina", "panadera", "panaderia"),
        VecinoEntity("julito", "Julito", "aprendiz de panadero", "panaderia"),
        VecinoEntity("wilfredo", "Maestro Wilfredo", "albañil", "obra"),
        VecinoEntity("edith", "Edith", "ingeniera de obra", "obra"),
        VecinoEntity("saturnino", "Don Saturnino", "chofer de combi", "paradero"),
        VecinoEntity("yaquelin", "Yaquelin", "controladora de horarios", "paradero"),
        VecinoEntity("epifania", "Doña Epifania", "feriante de la ruleta", "feria"),
        VecinoEntity("nestor", "Néstor", "juez de la feria", "feria"),
        VecinoEntity("ruben", "Don Rubén", "encargado del almacén", "almacen"),
        VecinoEntity("flor", "Flor", "chofer de camión", "almacen"),
        VecinoEntity("delia", "Maestra Delia", "artesana de baldosas", "plaza"),
        VecinoEntity("cirilo", "Cirilo", "jardinero de la plaza", "plaza"),
        VecinoEntity("abel", "Locutor Abel", "locutor de la Radio Municipal", "radio")
    )
}
