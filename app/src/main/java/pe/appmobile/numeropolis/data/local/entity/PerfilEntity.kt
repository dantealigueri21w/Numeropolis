package pe.appmobile.numeropolis.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/** Fila única (id fijo = 1). Nunca guarda nombre real: solo alias y un avatar local. */
@Entity(tableName = "perfil")
data class PerfilEntity(
    @PrimaryKey val id: Int = 1,
    val alias: String,
    val avatarId: Int
)
