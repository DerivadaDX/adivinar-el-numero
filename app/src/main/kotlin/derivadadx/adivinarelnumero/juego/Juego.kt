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
    private lateinit var partida: Partida
    private lateinit var tabla: TablaResultados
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
        intentosFinal = findViewById(R.id.intentos_final)
        numeroFinal = findViewById(R.id.numero_final)

        juego = findViewById(R.id.juego)
        menuGanar = findViewById(R.id.menu_ganar)

        mostrarReiniciar = findViewById(R.id.menu_juego)
        reiniciar = findViewById(R.id.reiniciar)
        cerrarMenu = findViewById(R.id.cerrar_menu_ganar)
        volverAJugar = findViewById(R.id.volver_a_jugar)

        val numeros: TextView = findViewById(R.id.numeros)
        val aciertos: TextView = findViewById(R.id.aciertos)
        val regulares: TextView = findViewById(R.id.regulares)
        tabla = TablaResultados(numeros, aciertos, regulares)

        teclado = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager

        partida = crearPartida()
        numInput.filters = arrayOf(InputFilter.LengthFilter(Numero.CANTIDAD_DE_CIFRAS))
        numInput.requestFocus()

        // Ingresar números
        numInput.setOnEditorActionListener { _, actionId, _ ->
            val esEnviar = actionId == EditorInfo.IME_ACTION_DONE
            if (esEnviar) {
                enviarPropuesta()
            }
            esEnviar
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

    private fun crearPartida(): Partida {
        val secreto = Numero.generar(DigitosAleatorios)
        val partida = Partida(secreto)
        return partida
    }

    private fun enviarPropuesta() {
        val texto = numInput.text.toString()

        val estaVacio = texto.isEmpty()
        if (estaVacio) {
            val debeIngresarUnNumero: String = getString(R.string.ingresar_numero)
            Mensajes.errorMsg(applicationContext, debeIngresarUnNumero)
            return
        }

        val noEsValido = !Numero.esValido(texto)
        if (noEsValido) {
            val numeroInvalido: String = getString(R.string.numero_invalido)
            Mensajes.errorMsg(applicationContext, numeroInvalido)
            return
        }

        val propuesta = Numero.desde(texto)
        probar(propuesta)
    }

    private fun probar(propuesta: Numero) {
        val pista: Pista = partida.probar(propuesta)
        numInput.setText("")
        tabla.agregar(propuesta, pista)
        actualizarIntentos(intentos)

        if (partida.gano) {
            mostrarVictoria(propuesta)
        }
    }

    private fun mostrarVictoria(numeroGanador: Numero) {
        val bienHecho: String = getString(R.string.ganar)
        numInput.isEnabled = false
        numInput.hint = bienHecho
        numeroFinal.text = numeroGanador.cifras
        actualizarIntentos(intentosFinal)
        toogleMenu()

        val menuInicio = 0f
        val menuFin = (rootLayoutHeight / 2 - menuGanarHeight / 2).toFloat()
        val cerrarMenuInicio = (-cerrarMenuHeight / 2).toFloat()
        val cerrarMenuFin = (rootLayoutHeight / 2 - menuGanarHeight / 2 - cerrarMenuHeight / 2).toFloat()
        val volverAJugarInicio = (menuGanarHeight - volverAJugarHeight / 4).toFloat()
        val volverAJugarFin = (rootLayoutHeight / 2 + 3 * volverAJugarHeight / 4).toFloat()

        menuTranslate = ObjectAnimator.ofFloat(menuGanar, View.Y, menuInicio, menuFin)
        cerrarMenuTranslate = ObjectAnimator.ofFloat(cerrarMenu, View.Y, cerrarMenuInicio, cerrarMenuFin)
        volverAJugarTranslate = ObjectAnimator.ofFloat(volverAJugar, View.Y, volverAJugarInicio, volverAJugarFin)

        menuTranslate.duration = DURACION
        cerrarMenuTranslate.duration = DURACION
        volverAJugarTranslate.duration = DURACION
        menuTranslate.start()
        cerrarMenuTranslate.start()
        volverAJugarTranslate.start()
    }

    private fun actualizarIntentos(vista: TextView) {
        val texto = "Intentos: ${partida.intentos}"
        vista.text = texto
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
            if (!partida.gano) {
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
        partida = crearPartida()
        numInput.setHint(R.string.numInput)
        numInput.isEnabled = true
        numInput.setText("")
        tabla.limpiar()
        actualizarIntentos(intentos)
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
