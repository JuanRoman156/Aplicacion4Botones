package com.example.sosphone

import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.LinearLayout
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.ScrollView
import android.widget.Spinner
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.WindowCompat

data class Carta(
    val valor: String,
    val palo: String,
    val roja: Boolean
)

class BarajaActivity : AppCompatActivity() {

    private val handler = Handler(Looper.getMainLooper())

    private lateinit var contenedor: LinearLayout
    private lateinit var botonRepartir: TextView
    private lateinit var spinnerTiempo: Spinner
    private lateinit var radioOrientacion: RadioGroup

    private val valores = listOf(
        "A", "2", "3", "4", "5", "6", "7",
        "8", "9", "10", "J", "Q", "K"
    )

    private val palos = listOf(
        Triple("Corazones", "♥", true),
        Triple("Diamantes", "♦", true),
        Triple("Tréboles", "♣", false),
        Triple("Picas", "♠", false)
    )

    private fun dp(valor: Int): Int =
        (valor * resources.displayMetrics.density).toInt()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        WindowCompat.setDecorFitsSystemWindows(window, true)

        val preferencias = getSharedPreferences("MisPrefs", MODE_PRIVATE)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(dp(18), dp(20), dp(18), dp(12))
            setBackgroundColor(Color.rgb(16, 24, 39))
        }

        setContentView(root)

        root.addView(TextView(this).apply {
            text = "Tiempo de espera"
            textSize = 15f
            setTextColor(Color.WHITE)
        })

        spinnerTiempo = Spinner(this)

        val tiempos = listOf(
            "1 segundo",
            "2 segundos",
            "3 segundos"
        )

        val adapter = object : ArrayAdapter<String>(
            this,
            android.R.layout.simple_spinner_item,
            tiempos
        ) {
            override fun getView(
                position: Int,
                convertView: View?,
                parent: ViewGroup
            ): View {
                return (super.getView(position, convertView, parent) as TextView).apply {
                    setTextColor(Color.WHITE)
                    textSize = 14f
                    setPadding(dp(8), dp(4), dp(8), dp(4))
                }
            }

            override fun getDropDownView(
                position: Int,
                convertView: View?,
                parent: ViewGroup
            ): View {
                return TextView(this@BarajaActivity).apply {
                    text = tiempos[position]
                    textSize = 15f
                    setTextColor(Color.WHITE)
                    gravity = Gravity.CENTER_VERTICAL
                    setPadding(dp(16), dp(12), dp(16), dp(12))
                    setBackgroundColor(Color.rgb(25, 38, 55))
                }
            }
        }

        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerTiempo.adapter = adapter

        spinnerTiempo.setSelection(
            (preferencias.getInt("tiempoReparto", 1) - 1).coerceIn(0, 2)
        )

        root.addView(
            spinnerTiempo,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                dp(48)
            )
        )

        root.addView(TextView(this).apply {
            text = "Presentación de las cartas"
            textSize = 15f
            setTextColor(Color.WHITE)
            setPadding(0, dp(12), 0, dp(4))
        })

        radioOrientacion = RadioGroup(this).apply {
            orientation = RadioGroup.HORIZONTAL
            gravity = Gravity.CENTER
        }

        val horizontal = RadioButton(this).apply {
            id = View.generateViewId()
            text = "Horizontal"
            textSize = 13f
            setTextColor(Color.WHITE)
            buttonTintList = android.content.res.ColorStateList.valueOf(
                Color.rgb(53, 198, 176)
            )
        }

        val vertical = RadioButton(this).apply {
            id = View.generateViewId()
            text = "Vertical"
            textSize = 13f
            setTextColor(Color.WHITE)
            buttonTintList = android.content.res.ColorStateList.valueOf(
                Color.rgb(53, 198, 176)
            )
        }

        radioOrientacion.addView(horizontal)
        radioOrientacion.addView(vertical)
        root.addView(
            radioOrientacion,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                dp(48)
            )
        )

        if (preferencias.getString("orientacionCartas", "horizontal") == "vertical") {
            radioOrientacion.check(vertical.id)
        } else {
            radioOrientacion.check(horizontal.id)
        }

        val scroll = ScrollView(this).apply {
            isFillViewport = true
        }

        contenedor = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(0, dp(12), 0, dp(12))
        }

        scroll.addView(contenedor)

        root.addView(
            scroll,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        )

        botonRepartir = crearBoton("REPARTIR CARTAS") {
            repartir()
        }

        root.addView(
            botonRepartir,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                dp(58)
            ).apply {
                setMargins(0, dp(8), 0, dp(6))
            }
        )

        root.addView(
            crearBoton("VOLVER AL INICIO") {
                finish()
            },
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                dp(58)
            ).apply {
                setMargins(0, dp(4), 0, dp(4))
            }
        )
    }

    private fun crearBoton(
        texto: String,
        accion: () -> Unit
    ): TextView {

        val fondo = GradientDrawable().apply {
            setColor(Color.rgb(39, 52, 73))
            cornerRadius = dp(12).toFloat()
            setStroke(dp(2), Color.rgb(53, 198, 176))
        }

        return TextView(this).apply {
            text = texto
            textSize = 15f
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
            typeface = Typeface.DEFAULT_BOLD
            background = fondo
            isClickable = true
            isFocusable = true
            setPadding(dp(12), dp(8), dp(12), dp(8))
            minimumHeight = dp(58)
            elevation = dp(4).toFloat()
            setOnClickListener {
                accion()
            }
        }
    }

    private fun repartir() {

        val segundos = spinnerTiempo.selectedItemPosition + 1

        val orientacion = if (
            radioOrientacion.checkedRadioButtonId ==
            radioOrientacion.getChildAt(1).id
        ) {
            "vertical"
        } else {
            "horizontal"
        }

        getSharedPreferences("MisPrefs", MODE_PRIVATE).edit()
            .putInt("tiempoReparto", segundos)
            .putString("orientacionCartas", orientacion)
            .apply()

        botonRepartir.isEnabled = false
        botonRepartir.alpha = 0.6f
        spinnerTiempo.isEnabled = false

        for (i in 0 until radioOrientacion.childCount) {
            radioOrientacion.getChildAt(i).isEnabled = false
        }

        contenedor.removeAllViews()

        handler.postDelayed({

            val baraja = valores.flatMap { valor ->
                palos.map { palo ->
                    Carta(valor, palo.second, palo.third)
                }
            }.shuffled()

            val mano = baraja.take(5)

            if (orientacion == "vertical") {
                contenedor.orientation = LinearLayout.VERTICAL

                mano.forEach {
                    contenedor.addView(crearCarta(it))
                }
            } else {
                contenedor.orientation = LinearLayout.VERTICAL

                mano.chunked(2).forEach { fila ->
                    val row = LinearLayout(this).apply {
                        orientation = LinearLayout.HORIZONTAL
                        gravity = Gravity.CENTER
                    }

                    fila.forEach {
                        row.addView(crearCarta(it))
                    }

                    contenedor.addView(row)
                }
            }

            botonRepartir.isEnabled = true
            botonRepartir.alpha = 1f
            spinnerTiempo.isEnabled = true

            for (i in 0 until radioOrientacion.childCount) {
                radioOrientacion.getChildAt(i).isEnabled = true
            }

        }, segundos * 1000L)
    }

    private fun crearCarta(carta: Carta): TextView {

        val fondo = GradientDrawable().apply {
            setColor(Color.rgb(248, 250, 252))
            cornerRadius = dp(16).toFloat()
            setStroke(dp(2), Color.rgb(53, 198, 176))
        }

        return TextView(this).apply {
            text = "${carta.valor}\n${carta.palo}"
            textSize = 21f
            gravity = Gravity.CENTER
            typeface = Typeface.DEFAULT_BOLD

            setTextColor(
                if (carta.roja) Color.rgb(190, 45, 65)
                else Color.rgb(25, 35, 50)
            )

            background = fondo
            elevation = dp(7).toFloat()
            setPadding(dp(5), dp(5), dp(5), dp(5))

            layoutParams = LinearLayout.LayoutParams(
                dp(82),
                dp(100)
            ).apply {
                setMargins(dp(4), dp(4), dp(4), dp(4))
            }
        }
    }

    override fun onDestroy() {
        handler.removeCallbacksAndMessages(null)
        super.onDestroy()
    }
}
