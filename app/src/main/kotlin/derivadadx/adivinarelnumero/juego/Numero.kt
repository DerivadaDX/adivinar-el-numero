package derivadadx.adivinarelnumero.juego

@JvmInline
internal value class Numero private constructor(val cifras: String) {

    companion object {

        const val CANTIDAD_DE_CIFRAS = 4

        fun generar(generador: GeneradorDigitos): Numero {
            val cifras = List(CANTIDAD_DE_CIFRAS) { generador.siguiente() }.joinToString("")
            val numero = Numero(cifras)
            return numero
        }
    }
}
