package derivadadx.adivinarelnumero;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.TextView;

import androidx.test.core.app.ActivityScenario;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.shadows.ShadowToast;

import java.util.ArrayList;
import java.util.List;

@RunWith(RobolectricTestRunner.class)
public class JuegoTest {

    private static final int CIFRAS = 4;
    private static final String NUMERO_INVALIDO = "El número ingresado no es un número válido";
    private static final String DEBE_INGRESAR_UN_NUMERO = "Debe ingresar un número";

    private ActivityScenario<Juego> escenario;
    private Juego pantalla;

    @Before
    public void abrirPantalla() {
        escenario = ActivityScenario.launch(Juego.class);
        escenario.onActivity(activity -> pantalla = activity);
    }

    @After
    public void cerrarPantalla() {
        escenario.close();
    }

    @Test
    public void abrir_PartidaNueva_EmpiezaSinIntentosNiResultados() {
        assertPartidaNueva();
    }

    @Test
    public void ingresarNumero_MasDeCuatroCifras_ConservaLasPrimerasCuatro() {
        campo().setText("12345");

        assertEquals("1234", texto(R.id.numInput));
    }

    @Test
    public void enviarNumero_Valido_SumaUnIntentoYVaciaElCampo() {
        proponerSinGanar("1234");

        assertEquals("Intentos: 1", texto(R.id.intentos));
        assertEquals("1234", ultimaFila(R.id.numeros));
        assertEquals("", texto(R.id.numInput));
        assertTrue(campo().isEnabled());
        assertNull(ShadowToast.getLatestToast());
    }

    @Test
    public void enviarNumero_VariosValidos_MuestraElUltimoArriba() {
        proponerSinGanar("1234", "5678");

        assertEquals("Intentos: 2", texto(R.id.intentos));
        assertEquals("5678\n1234\n", texto(R.id.numeros));
    }

    @Test
    public void enviarNumero_CifrasRepetidas_MuestraErrorYNoSumaIntento() {
        assertEnvioInvalido("1123", NUMERO_INVALIDO);
    }

    @Test
    public void enviarNumero_MenosCifras_MuestraErrorYNoSumaIntento() {
        assertEnvioInvalido("123", NUMERO_INVALIDO);
    }

    @Test
    public void enviarNumero_EmpiezaConCero_MuestraErrorYNoSumaIntento() {
        assertEnvioInvalido("0123", NUMERO_INVALIDO);
    }

    @Test
    public void enviarNumero_Vacio_MuestraErrorYNoSumaIntento() {
        assertEnvioInvalido("", DEBE_INGRESAR_UN_NUMERO);
    }

    @Test
    public void ganar_PartidaCompleta_MuestraElNumeroYLosIntentos() {
        Victoria victoria = ganar();

        assertTrue(seVe(R.id.menu_ganar));
        assertTrue(seVe(R.id.volver_a_jugar));
        assertTrue(seVe(R.id.cerrar_menu_ganar));
        assertEquals(victoria.numero, texto(R.id.numero_final));
        assertEquals("Intentos: " + victoria.intentos, texto(R.id.intentos_final));
        assertEquals("Intentos: " + victoria.intentos, texto(R.id.intentos));
        assertEquals(victoria.numero, ultimaFila(R.id.numeros));
        assertEquals("4", ultimaFila(R.id.aciertos));
        assertEquals("0", ultimaFila(R.id.regulares));
        assertNull(ShadowToast.getLatestToast());
    }

    @Test
    public void ganar_PartidaCompleta_NoPermiteSeguirJugando() {
        ganar();

        assertFalse(campo().isEnabled());
        assertEquals("", texto(R.id.numInput));
        assertEquals("¡Bien hecho!", campo().getHint().toString());
        assertFalse(vista(R.id.menu_juego).isEnabled());
    }

    @Test
    public void volverAJugar_DespuesDeGanar_EmpiezaOtraPartida() {
        ganar();

        tocar(R.id.volver_a_jugar);

        assertPartidaNueva();
    }

    @Test
    public void volverAJugar_DespuesDeGanar_SePuedeGanarOtraVez() {
        ganar();
        tocar(R.id.volver_a_jugar);

        Victoria victoria = ganar();

        assertEquals(victoria.numero, texto(R.id.numero_final));
        assertEquals("Intentos: " + victoria.intentos, texto(R.id.intentos_final));
    }

    @Test
    public void cerrarMenuGanar_DespuesDeGanar_DejaLosResultadosALaVista() {
        Victoria victoria = ganar();

        tocar(R.id.cerrar_menu_ganar);

        assertFalse(seVe(R.id.menu_ganar));
        assertFalse(seVe(R.id.volver_a_jugar));
        assertFalse(seVe(R.id.cerrar_menu_ganar));
        assertEquals(victoria.numero, ultimaFila(R.id.numeros));
        assertEquals("Intentos: " + victoria.intentos, texto(R.id.intentos));
        assertFalse(campo().isEnabled());
    }

    @Test
    public void reiniciar_DespuesDeCerrarMenuGanar_EmpiezaOtraPartida() {
        ganar();
        tocar(R.id.cerrar_menu_ganar);

        tocar(R.id.menu_juego);
        tocar(R.id.reiniciar);

        assertPartidaNueva();
    }

