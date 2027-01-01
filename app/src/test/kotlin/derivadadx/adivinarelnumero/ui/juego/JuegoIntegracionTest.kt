package derivadadx.adivinarelnumero.ui.juego

import android.content.Context
import android.content.Intent
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.EditText
import android.widget.TextView
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import derivadadx.adivinarelnumero.R
import derivadadx.adivinarelnumero.data.PartidaGuardada
import derivadadx.adivinarelnumero.model.Numero
import derivadadx.adivinarelnumero.model.Partida
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.shadows.ShadowToast

@RunWith(RobolectricTestRunner::class)
class JuegoIntegracionTest {

    private lateinit var escenario: ActivityScenario<Juego>
    private lateinit var pantalla: Juego
    private lateinit var contexto: Context
    private lateinit var partidaGuardada: PartidaGuardada

    @Before
    fun abrirPantalla() {
        contexto = ApplicationProvider.getApplicationContext()
        partidaGuardada = PartidaGuardada(contexto)
        val numeroGanador = Numero.desde(NUMERO_GANADOR)
        val intent: Intent = Juego.crearIntent(contexto, numeroGanador)

        escenario = ActivityScenario.launch(intent)
        escenario.onActivity { pantalla = it }
    }

    @After
    fun cerrarPantalla() {
        escenario.close()
    }

    @Test
    fun abrir_PartidaNueva_EmpiezaSinIntentosNiResultados() {
        assertPartidaNueva()
    }

    @Test
    fun abrir_SinNumeroGanador_EmpiezaSinIntentosNiResultados() {
        ActivityScenario.launch(Juego::class.java).use { escenario ->
            escenario.onActivity { pantalla = it }

            assertPartidaNueva()
        }
    }

    @Test
    fun ingresarNumero_MasDeCuatroCifras_ConservaLasPrimerasCuatro() {
        campo().setText("12345")

        assertEquals("1234", texto(R.id.campo_numero))
    }

    @Test
    fun enviarNumero_Valido_SumaUnIntentoYVaciaElCampo() {
        proponer("1234")

        assertEquals("Intentos: 1", texto(R.id.intentos))
        assertEquals("1234", ultimaFila(R.id.numeros))
        assertEquals("1", ultimaFila(R.id.aciertos))
        assertEquals("2", ultimaFila(R.id.regulares))
        assertEquals("", texto(R.id.campo_numero))
        assertTrue(campo().isEnabled)
        assertNull(ShadowToast.getLatestToast())
    }

    @Test
    fun enviarNumero_VariosValidos_CuentaCadaIntento() {
        proponer("1234")
        proponer("5678")

        assertEquals("Intentos: 2", texto(R.id.intentos))
    }

    @Test
    fun enviarNumero_CifrasRepetidas_MuestraErrorYNoSumaIntento() {
        assertEnvioInvalido("1123", NUMERO_INVALIDO)
    }

    @Test
    fun enviarNumero_MenosCifras_MuestraErrorYNoSumaIntento() {
        assertEnvioInvalido("123", NUMERO_INVALIDO)
    }

    @Test
    fun enviarNumero_EmpiezaConCero_MuestraErrorYNoSumaIntento() {
        assertEnvioInvalido("0123", NUMERO_INVALIDO)
    }

    @Test
    fun enviarNumero_Vacio_MuestraErrorYNoSumaIntento() {
        assertEnvioInvalido("", DEBE_INGRESAR_UN_NUMERO)
    }

    @Test
    fun ganar_PartidaCompleta_MuestraElNumeroYLosIntentos() {
        proponer("1234")
        ganar()

        assertTrue(seVe(R.id.menu_ganar))
        assertTrue(seVe(R.id.boton_volver_a_jugar))
        assertTrue(seVe(R.id.boton_cerrar_menu_ganar))
        assertEquals(NUMERO_GANADOR, texto(R.id.numero_final))
        assertEquals("Intentos: 2", texto(R.id.intentos_final))
        assertEquals("Intentos: 2", texto(R.id.intentos))
        assertEquals(NUMERO_GANADOR, ultimaFila(R.id.numeros))
        assertEquals("4", ultimaFila(R.id.aciertos))
        assertEquals("0", ultimaFila(R.id.regulares))
        assertNull(ShadowToast.getLatestToast())
    }

    @Test
    fun ganar_PartidaCompleta_NoPermiteSeguirJugando() {
        ganar()

        assertFalse(campo().isEnabled)
        assertEquals("", texto(R.id.campo_numero))
        assertEquals("¡Bien hecho!", campo().hint.toString())
        assertFalse(vista(R.id.boton_menu).isEnabled)
    }

    @Test
    fun volverAJugar_DespuesDeGanar_EmpiezaOtraPartida() {
        ganar()

        tocar(R.id.boton_volver_a_jugar)

        assertPartidaNueva()
    }

    @Test
    fun volverAJugar_DespuesDeGanar_SePuedeGanarOtraVez() {
        ganar()
        tocar(R.id.boton_volver_a_jugar)

        ganar()

        assertEquals(NUMERO_GANADOR, texto(R.id.numero_final))
        assertEquals("Intentos: 1", texto(R.id.intentos_final))
    }

