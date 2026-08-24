package pe.appmobile.numeropolis.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "barrio")
data class BarrioEntity(
    @PrimaryKey val id: String,
    val nombre: String,
    val estado: String,
    val problemasResueltos: Int = 0,
    val aciertosPrimerIntento: Int = 0,
    val orden: Int
)
