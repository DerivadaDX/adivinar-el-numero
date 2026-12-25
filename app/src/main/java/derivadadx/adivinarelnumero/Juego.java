package derivadadx.adivinarelnumero;

import android.animation.ObjectAnimator;
import android.annotation.SuppressLint;
import android.content.Context;
import androidx.core.content.ContextCompat;
import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.text.InputFilter;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RelativeLayout;
import android.widget.TextView;

import static derivadadx.adivinarelnumero.R.drawable.boton_negro_apretado;
import static derivadadx.adivinarelnumero.R.drawable.boton_negro_normal;
import static derivadadx.adivinarelnumero.R.drawable.boton_verde_apretado;
import static derivadadx.adivinarelnumero.R.drawable.boton_verde_normal;
import static derivadadx.adivinarelnumero.R.drawable.boton_rojo_apretado;
import static derivadadx.adivinarelnumero.R.drawable.boton_rojo_normal;

public class Juego extends AppCompatActivity {

    // EditText
    private EditText numInput;

    // TextView
    private TextView intentos;
    private TextView numeros;
    private TextView aciertos;
    private TextView regulares;
    private TextView intentosFinal;
    private TextView numeroFinal;

    // RelativeLayout
    private RelativeLayout juego;
    private RelativeLayout menuGanar;

    // Button
    private Button mostrarReiniciar;
    private Button reiniciar;
    private Button cerrarMenu;
    private Button volverAJugar;

    // Varios
    private Numero numero;
    private int cifras;
    private long numeroGanador;
    private int cantIntentos;
    private boolean gano;
    private InputMethodManager teclado;

