package derivadadx.adivinarelnumero;

import android.graphics.Color;
import android.view.View;

import androidx.activity.ComponentActivity;
import androidx.activity.EdgeToEdge;
import androidx.activity.SystemBarStyle;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

class BordesDePantalla {

    // Fondo de la barra de navegación en versiones de Android que no permiten íconos oscuros.
    private static final int FONDO_OSCURO = Color.argb(0x80, 0x1b, 0x1b, 0x1b);

    /**
     * Extiende el fondo de la pantalla hasta los bordes y agrega márgenes para que las barras del sistema
     * y el teclado no tapen el contenido.
     */
    static void ajustar(ComponentActivity activity, View raiz) {
        SystemBarStyle estilo = SystemBarStyle.light(Color.TRANSPARENT, FONDO_OSCURO);
        EdgeToEdge.enable(activity, estilo, estilo);

        int izquierda = raiz.getPaddingLeft();
        int arriba = raiz.getPaddingTop();
        int derecha = raiz.getPaddingRight();
        int abajo = raiz.getPaddingBottom();

        ViewCompat.setOnApplyWindowInsetsListener(raiz, (view, windowInsets) -> {
            Insets bordes = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars()
                    | WindowInsetsCompat.Type.displayCutout()
                    | WindowInsetsCompat.Type.ime());
            view.setPadding(izquierda + bordes.left, arriba + bordes.top, derecha + bordes.right, abajo + bordes.bottom);
            return WindowInsetsCompat.CONSUMED;
        });
    }
}
