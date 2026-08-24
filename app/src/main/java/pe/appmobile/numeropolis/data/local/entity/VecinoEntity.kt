package pe.appmobile.numeropolis.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/** Un vecino del Álbum. [descripcionDesbloqueo] guarda QUÉ hizo el niño para ganarlo. */
@Entity(tableName = "vecino")
data class VecinoEntity(
    @PrimaryKey val id: String,
    val nombre: String,
    val oficio: String,
    val barrioId: String,
    val desbloqueado: Boolean = false,
    val descripcionDesbloqueo: String? = null,
    val fechaDesbloqueoEpochMillis: Long? = null
)
