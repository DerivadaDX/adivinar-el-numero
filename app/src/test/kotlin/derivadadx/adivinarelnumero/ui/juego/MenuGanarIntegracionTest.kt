package derivadadx.adivinarelnumero.ui.juego

import android.content.Context
import android.view.ContextThemeWrapper
import android.view.View
import android.widget.TextView
import androidx.test.core.app.ApplicationProvider
import derivadadx.adivinarelnumero.R
import derivadadx.adivinarelnumero.model.Numero
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class MenuGanarIntegracionTest {

    private lateinit var pantalla: View
    private lateinit var menuGanar: MenuGanar
    private var vecesCerrado = 0
    private var vecesVueltoAJugar = 0

    @Before
    fun crearMenu() {
        val aplicacion: Context = ApplicationProvider.getApplicationContext()
        val contexto = ContextThemeWrapper(aplicacion, R.style.AppTheme)
        pantalla = View.inflate(contexto, R.layout.activity_juego, null)
        menuGanar = MenuGanar(
            pantalla = pantalla,
            alCerrar = { vecesCerrado++ },
            alVolverAJugar = { vecesVueltoAJugar++ }
        )
    }

    @Test
    fun mostrar_MenuOculto_MuestraElNumeroYLosIntentos() {
        mostrarMenu()

        assertVisibilidad(View.VISIBLE)
        assertEquals("1234", texto(R.id.numero_final))
        assertEquals("Intentos: 5", texto(R.id.intentos_final))
    }

    @Test
    fun cerrar_MenuVisible_OcultaElMenuYAvisa() {
        mostrarMenu()

        vista(R.id.boton_cerrar_menu_ganar).performClick()

        assertVisibilidad(View.GONE)
        assertEquals(1, vecesCerrado)
        assertEquals(0, vecesVueltoAJugar)
    }

    @Test
    fun volverAJugar_MenuVisible_OcultaElMenuYAvisa() {
        mostrarMenu()

        vista(R.id.boton_volver_a_jugar).performClick()

        assertVisibilidad(View.GONE)
        assertEquals(0, vecesCerrado)
        assertEquals(1, vecesVueltoAJugar)
    }

    private fun mostrarMenu() {
        val numeroGanador = Numero.desde("1234")
        menuGanar.mostrar(numeroGanador, "Intentos: 5")
    }

    private fun assertVisibilidad(visibilidad: Int) {
        assertEquals(visibilidad, vista(R.id.menu_ganar).visibility)
        assertEquals(visibilidad, vista(R.id.boton_cerrar_menu_ganar).visibility)
        assertEquals(visibilidad, vista(R.id.boton_volver_a_jugar).visibility)
    }

    private fun vista(id: Int): View = pantalla.findViewById(id)

    private fun texto(id: Int) = (vista(id) as TextView).text.toString()
}
