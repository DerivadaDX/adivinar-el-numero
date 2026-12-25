package derivadadx.adivinarelnumero;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.robolectric.Shadows.shadowOf;

import android.app.Application;
import android.content.Intent;

import androidx.test.core.app.ActivityScenario;
import androidx.test.core.app.ApplicationProvider;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.shadows.ShadowApplication;
import org.robolectric.shadows.ShadowToast;

@RunWith(RobolectricTestRunner.class)
public class MainActivityTest {

    private ActivityScenario<MainActivity> escenario;
    private MainActivity pantalla;
    private ShadowApplication aplicacion;

    @Before
    public void abrirPantalla() {
        escenario = ActivityScenario.launch(MainActivity.class);
        escenario.onActivity(activity -> pantalla = activity);
        aplicacion = shadowOf((Application) ApplicationProvider.getApplicationContext());
        aplicacion.clearNextStartedActivities();
    }

    @After
    public void cerrarPantalla() {
        escenario.close();
    }

    @Test
    public void jugar_Tocar_AbreElJuego() {
        tocar(R.id.jugar);

        assertEquals(Juego.class.getName(), pantallaAbierta().getComponent().getClassName());
    }

    @Test
    public void instrucciones_Tocar_AbreLasInstrucciones() {
        tocar(R.id.instrucciones);

        assertEquals(Instrucciones.class.getName(), pantallaAbierta().getComponent().getClassName());
    }

    @Test
    public void salir_Tocar_CierraLaPantallaYVuelveAlInicioDelTelefono() {
        tocar(R.id.salir);

        Intent intent = pantallaAbierta();
        assertTrue(pantalla.isFinishing());
        assertEquals(Intent.ACTION_MAIN, intent.getAction());
        assertTrue(intent.hasCategory(Intent.CATEGORY_HOME));
    }

    @Test
    public void politicaDePrivacidad_Tocar_AbreLaPaginaEnElNavegador() {
        tocar(R.id.politica_de_privacidad);

        Intent intent = pantallaAbierta();
        assertEquals(Intent.ACTION_VIEW, intent.getAction());
        assertEquals("https://derivadadx.com/adivinar-el-numero/privacy/", intent.getDataString());
        assertNull(ShadowToast.getLatestToast());
    }

    @Test
    public void politicaDePrivacidad_SinNavegador_MuestraErrorYSigueAbierta() {
        aplicacion.checkActivities(true);

        tocar(R.id.politica_de_privacidad);

        assertEquals("No se pudo abrir la política de privacidad", ShadowToast.getTextOfLatestToast());
        assertFalse(pantalla.isFinishing());
    }

    private void tocar(int id) {
        pantalla.findViewById(id).performClick();
    }

    private Intent pantallaAbierta() {
        return aplicacion.getNextStartedActivity();
    }
}
