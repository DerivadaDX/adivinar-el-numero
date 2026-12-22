package derivadadx.juegodelnumero;

import java.util.Random;

/**
 * Genera un numArray aleatorio con todas sus cifras distintas,
 * la cantidad de cifras se indica en el constructor (debe ser menor a 10).
 *
 * @author Iván F. (DerivadaDX)
 *
 */
class Numero {

    private int length;
    private int[] numArray;
    private long numero;

    /**
     * Constructor para la instancia de Numero, el cuál será un número aleatorio y sin cifras repetidas,
     * por lo que su longitud máxima será de 10 cifras.
     * Éste método sólo crea una instancia de Numero inicializada en 0. Para obtener un valor debe
     * llamarse al método de instancia <b>generar()</b>.
     *
     * @param length Cantidad de cifras que tendrá el número (hasta 10).
     */
    Numero(int length) {
        this.length = length;
        this.numArray = new int[this.length];
        this.numero = 0;
    }

    // Métodos de instancia

    /**
     * Método <b>toString</b> de la clase.
     *
     * @return Devuelve un <b>String</b> con la representación de la variable <i>numArray</i>.
     */
    @Override
    public String toString() {
        String numero = "";
        for (int i = 0; i < length; i++) {
            numero += this.numArray[i];
        }
        return numero;
    }

    /**
     * Método que verifica si un dígito ya es parte del número instanciado.
     *
     * @param digito Dígito que se va a verificar si ya es parte del número.
     * @param indice Ubicación del dígito dentro del número.
     * @return Devuelve <b>true</b> en caso de que el parámetro <i>numArray</i> ya forme parte del número instanciado y <b>false</b> en caso contrario.
     */
    private boolean esRepetido(int digito, int indice) {
        for (int i = 0; i < indice; i++) {
            if (digito == this.numArray[i]) {
                return true;
            }
        }
        return false;
    }

    /**
     * Asigna al número instanciado el valor de <i>numArray</i>, en la posición "<i>posicion</i>".
     *
     * @param numero   Valor a asignar al número instanciado.
     * @param posicion Posición dentro del número que ocupará el valor de <i>numArray</i>.
     */
    private void setDigito(int numero, int posicion) {
        this.numArray[posicion] = numero;
    }

    /**
     * Método que asigna valor a la variable de clase <i>numero</i> según lo almacenado en <i>numArray</i>.
     */
    private void setNumero() {
        for (int i = 0; i < length; i++) {
            this.numero += this.numArray[i] * Math.pow(10, length - i - 1);
        }
    }

    /**
     * Método que inicializa el valor del número asignando valores aleatorios y no repetidos a las cifras.
     */
    void generar() {
        Random rnd = new Random();
        setDigito((int) (rnd.nextDouble() * 9 + 1), 0);
        for (int i = 1; i < length; i++) {
            int candidato = (int) (rnd.nextDouble() * 10);
            while (esRepetido(candidato, i)) {
                candidato = (int) (rnd.nextDouble() * 10);
            }
            setDigito(candidato, i);
        }
        setNumero();
    }

    /**
     * Método que retorna un <b>long</b> con el valor del número generado.
     */

    long getNumero() {
        return this.numero;
    }

    /**
     * Método que retorna un <b>int[]</b> con las cifras separadas del número instanciado.<br>
     * Ej: Si Numero num = 12345, num.<i>getIntArray()</i> = [1,2,3,4,5].
     */

    int[] getArray() {
        return this.numArray;
    }

    // Métodos de clase

    /**
     * Dado un número entero devuelve un <b>int[]</b> que contiene la cantidad de apariciones
     * de cada cifra del entero, cada cifra se corresponde con los índices del <b>int[]</b>.
     * @param num Número que se quiere saber la cantidad de cifras repetidas que tiene.
     * @return Devuelve un <i>Array de enteros</i> (<b>int[]</b>), con <i>length</i> = 10
     * en el cual figuran la cantidad de repeticiones de cada cifra del parámetro <i>numArray</i>
     * Ej: El 1123 dará como resultado [0,2,1,1,0,0,0,0,0,0].
     */
    private static int[] cantidadDeRepeticiones(long num) {
        int[] repeticiones = new int[10];
        while (num > 0) {
            long digito = num % 10;
            repeticiones[(int) digito]++;
            num /= 10;
        }
        System.out.println(repeticiones[0]);
        return repeticiones;
    }

