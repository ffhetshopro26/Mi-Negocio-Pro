cat > app/src/main/java/com/minegociopro/app/MainActivity.kt <<'EOF'
package com.minegociopro.app

import android.app.Activity
import android.app.AlertDialog
import android.os.Bundle
import android.graphics.Color
import android.view.Gravity
import android.widget.*
import android.text.InputType

class MainActivity : Activity() {

    private var ventas = 0.0
    private var gastos = 0.0
    private lateinit var resumen: TextView

    private fun dp(valor: Int): Int {
        return (valor * resources.displayMetrics.density).toInt()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val prefs = getSharedPreferences("negocio", MODE_PRIVATE)
        ventas = prefs.getFloat("ventas", 0f).toDouble()
        gastos = prefs.getFloat("gastos", 0f).toDouble()

        val fondo = Color.rgb(12, 20, 36)
        val verde = Color.rgb(30, 190, 130)
        val blanco = Color.WHITE

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(24), dp(28), dp(24), dp(24))
            setBackgroundColor(fondo)
        }

        val scroll = ScrollView(this)

        val contenido = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        val titulo = TextView(this).apply {
            text = "MI NEGOCIO PRO"
            textSize = 27f
            setTextColor(blanco)
            gravity = Gravity.CENTER
            setPadding(0, dp(8), 0, dp(8))
        }

        val subtitulo = TextView(this).apply {
            text = "Tu negocio, bajo control"
            textSize = 15f
            setTextColor(verde)
            gravity = Gravity.CENTER
            setPadding(0, 0, 0, dp(18))
        }

        resumen = TextView(this).apply {
            textSize = 19f
            setTextColor(blanco)
            gravity = Gravity.CENTER
            setPadding(dp(12), dp(24), dp(12), dp(24))
            setBackgroundColor(Color.rgb(25, 39, 59))
        }

        contenido.addView(titulo)
        contenido.addView(subtitulo)
        contenido.addView(resumen)

        agregarBoton(contenido, "＋ REGISTRAR VENTA", verde) {
            registrar("venta")
        }

        agregarBoton(
            contenido,
            "－ REGISTRAR GASTO",
            Color.rgb(210, 90, 75)
        ) {
            registrar("gasto")
        }

        agregarBoton(
            contenido,
            "🧮 CALCULADORA DE GANANCIAS",
            Color.rgb(45, 90, 150)
        ) {
            calculadora()
        }

        actualizarResumen()

        scroll.addView(contenido)
        layout.addView(scroll)

        setContentView(layout)
    }

    private fun agregarBoton(
        layout: LinearLayout,
        texto: String,
        color: Int,
        accion: () -> Unit
    ) {
        val boton = Button(this).apply {
            text = texto
            textSize = 14f
            setTextColor(Color.WHITE)
            setBackgroundColor(color)
            gravity = Gravity.CENTER
            setPadding(dp(12), dp(8), dp(12), dp(8))
            minHeight = dp(64)
            setOnClickListener { accion() }
        }

        val params = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            dp(64)
        )

        params.setMargins(0, dp(14), 0, 0)

        layout.addView(boton, params)
    }

    private fun registrar(tipo: String) {

        val entrada = EditText(this).apply {
            hint = "Cantidad en Q"
            inputType = InputType.TYPE_CLASS_NUMBER or
                InputType.TYPE_NUMBER_FLAG_DECIMAL
        }

        AlertDialog.Builder(this)
            .setTitle(
                if (tipo == "venta") "Registrar venta"
                else "Registrar gasto"
            )
            .setView(entrada)
            .setPositiveButton("Guardar") { _, _ ->

                val cantidad = entrada.text.toString().toDoubleOrNull()

                if (cantidad != null && cantidad > 0) {

                    if (tipo == "venta") {
                        ventas += cantidad
                    } else {
                        gastos += cantidad
                    }

                    guardar()
                    actualizarResumen()

                } else {
                    Toast.makeText(
                        this,
                        "Ingresa una cantidad válida",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun guardar() {
        getSharedPreferences("negocio", MODE_PRIVATE)
            .edit()
            .putFloat("ventas", ventas.toFloat())
            .putFloat("gastos", gastos.toFloat())
            .apply()
    }

    private fun actualizarResumen() {

        val ganancia = ventas - gastos

        resumen.text = """
            RESUMEN DE TU NEGOCIO

            Ventas: Q ${"%.2f".format(ventas)}

            Gastos: Q ${"%.2f".format(gastos)}

            GANANCIA: Q ${"%.2f".format(ganancia)}
        """.trimIndent()
    }

    private fun calculadora() {

        AlertDialog.Builder(this)
            .setTitle("Calculadora de ganancias")
            .setMessage(
                "Ventas: Q ${"%.2f".format(ventas)}\n" +
                "Gastos: Q ${"%.2f".format(gastos)}\n" +
                "Resultado: Q ${"%.2f".format(ventas - gastos)}"
            )
            .setPositiveButton("Cerrar", null)
            .show()
    }
}
EOF
