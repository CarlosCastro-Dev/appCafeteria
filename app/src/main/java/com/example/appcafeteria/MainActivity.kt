package com.example.appcafeteria

import android.content.Intent
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.appcafeteria.datos.CafeteriaDatabase
import com.example.appcafeteria.datos.Producto
import com.example.appcafeteria.datos.ProductosRepositorio
import kotlinx.coroutines.launch
import kotlin.math.sqrt

class MainActivity : AppCompatActivity(), SensorEventListener {
    private lateinit var sensorManager: SensorManager
    private var acelerometro: Sensor? = null
    private var ultimoAgitado = 0L// indica que el valor va a ser de tipo long

    private lateinit var db: CafeteriaDatabase//Variable que alberga la BD de la app
    private lateinit var repo: ProductosRepositorio
    private var productos: List<Producto> = emptyList()//Lista que almacena los productos, se pone vacia por defecto y en el metodo se la llena


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        db = CafeteriaDatabase.crear(this)
        repo = ProductosRepositorio(db)
        cargarCartaInicial()

        setSupportActionBar(findViewById(R.id.barraMenu))
        supportActionBar?.setDisplayShowTitleEnabled(false)



        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        sensorManager = getSystemService(SensorManager::class.java)
        acelerometro = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)





    }

    override fun onDestroy() {//Metodo que cierra la BD
        db.close()
        super.onDestroy()
    }
    private suspend fun mostrarCarta() {
        productos = repo.productos(soloDisponibles = false)      // en segundo plano
        val nombres = listOf(
            findViewById<TextView>(R.id.tvCafe),
            findViewById<TextView>(R.id.tvCapuchino),
            findViewById<TextView>(R.id.tvChocolate),
            findViewById<TextView>(R.id.tvTe)
        )

        val botones = listOf(
            R.id.btnVer1,
            R.id.btnVer2,
            R.id.btnVer3,
            R.id.btnVer4
        )

        nombres.forEachIndexed { i, textView ->

            if (i < productos.size) {

                val producto = productos[i]

                // Mostrar el nombre del producto
                textView.text = producto.nombre

                // Configurar su botón correspondiente
                configurarBoton(botones[i], producto)

            } else {

                // Ocultar los elementos que no tengan producto
                textView.visibility = View.GONE
                findViewById<Button>(botones[i]).visibility = View.GONE
            }
        }
    }
    private fun cargarCartaInicial() {
        lifecycleScope.launch {                                   // corrutina ligada a la Activity
            if (repo.productos(soloDisponibles = false).isEmpty()) {
                val calientes = repo.categoria("Bebidas calientes")!!.id
                val postres = repo.categoria("Postres")!!.id
                repo.guardar("Café con leche", 1.50, calientes,
                    mapOf("Leche de avena" to 0.30, "Nata" to 0.50))
                repo.guardar("Capuchino", 2.00, calientes, mapOf("Nata" to 0.50))
                repo.guardar("Té verde", 1.40, calientes, emptyMap())
                repo.guardar("Chocolate caliente", 3.50, postres, mapOf("Sirope" to 0.40))
            }
            mostrarCarta()
        }
    }
    private fun configurarBoton(idBoton: Int, producto: Producto) {



        findViewById<Button>(idBoton).setOnClickListener {
            val aDetalle = Intent(this, DetalleActivity::class.java).apply {
                putExtra(DetalleActivity.EXTRA_ID, producto.id)
            }
            startActivity(aDetalle)
            // Intent explícito: de esta pantalla a DetalleActivity
        }
        findViewById<Button>(idBoton).setOnLongClickListener {
            val contenidoToast = when (producto.nombre) {
                "Café con leche" -> "${producto.nombre}, el de toda la vida, sin mas :)"
                "Capuchino" -> "${producto.nombre}, el cafe italiano por excelencia"
                "Chocolate caliente" -> "${producto.nombre}, la bebida ideal para los dias mas frios y los apasionados del dulce"
                "Té verde" -> "${producto.nombre}, infusion relajante con un ligero toque de limón"
                else -> ""
            }
            Toast.makeText(this, contenidoToast, Toast.LENGTH_SHORT).show()
            true

        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}

    override fun onSensorChanged(event: SensorEvent) {
        val (x, y, z) = event.values
        val fuerza = sqrt(x * x + y * y + z * z) / SensorManager.GRAVITY_EARTH
        val ahora = System.currentTimeMillis()
        if (fuerza > 2.5f && ahora - ultimoAgitado > 1000) {
            ultimoAgitado = ahora
            AlertDialog.Builder(this).setTitle("Vaciar pedido").setMessage("¿Seguro que quieres vaciar el pedido?")
        }
    }

    override fun onResume() {
        super.onResume()
        acelerometro?.let {sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_UI)
        }
    }
    override fun onPause() {
        super.onPause()
        sensorManager.unregisterListener(this)
    }
    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        // Crea el menu desde kotlin sin necesidad de hacerlo en un layout porque ahi da problemas
        menuInflater.inflate(R.menu.menu_principal, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        val version = packageManager.getPackageInfo(packageName, 0).versionName

        return when (item.itemId) {
            R.id.opcionAcercaDe -> {

                AlertDialog.Builder(this).setTitle("Acerca").setMessage("Mi cafetería\nVersion: $version\nAutor: Carlos Castro")
                    .setPositiveButton("Aceptar", null).show()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

}