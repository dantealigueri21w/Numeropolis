package pe.appmobile.numeropolis.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow
import pe.appmobile.numeropolis.data.local.entity.InsigniaEntity

@Dao
interface InsigniaDao {
    @Query("SELECT * FROM insignia ORDER BY id")
    fun observarTodas(): Flow<List<InsigniaEntity>>

    @Query("SELECT * FROM insignia WHERE obtenida = 1")
    suspend fun obtenerGanadas(): List<InsigniaEntity>

    @Query("SELECT COUNT(*) FROM insignia")
    suspend fun contar(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarTodas(insignias: List<InsigniaEntity>)

    @Update
    suspend fun actualizar(insignia: InsigniaEntity)
}
