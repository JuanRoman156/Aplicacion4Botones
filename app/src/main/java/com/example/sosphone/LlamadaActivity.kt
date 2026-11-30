package com.example.sosphone

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat

class LlamadaActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_PHONE_NUMBER = "PHONE_NUMBER"
        private const val REQUEST_CODE_CALL_PHONE = 41
    }

    private var numeroTelefono = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_llamada)

        numeroTelefono = intent.getStringExtra(
            EXTRA_PHONE_NUMBER
        ).orEmpty()

        findViewById<TextView>(R.id.tvNumeroLlamada).text =
            if (numeroTelefono.isBlank()) {
                "No hay teléfono configurado"
            } else {
                numeroTelefono
            }

        findViewById<Button>(R.id.btnCallAction).setOnClickListener {
            comprobarPermisoYLlamar()
        }
    }

    private fun comprobarPermisoYLlamar() {

        if (numeroTelefono.isBlank()) {
            Toast.makeText(
                this,
                "Introduce un teléfono en configuración",
                Toast.LENGTH_LONG
            ).show()
            return
        }

        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.M) {
            realizarLlamada()
        } else if (
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.CALL_PHONE
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            realizarLlamada()
        } else {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.CALL_PHONE),
                REQUEST_CODE_CALL_PHONE
            )
        }
    }

    private fun realizarLlamada() {
        val intent = Intent(
            Intent.ACTION_CALL,
            Uri.parse("tel:${Uri.encode(numeroTelefono)}")
        )

        try {
            startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(
                this,
                "No se puede realizar la llamada",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(
            requestCode,
            permissions,
            grantResults
        )

        if (requestCode == REQUEST_CODE_CALL_PHONE) {
            if (grantResults.isNotEmpty() &&
                grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                realizarLlamada()
            } else {
                Toast.makeText(
                    this,
                    "Necesitas conceder el permiso para llamar",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }
}
