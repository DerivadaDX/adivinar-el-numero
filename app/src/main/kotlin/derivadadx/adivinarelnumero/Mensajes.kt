package derivadadx.adivinarelnumero

import android.content.Context
import android.view.Gravity
import android.widget.Toast

internal object Mensajes {

    fun errorMsg(appContext: Context, msg: String) {
        val notificacion = Toast.makeText(appContext, msg, Toast.LENGTH_SHORT)
        notificacion.setGravity(Gravity.CENTER, 0, 0)
        notificacion.show()
    }
}
