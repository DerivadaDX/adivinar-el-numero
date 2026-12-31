package derivadadx.adivinarelnumero.inicio

import android.content.ActivityNotFoundException
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.net.toUri
import derivadadx.adivinarelnumero.BordesDePantalla
import derivadadx.adivinarelnumero.Mensajes
import derivadadx.adivinarelnumero.R
import derivadadx.adivinarelnumero.instrucciones.Instrucciones
import derivadadx.adivinarelnumero.juego.Juego

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val pantalla: View = findViewById(R.id.main)
        val botonJugar: Button = findViewById(R.id.jugar)
        val botonInstrucciones: Button = findViewById(R.id.instrucciones)
        val botonSalir: Button = findViewById(R.id.salir)
        val enlacePrivacidad: TextView = findViewById(R.id.politica_de_privacidad)

        BordesDePantalla.ajustar(this, pantalla)
        botonJugar.setOnClickListener { abrirJuego() }
        botonInstrucciones.setOnClickListener { abrirInstrucciones() }
        botonSalir.setOnClickListener { salir() }
        enlacePrivacidad.setOnClickListener { abrirPoliticaDePrivacidad() }
    }

    private fun abrirJuego() {
        val intent = Intent(this, Juego::class.java)
        startActivity(intent)
    }

    private fun abrirInstrucciones() {
        val intent = Intent(this, Instrucciones::class.java)
        startActivity(intent)
    }

    private fun salir() {
        finish()

        val intent = Intent(Intent.ACTION_MAIN)
        intent.addCategory(Intent.CATEGORY_HOME)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
        startActivity(intent)
    }

    private fun abrirPoliticaDePrivacidad() {
        val direccion: String = getString(R.string.url_politica_de_privacidad)
        val url = direccion.toUri()
        val intent = Intent(Intent.ACTION_VIEW, url)

        try {
            startActivity(intent)
        } catch (_: ActivityNotFoundException) {
            val noSePudoAbrir: String = getString(R.string.error_politica_de_privacidad)
            Mensajes.errorMsg(applicationContext, noSePudoAbrir)
        }
    }
}