    @Test
    public void menuJuego_Abrir_MuestraReiniciarYDeshabilitaElCampo() {
        tocar(R.id.menu_juego);

        assertTrue(seVe(R.id.reiniciar));
        assertFalse(campo().isEnabled());
    }

    @Test
    public void menuJuego_AbrirYCerrar_ContinuaLaPartida() {
        proponerSinGanar("1234");

        tocar(R.id.menu_juego);
        tocar(R.id.menu_juego);

        assertFalse(seVe(R.id.reiniciar));
        assertTrue(campo().isEnabled());
        assertTrue(campo().isFocused());
        assertEquals("Intentos: 1", texto(R.id.intentos));
        assertEquals("1234", ultimaFila(R.id.numeros));
    }

    @Test
    public void menuJuego_AbrirYCerrarDespuesDeGanar_NoPermiteSeguirJugando() {
        ganar();
        tocar(R.id.cerrar_menu_ganar);

        tocar(R.id.menu_juego);
        tocar(R.id.menu_juego);

        assertFalse(seVe(R.id.reiniciar));
        assertFalse(campo().isEnabled());
    }

    @Test
    public void reiniciar_ConIntentosHechos_EmpiezaOtraPartida() {
        proponerSinGanar("1234", "5678");

        tocar(R.id.menu_juego);
        tocar(R.id.reiniciar);

        assertPartidaNueva();
    }

    private void assertPartidaNueva() {
        assertEquals("Intentos: 0", texto(R.id.intentos));
        assertEquals("", texto(R.id.numeros));
        assertEquals("", texto(R.id.aciertos));
        assertEquals("", texto(R.id.regulares));
        assertEquals("", texto(R.id.numInput));
        assertEquals("Ingrese su número", campo().getHint().toString());
        assertTrue(campo().isEnabled());
        assertTrue(campo().isFocused());
        assertTrue(vista(R.id.menu_juego).isEnabled());
        assertFalse(seVe(R.id.reiniciar));
        assertFalse(seVe(R.id.menu_ganar));
        assertFalse(seVe(R.id.volver_a_jugar));
        assertFalse(seVe(R.id.cerrar_menu_ganar));
    }

    private void assertEnvioInvalido(String numero, String error) {
        proponer(numero);

        assertEquals(error, ShadowToast.getTextOfLatestToast());
        assertEquals("Intentos: 0", texto(R.id.intentos));
        assertEquals("", texto(R.id.numeros));
        assertEquals(numero, texto(R.id.numInput));
    }

    private void proponer(String numero) {
        campo().setText(numero);
        campo().onEditorAction(EditorInfo.IME_ACTION_DONE);
    }

    private void proponerSinGanar(String... propuestas) {
        for (int i = 0; i < propuestas.length; i++) {
            proponer(propuestas[i]);
            if (seVe(R.id.menu_ganar)) {
                tocar(R.id.volver_a_jugar);
                i = -1;
            }
        }
    }

    private Victoria ganar() {
        List<String> candidatos = numerosPosibles();
        int intentos = 0;
        while (!candidatos.isEmpty()) {
            String propuesta = candidatos.get(0);
            proponer(propuesta);
            intentos++;
            if (seVe(R.id.menu_ganar)) {
                return new Victoria(propuesta, intentos);
            }
            int aciertos = Integer.parseInt(ultimaFila(R.id.aciertos));
            int regulares = Integer.parseInt(ultimaFila(R.id.regulares));
            candidatos.removeIf(candidato -> candidato.equals(propuesta)
                    || aciertos(candidato, propuesta) != aciertos
                    || cifrasEnComun(candidato, propuesta) != aciertos + regulares);
        }
        throw new AssertionError("Los aciertos y regulares mostrados no corresponden a ningún número");
    }

    private static List<String> numerosPosibles() {
        List<String> numeros = new ArrayList<>();
        for (int i = 1000; i <= 9999; i++) {
            String numero = String.valueOf(i);
            if (numero.chars().distinct().count() == CIFRAS) {
                numeros.add(numero);
            }
        }
        return numeros;
    }

    private static int aciertos(String unNumero, String otroNumero) {
        int aciertos = 0;
        for (int i = 0; i < CIFRAS; i++) {
            if (unNumero.charAt(i) == otroNumero.charAt(i)) {
                aciertos++;
            }
        }
        return aciertos;
    }

    private static int cifrasEnComun(String unNumero, String otroNumero) {
        return (int) unNumero.chars().filter(cifra -> otroNumero.indexOf(cifra) >= 0).count();
    }

    private void tocar(int id) {
        assertTrue("El botón no se ve", seVe(id));
        assertTrue("El botón está deshabilitado", vista(id).isEnabled());
        vista(id).performClick();
    }

    private View vista(int id) {
        return pantalla.findViewById(id);
    }

    private EditText campo() {
        return pantalla.findViewById(R.id.numInput);
    }

    private boolean seVe(int id) {
        return vista(id).isShown();
    }

    private String texto(int id) {
        return ((TextView) vista(id)).getText().toString();
    }

    private String ultimaFila(int id) {
        return texto(id).split("\n")[0];
    }

    private static class Victoria {

        final String numero;
        final int intentos;

        Victoria(String numero, int intentos) {
            this.numero = numero;
            this.intentos = intentos;
        }
    }
}
