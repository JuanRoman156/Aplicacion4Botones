package com.example.sosphone

import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.WindowCompat
import java.util.Locale

class ChistesActivity : AppCompatActivity(),
    TextToSpeech.OnInitListener {

    private val handler = Handler(Looper.getMainLooper())

    private var tts: TextToSpeech? = null
    private lateinit var texto: TextView
    private lateinit var progreso: ProgressBar
    private lateinit var botonHablar: TextView
    private lateinit var botonNuevo: TextView
    private lateinit var botonVolver: TextView

    private var indice = -1
    private var inicializado = false
    private var tiempoCumplido = false

    private val chistes = listOf(
        "¿Qué le dice un jardinero a otro? Disfrutemos mientras podamos.",
        "¿Por qué estaba triste el libro de matemáticas? Porque tenía muchos problemas.",
        "¿Qué hace una abeja en el gimnasio? Zum-ba.",
        "¿Cuál es el colmo de Aladdín? Tener mal genio.",
        "¿Qué le dice un techo a otro? Techo de menos.",
        "¿Por qué los pájaros no usan Facebook? Porque ya tienen Twitter.",
        "¿Qué hace una vaca cuando sale el sol? Sombra.",
        "Doctor, doctor, tengo complejo de perro. ¿Desde cuándo? Desde cachorro.",
        "¿Cómo se despiden los químicos? Ácido un placer.",
        "Mamá, en el colegio me llaman distraído. Niño, tú vives en la casa de enfrente."
    )

    private fun dp(valor: Int): Int =
        (valor * resources.displayMetrics.density).toInt()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        WindowCompat.setDecorFitsSystemWindows(window, true)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(dp(20), dp(16), dp(20), dp(16))
            setBackgroundColor(Color.rgb(16, 24, 39))
        }

        setContentView(root)

        val zonaCentral = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
        }

        progreso = ProgressBar(
            this,
            null,
            android.R.attr.progressBarStyleLarge
        ).apply {
            visibility = View.VISIBLE
            indeterminateTintList =
                android.content.res.ColorStateList.valueOf(
                    Color.rgb(53, 198, 176)
                )
        }

        zonaCentral.addView(
            progreso,
            LinearLayout.LayoutParams(
                dp(90),
                dp(90)
            )
        )

        texto = TextView(this).apply {
            text = ""
            textSize = 22f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            visibility = View.GONE
            setPadding(dp(12), dp(24), dp(12), dp(24))
        }

        zonaCentral.addView(
            texto,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        )

        root.addView(
            zonaCentral,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        )

        botonHablar = crearBoton(
            "ESCUCHAR CHISTE",
            Color.rgb(23, 107, 120)
        ) {
            hablar()
        }

        botonHablar.visibility = View.GONE

        root.addView(
            botonHablar,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(56)
            ).apply {
                setMargins(0, dp(5), 0, dp(5))
            }
        )

        botonNuevo = crearBoton(
            "OTRO CHISTE",
            Color.rgb(39, 52, 73)
        ) {
            nuevoChiste()
        }

        botonNuevo.visibility = View.GONE

        root.addView(
            botonNuevo,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(56)
            ).apply {
                setMargins(0, dp(5), 0, dp(5))
            }
        )

        botonVolver = crearBoton(
            "VOLVER AL INICIO",
            Color.rgb(39, 52, 73)
        ) {
            finish()
        }

        botonVolver.visibility = View.GONE

        root.addView(
            botonVolver,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(56)
            ).apply {
                setMargins(0, dp(5), 0, dp(5))
            }
        )

        handler.postDelayed({
            tiempoCumplido = true
            comprobarCarga()
        }, 2000L)

        tts = TextToSpeech(this, this)
    }

    private fun crearBoton(
        titulo: String,
        color: Int,
        accion: () -> Unit
    ): TextView {

        val fondo = GradientDrawable().apply {
            setColor(color)
            cornerRadius = dp(12).toFloat()
            setStroke(dp(1), Color.rgb(53, 198, 176))
        }

        return TextView(this).apply {
            text = titulo
            textSize = 14f
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
            typeface = Typeface.DEFAULT_BOLD
            background = fondo
            isClickable = true
            isFocusable = true
            setPadding(dp(12), dp(8), dp(12), dp(8))
            minimumHeight = dp(56)
            elevation = dp(3).toFloat()

            setOnClickListener {
                if (isEnabled) {
                    accion()
                }
            }
        }
    }

    override fun onInit(status: Int) {

        if (status == TextToSpeech.SUCCESS) {

            val resultado = tts?.setLanguage(Locale("es", "ES"))

            if (resultado == TextToSpeech.LANG_MISSING_DATA ||
                resultado == TextToSpeech.LANG_NOT_SUPPORTED
            ) {
                mostrarError("El idioma español no está disponible")
                return
            }

            inicializado = true
            comprobarCarga()

        } else {
            mostrarError("No se pudo iniciar el motor de voz")
        }
    }

    private fun comprobarCarga() {

        if (inicializado && tiempoCumplido) {

            progreso.visibility = View.GONE
            texto.visibility = View.VISIBLE

            botonHablar.visibility = View.VISIBLE
            botonNuevo.visibility = View.VISIBLE
            botonVolver.visibility = View.VISIBLE

            botonHablar.isEnabled = true
            botonNuevo.isEnabled = true

            nuevoChiste()
        }
    }

    private fun mostrarError(mensaje: String) {

        progreso.visibility = View.GONE
        texto.visibility = View.VISIBLE
        texto.text = mensaje

        botonVolver.visibility = View.VISIBLE
        botonHablar.visibility = View.GONE
        botonNuevo.visibility = View.GONE

        Toast.makeText(
            this,
            mensaje,
            Toast.LENGTH_LONG
        ).show()
    }

    private fun nuevoChiste() {

        var nuevo = chistes.indices.random()

        while (chistes.size > 1 && nuevo == indice) {
            nuevo = chistes.indices.random()
        }

        indice = nuevo
        texto.text = chistes[indice]
        tts?.stop()
    }

    private fun hablar() {

        if (!inicializado || indice < 0) {
            return
        }

        tts?.speak(
            chistes[indice],
            TextToSpeech.QUEUE_FLUSH,
            null,
            "chiste_$indice"
        )
    }

    override fun onDestroy() {
        handler.removeCallbacksAndMessages(null)
        tts?.stop()
        tts?.shutdown()
        tts = null
        super.onDestroy()
    }
}
