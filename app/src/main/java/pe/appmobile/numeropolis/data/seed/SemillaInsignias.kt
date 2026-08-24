package pe.appmobile.numeropolis.data.seed

import pe.appmobile.numeropolis.data.local.entity.InsigniaEntity
import pe.appmobile.numeropolis.domain.model.Insignia

object SemillaInsignias {
    val insignias = listOf(
        InsigniaEntity(Insignia.PRIMER_VECINO.id, "Primer Vecino", "Resolviste tu primer reto y un vecino se mudó a tu ciudad."),
        InsigniaEntity(Insignia.VUELTO_EXACTO.id, "Vuelto Exacto", "Diste el vuelto exacto 5 veces seguidas en el Mercado."),
        InsigniaEntity(Insignia.BUEN_OJO.id, "Buen Ojo", "Resolviste 3 retos seguidos sin pedir ninguna pista."),
        InsigniaEntity(Insignia.MANOS_DE_MASA.id, "Manos de Masa", "Completaste todos los retos de la Panadería."),
        InsigniaEntity(Insignia.A_PLOMO.id, "A Plomo", "Completaste todos los retos de la Obra."),
        InsigniaEntity(Insignia.PUNTUAL.id, "Puntual", "Completaste todos los retos del Paradero."),
        InsigniaEntity(Insignia.CORAZONADA.id, "Corazonada", "Acertaste 5 predicciones en la Feria."),
        InsigniaEntity(Insignia.BIEN_REPARTIDO.id, "Bien Repartido", "Completaste todos los retos del Almacén."),
        InsigniaEntity(Insignia.SIMETRIA.id, "Simetría", "Completaste todos los retos de la Plaza."),
        InsigniaEntity(Insignia.VOZ_DE_LA_CIUDAD.id, "Voz de la Ciudad", "Publicaste tu primer gráfico en la Radio Municipal.")
    )
}
