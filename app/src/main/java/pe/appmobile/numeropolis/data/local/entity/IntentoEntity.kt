package pe.appmobile.numeropolis.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/** Cada vez que el niño resuelve (o falla) un problema, queda un registro real aquí. */
@Entity(
    tableName = "intento",
    foreignKeys = [
        ForeignKey(
            entity = ProblemaEntity::class,
            parentColumns = ["id"],
            childColumns = ["problemaId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("problemaId")]
)
data class IntentoEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val problemaId: Long,
    val fueCorrectoPrimerIntento: Boolean,
    val pidioPista: Boolean,
    val fechaHoraEpochMillis: Long
)
