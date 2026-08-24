package pe.appmobile.numeropolis.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import pe.appmobile.numeropolis.data.local.entity.IntentoEntity

@Dao
interface IntentoDao {
    @Insert
    suspend fun registrar(intento: IntentoEntity): Long

    @Query("SELECT COUNT(*) FROM intento")
    suspend fun contarTotal(): Int

    /** Racha de aciertos consecutivos al primer intento, contando desde el más reciente. */
    @Query("SELECT fueCorrectoPrimerIntento FROM intento ORDER BY fechaHoraEpochMillis DESC")
    suspend fun obtenerHistorialOrdenado(): List<Boolean>

    @Query("SELECT pidioPista FROM intento ORDER BY fechaHoraEpochMillis DESC")
    suspend fun obtenerPistasOrdenado(): List<Boolean>
}
