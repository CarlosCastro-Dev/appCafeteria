package com.example.appcafeteria.datos

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction

@Dao
interface CategoriaDao {
    /** Inserta una categoría y devuelve su id. */
    @Insert
    suspend fun insertar(categoria: Categoria): Long

    /** Todas las categorías, por nombre. */
    @Query("SELECT * FROM categorias ORDER BY nombre")
    suspend fun todas(): List<Categoria>

    /** La categoría con ese nombre; null si no existe. */
    @Query("SELECT * FROM categorias WHERE nombre = :nombre")
    suspend fun buscarPorNombre(nombre: String): Categoria?
}

@Dao
interface ProductoDao {
    @Insert
    suspend fun insertar(producto: Producto): Long

    /** Borra el producto con ese id. Sus extras se borran por el CASCADE. */
    @Query("DELETE FROM productos WHERE id = :id")
    suspend fun borrar(id: Long)

    /** Todos los productos por nombre, sin distinguir mayúsculas. */
    @Query("SELECT * FROM productos ORDER BY nombre COLLATE NOCASE")
    suspend fun todos(): List<Producto>

    @Query("SELECT * FROM productos WHERE disponible = 1 ORDER BY nombre COLLATE NOCASE")
    suspend fun disponibles(): List<Producto>

    @Query("UPDATE productos SET disponible = :disponible WHERE id = :id")
    suspend fun marcarDisponible(id: Long, disponible: Boolean)

    /** Un producto con su categoría y sus extras; null si no existe. */
    @Transaction        // Room hace varias consultas: así se leen todas a la vez
    @Query("SELECT * FROM productos WHERE id = :id")
    suspend fun buscar(id: Long): ProductoCompleto?
}

@Dao
interface ExtraDao {
    /** Inserta varios extras de una vez (en una sola transacción). */
    @Insert
    suspend fun insertarTodos(extras: List<Extra>)

    @Query("SELECT * FROM extras WHERE productoId = :productoId ORDER BY id")
    suspend fun deProducto(productoId: Long): List<Extra>
}