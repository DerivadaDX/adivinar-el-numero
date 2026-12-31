package derivadadx.adivinarelnumero.ui.juego

import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.EditText
import android.widget.TextView
import androidx.test.core.app.ActivityScenario
import derivadadx.adivinarelnumero.R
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
class JuegoTest {

    private lateinit var escenario: ActivityScenario<Juego>
    private lateinit var pantalla: Juego

    @Before
    fun abrirPantalla() {
        escenario = ActivityScenario.launch(Juego::class.java)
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
    fun ingresarNumero_MasDeCuatroCifras_ConservaLasPrimerasCuatro() {
        campo().setText("12345")

        assertEquals("1234", texto(R.id.campo_numero))
    }

    @Test
    fun enviarNumero_Valido_SumaUnIntentoYVaciaElCampo() {
        proponerSinGanar("1234")

        assertEquals("Intentos: 1", texto(R.id.intentos))
        assertEquals("1234", ultimaFila(R.id.numeros))
        assertEquals("", texto(R.id.campo_numero))
        assertTrue(campo().isEnabled)
        assertNull(ShadowToast.getLatestToast())
    }

    @Test
    fun enviarNumero_VariosValidos_CuentaCadaIntento() {
        proponerSinGanar("1234", "5678")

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
        val victoria = ganar()

        assertTrue(seVe(R.id.menu_ganar))
        assertTrue(seVe(R.id.boton_volver_a_jugar))
        assertTrue(seVe(R.id.boton_cerrar_menu_ganar))
        assertEquals(victoria.numero, texto(R.id.numero_final))
        assertEquals("Intentos: ${victoria.intentos}", texto(R.id.intentos_final))
        assertEquals("Intentos: ${victoria.intentos}", texto(R.id.intentos))
        assertEquals(victoria.numero, ultimaFila(R.id.numeros))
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

        val victoria = ganar()

        assertEquals(victoria.numero, texto(R.id.numero_final))
        assertEquals("Intentos: ${victoria.intentos}", texto(R.id.intentos_final))
    }

    @Test
    fun cerrarMenuGanar_DespuesDeGanar_DejaLosResultadosALaVista() {
        val victoria = ganar()

        tocar(R.id.boton_cerrar_menu_ganar)

        assertFalse(seVe(R.id.menu_ganar))
        assertFalse(seVe(R.id.boton_volver_a_jugar))
        assertFalse(seVe(R.id.boton_cerrar_menu_ganar))
        assertEquals(victoria.numero, ultimaFila(R.id.numeros))
        assertEquals("Intentos: ${victoria.intentos}", texto(R.id.intentos))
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
        proponerSinGanar("1234")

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
        proponerSinGanar("1234", "5678")

        tocar(R.id.boton_menu)
        tocar(R.id.boton_reiniciar)

        assertPartidaNueva()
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

    private fun proponerSinGanar(vararg propuestas: String) {
        do {
            for (propuesta in propuestas) {
                proponer(propuesta)
                if (seVe(R.id.menu_ganar)) {
                    break
                }
            }
            val gano = seVe(R.id.menu_ganar)
            if (gano) {
                tocar(R.id.boton_volver_a_jugar)
            }
        } while (gano)
    }

    private fun ganar(): Victoria {
        var candidatos = numerosPosibles()
        var intentos = 0
        while (candidatos.isNotEmpty()) {
            val propuesta = candidatos.first()
            proponer(propuesta)
            intentos++
            if (seVe(R.id.menu_ganar)) {
                return Victoria(propuesta, intentos)
            }
            val aciertos = ultimaFila(R.id.aciertos).toInt()
            val regulares = ultimaFila(R.id.regulares).toInt()
            candidatos = candidatos.filter {
                it != propuesta &&
                    aciertos(it, propuesta) == aciertos &&
                    cifrasEnComun(it, propuesta) == aciertos + regulares
            }
        }
        throw AssertionError("Los aciertos y regulares mostrados no corresponden a ningún número")
    }

    private fun numerosPosibles() = (1000..9999).map { it.toString() }.filter { it.toSet().size == CIFRAS }

    private fun aciertos(unNumero: String, otroNumero: String) =
        unNumero.indices.count { unNumero[it] == otroNumero[it] }

    private fun cifrasEnComun(unNumero: String, otroNumero: String) = unNumero.count { it in otroNumero }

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

    private class Victoria(val numero: String, val intentos: Int)

    private companion object {

        const val CIFRAS = 4
        const val NUMERO_INVALIDO = "El número ingresado no es un número válido"
        const val DEBE_INGRESAR_UN_NUMERO = "Debe ingresar un número"
    }
}
