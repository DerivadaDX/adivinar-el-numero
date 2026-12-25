package derivadadx.adivinarelnumero

import android.content.Context
import android.view.Gravity
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast

internal object Resultado {

    fun errorMsg(appContext: Context, msg: String) {
        val notificacion = Toast.makeText(appContext, msg, Toast.LENGTH_SHORT)
        notificacion.setGravity(Gravity.CENTER, 0, 0)
        notificacion.show()
    }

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
        numeroGanador: Long,
        strInput: String,
        input: Long,
        cantIntentos: Int
    ) {
        numeros.text = agregarAlInicio(numeros.text.toString(), strInput)
        aciertos.text = agregarAlInicio(aciertos.text.toString(), Numero.aciertos(numeroGanador, input).toString())
        regulares.text = agregarAlInicio(regulares.text.toString(), Numero.regulares(numeroGanador, input).toString())
        setIntentos(intentos, cantIntentos)
    }

    fun ganar(numInput: EditText, hint: String) {
        numInput.setText("")
        numInput.isEnabled = false
        numInput.hint = hint
    }

    fun menuGanar(intentosFinal: TextView, numeroFinal: TextView, cantIntentos: Int, numero: Long) {
        setIntentos(intentosFinal, cantIntentos)
        numeroFinal.text = numero.toString()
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
