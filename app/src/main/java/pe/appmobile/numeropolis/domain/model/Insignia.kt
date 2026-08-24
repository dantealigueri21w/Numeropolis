package pe.appmobile.numeropolis.domain.model

/** Las 10 insignias de Numerópolis y la condición real que las desbloquea. */
enum class Insignia(val id: String) {
    PRIMER_VECINO("primer_vecino"),
    VUELTO_EXACTO("vuelto_exacto"),
    BUEN_OJO("buen_ojo"),
    MANOS_DE_MASA("manos_de_masa"),
    A_PLOMO("a_plomo"),
    PUNTUAL("puntual"),
    CORAZONADA("corazonada"),
    BIEN_REPARTIDO("bien_repartido"),
    SIMETRIA("simetria"),
    VOZ_DE_LA_CIUDAD("voz_de_la_ciudad");

    companion object {
        const val BARRIO_PANADERIA = "panaderia"
        const val BARRIO_OBRA = "obra"
        const val BARRIO_PARADERO = "paradero"
        const val BARRIO_ALMACEN = "almacen"
        const val BARRIO_PLAZA = "plaza"
    }
}
