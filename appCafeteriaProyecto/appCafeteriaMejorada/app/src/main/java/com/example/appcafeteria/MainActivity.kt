package com.example.appcafeteria

import android.content.Intent
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import kotlin.math.sqrt

class MainActivity : AppCompatActivity(), SensorEventListener {
    private lateinit var sensorManager: SensorManager
    private var acelerometro: Sensor? = null
    private var ultimoAgitado = 0L// indica que el valor va a ser de tipo long
    private lateinit var mensaje: AlertDialog.Builder
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)



        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        sensorManager = getSystemService(SensorManager::class.java)
        acelerometro = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        mensaje = AlertDialog.Builder(this)
        configurarBoton(R.id.btnVer1, "Café con leche", 1.50)
        configurarBoton(R.id.btnVer2, "Capuchino",2.00)
        configurarBoton(R.id.btnVer3,"Chocolate caliente",2.20)
        configurarBoton(R.id.btnVer4,"Té verde",1.40)

    }

    private fun configurarBoton(idBoton: Int, nombre: String, precio: Double) {



        findViewById<Button>(idBoton).setOnClickListener {
            val aDetalle = Intent(this, DetalleActivity::class.java).apply {
                putExtra(DetalleActivity.EXTRA_NOMBRE, nombre)
                putExtra(DetalleActivity.EXTRA_PRECIO,precio)
            }
            startActivity(aDetalle)
            // Intent explícito: de esta pantalla a DetalleActivity
        }
        findViewById<Button>(idBoton).setOnLongClickListener {
            val contenidoToast = when (nombre) {
                "Café con leche" -> "$nombre, el de toda la vida, sin mas :)"
                "Capuchino" -> "$nombre, el cafe italiano por excelencia"
                "Chocolate caliente" -> "$nombre, la bebida ideal para los dias mas frios y los apasionados del dulce"
                "Té verde" -> "$nombre, infusion relajante con un ligero toque de limón"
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
            mensaje.setTitle("Vaciar pedido").setMessage("¿Seguro que quieres vaciar el pedido?").setPositiveButton("Sí", null)
                .setNegativeButton("No", null)
                .show()
        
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
    companion object {
        const val EXTRA_UNIDADES=0
    }
}