    @Test
    fun cerrarMenuGanar_DespuesDeGanar_DejaLosResultadosALaVista() {
        ganar()

        tocar(R.id.boton_cerrar_menu_ganar)

        assertFalse(seVe(R.id.menu_ganar))
        assertFalse(seVe(R.id.boton_volver_a_jugar))
        assertFalse(seVe(R.id.boton_cerrar_menu_ganar))
        assertEquals(NUMERO_GANADOR, ultimaFila(R.id.numeros))
        assertEquals("Intentos: 1", texto(R.id.intentos))
        assertFalse(campo().isEnabled)
    }

    @Test
    fun reiniciar_DespuesDeCerrarMenuGanar_EmpiezaOtraPartida() {
        ganar()
        tocar(R.id.boton_cerrar_menu_ganar)

        tocar(R.id.boton_menu)
        tocar(R.id.boton_reiniciar)

        assertPartidaNueva()
    }

    @Test
    fun menuJuego_Abrir_MuestraReiniciarYDeshabilitaElCampo() {
        tocar(R.id.boton_menu)

        assertTrue(seVe(R.id.boton_reiniciar))
        assertFalse(campo().isEnabled)
    }

    @Test
    fun menuJuego_AbrirYCerrar_ContinuaLaPartida() {
        proponer("1234")

        tocar(R.id.boton_menu)
        tocar(R.id.boton_menu)

        assertFalse(seVe(R.id.boton_reiniciar))
        assertTrue(campo().isEnabled)
        assertTrue(campo().isFocused)
        assertEquals("Intentos: 1", texto(R.id.intentos))
        assertEquals("1234", ultimaFila(R.id.numeros))
    }

    @Test
    fun menuJuego_AbrirYCerrarDespuesDeGanar_NoPermiteSeguirJugando() {
        ganar()
        tocar(R.id.boton_cerrar_menu_ganar)

        tocar(R.id.boton_menu)
        tocar(R.id.boton_menu)

        assertFalse(seVe(R.id.boton_reiniciar))
        assertFalse(campo().isEnabled)
    }

    @Test
    fun reiniciar_ConIntentosHechos_EmpiezaOtraPartida() {
        proponer("1234")
        proponer("5678")

        tocar(R.id.boton_menu)
        tocar(R.id.boton_reiniciar)

        assertPartidaNueva()
    }

    @Test
    fun recrearPantalla_PartidaEnCurso_ContinuaLaMismaPartida() {
        proponer("1234")
        proponer("5678")

        recrearPantalla()

        assertEquals("Intentos: 2", texto(R.id.intentos))
        assertEquals("5678\n1234\n", texto(R.id.numeros))
        assertEquals("0\n1\n", texto(R.id.aciertos))
        assertEquals("1\n2\n", texto(R.id.regulares))
        ganar()
        assertTrue(seVe(R.id.menu_ganar))
        assertEquals("Intentos: 3", texto(R.id.intentos_final))
    }

    @Test
    fun recrearPantalla_MenuGanarAbierto_SigueAbierto() {
        proponer("1234")
        ganar()

        recrearPantalla()

        assertTrue(seVe(R.id.menu_ganar))
        assertTrue(seVe(R.id.boton_volver_a_jugar))
        assertTrue(seVe(R.id.boton_cerrar_menu_ganar))
        assertEquals(NUMERO_GANADOR, texto(R.id.numero_final))
        assertEquals("Intentos: 2", texto(R.id.intentos_final))
        assertEquals("¡Bien hecho!", campo().hint.toString())
        assertFalse(campo().isEnabled)
        assertFalse(campo().isFocusable)
        assertFalse(vista(R.id.boton_menu).isEnabled)
    }

    @Test
    fun recrearPantalla_MenuGanarCerrado_SigueCerrado() {
        ganar()
        tocar(R.id.boton_cerrar_menu_ganar)

        recrearPantalla()

        assertFalse(seVe(R.id.menu_ganar))
        assertFalse(seVe(R.id.boton_volver_a_jugar))
        assertFalse(seVe(R.id.boton_cerrar_menu_ganar))
        assertEquals("¡Bien hecho!", campo().hint.toString())
        assertFalse(campo().isEnabled)
        assertTrue(vista(R.id.boton_menu).isEnabled)
    }

    @Test
    fun recrearPantalla_NumeroAMedioEscribir_LoConserva() {
        campo().setText("12")

        recrearPantalla()

        assertEquals("12", texto(R.id.campo_numero))
    }

    @Test
    fun enviarNumero_Valido_GuardaLaPartida() {
        proponer("1234")
        proponer("5678")

        val partida: Partida? = partidaGuardada.leer()
        val cifrasPropuestas: List<String>? = partida?.jugadas?.map { it.numeroPropuesto.cifras }
        assertEquals(NUMERO_GANADOR, partida?.numeroGanador?.cifras)
        assertEquals(listOf("1234", "5678"), cifrasPropuestas)
    }

