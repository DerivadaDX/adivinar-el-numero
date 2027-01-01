package derivadadx.adivinarelnumero.data

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit
import derivadadx.adivinarelnumero.model.Numero
import derivadadx.adivinarelnumero.model.Partida

internal class PartidaGuardada(contexto: Context) {

    private val preferencias: SharedPreferences = contexto.getSharedPreferences(ARCHIVO, Context.MODE_PRIVATE)

    fun guardar(partida: Partida) {
        val cifrasPropuestas: String = partida.jugadas.joinToString(SEPARADOR) { it.numeroPropuesto.cifras }

        preferencias.edit {
            putString(NUMERO_GANADOR, partida.numeroGanador.cifras)
            putString(NUMEROS_PROPUESTOS, cifrasPropuestas)
        }
    }

    fun borrar() {
        preferencias.edit { clear() }
    }

    fun leer(): Partida? {
        val cifrasGanadoras: String? = preferencias.getString(NUMERO_GANADOR, null)
        val noHayPartidaGuardada = cifrasGanadoras == null
        if (noHayPartidaGuardada) {
            return null
        }

        val cifrasPropuestas: String = preferencias.getString(NUMEROS_PROPUESTOS, null).orEmpty()
        val numeroGanador = Numero.desde(cifrasGanadoras)
        val numerosPropuestos: List<Numero> = cifrasPropuestas
            .split(SEPARADOR)
            .filter { it.isNotEmpty() }
            .map { Numero.desde(it) }

        val partida = Partida.reanudar(numeroGanador, numerosPropuestos)
        return partida
    }

    private companion object {
        const val ARCHIVO = "partida_guardada"
        const val NUMERO_GANADOR = "numero_ganador"
        const val NUMEROS_PROPUESTOS = "numeros_propuestos"
        const val SEPARADOR = ","
    }
}
