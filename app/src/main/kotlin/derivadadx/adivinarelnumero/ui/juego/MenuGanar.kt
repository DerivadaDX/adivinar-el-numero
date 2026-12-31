package derivadadx.adivinarelnumero.ui.juego

import android.animation.ObjectAnimator
import android.view.View
import android.widget.Button
import android.widget.RelativeLayout
import android.widget.TextView
import androidx.core.view.isVisible
import androidx.core.view.updateLayoutParams
import derivadadx.adivinarelnumero.R
import derivadadx.adivinarelnumero.model.Numero

internal class MenuGanar(
    private val pantalla: View,
    private val alCerrar: () -> Unit,
    private val alVolverAJugar: () -> Unit
) {

    private val menu: View = pantalla.findViewById(R.id.menu_ganar)
    private val numero: TextView = pantalla.findViewById(R.id.numero_final)
    private val intentos: TextView = pantalla.findViewById(R.id.intentos_final)
    private val cerrar: Button = pantalla.findViewById(R.id.boton_cerrar_menu_ganar)
    private val volverAJugar: Button = pantalla.findViewById(R.id.boton_volver_a_jugar)

    val estaAbierto get() = menu.isVisible

    private val anchoMenu get() = 3 * pantalla.width / 4
    private val altoMenu get() = anchoMenu / 2
    private val ladoCerrar get() = anchoMenu / 8
    private val anchoVolverAJugar get() = anchoMenu / 2
    private val altoVolverAJugar get() = anchoVolverAJugar / 2

    init {
        cerrar.setOnClickListener {
            ocultar()
            alCerrar()
        }

        volverAJugar.setOnClickListener {
            ocultar()
            alVolverAJugar()
        }
    }

    fun mostrar(numeroGanador: Numero, textoIntentos: String) {
        numero.text = numeroGanador.cifras
        intentos.text = textoIntentos

        ajustarTamaños()
        cambiarVisibilidad(View.VISIBLE)
        deslizarAlCentro()
    }

    private fun ocultar() {
        cambiarVisibilidad(View.GONE)
    }

    private fun cambiarVisibilidad(visibilidad: Int) {
        menu.visibility = visibilidad
        cerrar.visibility = visibilidad
        volverAJugar.visibility = visibilidad
    }

    private fun ajustarTamaños() {
        menu.updateLayoutParams {
            width = anchoMenu
            height = altoMenu
        }
        numero.updateLayoutParams<RelativeLayout.LayoutParams> {
            width = 3 * anchoMenu / 4
            topMargin = altoMenu / 8
        }
        intentos.updateLayoutParams {
            width = anchoMenu / 2
            height = anchoMenu / 4
        }
        cerrar.updateLayoutParams<RelativeLayout.LayoutParams> {
            width = ladoCerrar
            height = ladoCerrar
            leftMargin = anchoMenu - ladoCerrar / 2
        }
        volverAJugar.updateLayoutParams {
            width = anchoVolverAJugar
            height = altoVolverAJugar
        }
    }

    private fun deslizarAlCentro() {
        deslizar(menu, desde = 0)
        deslizar(cerrar, desde = -ladoCerrar / 2)
        deslizar(volverAJugar, desde = altoMenu - altoVolverAJugar / 4)
    }

    private fun deslizar(vista: View, desde: Int) {
        val distanciaAlCentro = pantalla.height / 2 - altoMenu / 2
        val inicio = desde.toFloat()
        val fin = inicio + distanciaAlCentro

        val animacion: ObjectAnimator = ObjectAnimator.ofFloat(vista, View.Y, inicio, fin)
        animacion.duration = DURACION
        animacion.start()
    }

    private companion object {
        const val DURACION = 500L
    }
}
