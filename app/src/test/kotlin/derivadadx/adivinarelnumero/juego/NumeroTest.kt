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

    @Test
    fun generar_DigitosRepetidos_LosDescarta() {
        val digitos = listOf(1, 1, 2, 3, 4).iterator()
        val numero = Numero.generar(GeneradorDigitos { digitos.next() })

        assertEquals("1234", numero.cifras)
    }

    @Test
    fun generar_CeroAlPrincipio_LoDescarta() {
        val digitos = listOf(0, 0, 1, 2, 3, 4).iterator()
        val numero = Numero.generar(GeneradorDigitos { digitos.next() })

        assertEquals("1234", numero.cifras)
    }

    @Test
    fun generar_CeroNoAlPrincipio_LoConserva() {
        val digitos = listOf(1, 0, 2, 3).iterator()
        val numero = Numero.generar(GeneradorDigitos { digitos.next() })

        assertEquals("1023", numero.cifras)
    }
}
