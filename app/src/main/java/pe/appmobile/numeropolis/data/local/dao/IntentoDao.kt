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

    /** Aciertos al primer intento de UN barrio, del más reciente al más antiguo. */
    @Query(
        """
        SELECT i.fueCorrectoPrimerIntento FROM intento i
        INNER JOIN problema p ON p.id = i.problemaId
        WHERE p.barrioId = :barrioId
        ORDER BY i.fechaHoraEpochMillis DESC
        """
    )
    suspend fun obtenerHistorialDeBarrio(barrioId: String): List<Boolean>

    /** Cuántos retos de un barrio se acertaron al primer intento. */
    @Query(
        """
        SELECT COUNT(*) FROM intento i
        INNER JOIN problema p ON p.id = i.problemaId
        WHERE p.barrioId = :barrioId AND i.fueCorrectoPrimerIntento = 1
        """
    )
    suspend fun contarAciertosDeBarrio(barrioId: String): Int
}
