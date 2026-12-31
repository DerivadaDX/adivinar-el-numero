package derivadadx.adivinarelnumero.ui

import android.graphics.Color
import android.view.View
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.core.graphics.Insets
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

internal object BordesDePantalla {

    // Fondo de la barra de navegación en versiones de Android que no permiten íconos oscuros.
    private val FONDO_OSCURO = Color.argb(0x80, 0x1b, 0x1b, 0x1b)

    /**
     * Extiende el fondo de la pantalla hasta los bordes y agrega márgenes para que las barras del sistema
     * y el teclado no tapen el contenido.
     */
    fun ajustar(activity: ComponentActivity, pantalla: View) {
        val estilo: SystemBarStyle = SystemBarStyle.light(Color.TRANSPARENT, FONDO_OSCURO)
        activity.enableEdgeToEdge(estilo, estilo)

        val izquierda = pantalla.paddingLeft
        val arriba = pantalla.paddingTop
        val derecha = pantalla.paddingRight
        val abajo = pantalla.paddingBottom
        val barrasMuescaYTeclado: Int =
            WindowInsetsCompat.Type.systemBars() or
                WindowInsetsCompat.Type.displayCutout() or
                WindowInsetsCompat.Type.ime()

        ViewCompat.setOnApplyWindowInsetsListener(pantalla) { _, espacios ->
            val bordes: Insets = espacios.getInsets(barrasMuescaYTeclado)
            pantalla.setPadding(
                izquierda + bordes.left,
                arriba + bordes.top,
                derecha + bordes.right,
                abajo + bordes.bottom
            )
            WindowInsetsCompat.CONSUMED
        }
    }
}
