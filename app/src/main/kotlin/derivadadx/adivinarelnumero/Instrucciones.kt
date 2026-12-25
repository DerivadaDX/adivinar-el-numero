package derivadadx.adivinarelnumero

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity

class Instrucciones : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_instrucciones)
        BordesDePantalla.ajustar(this, findViewById<View>(R.id.juego))
    }
}
