package derivadadx.adivinarelnumero.juego

@JvmInline
internal value class Numero private constructor(val cifras: String) {

    companion object {

        const val CANTIDAD_DE_CIFRAS = 4

        fun generar(generador: GeneradorDigitos): Numero {
            val cifras = generateSequence { generador.siguiente() }
                .dropWhile { it == 0 }
                .distinct()
                .take(CANTIDAD_DE_CIFRAS)
                .joinToString("")

            val numero = Numero(cifras)
            return numero
        }
    }
}
