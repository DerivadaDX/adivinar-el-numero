package derivadadx.adivinarelnumero.ui.inicio

import android.content.ActivityNotFoundException
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.net.toUri
import androidx.core.view.isVisible
import derivadadx.adivinarelnumero.BuildConfig
import derivadadx.adivinarelnumero.R
import derivadadx.adivinarelnumero.data.PartidaGuardada
import derivadadx.adivinarelnumero.model.Partida
import derivadadx.adivinarelnumero.ui.BordesDePantalla
import derivadadx.adivinarelnumero.ui.Mensajes
import derivadadx.adivinarelnumero.ui.instrucciones.Instrucciones
import derivadadx.adivinarelnumero.ui.juego.Juego

class MainActivity : AppCompatActivity() {

    private lateinit var botonContinuar: Button
    private lateinit var partidaGuardada: PartidaGuardada

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val pantalla: View = findViewById(R.id.pantalla_inicio)
        val botonNuevaPartida: Button = findViewById(R.id.boton_nueva_partida)
        val botonInstrucciones: Button = findViewById(R.id.boton_instrucciones)
        val botonSalir: Button = findViewById(R.id.boton_salir)
        val enlacePrivacidad: TextView = findViewById(R.id.enlace_privacidad)
        val version: TextView = findViewById(R.id.version)
        botonContinuar = findViewById(R.id.boton_continuar)
        partidaGuardada = PartidaGuardada(this)

        BordesDePantalla.ajustar(this, pantalla)
        botonContinuar.setOnClickListener { continuarPartida() }
        botonNuevaPartida.setOnClickListener { empezarPartidaNueva() }
        botonInstrucciones.setOnClickListener { abrirInstrucciones() }
        botonSalir.setOnClickListener { salir() }
        enlacePrivacidad.setOnClickListener { abrirPoliticaDePrivacidad() }
        version.text = getString(R.string.version, BuildConfig.VERSION_NAME)
    }

    override fun onStart() {
        super.onStart()

        val partidaAnterior: Partida? = partidaGuardada.leer()
        val hayPartidaAnterior = partidaAnterior != null
        botonContinuar.isVisible = hayPartidaAnterior
    }

    private fun continuarPartida() {
        val intent: Intent = Juego.crearIntentParaContinuar(this)
        startActivity(intent)
    }

    private fun empezarPartidaNueva() {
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
            Mensajes.mostrarError(applicationContext, R.string.error_politica_de_privacidad)
        }
    }
}
