package derivadadx.adivinarelnumero.juego

import android.animation.ObjectAnimator
import android.content.Context
import android.os.Bundle
import android.text.InputFilter
import android.view.MotionEvent
import android.view.View
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.Button
import android.widget.EditText
import android.widget.RelativeLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import derivadadx.adivinarelnumero.BordesDePantalla
import derivadadx.adivinarelnumero.Mensajes
import derivadadx.adivinarelnumero.R

class Juego : AppCompatActivity() {

    // EditText
    private lateinit var numInput: EditText

    // TextView
    private lateinit var intentos: TextView
    private lateinit var numeros: TextView
    private lateinit var aciertos: TextView
    private lateinit var regulares: TextView
    private lateinit var intentosFinal: TextView
    private lateinit var numeroFinal: TextView

    // RelativeLayout
    private lateinit var juego: RelativeLayout
    private lateinit var menuGanar: RelativeLayout

    // Button
    private lateinit var mostrarReiniciar: Button
    private lateinit var reiniciar: Button
    private lateinit var cerrarMenu: Button
    private lateinit var volverAJugar: Button

    // Varios
    private lateinit var numero: NumeroViejo
    private var cifras = 0
    private var numeroGanador = 0L
    private var cantIntentos = 0
    private var gano = false
    private lateinit var teclado: InputMethodManager