    @Test
    fun ganar_ConPartidaGuardada_LaBorra() {
        proponer("1234")

        ganar()

        val partida: Partida? = partidaGuardada.leer()
        assertNull(partida)
    }

    @Test
    fun reiniciar_ConPartidaGuardada_LaBorra() {
        proponer("1234")

        tocar(R.id.boton_menu)
        tocar(R.id.boton_reiniciar)

        val partida: Partida? = partidaGuardada.leer()
        assertNull(partida)
    }

    @Test
    fun abrir_ParaContinuar_MuestraLaPartidaGuardada() {
        proponer("1234")
        proponer("5678")
        val intent: Intent = Juego.crearIntentParaContinuar(contexto)

        ActivityScenario.launch<Juego>(intent).use { escenario ->
            escenario.onActivity { pantalla = it }

            assertEquals("Intentos: 2", texto(R.id.intentos))
            assertEquals("5678\n1234\n", texto(R.id.numeros))
            assertEquals("0\n1\n", texto(R.id.aciertos))
            assertEquals("1\n2\n", texto(R.id.regulares))
            ganar()
            assertTrue(seVe(R.id.menu_ganar))
        }
    }

    @Test
    fun abrir_ParaContinuarSinPartidaGuardada_EmpiezaOtraPartida() {
        val intent: Intent = Juego.crearIntentParaContinuar(contexto)

        ActivityScenario.launch<Juego>(intent).use { escenario ->
            escenario.onActivity { pantalla = it }

            assertPartidaNueva()
        }
    }

    @Test
    fun abrir_PartidaNuevaConOtraGuardada_LaConservaHastaElPrimerIntento() {
        proponer("5678")
        val numeroGanador = Numero.desde("9876")
        val intent: Intent = Juego.crearIntent(contexto, numeroGanador)

        ActivityScenario.launch<Juego>(intent).use { escenario ->
            escenario.onActivity { pantalla = it }

            assertPartidaNueva()
            val partidaAnterior: Partida? = partidaGuardada.leer()
            assertEquals(NUMERO_GANADOR, partidaAnterior?.numeroGanador?.cifras)
            proponer("1234")
            val partidaNueva: Partida? = partidaGuardada.leer()
            assertEquals("9876", partidaNueva?.numeroGanador?.cifras)
        }
    }

    @Test
    fun recrearPantalla_PartidaContinuadaYReiniciada_SigueLaNueva() {
        proponer("1234")
        val intent: Intent = Juego.crearIntentParaContinuar(contexto)

        ActivityScenario.launch<Juego>(intent).use { escenario ->
            escenario.onActivity { pantalla = it }
            tocar(R.id.boton_menu)
            tocar(R.id.boton_reiniciar)

            escenario.recreate()

            escenario.onActivity { pantalla = it }
            assertPartidaNueva()
        }
    }

    private fun assertPartidaNueva() {
        assertEquals("Intentos: 0", texto(R.id.intentos))
        assertEquals("", texto(R.id.numeros))
        assertEquals("", texto(R.id.aciertos))
        assertEquals("", texto(R.id.regulares))
        assertEquals("", texto(R.id.campo_numero))
        assertEquals("Ingrese su número", campo().hint.toString())
        assertTrue(campo().isEnabled)
        assertTrue(campo().isFocused)
        assertTrue(vista(R.id.boton_menu).isEnabled)
        assertFalse(seVe(R.id.boton_reiniciar))
        assertFalse(seVe(R.id.menu_ganar))
        assertFalse(seVe(R.id.boton_volver_a_jugar))
        assertFalse(seVe(R.id.boton_cerrar_menu_ganar))
    }

    private fun assertEnvioInvalido(numero: String, error: String) {
        proponer(numero)

        assertEquals(error, ShadowToast.getTextOfLatestToast())
        assertEquals("Intentos: 0", texto(R.id.intentos))
        assertEquals("", texto(R.id.numeros))
        assertEquals(numero, texto(R.id.campo_numero))
    }

    private fun proponer(numero: String) {
        campo().setText(numero)
        campo().onEditorAction(EditorInfo.IME_ACTION_DONE)
    }

    private fun ganar() {
        proponer(NUMERO_GANADOR)
    }

    private fun recrearPantalla() {
        pantalla.intent.removeExtra(Juego.NUMERO_GANADOR)
        escenario.recreate()
        escenario.onActivity { pantalla = it }
    }

    private fun tocar(id: Int) {
        assertTrue("El botón no se ve", seVe(id))
        assertTrue("El botón está deshabilitado", vista(id).isEnabled)
        vista(id).performClick()
    }

    private fun vista(id: Int): View = pantalla.findViewById(id)

    private fun campo(): EditText = pantalla.findViewById(R.id.campo_numero)

    private fun seVe(id: Int) = vista(id).isShown

    private fun texto(id: Int) = (vista(id) as TextView).text.toString()

    private fun ultimaFila(id: Int) = texto(id).split("\n").first()

    private companion object {

        const val NUMERO_GANADOR = "1325"
        const val NUMERO_INVALIDO = "El número ingresado no es un número válido"
        const val DEBE_INGRESAR_UN_NUMERO = "Debe ingresar un número"
    }
}
