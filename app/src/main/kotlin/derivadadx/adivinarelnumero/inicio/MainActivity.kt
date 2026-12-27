package derivadadx.adivinarelnumero.inicio

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.MotionEvent
import android.view.View
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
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

        jugar.setOnTouchListener { _, event ->
            if (event.action == MotionEvent.ACTION_DOWN) {
                jugar.background = ContextCompat.getDrawable(applicationContext, R.drawable.boton_verde_apretado)
                jugar.setPadding(10, 10, 0, 0)
            } else if (event.action == MotionEvent.ACTION_UP) {
                jugar.background = ContextCompat.getDrawable(applicationContext, R.drawable.boton_verde_normal)
            }
            false
        }

        jugar.setOnClickListener {
            startActivity(Intent(applicationContext, Juego::class.java))
        }

        instrucciones.setOnTouchListener { _, event ->
            if (event.action == MotionEvent.ACTION_DOWN) {
                instrucciones.background = ContextCompat.getDrawable(applicationContext, R.drawable.boton_azul_apretado)
                instrucciones.setPadding(10, 10, 0, 0)
            } else if (event.action == MotionEvent.ACTION_UP) {
                instrucciones.background = ContextCompat.getDrawable(applicationContext, R.drawable.boton_azul_normal)
            }
            false
        }

        instrucciones.setOnClickListener {
            startActivity(Intent(applicationContext, Instrucciones::class.java))
        }

        salir.setOnTouchListener { _, event ->
            if (event.action == MotionEvent.ACTION_DOWN) {
                salir.background = ContextCompat.getDrawable(applicationContext, R.drawable.boton_rojo_apretado)
                salir.setPadding(10, 10, 0, 0)
            } else if (event.action == MotionEvent.ACTION_UP) {
                salir.background = ContextCompat.getDrawable(applicationContext, R.drawable.boton_rojo_normal)
            }
            false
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
