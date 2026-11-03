package com.example.sosphone

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class ConfigActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_conf)

        val phoneInput = findViewById<EditText>(R.id.etTelefonoConfig)
        val saveButton = findViewById<Button>(R.id.btnGuardarConfig)
        val prefs = getSharedPreferences("MisPrefs", Context.MODE_PRIVATE)
        phoneInput.setText(prefs.getString("telefono", ""))

        saveButton.setOnClickListener {
            val phone = phoneInput.text.toString().trim()
            if (phone.isBlank() || phone.count { it.isDigit() } < 6) {
                phoneInput.error = "Introduce un número de teléfono válido"
                return@setOnClickListener
            }
            prefs.edit().putString("telefono", phone).apply()

            val extras = Bundle().apply { putString(MainActivity.EXTRA_TELEFONO, phone) }
            val next = Intent(this, MainActivity::class.java).apply {
                putExtras(extras)
                addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            }
            startActivity(next)
            finish()
        }
    }
}
