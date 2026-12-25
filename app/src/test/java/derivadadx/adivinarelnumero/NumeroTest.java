package derivadadx.adivinarelnumero;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class NumeroTest {

    private static final int CIFRAS = 4;

    // Problema conocido: los tests de generar() usan números aleatorios sin una semilla fija, así que cada ejecución
    // evalúa números distintos y una falla puede no repetirse. Se va a resolver en el refactor de la app.
    private static final int REPETICIONES = 10_000;

    @Test
    public void getNumero_SinGenerar_DevuelveCero() {
        assertEquals(0, new Numero(CIFRAS).getNumero());
    }

    @Test
    public void generar_MuchosNumeros_TienenCuatroCifrasYNoEmpiezanConCero() {
        for (int i = 0; i < REPETICIONES; i++) {
            long numero = generarNumero();

            assertTrue("Generado: " + numero, numero >= 1000 && numero <= 9999);
        }
    }

    @Test
    public void generar_MuchosNumeros_TienenTodasLasCifrasDistintas() {
        for (int i = 0; i < REPETICIONES; i++) {
            long numero = generarNumero();

            assertEquals("Generado: " + numero, CIFRAS, String.valueOf(numero).chars().distinct().count());
        }
    }

    @Test
    public void generar_MuchosNumeros_UsanTodasLasCifrasPosiblesEnCadaPosicion() {
        boolean[][] usadas = new boolean[CIFRAS][10];

        for (int i = 0; i < REPETICIONES; i++) {
            String numero = String.valueOf(generarNumero());
            for (int posicion = 0; posicion < CIFRAS; posicion++) {
                usadas[posicion][numero.charAt(posicion) - '0'] = true;
            }
        }

        for (int posicion = 0; posicion < CIFRAS; posicion++) {
            for (int cifra = 0; cifra < 10; cifra++) {
                boolean esperada = posicion > 0 || cifra > 0;
                assertEquals("Cifra " + cifra + " en la posición " + posicion, esperada, usadas[posicion][cifra]);
            }
        }
    }

    @Test
    public void generar_DosVecesEnLaMismaInstancia_ReemplazaElNumeroAnterior() {
        Numero numero = new Numero(CIFRAS);

        for (int i = 0; i < REPETICIONES; i++) {
            numero.generar();

            assertTrue("Generado: " + numero.getNumero(), Numero.esValido(numero.getNumero(), CIFRAS));
        }
    }

    @Test
    public void aciertos_NingunaCifraEnComun_DevuelveCero() {
        assertEquals(0, Numero.aciertos(1234, 5678));
    }

    @Test
    public void aciertos_CifrasEnOtraPosicion_DevuelveCero() {
        assertEquals(0, Numero.aciertos(1234, 4321));
    }

    @Test
    public void aciertos_AlgunasEnSuLugar_CuentaSoloEsas() {
        assertEquals(2, Numero.aciertos(1234, 1532));
    }

    @Test
    public void aciertos_TodasEnSuLugar_DevuelveCuatro() {
        assertEquals(4, Numero.aciertos(1234, 1234));
    }

    @Test
    public void aciertos_DistintaCantidadDeCifras_LanzaExcepcion() {
        assertThrows(IllegalArgumentException.class, () -> Numero.aciertos(1234, 123));
        assertThrows(IllegalArgumentException.class, () -> Numero.aciertos(123, 1234));
    }

    @Test
    public void regulares_NingunaCifraEnComun_DevuelveCero() {
        assertEquals(0, Numero.regulares(1234, 5678));
    }

    @Test
    public void regulares_TodasEnSuLugar_DevuelveCero() {
        assertEquals(0, Numero.regulares(1234, 1234));
    }

    @Test
    public void regulares_AlgunasEnOtraPosicion_CuentaSoloEsas() {
        assertEquals(1, Numero.regulares(1234, 1532));
    }

    @Test
    public void regulares_TodasEnOtraPosicion_DevuelveCuatro() {
        assertEquals(4, Numero.regulares(1234, 4321));
    }

    @Test
    public void regulares_DistintaCantidadDeCifras_LanzaExcepcion() {
        assertThrows(IllegalArgumentException.class, () -> Numero.regulares(1234, 123));
        assertThrows(IllegalArgumentException.class, () -> Numero.regulares(123, 1234));
    }

    @Test
    public void aciertosYRegulares_EjemploDelReadme_CoincidenConLoDocumentado() {
        assertEquals(1, Numero.aciertos(5904, 4951));
        assertEquals(2, Numero.regulares(5904, 4951));
    }

    @Test
    public void aciertosYRegulares_EjemplosDeLasInstrucciones_CoincidenConLoDocumentado() {
        assertEquals(0, Numero.aciertos(1234, 4567));
        assertEquals(1, Numero.regulares(1234, 4567));
        assertEquals(1, Numero.aciertos(5904, 5281));
        assertEquals(0, Numero.regulares(5904, 5281));
    }

    @Test
    public void repiteCifras_TodasDistintas_DevuelveFalse() {
        assertFalse(Numero.repiteCifras(1234));
    }

    @Test
    public void repiteCifras_CifrasRepetidas_DevuelveTrue() {
        assertTrue(Numero.repiteCifras(1123));
        assertTrue(Numero.repiteCifras(1231));
        assertTrue(Numero.repiteCifras(1002));
        assertTrue(Numero.repiteCifras(9999));
    }

    @Test
    public void length_DistintasCantidades_DevuelveLaCantidadDeCifras() {
        assertEquals(1, Numero.length(7));
        assertEquals(3, Numero.length(123));
        assertEquals(4, Numero.length(1000));
        assertEquals(5, Numero.length(12345));
    }

    @Test
    public void length_Cero_DevuelveCero() {
        assertEquals(0, Numero.length(0));
    }

    @Test
    public void esValido_CuatroCifrasDistintas_DevuelveTrue() {
        assertTrue(Numero.esValido(1234, CIFRAS));
    }

    @Test
    public void esValido_CifrasRepetidas_DevuelveFalse() {
        assertFalse(Numero.esValido(1123, CIFRAS));
    }

    @Test
    public void esValido_OtraCantidadDeCifras_DevuelveFalse() {
        assertFalse(Numero.esValido(0, CIFRAS));
        assertFalse(Numero.esValido(123, CIFRAS));
        assertFalse(Numero.esValido(12345, CIFRAS));
    }

    @Test
    public void getArray_NumeroDeVariasCifras_LasSeparaEnOrden() {
        assertArrayEquals(new int[] {1, 0, 2, 3}, Numero.getArray(1023));
    }

    private static long generarNumero() {
        Numero numero = new Numero(CIFRAS);
        numero.generar();
        return numero.getNumero();
    }
}
