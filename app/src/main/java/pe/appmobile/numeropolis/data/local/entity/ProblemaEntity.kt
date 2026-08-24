package pe.appmobile.numeropolis.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Un reto de un barrio. [parametros] y [respuesta] van codificados como
 * "clave:valor|clave:valor" (ver [pe.appmobile.numeropolis.data.local.CodecParametros])
 * porque cada barrio necesita campos numéricos distintos y no vale la pena
 * una tabla con quince columnas casi siempre vacías.
 */
@Entity(
    tableName = "problema",
    foreignKeys = [
        ForeignKey(
            entity = BarrioEntity::class,
            parentColumns = ["id"],
            childColumns = ["barrioId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("barrioId")]
)
data class ProblemaEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val barrioId: String,
    val dificultad: String,
    val enunciado: String,
    val parametros: String,
    val respuesta: String
)
