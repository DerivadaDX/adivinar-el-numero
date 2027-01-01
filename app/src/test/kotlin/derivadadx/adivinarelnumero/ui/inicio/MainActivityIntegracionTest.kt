package derivadadx.adivinarelnumero.ui.inicio

import android.app.Application
import android.content.Intent
import android.graphics.Rect
import android.view.View
import android.widget.TextView
import androidx.lifecycle.Lifecycle
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import derivadadx.adivinarelnumero.BuildConfig
import derivadadx.adivinarelnumero.R
import derivadadx.adivinarelnumero.data.PartidaGuardada
import derivadadx.adivinarelnumero.model.Numero
import derivadadx.adivinarelnumero.model.Partida
import derivadadx.adivinarelnumero.ui.instrucciones.Instrucciones
import derivadadx.adivinarelnumero.ui.juego.Juego
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowApplication
import org.robolectric.shadows.ShadowToast

@RunWith(RobolectricTestRunner::class)
class MainActivityIntegracionTest {

    private lateinit var escenario: ActivityScenario<MainActivity>
    private lateinit var pantalla: MainActivity
    private lateinit var aplicacion: ShadowApplication
    private lateinit var partidaGuardada: PartidaGuardada

    @Before
    fun abrirPantalla() {
        escenario = ActivityScenario.launch(MainActivity::class.java)
        escenario.onActivity { pantalla = it }
        val contexto: Application = ApplicationProvider.getApplicationContext()
        partidaGuardada = PartidaGuardada(contexto)
        aplicacion = shadowOf(contexto)
        aplicacion.clearNextStartedActivities()
    }

    @After
    fun cerrarPantalla() {
        escenario.close()
    }

    @Test
    fun nuevaPartida_Tocar_AbreElJuego() {
        tocar(R.id.boton_nueva_partida)

        assertEquals(Juego::class.java.name, pantallaAbierta().component?.className)
    }

    @Test
    fun abrir_SinPartidaGuardada_NoMuestraContinuar() {
        assertFalse(seVe(R.id.boton_continuar))
    }

    @Test
    fun volver_ConPartidaGuardada_MuestraContinuar() {
        guardarPartida()

        volverALaPantalla()

        assertTrue(seVe(R.id.boton_continuar))
    }

    @Test
    fun volver_ConPartidaBorrada_NoMuestraContinuar() {
        guardarPartida()
        volverALaPantalla()
        partidaGuardada.borrar()

        volverALaPantalla()

        assertFalse(seVe(R.id.boton_continuar))
    }

    @Test
    fun continuar_Tocar_AbreLaPartidaGuardada() {
        guardarPartida()
        volverALaPantalla()

        tocar(R.id.boton_continuar)

        assertJuegoAbiertoConIntentos("Intentos: 1")
    }

    @Test
    fun nuevaPartida_ConPartidaGuardada_AbreOtraPartida() {
        guardarPartida()
        volverALaPantalla()

        tocar(R.id.boton_nueva_partida)

        assertJuegoAbiertoConIntentos("Intentos: 0")
    }

    @Test
    fun instrucciones_Tocar_AbreLasInstrucciones() {
        tocar(R.id.boton_instrucciones)

        assertEquals(Instrucciones::class.java.name, pantallaAbierta().component?.className)
    }

    @Test
    fun salir_Tocar_CierraLaPantallaYVuelveAlInicioDelTelefono() {
        tocar(R.id.boton_salir)

        val intent = pantallaAbierta()
        assertTrue(pantalla.isFinishing)
        assertEquals(Intent.ACTION_MAIN, intent.action)
        assertTrue(intent.hasCategory(Intent.CATEGORY_HOME))
    }

    @Test
    @Config(qualifiers = "w320dp-h480dp")
    fun desplazar_PantallaChicaConPartidaGuardada_MuestraSalirEntero() {
        guardarPartida()
        volverALaPantalla()
        val altoContinuar: Int = vista(R.id.boton_continuar).height

        desplazarHasta(R.id.boton_salir)

        val altoVisible: Int = altoVisible(R.id.boton_salir)
        assertEquals(altoContinuar, altoVisible)
    }

    @Test
    fun politicaDePrivacidad_Tocar_AbreLaPaginaEnElNavegador() {
        tocar(R.id.enlace_privacidad)

        val intent = pantallaAbierta()
        assertEquals(Intent.ACTION_VIEW, intent.action)
        assertEquals("https://derivadadx.com/adivinar-el-numero/privacy/", intent.dataString)
        assertNull(ShadowToast.getLatestToast())
    }

    @Test
    fun politicaDePrivacidad_SinNavegador_MuestraErrorYSigueAbierta() {
        aplicacion.checkActivities(true)

        tocar(R.id.enlace_privacidad)

        assertEquals("No se pudo abrir la política de privacidad", ShadowToast.getTextOfLatestToast())
        assertFalse(pantalla.isFinishing)
    }

    @Test
    fun abrir_VersionDeApp_SeMuestra() {
        val version: TextView = pantalla.findViewById(R.id.version)

        assertTrue(seVe(R.id.version))
        assertEquals("v.${BuildConfig.VERSION_NAME}", version.text.toString())
    }

    private fun assertJuegoAbiertoConIntentos(intentosEsperados: String) {
        val intent: Intent? = aplicacion.nextStartedActivity
        assertNotNull("No se abrió el juego", intent)

        ActivityScenario.launch<Juego>(intent).use { escenarioJuego ->
            escenarioJuego.onActivity { juego ->
                val intentos: TextView = juego.findViewById(R.id.intentos)
                assertEquals(intentosEsperados, intentos.text.toString())
            }
        }
    }

    private fun guardarPartida() {
        val numeroGanador = Numero.desde("1325")
        val numeroPropuesto = Numero.desde("1234")
        val partida = Partida(numeroGanador)
        partida.probar(numeroPropuesto)
        partidaGuardada.guardar(partida)
    }

    private fun volverALaPantalla() {
        escenario.moveToState(Lifecycle.State.CREATED)
        escenario.moveToState(Lifecycle.State.RESUMED)
    }

    private fun tocar(id: Int) {
        assertTrue("El botón no se ve", seVe(id))
        vista(id).performClick()
    }

    private fun desplazarHasta(id: Int) {
        val vista: View = vista(id)
        val vistaEntera = Rect(0, 0, vista.width, vista.height)
        vista.requestRectangleOnScreen(vistaEntera, true)
    }

    private fun altoVisible(id: Int): Int {
        val parteVisible = Rect()
        vista(id).getGlobalVisibleRect(parteVisible)
        val alto: Int = parteVisible.height()
        return alto
    }

    private fun seVe(id: Int) = vista(id).isShown

    private fun vista(id: Int): View = pantalla.findViewById(id)

    private fun pantallaAbierta(): Intent = aplicacion.nextStartedActivity
}
