package com.example.sosphone

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.os.Build
import android.provider.AlarmClock


class MainActivity : AppCompatActivity() {
    companion object { const val EXTRA_TELEFONO = "EXTRA_TELEFONO" }
    private var telefonoRecibido: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_ppal)

        if (Build.VERSION.SDK_INT >= 33 &&
            checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) != android.content.pm.PackageManager.PERMISSION_GRANTED
        ) {
            requestPermissions(arrayOf(android.Manifest.permission.POST_NOTIFICATIONS), 3001)
        }

        telefonoRecibido = intent.getStringExtra(EXTRA_TELEFONO)
            ?: getSharedPreferences("MisPrefs", MODE_PRIVATE).getString("telefono", "").orEmpty()

        val urlInput = findViewById<EditText>(R.id.etUrl)
        findViewById<Button>(R.id.btnLlamada).setOnClickListener {
            val extras = Bundle().apply { putString(LlamadaActivity.EXTRA_PHONE_NUMBER, telefonoRecibido) }
            val callScreen = Intent(this, LlamadaActivity::class.java).apply {
                putExtras(extras)
                addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            }
            startActivity(callScreen)
        }

        findViewById<Button>(R.id.btnUrl).setOnClickListener {
            var address = urlInput.text.toString().trim()
            if (address.isBlank()) address = "https://www.android.com"
            if (!address.startsWith("http://") && !address.startsWith("https://")) address = "https://$address"
            try {
                startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(address)))
            } catch (_: Exception) {
                Toast.makeText(this, "No se ha encontrado un navegador", Toast.LENGTH_SHORT).show()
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
            } catch (e: android.content.ActivityNotFoundException) {
                Toast.makeText(
                    this,
                    "No tienes una aplicación de reloj instalada",
                    Toast.LENGTH_LONG
                ).show()
            } catch (e: Exception) {
                Toast.makeText(
                    this,
                    "Error al abrir el reloj: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }

        findViewById<Button>(R.id.btnExtra).setOnClickListener {
            val emailIntent = Intent(Intent.ACTION_SENDTO).apply {
                data = Uri.parse("mailto:")
                putExtra(Intent.EXTRA_EMAIL, arrayOf(""))
                putExtra(Intent.EXTRA_SUBJECT, "Contacto desde SOSPhone")
                putExtra(Intent.EXTRA_TEXT, "Hola, estoy utilizando SOSPhone.")
            }
            try { startActivity(emailIntent) }
            catch (_: Exception) { Toast.makeText(this, "No hay aplicación de correo instalada", Toast.LENGTH_SHORT).show() }
        }

        findViewById<Button>(R.id.btnConfiguracion).setOnClickListener {
            val configIntent = Intent(this, ConfigActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            }
            startActivity(configIntent)
            finish()
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        telefonoRecibido = intent.getStringExtra(EXTRA_TELEFONO) ?: telefonoRecibido
    }
}
