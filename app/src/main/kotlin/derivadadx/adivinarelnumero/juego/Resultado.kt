package derivadadx.adivinarelnumero.juego

import android.widget.EditText
import android.widget.TextView
import derivadadx.adivinarelnumero.R

internal object Resultado {

    private fun agregarAlInicio(actual: String, agregar: String) = "$agregar\n$actual"

    private fun intentos(cantidad: Int) = "Intentos: $cantidad"

    private fun setIntentos(textView: TextView, cantIntentos: Int) {
        textView.text = intentos(cantIntentos)
    }

    fun actualizarResultados(
        numeros: TextView,
        aciertos: TextView,
        regulares: TextView,
        intentos: TextView,
        propuesta: Numero,
        pista: Pista,
        cantIntentos: Int
    ) {
        numeros.text = agregarAlInicio(numeros.text.toString(), propuesta.cifras)
        aciertos.text = agregarAlInicio(aciertos.text.toString(), pista.aciertos.toString())
        regulares.text = agregarAlInicio(regulares.text.toString(), pista.regulares.toString())
        setIntentos(intentos, cantIntentos)
    }

    fun ganar(numInput: EditText, hint: String) {
        numInput.isEnabled = false
        numInput.hint = hint
    }

    fun menuGanar(intentosFinal: TextView, numeroFinal: TextView, cantIntentos: Int, numero: Numero) {
        setIntentos(intentosFinal, cantIntentos)
        numeroFinal.text = numero.cifras
    }

    fun limpiarResultados(
        numInput: EditText,
        numeros: TextView,
        aciertos: TextView,
        regulares: TextView,
        intentos: TextView
    ) {
        numInput.setHint(R.string.numInput)
        numInput.isEnabled = true
        numInput.setText("")
        numeros.text = ""
        aciertos.text = ""
        regulares.text = ""
        setIntentos(intentos, 0)
    }
}
