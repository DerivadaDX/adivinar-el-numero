package derivadadx.adivinarelnumero.ui.juego

import android.content.Context
import android.content.Intent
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
import derivadadx.adivinarelnumero.data.PartidaGuardada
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
    private lateinit var partidaGuardada: PartidaGuardada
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
        partidaGuardada = PartidaGuardada(this)
        partida = crearOReanudarPartida(savedInstanceState)

        BordesDePantalla.ajustar(this, pantalla)
        prepararCampoNumero()
        botonMenu.setOnClickListener { alternarBotonReiniciar() }
        botonReiniciar.setOnClickListener { reiniciar() }
        mostrarPartida()
        restaurarMenuGanar(savedInstanceState)
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)

        val cifrasPropuestas: List<String> = partida.jugadas.map { it.numeroPropuesto.cifras }
        val cifrasPropuestasGuardables = ArrayList(cifrasPropuestas)
        outState.putString(NUMERO_GANADOR, partida.numeroGanador.cifras)
        outState.putStringArrayList(NUMEROS_PROPUESTOS, cifrasPropuestasGuardables)
        outState.putBoolean(MENU_GANAR_ABIERTO, menuGanar.estaAbierto)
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

    private fun crearOReanudarPartida(estado: Bundle?): Partida {
        val cifrasGanadoras: String? = estado?.getString(NUMERO_GANADOR)
        val seAbrePorPrimeraVez = cifrasGanadoras == null
        if (seAbrePorPrimeraVez) {
            val partidaInicial: Partida = determinarPartidaInicial()
            return partidaInicial
        }

        val cifrasPropuestas: List<String> = estado.getStringArrayList(NUMEROS_PROPUESTOS).orEmpty()
        val numeroGanador = Numero.desde(cifrasGanadoras)
        val numerosPropuestos: List<Numero> = cifrasPropuestas.map { Numero.desde(it) }
        val partidaReanudada = Partida.reanudar(numeroGanador, numerosPropuestos)
        return partidaReanudada
    }

    private fun determinarPartidaInicial(): Partida {
        val esParaContinuar: Boolean = intent.getBooleanExtra(CONTINUAR, false)
        if (esParaContinuar) {
            val partidaAnterior: Partida? = partidaGuardada.leer()
            val hayPartidaAnterior = partidaAnterior != null
            if (hayPartidaAnterior) {
                return partidaAnterior
            }
        }

        val partidaNueva: Partida = crearPartida()
        return partidaNueva
    }

    private fun crearPartida(): Partida {
        val numeroGanador: Numero = determinarNumeroGanador()
        val partida = Partida(numeroGanador)
        return partida
    }

    private fun determinarNumeroGanador(): Numero {
        if (BuildConfig.DEBUG) {
            val cifras: String? = intent.getStringExtra(NUMERO_GANADOR)
            val seRecibioUnNumero = cifras != null
            if (seRecibioUnNumero) {
                val numeroGanadorRecibido = Numero.desde(cifras)
                return numeroGanadorRecibido
            }
        }

        val numeroGanador = Numero.generar(DigitosAleatorios)
        return numeroGanador
    }

    private fun mostrarPartida() {
        partida.jugadas.forEach { tabla.agregar(it.numeroPropuesto, it.pista) }
        actualizarIntentos()

        if (partida.gano) {
            terminarPartida()
        }
    }

    private fun restaurarMenuGanar(estado: Bundle?) {
        val estabaAbierto: Boolean = estado?.getBoolean(MENU_GANAR_ABIERTO) ?: false
        if (estabaAbierto) {
            // Se espera a que la pantalla tenga medidas porque el menú calcula las suyas a partir de ellas.
            pantalla.post { abrirMenuGanar() }
        }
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
        actualizarPartidaGuardada()
        campoNumero.setText("")
        tabla.agregar(numeroPropuesto, pista)
        actualizarIntentos()

        if (partida.gano) {
            terminarPartida()
            abrirMenuGanar()
        }
    }

    private fun actualizarPartidaGuardada() {
        if (partida.gano) {
            partidaGuardada.borrar()
            return
        }

        partidaGuardada.guardar(partida)
    }

    private fun terminarPartida() {
        impedirIngreso()
        campoNumero.setHint(R.string.mensaje_victoria)
    }

    private fun abrirMenuGanar() {
        botonMenu.isEnabled = false

        val textoIntentos = crearTextoIntentos()
        menuGanar.mostrar(partida.numeroGanador, textoIntentos)
    }

    private fun reiniciar() {
        partidaGuardada.borrar()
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
        campoNumero.isFocusableInTouchMode = true
        campoNumero.requestFocus()
        teclado.showSoftInput(campoNumero, InputMethodManager.SHOW_IMPLICIT)
    }

    private fun impedirIngreso() {
        campoNumero.isEnabled = false
        campoNumero.isFocusable = false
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
        private const val CONTINUAR = "continuar"
        const val NUMERO_GANADOR = "numero_ganador"
        private const val NUMEROS_PROPUESTOS = "numeros_propuestos"
        private const val MENU_GANAR_ABIERTO = "menu_ganar_abierto"

        fun crearIntentParaContinuar(contexto: Context): Intent {
            val intent = Intent(contexto, Juego::class.java)
            intent.putExtra(CONTINUAR, true)
            return intent
        }
    }
}
