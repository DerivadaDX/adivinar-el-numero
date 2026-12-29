package derivadadx.adivinarelnumero.juego

import org.junit.Assert.assertEquals
import org.junit.Test

class NumeroTest {

    @Test
    fun generar_DigitosDistintos_LosUsaEnOrden() {
        val digitos = listOf(1, 2, 3, 4, 5).iterator()
        val numero = Numero.generar(GeneradorDigitos { digitos.next() })

        assertEquals("1234", numero.cifras)
    }
}
