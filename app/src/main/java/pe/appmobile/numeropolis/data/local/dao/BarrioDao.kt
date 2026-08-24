package pe.appmobile.numeropolis.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow
import pe.appmobile.numeropolis.data.local.entity.BarrioEntity

@Dao
interface BarrioDao {
    @Query("SELECT * FROM barrio ORDER BY orden")
    fun observarTodos(): Flow<List<BarrioEntity>>

    @Query("SELECT * FROM barrio ORDER BY orden")
    suspend fun obtenerTodos(): List<BarrioEntity>

    @Query("SELECT * FROM barrio WHERE id = :barrioId")
    suspend fun obtenerPorId(barrioId: String): BarrioEntity?

    @Query("SELECT COUNT(*) FROM barrio")
    suspend fun contar(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarTodos(barrios: List<BarrioEntity>)

    @Update
    suspend fun actualizar(barrio: BarrioEntity)
}
