package com.example.appcafeteria.datos

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/** Una categoría de la carta: Bebidas calientes, Bebidas frías, Comida o Postres. */
@Entity(
    tableName = "categorias",
    indices = [Index(value = ["nombre"], unique = true)]   // no se repiten nombres
)
data class Categoria(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,     // 0: lo pone SQLite al insertar
    val nombre: String
)

/** Un producto de la carta. categoriaId es la clave ajena a categorias. */
@Entity(
    tableName = "productos",
    foreignKeys = [ForeignKey(
        entity = Categoria::class,
        parentColumns = ["id"],
        childColumns = ["categoriaId"],
        onDelete = ForeignKey.RESTRICT      // no se puede borrar una categoría con productos
    )],
    indices = [Index("categoriaId")]        // índice para la clave ajena
)
data class Producto(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val nombre: String,
    val precio: Double,                     // en euros
    val categoriaId: Long,
    val disponible: Boolean = true          // Room lo guarda como 0 o 1
)

/** Un extra de un producto, con su precio. Se borra al borrar su producto. */
@Entity(
    tableName = "extras",
    foreignKeys = [ForeignKey(
        entity = Producto::class,
        parentColumns = ["id"],
        childColumns = ["productoId"],
        onDelete = ForeignKey.CASCADE       // borrar el producto borra sus extras
    )],
    indices = [Index("productoId")]
)
data class Extra(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val productoId: Long,
    val nombre: String,
    val precio: Double
)