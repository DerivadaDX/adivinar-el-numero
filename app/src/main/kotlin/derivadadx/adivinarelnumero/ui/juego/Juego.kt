package derivadadx.adivinarelnumero.ui.juego

import android.os.Bundle
import android.text.InputFilter
import android.view.View
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.core.view.updateLayoutParams
import derivadadx.adivinarelnumero.BuildConfig
import derivadadx.adivinarelnumero.R
import derivadadx.adivinarelnumero.model.DigitosAleatorios
import derivadadx.adivinarelnumero.model.Numero
import derivadadx.adivinarelnumero.model.Partida
import derivadadx.adivinarelnumero.model.Pista
import derivadadx.adivinarelnumero.ui.BordesDePantalla
import derivadadx.adivinarelnumero.ui.Mensajes

class Juego : AppCompatActivity() {

    private lateinit var pantalla: View
    private lateinit var campoNumero: EditText
    private lateinit var intentos: TextView
    private lateinit var botonMenu: Button
    private lateinit var botonReiniciar: Button
    private lateinit var tabla: TablaResultados
    private lateinit var menuGanar: MenuGanar
    private lateinit var teclado: InputMethodManager
    private lateinit var partida: Partida

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_juego)

        pantalla = findViewById(R.id.pantalla_juego)
        campoNumero = findViewById(R.id.campo_numero)
        intentos = findViewById(R.id.intentos)
        botonMenu = findViewById(R.id.boton_menu)
        botonReiniciar = findViewById(R.id.boton_reiniciar)
        tabla = crearTabla()
        menuGanar = MenuGanar(
            pantalla = pantalla,
            alCerrar = { botonMenu.isEnabled = true },
            alVolverAJugar = { reiniciar() }
        )
        teclado = getSystemService(InputMethodManager::class.java)
        partida = crearPartida()

        BordesDePantalla.ajustar(this, pantalla)
        actualizarIntentos()
        prepararCampoNumero()
        botonMenu.setOnClickListener { alternarBotonReiniciar() }
        botonReiniciar.setOnClickListener { reiniciar() }
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        ajustarTamaños()
    }

    private fun crearTabla(): TablaResultados {
        val numeros: TextView = findViewById(R.id.numeros)
        val aciertos: TextView = findViewById(R.id.aciertos)
        val regulares: TextView = findViewById(R.id.regulares)
        val tabla = TablaResultados(numeros, aciertos, regulares)
        return tabla
    }

    private fun crearPartida(): Partida {
        val numeroGanador: Numero = determinarNumeroGanador()
        val partida = Partida(numeroGanador)
        return partida
    }

    private fun determinarNumeroGanador(): Numero {
        if (BuildConfig.DEBUG) {
            val cifras: String? = intent.getStringExtra(NUMERO_GANADOR)
            if (cifras != null) {
                val numeroGanadorRecibido = Numero.desde(cifras)
                return numeroGanadorRecibido
            }
        }

        val numeroGanador = Numero.generar(DigitosAleatorios)
        return numeroGanador
    }

    private fun prepararCampoNumero() {
        val limiteDeCifras = InputFilter.LengthFilter(Numero.CANTIDAD_DE_CIFRAS)
        campoNumero.filters = arrayOf(limiteDeCifras)
        campoNumero.requestFocus()

        campoNumero.setOnEditorActionListener { _, actionId, _ ->
            val esEnviar = actionId == EditorInfo.IME_ACTION_DONE
            if (esEnviar) {
                enviarPropuesta()
            }
            esEnviar
        }
    }

    private fun ajustarTamaños() {
        botonMenu.updateLayoutParams {
            width = botonMenu.height
        }

        val anchoReiniciar = 3 * pantalla.width / 8
        botonReiniciar.updateLayoutParams {
            width = anchoReiniciar
            height = anchoReiniciar / 2
        }
    }

    private fun enviarPropuesta() {
        val texto = campoNumero.text.toString()

        val estaVacio = texto.isEmpty()
        if (estaVacio) {
            Mensajes.mostrarError(applicationContext, R.string.error_numero_vacio)
            return
        }

        val noEsValido = !Numero.esValido(texto)
        if (noEsValido) {
            Mensajes.mostrarError(applicationContext, R.string.error_numero_invalido)
            return
        }

        val numeroPropuesto = Numero.desde(texto)
        probar(numeroPropuesto)
    }

    private fun probar(numeroPropuesto: Numero) {
        val pista: Pista = partida.probar(numeroPropuesto)
        campoNumero.setText("")
        tabla.agregar(numeroPropuesto, pista)
        actualizarIntentos()

        if (partida.gano) {
            mostrarVictoria(numeroPropuesto)
        }
    }

    private fun mostrarVictoria(numeroGanador: Numero) {
        impedirIngreso()
        campoNumero.setHint(R.string.mensaje_victoria)
        botonMenu.isEnabled = false

        val textoIntentos = crearTextoIntentos()
        menuGanar.mostrar(numeroGanador, textoIntentos)
    }

    private fun reiniciar() {
        partida = crearPartida()
        tabla.limpiar()
        actualizarIntentos()

        botonReiniciar.isVisible = false
        botonMenu.isEnabled = true
        campoNumero.setText("")
        campoNumero.setHint(R.string.indicacion_numero)
        permitirIngreso()
    }

    private fun alternarBotonReiniciar() {
        if (botonReiniciar.isVisible) {
            ocultarBotonReiniciar()
            return
        }

        mostrarBotonReiniciar()
    }

    private fun mostrarBotonReiniciar() {
        botonReiniciar.isVisible = true
        impedirIngreso()
    }

    private fun ocultarBotonReiniciar() {
        botonReiniciar.isVisible = false
        if (!partida.gano) {
            permitirIngreso()
        }
    }

    private fun permitirIngreso() {
        campoNumero.isEnabled = true
        campoNumero.requestFocus()
        teclado.showSoftInput(campoNumero, InputMethodManager.SHOW_IMPLICIT)
    }

    private fun impedirIngreso() {
        campoNumero.isEnabled = false
        teclado.hideSoftInputFromWindow(campoNumero.windowToken, 0)
    }

    private fun actualizarIntentos() {
        val texto = crearTextoIntentos()
        intentos.text = texto
    }

    private fun crearTextoIntentos(): String {
        val texto: String = getString(R.string.intentos, partida.intentos)
        return texto
    }

    internal companion object {
        const val NUMERO_GANADOR = "numero_ganador"
    }
}
