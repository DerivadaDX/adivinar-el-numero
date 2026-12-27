package derivadadx.adivinarelnumero.juego

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class NumeroTest {

    @Test
    fun getNumero_SinGenerar_DevuelveCero() {
        assertEquals(0, Numero(CIFRAS).numero)
    }

    @Test
    fun generar_MuchosNumeros_TienenCuatroCifrasYNoEmpiezanConCero() {
        repeat(REPETICIONES) {
            val numero = generarNumero()

            assertTrue("Generado: $numero", numero in 1000..9999)
        }
    }

    @Test
    fun generar_MuchosNumeros_TienenTodasLasCifrasDistintas() {
        repeat(REPETICIONES) {
            val numero = generarNumero()

            assertEquals("Generado: $numero", CIFRAS, numero.toString().toSet().size)
        }
    }

    @Test
    fun generar_MuchosNumeros_UsanTodasLasCifrasPosiblesEnCadaPosicion() {
        val usadas = Array(CIFRAS) { BooleanArray(10) }

        repeat(REPETICIONES) {
            val numero = generarNumero().toString()
            for (posicion in 0 until CIFRAS) {
                usadas[posicion][numero[posicion] - '0'] = true
            }
        }

        for (posicion in 0 until CIFRAS) {
            for (cifra in 0..9) {
                val esperada = posicion > 0 || cifra > 0
                assertEquals("Cifra $cifra en la posición $posicion", esperada, usadas[posicion][cifra])
            }
        }
    }

    @Test
    fun generar_DosVecesEnLaMismaInstancia_ReemplazaElNumeroAnterior() {
        val numero = Numero(CIFRAS)

        repeat(REPETICIONES) {
            numero.generar()

            assertTrue("Generado: ${numero.numero}", Numero.esValido(numero.numero, CIFRAS))
        }
    }

    @Test
    fun aciertos_NingunaCifraEnComun_DevuelveCero() {
        assertEquals(0, Numero.aciertos(1234, 5678))
    }

    @Test
    fun aciertos_CifrasEnOtraPosicion_DevuelveCero() {
        assertEquals(0, Numero.aciertos(1234, 4321))
    }

    @Test
    fun aciertos_AlgunasEnSuLugar_CuentaSoloEsas() {
        assertEquals(2, Numero.aciertos(1234, 1532))
    }

    @Test
    fun aciertos_TodasEnSuLugar_DevuelveCuatro() {
        assertEquals(4, Numero.aciertos(1234, 1234))
    }

    @Test
    fun aciertos_DistintaCantidadDeCifras_LanzaExcepcion() {
        assertThrows(IllegalArgumentException::class.java) { Numero.aciertos(1234, 123) }
        assertThrows(IllegalArgumentException::class.java) { Numero.aciertos(123, 1234) }
    }

    @Test
    fun regulares_NingunaCifraEnComun_DevuelveCero() {
        assertEquals(0, Numero.regulares(1234, 5678))
    }

    @Test
    fun regulares_TodasEnSuLugar_DevuelveCero() {
        assertEquals(0, Numero.regulares(1234, 1234))
    }

    @Test
    fun regulares_AlgunasEnOtraPosicion_CuentaSoloEsas() {
        assertEquals(1, Numero.regulares(1234, 1532))
    }

    @Test
    fun regulares_TodasEnOtraPosicion_DevuelveCuatro() {
        assertEquals(4, Numero.regulares(1234, 4321))
    }

    @Test
    fun regulares_DistintaCantidadDeCifras_LanzaExcepcion() {
        assertThrows(IllegalArgumentException::class.java) { Numero.regulares(1234, 123) }
        assertThrows(IllegalArgumentException::class.java) { Numero.regulares(123, 1234) }
    }

    @Test
    fun aciertosYRegulares_EjemploDelReadme_CoincidenConLoDocumentado() {
        assertEquals(1, Numero.aciertos(5904, 4951))
        assertEquals(2, Numero.regulares(5904, 4951))
    }

    @Test
    fun aciertosYRegulares_EjemplosDeLasInstrucciones_CoincidenConLoDocumentado() {
        assertEquals(0, Numero.aciertos(1234, 4567))
        assertEquals(1, Numero.regulares(1234, 4567))
        assertEquals(1, Numero.aciertos(5904, 5281))
        assertEquals(0, Numero.regulares(5904, 5281))
    }

    @Test
    fun repiteCifras_TodasDistintas_DevuelveFalse() {
        assertFalse(Numero.repiteCifras(1234))
    }

    @Test
    fun repiteCifras_CifrasRepetidas_DevuelveTrue() {
        assertTrue(Numero.repiteCifras(1123))
        assertTrue(Numero.repiteCifras(1231))
        assertTrue(Numero.repiteCifras(1002))
        assertTrue(Numero.repiteCifras(9999))
    }

    @Test
    fun length_DistintasCantidades_DevuelveLaCantidadDeCifras() {
        assertEquals(1, Numero.length(7))
        assertEquals(3, Numero.length(123))
        assertEquals(4, Numero.length(1000))
        assertEquals(5, Numero.length(12345))
    }

    @Test
    fun length_Cero_DevuelveCero() {
        assertEquals(0, Numero.length(0))
    }

    @Test
    fun esValido_CuatroCifrasDistintas_DevuelveTrue() {
        assertTrue(Numero.esValido(1234, CIFRAS))
    }

    @Test
    fun esValido_CifrasRepetidas_DevuelveFalse() {
        assertFalse(Numero.esValido(1123, CIFRAS))
    }

    @Test
    fun esValido_OtraCantidadDeCifras_DevuelveFalse() {
        assertFalse(Numero.esValido(0, CIFRAS))
        assertFalse(Numero.esValido(123, CIFRAS))
        assertFalse(Numero.esValido(12345, CIFRAS))
    }

    @Test
    fun getArray_NumeroDeVariasCifras_LasSeparaEnOrden() {
        assertArrayEquals(intArrayOf(1, 0, 2, 3), Numero.getArray(1023))
    }

    private fun generarNumero(): Long {
        val numero = Numero(CIFRAS)
        numero.generar()
        return numero.numero
    }

    private companion object {

        const val CIFRAS = 4

        // Problema conocido: los tests de generar() usan números aleatorios sin una semilla fija, así que cada ejecución
        // evalúa números distintos y una falla puede no repetirse. Se va a resolver en el refactor de la app.
        const val REPETICIONES = 10_000
    }
}
