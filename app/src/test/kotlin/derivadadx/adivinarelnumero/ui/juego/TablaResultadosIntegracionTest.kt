package derivadadx.adivinarelnumero.ui.juego

import android.content.Context
import android.widget.TextView
import androidx.test.core.app.ApplicationProvider
import derivadadx.adivinarelnumero.model.Numero
import derivadadx.adivinarelnumero.model.Pista
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class TablaResultadosIntegracionTest {

    private lateinit var numeros: TextView
    private lateinit var aciertos: TextView
    private lateinit var regulares: TextView
    private lateinit var tabla: TablaResultados

    @Before
    fun crearTabla() {
        val contexto: Context = ApplicationProvider.getApplicationContext()
        numeros = TextView(contexto)
        aciertos = TextView(contexto)
        regulares = TextView(contexto)
        tabla = TablaResultados(numeros, aciertos, regulares)
    }

    @Test
    fun agregar_UnNumero_MuestraCadaValorEnSuColumna() {
        val numeroPropuesto = Numero.desde("1234")
        val pista = Pista(aciertos = 1, regulares = 2)

        tabla.agregar(numeroPropuesto, pista)

        assertColumnas(numeros = "1234\n", aciertos = "1\n", regulares = "2\n")
    }

    @Test
    fun agregar_VariosNumeros_MuestraElUltimoArriba() {
        val primerNumeroPropuesto = Numero.desde("1234")
        val primeraPista = Pista(aciertos = 1, regulares = 2)
        val segundoNumeroPropuesto = Numero.desde("5678")
        val segundaPista = Pista(aciertos = 3, regulares = 0)

        tabla.agregar(primerNumeroPropuesto, primeraPista)
        tabla.agregar(segundoNumeroPropuesto, segundaPista)

        assertColumnas(numeros = "5678\n1234\n", aciertos = "3\n1\n", regulares = "0\n2\n")
    }

    @Test
    fun limpiar_ConResultados_VaciaLasColumnas() {
        val numeroPropuesto = Numero.desde("1234")
        val pista = Pista(aciertos = 1, regulares = 2)
        tabla.agregar(numeroPropuesto, pista)

        tabla.limpiar()

        assertColumnas(numeros = "", aciertos = "", regulares = "")
    }

    private fun assertColumnas(numeros: String, aciertos: String, regulares: String) {
        assertEquals(numeros, this.numeros.text.toString())
        assertEquals(aciertos, this.aciertos.text.toString())
        assertEquals(regulares, this.regulares.text.toString())
    }
}
