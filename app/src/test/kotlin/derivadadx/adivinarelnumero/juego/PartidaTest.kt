package derivadadx.adivinarelnumero.juego

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class PartidaTest {

    @Test
    fun probar_NingunaCifraEnComun_DaPistaVacia() {
        val secreto = Numero.desde("1234")
        val propuesta = Numero.desde("5678")
        val partida = Partida(secreto)

        val pista: Pista = partida.probar(propuesta)

        val esperada = Pista(aciertos = 0, regulares = 0)
        assertEquals(esperada, pista)
    }

    @Test
    fun probar_CifrasEnSuLugar_CuentaAciertos() {
        val secreto = Numero.desde("1234")
        val propuesta = Numero.desde("1278")
        val partida = Partida(secreto)

        val pista: Pista = partida.probar(propuesta)

        val esperada = Pista(aciertos = 2, regulares = 0)
        assertEquals(esperada, pista)
    }

    @Test
    fun probar_CifrasEnOtraPosicion_CuentaRegulares() {
        val secreto = Numero.desde("1234")
        val propuesta = Numero.desde("4321")
        val partida = Partida(secreto)

        val pista: Pista = partida.probar(propuesta)

        val esperada = Pista(aciertos = 0, regulares = 4)
        assertEquals(esperada, pista)
    }

    @Test
    fun probar_CifrasEnSuLugarYEnOtraPosicion_CuentaAmbas() {
        val secreto = Numero.desde("1234")
        val propuesta = Numero.desde("1325")
        val partida = Partida(secreto)

        val pista: Pista = partida.probar(propuesta)

        val esperada = Pista(aciertos = 1, regulares = 2)
        assertEquals(esperada, pista)
    }

    @Test
    fun intentos_PartidaNueva_EsCero() {
        val secreto = Numero.desde("1234")
        val partida = Partida(secreto)

        assertEquals(0, partida.intentos)
    }

    @Test
    fun intentos_VariosNumeros_CuentaCadaUno() {
        val secreto = Numero.desde("1234")
        val primeraPropuesta = Numero.desde("5678")
        val segundaPropuesta = Numero.desde("4321")
        val partida = Partida(secreto)

        partida.probar(primeraPropuesta)
        partida.probar(segundaPropuesta)

        assertEquals(2, partida.intentos)
    }

    @Test
    fun gano_PartidaNueva_EsFalse() {
        val secreto = Numero.desde("1234")
        val partida = Partida(secreto)

        assertFalse(partida.gano)
    }

    @Test
    fun gano_MismasCifrasEnOtroOrden_EsFalse() {
        val secreto = Numero.desde("1234")
        val propuesta = Numero.desde("4321")
        val partida = Partida(secreto)

        partida.probar(propuesta)

        assertFalse(partida.gano)
    }

    @Test
    fun gano_NumeroSecreto_EsTrue() {
        val secreto = Numero.desde("1234")
        val propuesta = Numero.desde("1234")
        val partida = Partida(secreto)

        partida.probar(propuesta)

        assertTrue(partida.gano)
    }

    @Test
    fun probar_PartidaGanada_LanzaIllegalStateException() {
        val secreto = Numero.desde("1234")
        val propuesta = Numero.desde("5678")
        val partida = Partida(secreto)
        partida.probar(secreto)

        val excepcion = assertThrows(IllegalStateException::class.java) { partida.probar(propuesta) }
        val mensaje: String = excepcion.message.orEmpty()
        val explicaLaRegla: Boolean = mensaje.contains("la partida ya está ganada")

        assertTrue(explicaLaRegla)
    }

    @Test
    fun probar_PartidaGanada_ConservaLosIntentosYLaVictoria() {
        val secreto = Numero.desde("1234")
        val propuesta = Numero.desde("5678")
        val partida = Partida(secreto)
        partida.probar(secreto)

        assertThrows(IllegalStateException::class.java) { partida.probar(propuesta) }

        assertEquals(1, partida.intentos)
        assertTrue(partida.gano)
    }
}