    /**
     * Verifica si un número tiene cifras repetidas.
     * @param num Número que se quiere saber si tiene cifras repetidas.
     * @return Devuelve <b>true</b> en caso de que <i>numArray</i> tenga cifras repetidas
     * y <b>false</b> en caso contrario.
     */
    static boolean repiteCifras(long num) {
        int[] repeticiones = cantidadDeRepeticiones(num);
        for(int i = 0; i < repeticiones.length; i++) {
            if (repeticiones[i] > 1) {
                return true;
            }
        }
        return false;
    }

    /**
     * Método que determina la cantidad de cifras que componen un número, para ello divide sucesivamente
     * al número por 10, hasta que el resultado sea 0, lo cual indica que ya no hay más dígitos.
     * @param num Número del que se quiere saber la cantidad de cifras que tiene.
     * @return Devuelve un <b>int</b> que indica la cantidad de cifras que componen al parámetro <i>num</i>.
     */
    static int length(long num) {
        int length = 0;
        while(num > 0) {
            num /= 10;
            length++;
        }
        return length;
    }

    /**
     * Método para verificar si un número cumple con las características de un <i>Numero</i>,
     * es decir, no tiene cifras repetidas y su longitud es la misma.
     * @param num Número que se quiere comprobar si es válido o no.
     * @param cifras Cantidad de cifras que debería tener el <b>long</b>.
     * @return Devuelve <b>true</b> en caso de que el número sea válido y <b>false</b> en caso contrario.
     */
    static boolean esValido(long num, int cifras) {
        return (length(num) == cifras) && (!repiteCifras(num));
    }

    /**
     * Método que genera un array de enteros (<b>int[]</b>) que contiene cada cifra del <b>long</b> almacenada
     * en sus índices. Por lo tanto la propiedad <i>length</i> del <b>int[]</b> será igual a la cantidad de cifras
     * del parámetro <b>long</b>.
     * @param num Número del que se quiere obtener el arreglo de enteros con sus cifras en él.
     * @return Devuelve arreglo de enteros que contiene en cada índice una cifra correspondiente a las del parámetro de tipo <b>long</b>.<br>
     * Ej: <i>getNumArray(12345)</i> daría como resultado un <b>int[]</b> = [1,2,3,4,5].
     */
    static int[] getArray(long num) {
        int length =  length(num);
        int[] resultado = new int[length];
        int contador = 0;
        while(num > 0) {
            int indice = length - contador - 1;
            long digito = num % 10;
            resultado[indice] = (int)digito;
            num /= 10;
            contador++;
        }
        return resultado;
    }

    /**
     * Método para saber si dos números <b>long</b> son iguales.
     * @param x Primer número a comparar.
     * @param y Segundo número a comparar.
     * @return Devuelve el resultado de la comparación "x == y".
     */

    static boolean sonIguales(long x, long y) {
        return x == y;
    }

    /**
     * Compara el número <i>numUsuario</i> con <i>numJuego</i> en busca de cifras que coincidan
     * y devuelve la cantidad de coincidencias encontradas.<br>
     * Ej: <i>aciertos(1234, 3214)</i> = 1, porque el "4" es la única cifra que coincide.
     * @param numJuego El número con el cual se va a comparar las coincidencias.
     * @param numUsuario Número del que se quiere saber las coincidencias con el primer parámetro.
     * @return Devuelve la cantidad de cifras coincidentes que hay entre ambos parámetros.
     */
    static int aciertos(long numJuego, long numUsuario) {
        int [] juego = getArray(numJuego);
        int [] usuario = getArray(numUsuario);
        int contador = 0;
        for(int i = 0; i < juego.length; i++) {
            if(juego[i] == usuario[i]) {
                contador++;
            }
        }
        return contador;
    }

    /** Compara el número <i>numUsuario</i> con <i>numJuego</i> en busca de dígitos que coincidan,
     * pero que no sean la misma cifra, es decir que no ocupen posición dentro del número y
     * devuelve la cantidad de coincidencias encontradas.<br>
     * Ej: <i>regulares(1234,3214)</i> = 3, ya que 1, 2 y 3 son dígitos de ambos números, pero no se
     * encuentran en la misma posición, como el 4, que en ambos ocupa la unidad.
     * @param numJuego El número con el cual se va a comparar las coincidencias.
     * @param numUsuario Número del que se quiere saber las coincidencias con el primer parámetro.
     * @return Devuelve la cantidad de dígitos coincidentes que hay entre ambos parámetros.
     */
    static int regulares(long numJuego, long numUsuario) {
        int [] juego = getArray(numJuego);
        int [] usuario = getArray(numUsuario);
        int contador = 0;
        for(int i = 0; i < juego.length; i++) {
            for(int j = 0; j < usuario.length; j++) {
                if(juego[i] == usuario[j] && i != j) {
                    contador++;
                }
            }
        }
        return contador;
    }
}