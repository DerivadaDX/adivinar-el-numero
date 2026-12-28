package derivadadx.adivinarelnumero.juego

import java.util.Random
import kotlin.math.pow

/**
 * Genera un número aleatorio con todas sus cifras distintas,
 * la cantidad de cifras se indica en el constructor (debe ser menor a 10).
 *
 * El constructor sólo crea una instancia de NumeroViejo inicializada en 0. Para obtener un valor debe
 * llamarse al método de instancia [generar].
 *
 * @param length Cantidad de cifras que tendrá el número (hasta 10).
 */
internal class NumeroViejo(private val length: Int) {

    private val numArray = IntArray(length)

    /**
     * Valor del número generado.
     */
    var numero = 0L
        private set

    private fun esRepetido(digito: Int, indice: Int): Boolean {
        for (i in 0 until indice) {
            if (digito == numArray[i]) {
                return true
            }
        }
        return false
    }

    private fun setDigito(numero: Int, posicion: Int) {
        numArray[posicion] = numero
    }

    private fun setNumero() {
        numero = 0
        for (i in 0 until length) {
            numero += (numArray[i] * 10.0.pow(length - i - 1)).toLong()
        }
    }

    /**
     * Método que inicializa el valor del número asignando valores aleatorios y no repetidos a las cifras.
     */
    fun generar() {
        val rnd = Random()
        setDigito((rnd.nextDouble() * 9 + 1).toInt(), 0)
        for (i in 1 until length) {
            var candidato = (rnd.nextDouble() * 10).toInt()
            while (esRepetido(candidato, i)) {
                candidato = (rnd.nextDouble() * 10).toInt()
            }
            setDigito(candidato, i)
        }
        setNumero()
    }

    companion object {

        private fun cantidadDeRepeticiones(num: Long): IntArray {
            val repeticiones = IntArray(10)
            var resto = num
            while (resto > 0) {
                val digito = (resto % 10).toInt()
                repeticiones[digito]++
                resto /= 10
            }
            return repeticiones
        }

        /**
         * Verifica si un número tiene cifras repetidas.
         * @param num Número que se quiere saber si tiene cifras repetidas.
         * @return Devuelve **true** en caso de que [num] tenga cifras repetidas y **false** en caso contrario.
         */
        fun repiteCifras(num: Long): Boolean = cantidadDeRepeticiones(num).any { it > 1 }

        /**
         * Método que determina la cantidad de cifras que componen un número, para ello divide sucesivamente
         * al número por 10, hasta que el resultado sea 0, lo cual indica que ya no hay más dígitos.
         * @param num Número del que se quiere saber la cantidad de cifras que tiene.
         * @return Devuelve un [Int] que indica la cantidad de cifras que componen al parámetro [num].
         */
        fun length(num: Long): Int {
            var length = 0
            var resto = num
            while (resto > 0) {
                resto /= 10
                length++
            }
            return length
        }

        /**
         * Método para verificar si un número cumple con las características de un [NumeroViejo],
         * es decir, no tiene cifras repetidas y su longitud es la misma.
         * @param num Número que se quiere comprobar si es válido o no.
         * @param cifras Cantidad de cifras que debería tener [num].
         * @return Devuelve **true** en caso de que el número sea válido y **false** en caso contrario.
         */
        fun esValido(num: Long, cifras: Int): Boolean = length(num) == cifras && !repiteCifras(num)

        /**
         * Método que genera un [IntArray] que contiene cada cifra del número almacenada en sus índices.
         * Por lo tanto su tamaño será igual a la cantidad de cifras de [num].
         *
         * Ej: `getArray(12345)` daría como resultado `[1, 2, 3, 4, 5]`.
         * @param num Número del que se quiere obtener el arreglo de enteros con sus cifras en él.
         * @return Devuelve arreglo de enteros que contiene en cada índice una cifra correspondiente a las de [num].
         */
        fun getArray(num: Long): IntArray {
            val resultado = IntArray(length(num))
            var resto = num
            for (indice in resultado.indices.reversed()) {
                resultado[indice] = (resto % 10).toInt()
                resto /= 10
            }
            return resultado
        }

        /**
         * Compara el número [numUsuario] con [numJuego] en busca de cifras que coincidan
         * y devuelve la cantidad de coincidencias encontradas.
         *
         * Ej: `aciertos(1234, 3214)` = 2, porque el "2" y el "4" coinciden.
         * @param numJuego El número con el cual se va a comparar las coincidencias.
         * @param numUsuario Número del que se quiere saber las coincidencias con el primer parámetro.
         * @return Devuelve la cantidad de cifras coincidentes que hay entre ambos parámetros.
         * @throws IllegalArgumentException Si los números no tienen la misma cantidad de cifras.
         */
        fun aciertos(numJuego: Long, numUsuario: Long): Int {
            val juego = getArray(numJuego)
            val usuario = getArray(numUsuario)
            validarMismaCantidadDeCifras(juego, usuario)
            return juego.indices.count { juego[it] == usuario[it] }
        }

        /**
         * Compara el número [numUsuario] con [numJuego] en busca de dígitos que coincidan,
         * pero que no sean la misma cifra, es decir que no ocupen la misma posición dentro del número y
         * devuelve la cantidad de coincidencias encontradas.
         *
         * Ej: `regulares(1234, 3214)` = 2, ya que 1 y 3 son dígitos de ambos números, pero no se
         * encuentran en la misma posición, como el 2 y el 4.
         * @param numJuego El número con el cual se va a comparar las coincidencias.
         * @param numUsuario Número del que se quiere saber las coincidencias con el primer parámetro.
         * @return Devuelve la cantidad de dígitos coincidentes que hay entre ambos parámetros.
         * @throws IllegalArgumentException Si los números no tienen la misma cantidad de cifras.
         */
        fun regulares(numJuego: Long, numUsuario: Long): Int {
            val juego = getArray(numJuego)
            val usuario = getArray(numUsuario)
            validarMismaCantidadDeCifras(juego, usuario)
            var contador = 0
            for (i in juego.indices) {
                for (j in usuario.indices) {
                    if (juego[i] == usuario[j] && i != j) {
                        contador++
                    }
                }
            }
            return contador
        }

        private fun validarMismaCantidadDeCifras(juego: IntArray, usuario: IntArray) {
            require(juego.size == usuario.size) { "Los números deben tener la misma cantidad de cifras" }
        }
    }
}
