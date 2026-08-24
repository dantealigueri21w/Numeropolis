package pe.appmobile.numeropolis.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "insignia")
data class InsigniaEntity(
    @PrimaryKey val id: String,
    val nombre: String,
    val descripcion: String,
    val obtenida: Boolean = false,
    val fechaObtencionEpochMillis: Long? = null
)
