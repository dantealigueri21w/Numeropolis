package pe.appmobile.numeropolis.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import pe.appmobile.numeropolis.data.local.dao.BarrioDao
import pe.appmobile.numeropolis.data.local.dao.DatoCiudadDao
import pe.appmobile.numeropolis.data.local.dao.InsigniaDao
import pe.appmobile.numeropolis.data.local.dao.IntentoDao
import pe.appmobile.numeropolis.data.local.dao.PerfilDao
import pe.appmobile.numeropolis.data.local.dao.ProblemaDao
import pe.appmobile.numeropolis.data.local.dao.RachaDao
import pe.appmobile.numeropolis.data.local.dao.VecinoDao
import pe.appmobile.numeropolis.data.local.entity.BarrioEntity
import pe.appmobile.numeropolis.data.local.entity.DatoCiudadEntity
import pe.appmobile.numeropolis.data.local.entity.InsigniaEntity
import pe.appmobile.numeropolis.data.local.entity.IntentoEntity
import pe.appmobile.numeropolis.data.local.entity.PerfilEntity
import pe.appmobile.numeropolis.data.local.entity.ProblemaEntity
import pe.appmobile.numeropolis.data.local.entity.RachaEntity
import pe.appmobile.numeropolis.data.local.entity.VecinoEntity

@Database(
    entities = [
        PerfilEntity::class,
        BarrioEntity::class,
        ProblemaEntity::class,
        IntentoEntity::class,
        VecinoEntity::class,
        InsigniaEntity::class,
        DatoCiudadEntity::class,
        RachaEntity::class
    ],
    version = 1,
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun perfilDao(): PerfilDao
    abstract fun barrioDao(): BarrioDao
    abstract fun problemaDao(): ProblemaDao
    abstract fun intentoDao(): IntentoDao
    abstract fun vecinoDao(): VecinoDao
    abstract fun insigniaDao(): InsigniaDao
    abstract fun datoCiudadDao(): DatoCiudadDao
    abstract fun rachaDao(): RachaDao

    companion object {
        @Volatile private var instancia: AppDatabase? = null

        fun obtener(context: Context): AppDatabase {
            return instancia ?: synchronized(this) {
                instancia ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "numeropolis.db"
                ).build().also { instancia = it }
            }
        }
    }
}
