package derivadadx.adivinarelnumero.ui.inicio

import android.app.Application
import android.content.Intent
import android.view.View
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import derivadadx.adivinarelnumero.R
import derivadadx.adivinarelnumero.ui.instrucciones.Instrucciones
import derivadadx.adivinarelnumero.ui.juego.Juego
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.shadows.ShadowApplication
import org.robolectric.shadows.ShadowToast

@RunWith(RobolectricTestRunner::class)
class MainActivityIntegracionTest {

    private lateinit var escenario: ActivityScenario<MainActivity>
    private lateinit var pantalla: MainActivity
    private lateinit var aplicacion: ShadowApplication

    @Before
    fun abrirPantalla() {
        escenario = ActivityScenario.launch(MainActivity::class.java)
        escenario.onActivity { pantalla = it }
        aplicacion = shadowOf(ApplicationProvider.getApplicationContext<Application>())
        aplicacion.clearNextStartedActivities()
    }

    @After
    fun cerrarPantalla() {
        escenario.close()
    }

    @Test
    fun jugar_Tocar_AbreElJuego() {
        tocar(R.id.boton_jugar)

        assertEquals(Juego::class.java.name, pantallaAbierta().component?.className)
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

    private fun tocar(id: Int) {
        pantalla.findViewById<View>(id).performClick()
    }

    private fun pantallaAbierta(): Intent = aplicacion.nextStartedActivity
}
