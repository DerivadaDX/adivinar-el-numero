package derivadadx.adivinarelnumero.juego

internal object DigitosAleatorios : GeneradorDigitos {

    private val DIGITOS = 0..9

    override fun siguiente(): Int = DIGITOS.random()
}
