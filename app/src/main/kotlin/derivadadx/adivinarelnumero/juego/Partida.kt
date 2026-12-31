package derivadadx.adivinarelnumero.juego

internal class Partida(private val secreto: Numero) {

    var intentos = 0
        private set

    var gano = false
        private set

    fun probar(propuesta: Numero): Pista {
        check(!gano) { "No se puede probar otro número: la partida ya está ganada" }

        intentos++
        gano = propuesta == secreto

        val aciertos: Int = contarAciertos(propuesta)
        val cifrasEnComun: Int = contarCifrasEnComun(propuesta)
        val regulares: Int = cifrasEnComun - aciertos
        val pista = Pista(aciertos, regulares)
        return pista
    }

    private fun contarAciertos(propuesta: Numero): Int {
        val paresDeCifras: List<Pair<Char, Char>> = secreto.cifras.zip(propuesta.cifras)
        val aciertos: Int = paresDeCifras.count { (cifraSecreta, cifraPropuesta) -> cifraSecreta == cifraPropuesta }
        return aciertos
    }

    private fun contarCifrasEnComun(propuesta: Numero): Int {
        val cifrasEnComun: Int = propuesta.cifras.count { it in secreto.cifras }
        return cifrasEnComun
    }
}