    // Animación
    private ObjectAnimator menuTranslate;
    private ObjectAnimator cerrarMenuTranslate;
    private ObjectAnimator volverAJugarTranslate;
    private final int DURACION = 500;
    private int rootLayoutHeight;
    private int menuGanarHeight;
    private int cerrarMenuHeight;
    private int volverAJugarHeight;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_juego);
        BordesDePantalla.ajustar(this, findViewById(R.id.juego));

        numInput = (EditText) findViewById(R.id.numInput);
        intentos = (TextView) findViewById(R.id.intentos);
        numeros = (TextView) findViewById(R.id.numeros);
        aciertos = (TextView) findViewById(R.id.aciertos);
        regulares = (TextView) findViewById(R.id.regulares);
        intentosFinal = (TextView) findViewById(R.id.intentos_final);
        numeroFinal = (TextView) findViewById(R.id.numero_final);

        juego = (RelativeLayout) findViewById(R.id.juego);
        menuGanar = (RelativeLayout) findViewById(R.id.menu_ganar);

        mostrarReiniciar = (Button) findViewById(R.id.menu_juego);
        reiniciar = (Button) findViewById(R.id.reiniciar);
        cerrarMenu = (Button) findViewById(R.id.cerrar_menu_ganar);
        volverAJugar = (Button) findViewById(R.id.volver_a_jugar);

        teclado = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);

        final String NUMERO_INVALIDO = getString(R.string.numero_invalido);
        final String DEBE_INGRESAR_UN_NUMERO = getString(R.string.ingresar_numero);
        final String GANAR_STR = getString(R.string.ganar);

        cantIntentos = 0;
        gano = false;
        cifras = 4;
        numero = new Numero(cifras);
        numero.generar();
        numeroGanador = numero.getNumero();
        numInput.setFilters(new InputFilter[] {new InputFilter.LengthFilter(cifras)});
        numInput.requestFocus();

        // Ingresar números
        numInput.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView v, int actionId, KeyEvent event) {
                boolean handled = false;
                if (actionId == EditorInfo.IME_ACTION_DONE) {
                    Context appContext = getApplicationContext();
                    try {
                        String StrInput = numInput.getText().toString();
                        long input = Integer.valueOf(StrInput);
                        gano = (input == numeroGanador);
                        if(!gano) {
                            if (!Numero.esValido(input, cifras)) {
                                Resultado.errorMsg(appContext, NUMERO_INVALIDO);
                            } else {
                                cantIntentos++;
                                numInput.setText("");
                                Resultado.actualizarResultados(numeros, aciertos, regulares, intentos, numeroGanador, StrInput, input, cantIntentos);
                            }
                        } else {
                            cantIntentos++;
                            Resultado.actualizarResultados(numeros, aciertos, regulares, intentos, numeroGanador, StrInput, input, cantIntentos);
                            Resultado.ganar(numInput, GANAR_STR);
                            Resultado.menuGanar(intentosFinal, numeroFinal, cantIntentos, numeroGanador);
                            toogleMenu();
                            menuTranslate = ObjectAnimator.ofFloat(menuGanar, View.Y, 0, rootLayoutHeight/2 - menuGanarHeight/2);
                            cerrarMenuTranslate = ObjectAnimator.ofFloat(cerrarMenu, View.Y, -cerrarMenuHeight/2, rootLayoutHeight/2 - menuGanarHeight/2 - cerrarMenuHeight/2);
                            volverAJugarTranslate = ObjectAnimator.ofFloat(volverAJugar, View.Y, menuGanarHeight - volverAJugarHeight/4, rootLayoutHeight/2 + 3*volverAJugarHeight/4);
                            menuTranslate.setDuration(DURACION);
                            cerrarMenuTranslate.setDuration(DURACION);
                            volverAJugarTranslate.setDuration(DURACION);
                            menuTranslate.start();
                            cerrarMenuTranslate.start();
                            volverAJugarTranslate.start();
                        }
                    } catch(Exception e) {
                        Resultado.errorMsg(appContext, DEBE_INGRESAR_UN_NUMERO);
                    }
                    handled = true;
                }
                return handled;
            }
        });


        // Animación de botón
        mostrarReiniciar.setOnTouchListener(new View.OnTouchListener() {
            @SuppressLint("NewApi")
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                if(event.getAction() == MotionEvent.ACTION_DOWN) {
                    mostrarReiniciar.setBackground(ContextCompat.getDrawable(getApplicationContext(), boton_negro_apretado));
                    mostrarReiniciar.setPadding(10, 10, 0, 0);
                }
                else if(event.getAction() == MotionEvent.ACTION_UP) {
                    mostrarReiniciar.setBackground(ContextCompat.getDrawable(getApplicationContext(), boton_negro_normal));
                }
                return false;
            }
        });

        reiniciar.setOnTouchListener(new View.OnTouchListener() {
            @SuppressLint("NewApi")
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                if(event.getAction() == MotionEvent.ACTION_DOWN) {
                    reiniciar.setBackground(ContextCompat.getDrawable(getApplicationContext(), boton_rojo_apretado));
                    reiniciar.setPadding(10, 10, 0, 0);
                }
                else if(event.getAction() == MotionEvent.ACTION_UP) {
                    reiniciar.setBackground(ContextCompat.getDrawable(getApplicationContext(), boton_rojo_normal));
                }
                return false;
            }
        });

        cerrarMenu.setOnTouchListener(new View.OnTouchListener() {
            @SuppressLint("NewApi")
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                if(event.getAction() == MotionEvent.ACTION_DOWN) {
                    cerrarMenu.setBackground(ContextCompat.getDrawable(getApplicationContext(), boton_rojo_apretado));
                    cerrarMenu.setPadding(10, 10, 0, 0);
                }
                else if(event.getAction() == MotionEvent.ACTION_UP) {
                    cerrarMenu.setBackground(ContextCompat.getDrawable(getApplicationContext(), boton_rojo_normal));
                }
                return false;
            }
        });

        volverAJugar.setOnTouchListener(new View.OnTouchListener() {
            @SuppressLint("NewApi")
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                if(event.getAction() == MotionEvent.ACTION_DOWN) {
                    volverAJugar.setBackground(ContextCompat.getDrawable(getApplicationContext(), boton_verde_apretado));
                    volverAJugar.setPadding(10, 10, 0, 0);
                }
                else if(event.getAction() == MotionEvent.ACTION_UP) {
                    volverAJugar.setBackground(ContextCompat.getDrawable(getApplicationContext(), boton_verde_normal));
                }
                return false;
            }
        });

        // Acciones de botones
        mostrarReiniciar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                toogleVisibility(reiniciar);
            }
        });

        reiniciar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                reiniciar();
            }
        });

        cerrarMenu.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                toogleMenu();
                ocultarTeclado();
                numInput.setEnabled(false);
            }
        });

        volverAJugar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                toogleMenu();
                reiniciar();
            }
        });
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);

        rootLayoutHeight = juego.getHeight();

        // Parámetros Layout
        RelativeLayout.LayoutParams mostrarReiniciarLayoutParams = (RelativeLayout.LayoutParams) mostrarReiniciar.getLayoutParams();
        RelativeLayout.LayoutParams menuLayoutParams = (RelativeLayout.LayoutParams) menuGanar.getLayoutParams();
        RelativeLayout.LayoutParams numeroFinalLayoutParams = (RelativeLayout.LayoutParams) numeroFinal.getLayoutParams();
        RelativeLayout.LayoutParams intentosFinalLayoutParams = (RelativeLayout.LayoutParams) intentosFinal.getLayoutParams();
        RelativeLayout.LayoutParams volverAJugarLayoutParams = (RelativeLayout.LayoutParams) volverAJugar.getLayoutParams();
        RelativeLayout.LayoutParams reiniciarLayoutParams = (RelativeLayout.LayoutParams) reiniciar.getLayoutParams();
        RelativeLayout.LayoutParams cerrarMenuLayoutParams = (RelativeLayout.LayoutParams) cerrarMenu.getLayoutParams();

        // Dimensiones del boton que muestra reinicar.
        mostrarReiniciarLayoutParams.width = mostrarReiniciar.getHeight();

        // Dimensiones del menú ganar.
        int menuWidth = 3*juego.getWidth()/4;
        menuGanarHeight = menuWidth/2;
        menuLayoutParams.width = menuWidth;
        menuLayoutParams.height = menuGanarHeight;

        // Dimensiones del numero final.
        numeroFinalLayoutParams.width = 3*menuWidth/4;
        numeroFinalLayoutParams.topMargin = menuGanarHeight/8;

        // Dimensiones de intentos final.
        int intentosFinalWidth = menuWidth/2;
        intentosFinalLayoutParams.width = intentosFinalWidth;
        intentosFinalLayoutParams.height = intentosFinalWidth/2;

        // Dimensiones del botón volver a jugar.
        int volverAJugarWidth = menuWidth/2;
        volverAJugarHeight = volverAJugarWidth/2;
        volverAJugarLayoutParams.width = volverAJugarWidth;
        volverAJugarLayoutParams.height = volverAJugarHeight;

        // Dimensiones del botón limpiarResultados (mismas dimensiones que el botón volver a jugar)
        reiniciarLayoutParams.width = volverAJugarWidth;
        reiniciarLayoutParams.height = volverAJugarWidth/2;

        // Dimensiones del botón cerrar menú.
        int cerrarMenuWidth = menuWidth/8;
        cerrarMenuHeight = cerrarMenuWidth;
        cerrarMenuLayoutParams.width = cerrarMenuWidth;
        cerrarMenuLayoutParams.height = cerrarMenuHeight;
        cerrarMenuLayoutParams.leftMargin = menuWidth - cerrarMenuWidth/2;

        // Seteos de parámetros.
        mostrarReiniciar.setLayoutParams(mostrarReiniciarLayoutParams);
        menuGanar.setLayoutParams(menuLayoutParams);
        numeroFinal.setLayoutParams(numeroFinalLayoutParams);
        intentosFinal.setLayoutParams(intentosFinalLayoutParams);
        volverAJugar.setLayoutParams(volverAJugarLayoutParams);
        reiniciar.setLayoutParams(reiniciarLayoutParams);
        cerrarMenu.setLayoutParams(cerrarMenuLayoutParams);

        // Actualización de vistas.
        mostrarReiniciar.requestLayout();
        menuGanar.requestLayout();
        numeroFinal.requestLayout();
        intentosFinal.requestLayout();
        volverAJugar.requestLayout();
        reiniciar.requestLayout();
        cerrarMenu.requestLayout();
    }

    private void mostrarTeclado() {
        numInput.requestFocus();
        teclado.showSoftInput(numInput, InputMethodManager.SHOW_IMPLICIT);
    }

    private void ocultarTeclado() {
        teclado.hideSoftInputFromWindow(numInput.getWindowToken(), 0);
    }

    private void toogleVisibility(View view) {
        if(view.getVisibility() == View.VISIBLE) {
            view.setVisibility(View.GONE);
            if(!gano) {
                numInput.setEnabled(true);
                mostrarTeclado();
            }
        } else {
            view.setVisibility(View.VISIBLE);
            numInput.setEnabled(false);
            ocultarTeclado();
        }
    }

    private void reiniciar() {
        gano = false;
        cantIntentos = 0;
        numero = new Numero(cifras);
        numero.generar();
        numeroGanador = numero.getNumero();
        Resultado.limpiarResultados(numInput, numeros, aciertos, regulares, intentos);
        mostrarTeclado();
        if(reiniciar.getVisibility() == View.VISIBLE) {
            reiniciar.setVisibility(View.GONE);
        }
    }

    private void toogleMenu() {
        toogleVisibility(menuGanar);
        toogleVisibility(volverAJugar);
        toogleVisibility(cerrarMenu);
        mostrarReiniciar.setEnabled(!mostrarReiniciar.isEnabled());
    }
}