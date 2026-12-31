package derivadadx.adivinarelnumero.ui.juego

import android.content.Context
import android.content.Intent
import derivadadx.adivinarelnumero.model.Numero

internal fun Juego.Companion.crearIntent(contexto: Context, numeroGanador: Numero): Intent {
    val intent = Intent(contexto, Juego::class.java)
    intent.putExtra(NUMERO_GANADOR, numeroGanador.cifras)
    return intent
}
