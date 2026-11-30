package com.example.sosphone

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.NumberPicker
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import java.util.Calendar

class ConfigActivity : AppCompatActivity() {

    private lateinit var pickerMes: NumberPicker
    private lateinit var pickerDia: NumberPicker
    private lateinit var pickerAnio: NumberPicker

    private val meses = arrayOf(
        "Ene", "Feb", "Mar", "Abr",
        "May", "Jun", "Jul", "Ago",
        "Sep", "Oct", "Nov", "Dic"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_conf)

        val preferencias = getSharedPreferences("MisPrefs", MODE_PRIVATE)

        val etTelefono = findViewById<EditText>(R.id.etTelefonoConfig)

        pickerMes = findViewById(R.id.pickerMes)
        pickerDia = findViewById(R.id.pickerDia)
        pickerAnio = findViewById(R.id.pickerAnio)

        etTelefono.setText(preferencias.getString("telefono", ""))

        val calendario = Calendar.getInstance()
        val fechaGuardada = preferencias.getLong("fecha_sesion", 0L)

        if (fechaGuardada > 0L) {
            calendario.timeInMillis = fechaGuardada
        }

        pickerMes.minValue = 0
        pickerMes.maxValue = 11
        pickerMes.displayedValues = meses

        pickerAnio.minValue = 2020
        pickerAnio.maxValue = 2100

        pickerMes.value = calendario.get(Calendar.MONTH)
        pickerAnio.value = calendario.get(Calendar.YEAR)

        pickerDia.minValue = 1
        pickerDia.maxValue = calendario.getActualMaximum(Calendar.DAY_OF_MONTH)
        pickerDia.value = calendario.get(Calendar.DAY_OF_MONTH)

        pickerMes.setOnValueChangedListener { _, _, _ ->
            actualizarDias()
        }

        pickerAnio.setOnValueChangedListener { _, _, _ ->
            actualizarDias()
        }

        findViewById<Button>(R.id.btnGuardarConfig).setOnClickListener {

            val telefono = etTelefono.text.toString().trim()

            if (telefono.isNotEmpty() &&
                telefono.count { it.isDigit() } < 6
            ) {
                etTelefono.error = "Introduce un teléfono válido"
                return@setOnClickListener
            }

            val fecha = Calendar.getInstance()

            fecha.set(
                pickerAnio.value,
                pickerMes.value,
                pickerDia.value,
                12,
                0,
                0
            )

            fecha.set(Calendar.MILLISECOND, 0)

            preferencias.edit()
                .putString("telefono", telefono)
                .putLong("fecha_sesion", fecha.timeInMillis)
                .apply()

            Toast.makeText(
                this,
                "Configuración guardada",
                Toast.LENGTH_SHORT
            ).show()

            startActivity(Intent(this, MainActivity::class.java))
            finish()
        }
    }

    private fun actualizarDias() {

        val diaAnterior = pickerDia.value

        val calendario = Calendar.getInstance()
        calendario.set(Calendar.YEAR, pickerAnio.value)
        calendario.set(Calendar.MONTH, pickerMes.value)

        val maximo = calendario.getActualMaximum(Calendar.DAY_OF_MONTH)

        pickerDia.maxValue = maximo
        pickerDia.value = diaAnterior.coerceIn(1, maximo)
    }
}
