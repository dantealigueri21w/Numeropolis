package pe.appmobile.numeropolis.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow
import pe.appmobile.numeropolis.data.local.entity.VecinoEntity

@Dao
interface VecinoDao {
    @Query("SELECT * FROM vecino ORDER BY id")
    fun observarTodos(): Flow<List<VecinoEntity>>

    @Query("SELECT * FROM vecino WHERE barrioId = :barrioId LIMIT 1")
    suspend fun obtenerPorBarrio(barrioId: String): VecinoEntity?

    @Query("SELECT COUNT(*) FROM vecino")
    suspend fun contar(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarTodos(vecinos: List<VecinoEntity>)

    @Update
    suspend fun actualizar(vecino: VecinoEntity)
}