    // Animación
    private lateinit var menuTranslate: ObjectAnimator
    private lateinit var cerrarMenuTranslate: ObjectAnimator
    private lateinit var volverAJugarTranslate: ObjectAnimator
    private var rootLayoutHeight = 0
    private var menuGanarHeight = 0
    private var cerrarMenuHeight = 0
    private var volverAJugarHeight = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_juego)
        BordesDePantalla.ajustar(this, findViewById<View>(R.id.juego))

        numInput = findViewById(R.id.numInput)
        intentos = findViewById(R.id.intentos)
        numeros = findViewById(R.id.numeros)
        aciertos = findViewById(R.id.aciertos)
        regulares = findViewById(R.id.regulares)
        intentosFinal = findViewById(R.id.intentos_final)
        numeroFinal = findViewById(R.id.numero_final)

        juego = findViewById(R.id.juego)
        menuGanar = findViewById(R.id.menu_ganar)

        mostrarReiniciar = findViewById(R.id.menu_juego)
        reiniciar = findViewById(R.id.reiniciar)
        cerrarMenu = findViewById(R.id.cerrar_menu_ganar)
        volverAJugar = findViewById(R.id.volver_a_jugar)

        teclado = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager

        val numeroInvalido = getString(R.string.numero_invalido)
        val debeIngresarUnNumero = getString(R.string.ingresar_numero)
        val ganarStr = getString(R.string.ganar)

        cantIntentos = 0
        gano = false
        cifras = 4
        numero = NumeroViejo(cifras)
        numero.generar()
        numeroGanador = numero.numero
        numInput.filters = arrayOf(InputFilter.LengthFilter(cifras))
        numInput.requestFocus()

        // Ingresar números
        numInput.setOnEditorActionListener { _, actionId, _ ->
            var handled = false
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                try {
                    val strInput = numInput.text.toString()
                    val input = strInput.toInt().toLong()
                    gano = input == numeroGanador
                    if (!gano) {
                        if (!NumeroViejo.esValido(input, cifras)) {
                            Mensajes.errorMsg(applicationContext, numeroInvalido)
                        } else {
                            cantIntentos++
                            numInput.setText("")
                            Resultado.actualizarResultados(
                                numeros,
                                aciertos,
                                regulares,
                                intentos,
                                numeroGanador,
                                strInput,
                                input,
                                cantIntentos
                            )
                        }
                    } else {
                        cantIntentos++
                        Resultado.actualizarResultados(
                            numeros,
                            aciertos,
                            regulares,
                            intentos,
                            numeroGanador,
                            strInput,
                            input,
                            cantIntentos
                        )
                        Resultado.ganar(numInput, ganarStr)
                        Resultado.menuGanar(intentosFinal, numeroFinal, cantIntentos, numeroGanador)
                        toogleMenu()
                        menuTranslate = ObjectAnimator.ofFloat(
                            menuGanar,
                            View.Y,
                            0f,
                            (rootLayoutHeight / 2 - menuGanarHeight / 2).toFloat()
                        )
                        cerrarMenuTranslate = ObjectAnimator.ofFloat(
                            cerrarMenu,
                            View.Y,
                            (-cerrarMenuHeight / 2).toFloat(),
                            (rootLayoutHeight / 2 - menuGanarHeight / 2 - cerrarMenuHeight / 2).toFloat()
                        )
                        volverAJugarTranslate = ObjectAnimator.ofFloat(
                            volverAJugar,
                            View.Y,
                            (menuGanarHeight - volverAJugarHeight / 4).toFloat(),
                            (rootLayoutHeight / 2 + 3 * volverAJugarHeight / 4).toFloat()
                        )
                        menuTranslate.duration = DURACION
                        cerrarMenuTranslate.duration = DURACION
                        volverAJugarTranslate.duration = DURACION
                        menuTranslate.start()
                        cerrarMenuTranslate.start()
                        volverAJugarTranslate.start()
                    }
                } catch (e: Exception) {
                    Mensajes.errorMsg(applicationContext, debeIngresarUnNumero)
                }
                handled = true
            }
            handled
        }

        // Animación de botón
        mostrarReiniciar.setOnTouchListener { _, event ->
            if (event.action == MotionEvent.ACTION_DOWN) {
                mostrarReiniciar.background =
                    ContextCompat.getDrawable(applicationContext, R.drawable.boton_negro_apretado)
                mostrarReiniciar.setPadding(10, 10, 0, 0)
            } else if (event.action == MotionEvent.ACTION_UP) {
                mostrarReiniciar.background =
                    ContextCompat.getDrawable(applicationContext, R.drawable.boton_negro_normal)
            }
            false
        }

        reiniciar.setOnTouchListener { _, event ->
            if (event.action == MotionEvent.ACTION_DOWN) {
                reiniciar.background = ContextCompat.getDrawable(applicationContext, R.drawable.boton_rojo_apretado)
                reiniciar.setPadding(10, 10, 0, 0)
            } else if (event.action == MotionEvent.ACTION_UP) {
                reiniciar.background = ContextCompat.getDrawable(applicationContext, R.drawable.boton_rojo_normal)
            }
            false
        }

        cerrarMenu.setOnTouchListener { _, event ->
            if (event.action == MotionEvent.ACTION_DOWN) {
                cerrarMenu.background = ContextCompat.getDrawable(applicationContext, R.drawable.boton_rojo_apretado)
                cerrarMenu.setPadding(10, 10, 0, 0)
            } else if (event.action == MotionEvent.ACTION_UP) {
                cerrarMenu.background = ContextCompat.getDrawable(applicationContext, R.drawable.boton_rojo_normal)
            }
            false
        }

        volverAJugar.setOnTouchListener { _, event ->
            if (event.action == MotionEvent.ACTION_DOWN) {
                volverAJugar.background = ContextCompat.getDrawable(applicationContext, R.drawable.boton_verde_apretado)
                volverAJugar.setPadding(10, 10, 0, 0)
            } else if (event.action == MotionEvent.ACTION_UP) {
                volverAJugar.background = ContextCompat.getDrawable(applicationContext, R.drawable.boton_verde_normal)
            }
            false
        }

        // Acciones de botones
        mostrarReiniciar.setOnClickListener { toogleVisibility(reiniciar) }

        reiniciar.setOnClickListener { reiniciar() }

        cerrarMenu.setOnClickListener {
            toogleMenu()
            ocultarTeclado()
            numInput.isEnabled = false
        }

        volverAJugar.setOnClickListener {
            toogleMenu()
            reiniciar()
        }
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)

        rootLayoutHeight = juego.height

        // Parámetros Layout
        val mostrarReiniciarLayoutParams = mostrarReiniciar.layoutParams as RelativeLayout.LayoutParams
        val menuLayoutParams = menuGanar.layoutParams as RelativeLayout.LayoutParams
        val numeroFinalLayoutParams = numeroFinal.layoutParams as RelativeLayout.LayoutParams
        val intentosFinalLayoutParams = intentosFinal.layoutParams as RelativeLayout.LayoutParams
        val volverAJugarLayoutParams = volverAJugar.layoutParams as RelativeLayout.LayoutParams
        val reiniciarLayoutParams = reiniciar.layoutParams as RelativeLayout.LayoutParams
        val cerrarMenuLayoutParams = cerrarMenu.layoutParams as RelativeLayout.LayoutParams

        // Dimensiones del boton que muestra reinicar.
        mostrarReiniciarLayoutParams.width = mostrarReiniciar.height

        // Dimensiones del menú ganar.
        val menuWidth = 3 * juego.width / 4
        menuGanarHeight = menuWidth / 2
        menuLayoutParams.width = menuWidth
        menuLayoutParams.height = menuGanarHeight

        // Dimensiones del numero final.
        numeroFinalLayoutParams.width = 3 * menuWidth / 4
        numeroFinalLayoutParams.topMargin = menuGanarHeight / 8

        // Dimensiones de intentos final.
        val intentosFinalWidth = menuWidth / 2
        intentosFinalLayoutParams.width = intentosFinalWidth
        intentosFinalLayoutParams.height = intentosFinalWidth / 2

        // Dimensiones del botón volver a jugar.
        val volverAJugarWidth = menuWidth / 2
        volverAJugarHeight = volverAJugarWidth / 2
        volverAJugarLayoutParams.width = volverAJugarWidth
        volverAJugarLayoutParams.height = volverAJugarHeight

        // Dimensiones del botón limpiarResultados (mismas dimensiones que el botón volver a jugar)
        reiniciarLayoutParams.width = volverAJugarWidth
        reiniciarLayoutParams.height = volverAJugarWidth / 2

        // Dimensiones del botón cerrar menú.
        val cerrarMenuWidth = menuWidth / 8
        cerrarMenuHeight = cerrarMenuWidth
        cerrarMenuLayoutParams.width = cerrarMenuWidth
        cerrarMenuLayoutParams.height = cerrarMenuHeight
        cerrarMenuLayoutParams.leftMargin = menuWidth - cerrarMenuWidth / 2

        // Seteos de parámetros.
        mostrarReiniciar.layoutParams = mostrarReiniciarLayoutParams
        menuGanar.layoutParams = menuLayoutParams
        numeroFinal.layoutParams = numeroFinalLayoutParams
        intentosFinal.layoutParams = intentosFinalLayoutParams
        volverAJugar.layoutParams = volverAJugarLayoutParams
        reiniciar.layoutParams = reiniciarLayoutParams
        cerrarMenu.layoutParams = cerrarMenuLayoutParams

        // Actualización de vistas.
        mostrarReiniciar.requestLayout()
        menuGanar.requestLayout()
        numeroFinal.requestLayout()
        intentosFinal.requestLayout()
        volverAJugar.requestLayout()
        reiniciar.requestLayout()
        cerrarMenu.requestLayout()
    }

    private fun mostrarTeclado() {
        numInput.requestFocus()
        teclado.showSoftInput(numInput, InputMethodManager.SHOW_IMPLICIT)
    }

    private fun ocultarTeclado() {
        teclado.hideSoftInputFromWindow(numInput.windowToken, 0)
    }

    private fun toogleVisibility(view: View) {
        if (view.visibility == View.VISIBLE) {
            view.visibility = View.GONE
            if (!gano) {
                numInput.isEnabled = true
                mostrarTeclado()
            }
        } else {
            view.visibility = View.VISIBLE
            numInput.isEnabled = false
            ocultarTeclado()
        }
    }

    private fun reiniciar() {
        gano = false
        cantIntentos = 0
        numero = NumeroViejo(cifras)
        numero.generar()
        numeroGanador = numero.numero
        Resultado.limpiarResultados(numInput, numeros, aciertos, regulares, intentos)
        mostrarTeclado()
        if (reiniciar.visibility == View.VISIBLE) {
            reiniciar.visibility = View.GONE
        }
    }

    private fun toogleMenu() {
        toogleVisibility(menuGanar)
        toogleVisibility(volverAJugar)
        toogleVisibility(cerrarMenu)
        mostrarReiniciar.isEnabled = !mostrarReiniciar.isEnabled
    }

    private companion object {

        const val DURACION = 500L
    }
}
