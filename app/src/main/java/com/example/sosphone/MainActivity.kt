package com.example.sosphone

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.AlarmClock
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_TELEFONO = "EXTRA_TELEFONO"
    }

    private var telefonoRecibido = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_ppal)

        val preferencias = getSharedPreferences("MisPrefs", MODE_PRIVATE)

        telefonoRecibido = intent.getStringExtra(EXTRA_TELEFONO)
            ?: preferencias.getString("telefono", "").orEmpty()

        val urlInput = findViewById<EditText>(R.id.etUrl)

        val fecha = preferencias.getLong("fecha_sesion", 0L)

        findViewById<TextView>(R.id.tvFechaConfig).text =
            if (fecha > 0L) {
                "Día de sesión: " +
                        SimpleDateFormat("dd", Locale("es", "ES")).format(Date(fecha))
            } else {
                "Configura tu día de sesión"
            }

        findViewById<Button>(R.id.btnLlamada).setOnClickListener {
            val intent = Intent(this, LlamadaActivity::class.java)
            intent.putExtra(LlamadaActivity.EXTRA_PHONE_NUMBER, telefonoRecibido)
            startActivity(intent)
        }

        findViewById<Button>(R.id.btnUrl).setOnClickListener {
            var direccion = urlInput.text.toString().trim()

            if (direccion.isBlank()) {
                direccion = "https://www.android.com"
            }

            if (!direccion.startsWith("http://") &&
                !direccion.startsWith("https://")) {
                direccion = "https://$direccion"
            }

            try {
                startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(direccion)))
            } catch (e: Exception) {
                Toast.makeText(
                    this,
                    "No se ha encontrado un navegador",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

        findViewById<Button>(R.id.btnAlarma).setOnClickListener {
            val alarmaIntent = Intent(AlarmClock.ACTION_SET_TIMER).apply {
                putExtra(AlarmClock.EXTRA_LENGTH, 120)
                putExtra(AlarmClock.EXTRA_MESSAGE, "Alarma SOSPhone")
                putExtra(AlarmClock.EXTRA_SKIP_UI, false)
            }

            try {
                startActivity(alarmaIntent)
            } catch (e: Exception) {
                Toast.makeText(
                    this,
                    "No se puede abrir el reloj",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

        findViewById<Button>(R.id.btnExtra).setOnClickListener {
            val emailIntent = Intent(Intent.ACTION_SENDTO).apply {
                data = Uri.parse("mailto:")
                putExtra(Intent.EXTRA_SUBJECT, "Contacto desde SOSPhone")
                putExtra(
                    Intent.EXTRA_TEXT,
                    "Hola, estoy utilizando SOSPhone."
                )
            }

            try {
                startActivity(emailIntent)
            } catch (e: Exception) {
                Toast.makeText(
                    this,
                    "No hay aplicación de correo instalada",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

        findViewById<Button>(R.id.btnBaraja).setOnClickListener {
            startActivity(Intent(this, BarajaActivity::class.java))
        }

        findViewById<Button>(R.id.btnChistes).setOnClickListener {
            startActivity(Intent(this, ChistesActivity::class.java))
        }

        findViewById<Button>(R.id.btnConfiguracion).setOnClickListener {
            startActivity(Intent(this, ConfigActivity::class.java))
            finish()
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        telefonoRecibido = intent.getStringExtra(EXTRA_TELEFONO)
            ?: telefonoRecibido
    }
}
