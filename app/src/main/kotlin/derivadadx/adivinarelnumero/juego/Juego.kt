package derivadadx.adivinarelnumero.juego

import android.content.Context
import android.os.Bundle
import android.text.InputFilter
import android.view.View
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.Button
import android.widget.EditText
import android.widget.RelativeLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.updateLayoutParams
import derivadadx.adivinarelnumero.BordesDePantalla
import derivadadx.adivinarelnumero.Mensajes
import derivadadx.adivinarelnumero.R

class Juego : AppCompatActivity() {

    // EditText
    private lateinit var numInput: EditText

    // TextView
    private lateinit var intentos: TextView

    // RelativeLayout
    private lateinit var juego: RelativeLayout

    // Button
    private lateinit var mostrarReiniciar: Button
    private lateinit var reiniciar: Button

    // Varios
    private lateinit var partida: Partida
    private lateinit var tabla: TablaResultados
    private lateinit var menuGanar: MenuGanar
    private lateinit var teclado: InputMethodManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_juego)
        BordesDePantalla.ajustar(this, findViewById<View>(R.id.juego))

        numInput = findViewById(R.id.numInput)
        intentos = findViewById(R.id.intentos)

        juego = findViewById(R.id.juego)

        mostrarReiniciar = findViewById(R.id.menu_juego)
        reiniciar = findViewById(R.id.reiniciar)

        val numeros: TextView = findViewById(R.id.numeros)
        val aciertos: TextView = findViewById(R.id.aciertos)
        val regulares: TextView = findViewById(R.id.regulares)
        tabla = TablaResultados(numeros, aciertos, regulares)
        menuGanar = MenuGanar(
            pantalla = juego,
            alCerrar = { mostrarReiniciar.isEnabled = true },
            alVolverAJugar = { reiniciar() }
        )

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

        // Acciones de botones
        mostrarReiniciar.setOnClickListener { toogleVisibility(reiniciar) }

        reiniciar.setOnClickListener { reiniciar() }
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)

        mostrarReiniciar.updateLayoutParams {
            width = mostrarReiniciar.height
        }

        val anchoReiniciar = 3 * juego.width / 8
        reiniciar.updateLayoutParams {
            width = anchoReiniciar
            height = anchoReiniciar / 2
        }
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
        actualizarIntentos()

        if (partida.gano) {
            mostrarVictoria(propuesta)
        }
    }

    private fun mostrarVictoria(numeroGanador: Numero) {
        val bienHecho: String = getString(R.string.ganar)
        numInput.isEnabled = false
        numInput.hint = bienHecho
        mostrarReiniciar.isEnabled = false
        ocultarTeclado()

        val textoIntentos = crearTextoIntentos()
        menuGanar.mostrar(numeroGanador, textoIntentos)
    }

    private fun actualizarIntentos() {
        val texto = crearTextoIntentos()
        intentos.text = texto
    }

    private fun crearTextoIntentos(): String {
        val texto = "Intentos: ${partida.intentos}"
        return texto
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
        mostrarReiniciar.isEnabled = true
        numInput.setHint(R.string.numInput)
        numInput.isEnabled = true
        numInput.setText("")
        tabla.limpiar()
        actualizarIntentos()
        mostrarTeclado()
        if (reiniciar.visibility == View.VISIBLE) {
            reiniciar.visibility = View.GONE
        }
    }
}
