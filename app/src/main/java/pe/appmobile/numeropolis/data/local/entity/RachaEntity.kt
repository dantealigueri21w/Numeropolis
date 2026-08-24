package pe.appmobile.numeropolis.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/** Fila única (id fijo = 1). [ultimaFechaJuegoEpochDay] es LocalDate.toEpochDay(). */
@Entity(tableName = "racha")
data class RachaEntity(
    @PrimaryKey val id: Int = 1,
    val rachaActual: Int = 0,
    val ultimaFechaJuegoEpochDay: Long? = null
)
