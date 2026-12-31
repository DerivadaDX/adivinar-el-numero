package derivadadx.adivinarelnumero.model

internal object DigitosAleatorios : GeneradorDigitos {

    private val DIGITOS = 0..9

    override fun siguiente(): Int = DIGITOS.random()
}
