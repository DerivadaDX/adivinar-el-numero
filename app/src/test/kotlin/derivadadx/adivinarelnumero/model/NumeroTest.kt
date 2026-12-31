package derivadadx.adivinarelnumero.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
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

    @Test
    fun desde_NumeroValido_UsaLasCifras() {
        val numero = Numero.desde("1234")
        assertEquals("1234", numero.cifras)
    }

    @Test
    fun desde_NumeroInvalido_LanzaIllegalArgumentException() {
        val excepcion = assertThrows(IllegalArgumentException::class.java) { Numero.desde("1123") }
        val mensaje: String = excepcion.message.orEmpty()
        val explicaLaRegla: Boolean = mensaje.contains("debe tener 4 cifras distintas y no empezar con cero")

        assertTrue(explicaLaRegla)
    }

    @Test
    fun esValido_SinCifras_DevuelveFalse() {
        val esValido: Boolean = Numero.esValido("")
        assertFalse(esValido)
    }

    @Test
    fun esValido_ValorNoNumerico_DevuelveFalse() {
        val esValido: Boolean = Numero.esValido("12A4")
        assertFalse(esValido)
    }

    @Test
    fun esValido_MenosCifras_DevuelveFalse() {
        val esValido: Boolean = Numero.esValido("123")
        assertFalse(esValido)
    }

    @Test
    fun esValido_MasCifras_DevuelveFalse() {
        val esValido: Boolean = Numero.esValido("12345")
        assertFalse(esValido)
    }

    @Test
    fun esValido_CifrasRepetidas_DevuelveFalse() {
        val esValido: Boolean = Numero.esValido("1123")
        assertFalse(esValido)
    }

    @Test
    fun esValido_CeroAlPrincipio_DevuelveFalse() {
        val esValido: Boolean = Numero.esValido("0123")
        assertFalse(esValido)
    }

    @Test
    fun esValido_CeroNoAlPrincipio_DevuelveTrue() {
        val esValido: Boolean = Numero.esValido("1023")
        assertTrue(esValido)
    }

    @Test
    fun esValido_CuatroCifrasDistintas_DevuelveTrue() {
        val esValido: Boolean = Numero.esValido("1234")
        assertTrue(esValido)
    }
}
