package pe.appmobile.numeropolis.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import pe.appmobile.numeropolis.data.local.entity.ProblemaEntity

@Dao
interface ProblemaDao {
    @Query("SELECT * FROM problema WHERE barrioId = :barrioId ORDER BY id")
    suspend fun obtenerPorBarrio(barrioId: String): List<ProblemaEntity>

    @Query("SELECT * FROM problema WHERE id = :id")
    suspend fun obtenerPorId(id: Long): ProblemaEntity?

    @Query("SELECT COUNT(*) FROM problema")
    suspend fun contar(): Int

    /** Problemas que el niño falló al menos una vez, para armar el repaso real. */
    @Query(
        """
        SELECT DISTINCT p.* FROM problema p
        INNER JOIN intento i ON i.problemaId = p.id
        WHERE i.fueCorrectoPrimerIntento = 0
        ORDER BY i.fechaHoraEpochMillis DESC
        LIMIT :maximo
        """
    )
    suspend fun obtenerParaRepaso(maximo: Int = 20): List<ProblemaEntity>

    /** Los retos fallados de UN barrio, para repasar sin salir de su mecánica. */
    @Query(
        """
        SELECT DISTINCT p.* FROM problema p
        INNER JOIN intento i ON i.problemaId = p.id
        WHERE i.fueCorrectoPrimerIntento = 0 AND p.barrioId = :barrioId
        ORDER BY p.id
        """
    )
    suspend fun obtenerRepasoDeBarrio(barrioId: String): List<ProblemaEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarTodos(problemas: List<ProblemaEntity>)
}
