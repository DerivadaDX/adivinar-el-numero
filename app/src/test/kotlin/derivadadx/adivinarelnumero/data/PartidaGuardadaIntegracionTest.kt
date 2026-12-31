package derivadadx.adivinarelnumero.data

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import derivadadx.adivinarelnumero.model.Numero
import derivadadx.adivinarelnumero.model.Partida
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class PartidaGuardadaIntegracionTest {

    private lateinit var partidaGuardada: PartidaGuardada

    @Before
    fun crearPartidaGuardada() {
        val contexto: Context = ApplicationProvider.getApplicationContext()
        partidaGuardada = PartidaGuardada(contexto)
    }

    @Test
    fun leer_SinPartidaGuardada_DevuelveNull() {
        val partida: Partida? = partidaGuardada.leer()

        assertNull(partida)
    }

    @Test
    fun guardar_PartidaConJugadas_SePuedeLeer() {
        val numeroGanador = Numero.desde("1234")
        val primerNumeroPropuesto = Numero.desde("5678")
        val segundoNumeroPropuesto = Numero.desde("1243")
        val numerosPropuestos = listOf(primerNumeroPropuesto, segundoNumeroPropuesto)
        val partida = Partida.reanudar(numeroGanador, numerosPropuestos)

        partidaGuardada.guardar(partida)

        val partidaLeida: Partida? = partidaGuardada.leer()
        assertEquals(numeroGanador, partidaLeida?.numeroGanador)
        assertEquals(partida.jugadas, partidaLeida?.jugadas)
    }

    @Test
    fun guardar_PartidaSinJugadas_SePuedeLeer() {
        val numeroGanador = Numero.desde("1234")
        val partida = Partida(numeroGanador)

        partidaGuardada.guardar(partida)

        val partidaLeida: Partida? = partidaGuardada.leer()
        assertEquals(numeroGanador, partidaLeida?.numeroGanador)
        assertEquals(partida.jugadas, partidaLeida?.jugadas)
    }

    @Test
    fun borrar_ConPartidaGuardada_YaNoSePuedeLeer() {
        val numeroGanador = Numero.desde("1234")
        val partida = Partida(numeroGanador)
        partidaGuardada.guardar(partida)

        partidaGuardada.borrar()

        val partidaLeida: Partida? = partidaGuardada.leer()
        assertNull(partidaLeida)
    }

    @Test
    fun guardar_OtraPartida_ReemplazaLaAnterior() {
        val numeroGanadorAnterior = Numero.desde("1234")
        val numeroPropuesto = Numero.desde("5678")
        val partidaAnterior = Partida(numeroGanadorAnterior)
        partidaAnterior.probar(numeroPropuesto)
        partidaGuardada.guardar(partidaAnterior)
        val numeroGanador = Numero.desde("9876")
        val partida = Partida(numeroGanador)

        partidaGuardada.guardar(partida)

        val partidaLeida: Partida? = partidaGuardada.leer()
        assertEquals(numeroGanador, partidaLeida?.numeroGanador)
        assertEquals(partida.jugadas, partidaLeida?.jugadas)
    }
}
