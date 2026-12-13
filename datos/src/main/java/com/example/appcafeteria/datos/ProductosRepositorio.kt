package com.example.appcafeteria.datos

import androidx.room.withTransaction

/** Lo que la app puede hacer con su carta. La app no ve SQL ni DAO. */
class ProductosRepositorio(private val db: CafeteriaDatabase) {

    suspend fun categorias(): List<Categoria> = db.categoriaDao().todas()

    suspend fun categoria(nombre: String): Categoria? = db.categoriaDao().buscarPorNombre(nombre)

    /** Guarda un producto con sus extras (nombre → precio), todo o nada. Devuelve su id. */
    suspend fun guardar(nombre: String, precio: Double, categoriaId: Long,
                        extras: Map<String, Double>): Long =
        db.withTransaction {
            val id = db.productoDao().insertar(
                Producto(nombre = nombre, precio = precio, categoriaId = categoriaId))
            db.extraDao().insertarTodos(
                extras.map { (nombreExtra, precioExtra) ->
                    Extra(productoId = id, nombre = nombreExtra, precio = precioExtra) })
            id
        }

    suspend fun productos(soloDisponibles: Boolean): List<Producto> =
        if (soloDisponibles) db.productoDao().disponibles() else db.productoDao().todos()

    suspend fun buscar(id: Long): ProductoCompleto? = db.productoDao().buscar(id)

    suspend fun marcarDisponible(id: Long, disponible: Boolean) =
        db.productoDao().marcarDisponible(id, disponible)

    suspend fun borrar(id: Long) = db.productoDao().borrar(id)
}