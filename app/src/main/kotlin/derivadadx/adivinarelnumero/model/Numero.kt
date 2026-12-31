package derivadadx.adivinarelnumero.model

@JvmInline
internal value class Numero private constructor(val cifras: String) {

    companion object {

        const val CANTIDAD_DE_CIFRAS = 4

        fun generar(generador: GeneradorDigitos): Numero {
            val cifras: String = generateSequence { generador.siguiente() }
                .dropWhile { it == 0 }
                .distinct()
                .take(CANTIDAD_DE_CIFRAS)
                .joinToString("")

            val numero = Numero(cifras)
            return numero
        }

        fun desde(cifras: String): Numero {
            val esValido: Boolean = esValido(cifras)
            require(esValido) {
                "El número debe tener $CANTIDAD_DE_CIFRAS cifras distintas y no empezar con cero: $cifras"
            }

            val numero = Numero(cifras)
            return numero
        }

        fun esValido(cifras: String): Boolean {
            val tieneLaCantidadCorrecta = cifras.length == CANTIDAD_DE_CIFRAS
            val sonTodosDigitos: Boolean = cifras.all { it in '0'..'9' }
            val noEmpiezaConCero = !cifras.startsWith('0')
            val sonTodasDistintas = cifras.toSet().size == cifras.length

            val esValido = tieneLaCantidadCorrecta && sonTodosDigitos && noEmpiezaConCero && sonTodasDistintas
            return esValido
        }
    }
}
