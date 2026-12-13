package com.example.appcafeteria

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.CheckBox
import android.widget.ImageButton
import android.widget.RadioGroup
import android.widget.SeekBar
import android.widget.Switch
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.appcafeteria.datos.CafeteriaDatabase
import com.example.appcafeteria.datos.ProductosRepositorio
import kotlinx.coroutines.launch

private lateinit var db: CafeteriaDatabase
private lateinit var repo: ProductosRepositorio
class DetalleActivity : AppCompatActivity() {
    private var nombre = ""//Representa al nombre del producto
    private var precio = 0.0//Representa al precio del producto


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_detalle)

        db = CafeteriaDatabase.crear(this)
        repo = ProductosRepositorio(db)

        val id = intent.getLongExtra(EXTRA_ID, -1L)

        lifecycleScope.launch {

            val productoCompleto = repo.buscar(id)

            if (productoCompleto != null) {

                val producto = productoCompleto.producto
                nombre = producto.nombre
                precio = producto.precio
                totalDinamico()

                findViewById<TextView>(R.id.tvNombre).text = producto.nombre

                findViewById<TextView>(R.id.tvPrecio).text =
                    "Precio base: %.2f €".format(producto.precio)
                Log.d("Cafe","Nombre ${producto.nombre}, Precio: %.2f €".format(producto.precio))

            } else {
                Toast.makeText(
                    this@DetalleActivity,
                    "No se ha encontrado el producto",
                    Toast.LENGTH_SHORT
                ).show()

                finish()
            }
        }
        var totalIncremental=0.0
        findViewById<RadioGroup>(R.id.rgTamaño).setOnCheckedChangeListener { _, _ ->
            totalDinamico()
        }
        findViewById<CheckBox>(R.id.cbExtra).setOnCheckedChangeListener { _, _ ->
            totalDinamico()
        }
        findViewById<SeekBar>(R.id.sbAzucar).setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {

            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                findViewById<TextView>(R.id.tvAzucar).text = "Azúcar: $progress sobres"
            }

            override fun onStartTrackingTouch(seekBar: SeekBar?) {}

            override fun onStopTrackingTouch(seekBar: SeekBar?) {}

        })

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        findViewById<Button>(R.id.btnAñadir).setOnClickListener {
            val tamaño = findViewById<RadioGroup>(R.id.rgTamaño).checkedRadioButtonId
            val tamCafeTexto = when(tamaño) {
                R.id.rbMediano -> "mediano"
                R.id.rbGrande -> "grande"
                else -> "pequeño"
            }
            val tamCafe = when(tamaño) {
                R.id.rbMediano -> 0.3
                R.id.rbGrande -> 0.6
                else -> 0.0
            }
            val marcado = findViewById<CheckBox>(R.id.cbExtra).isChecked
            val valorExtra = when(marcado) {
                true -> 0.5
                else -> 0.0
            }
            val paraLlevar = findViewById<Switch>(R.id.swLlevar).isChecked
            val azucar = findViewById<SeekBar>(R.id.sbAzucar).progress
            val txtAzucar = when(azucar) {
                1 -> " Azucar: "+azucar+" sobres"
                2 -> " Azucar: "+azucar+" sobres"
                3 -> " Azucar: "+azucar+" sobres"
                else -> ""
            }
            val total = precio + tamCafe + valorExtra
            val resumen = "$nombre $tamCafeTexto"
            val resumenFinal = when(marcado) {
                true -> "$resumen con nata"
                else -> resumen
            }
            val mensaje = when(paraLlevar) {
                true -> "$resumenFinal$txtAzucar, para llevar: ${"%.2f €".format(total)}"
                else -> "$resumenFinal$txtAzucar: ${"%.2f €".format(total)}"
            }
            Toast.makeText(this, mensaje, Toast.LENGTH_LONG).show()
            totalIncremental+=total
            Log.d("Cafe","Total: $%.2f €".format(totalIncremental))
            findViewById<TextView>(R.id.tvTotal).text="Total a pagar: ${"%.2f €".format(totalIncremental)}"
        }
        findViewById<Button>(R.id.btnVolver).setOnClickListener {
            this.finish()
        }
        findViewById<ImageButton>(R.id.btnAtras).setOnClickListener {
            this.finish()
        }
    }

    override fun onDestroy() {
        db.close()
        super.onDestroy()
    }
    private fun totalDinamico() {
        val tamaño = findViewById<RadioGroup>(R.id.rgTamaño).checkedRadioButtonId
        val tamCafeTexto = when(tamaño) {
            R.id.rbMediano -> "mediano"
            R.id.rbGrande -> "grande"
            else -> "pequeño"
        }
        val tamCafe = when (tamaño) {
            R.id.rbMediano -> 0.3
            R.id.rbGrande -> 0.6
            else -> 0.0
        }

        val marcado = findViewById<CheckBox>(R.id.cbExtra).isChecked

        val valorExtra = when(marcado) {
            true -> 0.5
            else -> 0.0
        }
        val total = precio + tamCafe + valorExtra
        findViewById<TextView>(R.id.tvTotal).text = "Total a pagar: ${"%.2f €".format(total)}"
        Log.d("Cafe","Precio a pagar: ${"%.2f €".format(total)}")

    }
    companion object {
        const val EXTRA_NOMBRE = "nombre"
        const val EXTRA_PRECIO = "precio"
        const val EXTRA_ID = "id"

    }

}