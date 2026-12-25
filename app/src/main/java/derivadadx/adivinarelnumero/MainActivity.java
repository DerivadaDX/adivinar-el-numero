package derivadadx.adivinarelnumero;

import android.annotation.SuppressLint;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import androidx.core.content.ContextCompat;
import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;

import static derivadadx.adivinarelnumero.R.drawable.boton_azul_apretado;
import static derivadadx.adivinarelnumero.R.drawable.boton_azul_normal;
import static derivadadx.adivinarelnumero.R.drawable.boton_rojo_apretado;
import static derivadadx.adivinarelnumero.R.drawable.boton_rojo_normal;
import static derivadadx.adivinarelnumero.R.drawable.boton_verde_apretado;
import static derivadadx.adivinarelnumero.R.drawable.boton_verde_normal;

public class MainActivity extends AppCompatActivity {

    Button jugar;
    Button instrucciones;
    Button salir;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        BordesDePantalla.ajustar(this, findViewById(R.id.main));

        jugar = (Button) findViewById(R.id.jugar);
        instrucciones = (Button) findViewById(R.id.instrucciones);
        salir = (Button) findViewById(R.id.salir);

        jugar.setOnTouchListener(new View.OnTouchListener() {
            @SuppressLint("NewApi")
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                if(event.getAction() == MotionEvent.ACTION_DOWN) {
                    jugar.setBackground(ContextCompat.getDrawable(getApplicationContext(),boton_verde_apretado));
                    jugar.setPadding(10, 10, 0, 0);
                }
                else if(event.getAction() == MotionEvent.ACTION_UP) {
                    jugar.setBackground(ContextCompat.getDrawable(getApplicationContext(), boton_verde_normal));
                }
                return false;
            }
        });


        jugar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent juego = new Intent(getApplicationContext(), Juego.class);
                startActivity(juego);
            }
        });

        instrucciones.setOnTouchListener(new View.OnTouchListener() {
            @SuppressLint("NewApi")
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                if(event.getAction() == MotionEvent.ACTION_DOWN) {
                    instrucciones.setBackground(ContextCompat.getDrawable(getApplicationContext(), boton_azul_apretado));
                    instrucciones.setPadding(10, 10, 0, 0);
                }
                else if(event.getAction() == MotionEvent.ACTION_UP) {
                    instrucciones.setBackground(ContextCompat.getDrawable(getApplicationContext(), boton_azul_normal));
                }
                return false;
            }
        });

        instrucciones.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent instrucciones = new Intent(getApplicationContext(), Instrucciones.class);
                startActivity(instrucciones);
            }
        });

        salir.setOnTouchListener(new View.OnTouchListener() {
            @SuppressLint("NewApi")
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                if(event.getAction() == MotionEvent.ACTION_DOWN) {
                    salir.setBackground(ContextCompat.getDrawable(getApplicationContext(), boton_rojo_apretado));
                    salir.setPadding(10, 10, 0, 0);
                }
                else if(event.getAction() == MotionEvent.ACTION_UP) {
                    salir.setBackground(ContextCompat.getDrawable(getApplicationContext(), boton_rojo_normal));
                }
                return false;
            }
        });

        salir.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
                Intent intent = new Intent(Intent.ACTION_MAIN);
                intent.addCategory(Intent.CATEGORY_HOME);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(intent);
            }
        });

        findViewById(R.id.politica_de_privacidad).setOnClickListener(v -> abrirPoliticaDePrivacidad());
    }

    private void abrirPoliticaDePrivacidad() {
        Uri url = Uri.parse(getString(R.string.url_politica_de_privacidad));
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, url));
        } catch (ActivityNotFoundException e) {
            Resultado.errorMsg(getApplicationContext(), getString(R.string.error_politica_de_privacidad));
        }
    }
}