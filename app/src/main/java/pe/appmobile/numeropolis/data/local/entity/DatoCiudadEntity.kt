package pe.appmobile.numeropolis.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Fila única (id fijo = 1) con totales de toda la ciudad que la Radio Municipal
 * usa además de los contadores por barrio: dinero movido, cajas repartidas,
 * predicciones acertadas, baldosas colocadas. Todo se incrementa desde acciones reales.
 */
@Entity(tableName = "dato_ciudad")
data class DatoCiudadEntity(
    @PrimaryKey val id: Int = 1,
    val totalMonedasMovidasCentimos: Long = 0,
    val totalCajasRepartidas: Int = 0,
    val totalPrediccionesAcertadasFeria: Int = 0,
    val totalBaldosasColocadas: Int = 0
)
