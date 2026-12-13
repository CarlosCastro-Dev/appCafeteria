package com.example.appcafeteria.datos

import android.content.Context
import android.database.sqlite.SQLiteConstraintException
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import kotlin.collections.get

@RunWith(AndroidJUnit4::class)
class CafeteriaDatabaseTest {

    private lateinit var db: CafeteriaDatabase
    private lateinit var repo: ProductosRepositorio
    private var calientes = 0L                    // id de la categoría Bebidas calientes

    /** Antes de cada test: base de datos vacía, en memoria, con una categoría. */
    @Before
    fun crear(): Unit = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, CafeteriaDatabase::class.java).build()
        repo = ProductosRepositorio(db)
        calientes = db.categoriaDao().insertar(Categoria(nombre = "Bebidas calientes"))
    }

    /** Después de cada test: se cierra y desaparece. */
    @After
    fun cerrar() {
        db.close()
    }

    @Test
    fun guardarYBuscarUnProducto(): Unit = runBlocking {
        val id = repo.guardar("Café con leche", 1.50, calientes,
            mapOf("Leche de avena" to 0.30, "Nata" to 0.50))

        val leido = repo.buscar(id)!!
        assertEquals("Café con leche", leido.producto.nombre)
        assertEquals(1.50, leido.producto.precio, 0.001)   // con decimales, se da un margen
        assertEquals("Bebidas calientes", leido.categoria.nombre)
        assertEquals(2, leido.extras.size)
    }

    @Test
    fun losProductosSalenOrdenadosPorNombre(): Unit = runBlocking {
        repo.guardar("Té", 1.20, calientes, emptyMap())
        repo.guardar("chocolate", 2.00, calientes, emptyMap())

        val nombres = repo.productos(soloDisponibles = false).map { it.nombre }
        assertEquals(listOf("chocolate", "Té"), nombres)
    }

    @Test
    fun soloDisponibles(): Unit = runBlocking {
        val cafe = repo.guardar("Café", 1.20, calientes, emptyMap())
        repo.guardar("Té", 1.20, calientes, emptyMap())
        repo.marcarDisponible(cafe, false)         // el café se ha agotado

        val disponibles = repo.productos(soloDisponibles = true)
        assertEquals(1, disponibles.size)
        assertEquals("Té", disponibles[0].nombre)
    }

    @Test
    fun borrarUnProductoBorraSusExtras(): Unit = runBlocking {
        val id = repo.guardar("Café", 1.20, calientes, mapOf("Nata" to 0.50))

        repo.borrar(id)

        assertNull(repo.buscar(id))
        assertTrue(db.extraDao().deProducto(id).isEmpty())
    }

    /** La clave ajena no deja guardar un producto con una categoría que no existe. */
    @Test(expected = SQLiteConstraintException::class)
    fun noSePuedeUsarUnaCategoriaQueNoExiste(): Unit = runBlocking {
        db.productoDao().insertar(Producto(nombre = "Café", precio = 1.20, categoriaId = 999))
    }
}