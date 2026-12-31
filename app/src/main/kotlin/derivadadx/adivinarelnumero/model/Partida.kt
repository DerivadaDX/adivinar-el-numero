package derivadadx.adivinarelnumero.model

internal class Partida(private val numeroGanador: Numero) {

    var intentos = 0
        private set

    var gano = false
        private set

    fun probar(propuesta: Numero): Pista {
        check(!gano) { "No se puede probar otro número: la partida ya está ganada" }

        intentos++
        gano = propuesta == numeroGanador

        val aciertos: Int = contarAciertos(propuesta)
        val cifrasEnComun: Int = contarCifrasEnComun(propuesta)
        val regulares: Int = cifrasEnComun - aciertos
        val pista = Pista(aciertos, regulares)
        return pista
    }

    private fun contarAciertos(propuesta: Numero): Int {
        val paresDeCifras: List<Pair<Char, Char>> = numeroGanador.cifras.zip(propuesta.cifras)
        val aciertos: Int = paresDeCifras.count { (cifraGanadora, cifraPropuesta) -> cifraGanadora == cifraPropuesta }
        return aciertos
    }

    private fun contarCifrasEnComun(propuesta: Numero): Int {
        val cifrasEnComun: Int = propuesta.cifras.count { it in numeroGanador.cifras }
        return cifrasEnComun
    }
}
