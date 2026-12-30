package derivadadx.adivinarelnumero.inicio

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import derivadadx.adivinarelnumero.BordesDePantalla
import derivadadx.adivinarelnumero.Mensajes
import derivadadx.adivinarelnumero.R
import derivadadx.adivinarelnumero.instrucciones.Instrucciones
import derivadadx.adivinarelnumero.juego.Juego

class MainActivity : AppCompatActivity() {

    private lateinit var jugar: Button
    private lateinit var instrucciones: Button
    private lateinit var salir: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        BordesDePantalla.ajustar(this, findViewById<View>(R.id.main))

        jugar = findViewById(R.id.jugar)
        instrucciones = findViewById(R.id.instrucciones)
        salir = findViewById(R.id.salir)

        jugar.setOnClickListener {
            startActivity(Intent(applicationContext, Juego::class.java))
        }

        instrucciones.setOnClickListener {
            startActivity(Intent(applicationContext, Instrucciones::class.java))
        }

        salir.setOnClickListener {
            finish()
            val intent = Intent(Intent.ACTION_MAIN)
            intent.addCategory(Intent.CATEGORY_HOME)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
            startActivity(intent)
        }

        findViewById<View>(R.id.politica_de_privacidad).setOnClickListener { abrirPoliticaDePrivacidad() }
    }

    private fun abrirPoliticaDePrivacidad() {
        val url = Uri.parse(getString(R.string.url_politica_de_privacidad))
        try {
            startActivity(Intent(Intent.ACTION_VIEW, url))
        } catch (e: ActivityNotFoundException) {
            Mensajes.errorMsg(applicationContext, getString(R.string.error_politica_de_privacidad))
        }
    }
}
