package derivadadx.adivinarelnumero.juego

import android.widget.TextView

internal class TablaResultados(
    private val numeros: TextView,
    private val aciertos: TextView,
    private val regulares: TextView
) {

    fun agregar(propuesta: Numero, pista: Pista) {
        val aciertosDePista = pista.aciertos.toString()
        val regularesDePista = pista.regulares.toString()

        agregarAlInicio(numeros, propuesta.cifras)
        agregarAlInicio(aciertos, aciertosDePista)
        agregarAlInicio(regulares, regularesDePista)
    }

    fun limpiar() {
        numeros.text = ""
        aciertos.text = ""
        regulares.text = ""
    }

    private fun agregarAlInicio(columna: TextView, valor: String) {
        val filasAnteriores = columna.text.toString()
        val filas = "$valor\n$filasAnteriores"
        columna.text = filas
    }
}
