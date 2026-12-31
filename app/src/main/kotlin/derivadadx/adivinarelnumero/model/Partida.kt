package derivadadx.adivinarelnumero.model

internal class Partida(private val numeroGanador: Numero) {

    var jugadas: List<Jugada> = emptyList()
        private set

    val intentos get() = jugadas.size

    var gano = false
        private set

    fun probar(numeroPropuesto: Numero): Pista {
        check(!gano) { "No se puede probar otro número: la partida ya está ganada" }

        gano = numeroPropuesto == numeroGanador

        val aciertos: Int = contarAciertos(numeroPropuesto)
        val cifrasEnComun: Int = contarCifrasEnComun(numeroPropuesto)
        val regulares: Int = cifrasEnComun - aciertos
        val pista = Pista(aciertos, regulares)
        val jugada = Jugada(numeroPropuesto, pista)
        jugadas += jugada
        return pista
    }

    private fun contarAciertos(numeroPropuesto: Numero): Int {
        val paresDeCifras: List<Pair<Char, Char>> = numeroGanador.cifras.zip(numeroPropuesto.cifras)
        val aciertos: Int = paresDeCifras.count { (cifraGanadora, cifraPropuesta) -> cifraGanadora == cifraPropuesta }
        return aciertos
    }

    private fun contarCifrasEnComun(numeroPropuesto: Numero): Int {
        val cifrasEnComun: Int = numeroPropuesto.cifras.count { it in numeroGanador.cifras }
        return cifrasEnComun
    }

    companion object {

        fun reanudar(numeroGanador: Numero, numerosPropuestos: List<Numero>): Partida {
            val partida = Partida(numeroGanador)
            numerosPropuestos.forEach { partida.probar(it) }
            return partida
        }
    }
}
