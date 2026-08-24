package pe.appmobile.numeropolis.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow
import pe.appmobile.numeropolis.data.local.entity.DatoCiudadEntity

@Dao
interface DatoCiudadDao {
    @Query("SELECT * FROM dato_ciudad WHERE id = 1")
    fun observar(): Flow<DatoCiudadEntity?>

    @Query("SELECT * FROM dato_ciudad WHERE id = 1")
    suspend fun obtener(): DatoCiudadEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun inicializar(dato: DatoCiudadEntity = DatoCiudadEntity())

    @Update
    suspend fun actualizar(dato: DatoCiudadEntity)
}
