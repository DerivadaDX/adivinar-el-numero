package derivadadx.adivinarelnumero.ui

import android.content.Context
import android.view.Gravity
import android.widget.Toast
import androidx.annotation.StringRes

internal object Mensajes {

    fun mostrarError(contexto: Context, @StringRes mensaje: Int) {
        val notificacion: Toast = Toast.makeText(contexto, mensaje, Toast.LENGTH_SHORT)
        notificacion.setGravity(Gravity.CENTER, 0, 0)
        notificacion.show()
    }
}
