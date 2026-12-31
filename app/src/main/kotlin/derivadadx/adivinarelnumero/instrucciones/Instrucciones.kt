package derivadadx.adivinarelnumero.instrucciones

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import derivadadx.adivinarelnumero.BordesDePantalla
import derivadadx.adivinarelnumero.R

class Instrucciones : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_instrucciones)

        val pantalla: View = findViewById(R.id.pantalla_instrucciones)
        BordesDePantalla.ajustar(this, pantalla)
    }
}
