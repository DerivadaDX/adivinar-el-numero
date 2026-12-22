package derivadadx.juegodelnumero;

import android.content.Context;
import android.view.Gravity;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

/**
 * @author Iván F. (DerivadaDX)
 */

class Resultado {

    static void errorMsg(Context appContext, String msg) {
        Toast notificacion = Toast.makeText(appContext, msg, Toast.LENGTH_SHORT);
        notificacion.setGravity(Gravity.CENTER, 0, 0);
        notificacion.show();
    }

    private static String agregarAlInicio(String actual, String agregar) {
        return agregar + "\n" + actual;
    }


    private static String intentos(int cantidad) {
        return "Intentos: " + cantidad;
    }

    private static void setIntentos(TextView textView, int cantIntentos) {
        textView.setText(intentos(cantIntentos));
    }

    static void actualizarResultados(TextView numeros, TextView aciertos, TextView regulares, TextView intentos, long numeroGanador, String StrInput, long input, int cantIntentos) {
        numeros.setText(agregarAlInicio(numeros.getText().toString(), StrInput));
        aciertos.setText(agregarAlInicio(aciertos.getText().toString(), Numero.aciertos(numeroGanador, input) + ""));
        regulares.setText(agregarAlInicio(regulares.getText().toString(), Numero.regulares(numeroGanador, input) + ""));
        setIntentos(intentos,cantIntentos);
    }

    static void ganar(EditText numInput, String hint) {
        numInput.setText("");
        numInput.setEnabled(false);
        numInput.setHint(hint);
    }

    static void menuGanar(TextView intentosFinal, TextView numeroFinal, int cantIntentos, long numero) {
        setIntentos(intentosFinal, cantIntentos);
        String numStr = (int) numero + "";
        numeroFinal.setText(numStr);
    }

    static void limpiarResultados(EditText numInput, TextView numeros, TextView aciertos, TextView regulares, TextView intentos) {
        numInput.setHint(R.string.numInput);
        numInput.setEnabled(true);
        numInput.setText("");
        numeros.setText("");
        aciertos.setText("");
        regulares.setText("");
        setIntentos(intentos, 0);
    }

}
