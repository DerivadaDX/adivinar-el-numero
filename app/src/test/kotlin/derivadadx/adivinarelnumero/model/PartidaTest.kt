package derivadadx.adivinarelnumero.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class PartidaTest {

    @Test
    fun probar_NingunaCifraEnComun_DaPistaVacia() {
        val numeroGanador = Numero.desde("1234")
        val numeroPropuesto = Numero.desde("5678")
        val partida = Partida(numeroGanador)

        val pista: Pista = partida.probar(numeroPropuesto)

        val esperada = Pista(aciertos = 0, regulares = 0)
        assertEquals(esperada, pista)
    }

    @Test
    fun probar_CifrasEnSuLugar_CuentaAciertos() {
        val numeroGanador = Numero.desde("1234")
        val numeroPropuesto = Numero.desde("1278")
        val partida = Partida(numeroGanador)

        val pista: Pista = partida.probar(numeroPropuesto)

        val esperada = Pista(aciertos = 2, regulares = 0)
        assertEquals(esperada, pista)
    }

    @Test
    fun probar_CifrasEnOtraPosicion_CuentaRegulares() {
        val numeroGanador = Numero.desde("1234")
        val numeroPropuesto = Numero.desde("4321")
        val partida = Partida(numeroGanador)

        val pista: Pista = partida.probar(numeroPropuesto)

        val esperada = Pista(aciertos = 0, regulares = 4)
        assertEquals(esperada, pista)
    }

    @Test
    fun probar_CifrasEnSuLugarYEnOtraPosicion_CuentaAmbas() {
        val numeroGanador = Numero.desde("1234")
        val numeroPropuesto = Numero.desde("1325")
        val partida = Partida(numeroGanador)

        val pista: Pista = partida.probar(numeroPropuesto)

        val esperada = Pista(aciertos = 1, regulares = 2)
        assertEquals(esperada, pista)
    }

    @Test
    fun intentos_PartidaNueva_EsCero() {
        val numeroGanador = Numero.desde("1234")
        val partida = Partida(numeroGanador)

        assertEquals(0, partida.intentos)
    }

    @Test
    fun intentos_VariosNumeros_CuentaCadaUno() {
        val numeroGanador = Numero.desde("1234")
        val primerNumeroPropuesto = Numero.desde("5678")
        val segundoNumeroPropuesto = Numero.desde("4321")
        val partida = Partida(numeroGanador)

        partida.probar(primerNumeroPropuesto)
        partida.probar(segundoNumeroPropuesto)

        assertEquals(2, partida.intentos)
    }

    @Test
    fun gano_PartidaNueva_EsFalse() {
        val numeroGanador = Numero.desde("1234")
        val partida = Partida(numeroGanador)

        assertFalse(partida.gano)
    }

    @Test
    fun gano_MismasCifrasEnOtroOrden_EsFalse() {
        val numeroGanador = Numero.desde("1234")
        val numeroPropuesto = Numero.desde("4321")
        val partida = Partida(numeroGanador)

        partida.probar(numeroPropuesto)

        assertFalse(partida.gano)
    }

    @Test
    fun gano_NumeroGanador_EsTrue() {
        val numeroGanador = Numero.desde("1234")
        val numeroPropuesto = Numero.desde("1234")
        val partida = Partida(numeroGanador)

        partida.probar(numeroPropuesto)

        assertTrue(partida.gano)
    }

    @Test
    fun probar_PartidaGanada_LanzaIllegalStateException() {
        val numeroGanador = Numero.desde("1234")
        val numeroPropuesto = Numero.desde("5678")
        val partida = Partida(numeroGanador)
        partida.probar(numeroGanador)

        val excepcion = assertThrows(IllegalStateException::class.java) { partida.probar(numeroPropuesto) }
        val mensaje: String = excepcion.message.orEmpty()
        val explicaLaRegla: Boolean = mensaje.contains("la partida ya está ganada")

        assertTrue(explicaLaRegla)
    }

    @Test
    fun probar_PartidaGanada_ConservaLosIntentosYLaVictoria() {
        val numeroGanador = Numero.desde("1234")
        val numeroPropuesto = Numero.desde("5678")
        val partida = Partida(numeroGanador)
        partida.probar(numeroGanador)

        assertThrows(IllegalStateException::class.java) { partida.probar(numeroPropuesto) }

        assertEquals(1, partida.intentos)
        assertTrue(partida.gano)
    }

    @Test
    fun jugadas_VariosNumerosProbados_LasDevuelveEnOrden() {
        val numeroGanador = Numero.desde("1234")
        val primerNumeroPropuesto = Numero.desde("5678")
        val segundoNumeroPropuesto = Numero.desde("1243")
        val partida = Partida(numeroGanador)

        partida.probar(primerNumeroPropuesto)
        partida.probar(segundoNumeroPropuesto)

        val primeraPista = Pista(aciertos = 0, regulares = 0)
        val segundaPista = Pista(aciertos = 2, regulares = 2)
        val primeraJugada = Jugada(primerNumeroPropuesto, primeraPista)
        val segundaJugada = Jugada(segundoNumeroPropuesto, segundaPista)
        val esperadas = listOf(primeraJugada, segundaJugada)
        assertEquals(esperadas, partida.jugadas)
    }

    @Test
    fun reanudar_VariosNumerosPropuestos_ReconstruyeLasJugadas() {
        val numeroGanador = Numero.desde("1234")
        val primerNumeroPropuesto = Numero.desde("5678")
        val segundoNumeroPropuesto = Numero.desde("1243")
        val numerosPropuestos = listOf(primerNumeroPropuesto, segundoNumeroPropuesto)

        val partida = Partida.reanudar(numeroGanador, numerosPropuestos)

        val primeraPista = Pista(aciertos = 0, regulares = 0)
        val segundaPista = Pista(aciertos = 2, regulares = 2)
        val primeraJugada = Jugada(primerNumeroPropuesto, primeraPista)
        val segundaJugada = Jugada(segundoNumeroPropuesto, segundaPista)
        val esperadas = listOf(primeraJugada, segundaJugada)
        assertEquals(esperadas, partida.jugadas)
        assertEquals(2, partida.intentos)
        assertFalse(partida.gano)
    }

    @Test
    fun reanudar_IncluyeElNumeroGanador_SigueGanada() {
        val numeroGanador = Numero.desde("1234")
        val primerNumeroPropuesto = Numero.desde("5678")
        val numerosPropuestos = listOf(primerNumeroPropuesto, numeroGanador)

        val partida = Partida.reanudar(numeroGanador, numerosPropuestos)

        assertEquals(2, partida.intentos)
        assertTrue(partida.gano)
    }
}
