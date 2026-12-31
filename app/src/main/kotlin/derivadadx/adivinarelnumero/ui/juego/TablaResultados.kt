package derivadadx.adivinarelnumero.ui.juego

import android.widget.TextView
import derivadadx.adivinarelnumero.model.Numero
import derivadadx.adivinarelnumero.model.Pista

internal class TablaResultados(
    private val numeros: TextView,
    private val aciertos: TextView,
    private val regulares: TextView
) {

    fun agregar(numeroPropuesto: Numero, pista: Pista) {
        val aciertosDePista = pista.aciertos.toString()
        val regularesDePista = pista.regulares.toString()

        agregarAlInicio(numeros, numeroPropuesto.cifras)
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
