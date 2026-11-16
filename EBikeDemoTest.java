import static org.junit.Assert.*;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

/** Prueba los turnos, la presentación y el reinicio de la demo. */
public class EBikeDemoTest
{
    private EBikeDemo demo;
    private ByteArrayOutputStream salida;
    private PrintStream consola;
    private PrintStream captura;
    private String informacionInicial;
    private int numeroBicicletas;

    /** Crea una demo nueva y recoge su salida sin mezclarla con la de JUnit. */
    @Before
    public void setUp()
    {
        consola = System.out;
        salida = new ByteArrayOutputStream();
        captura = new PrintStream(salida);
        System.setOut(captura);
        demo = new EBikeDemo();
        informacionInicial = salida.toString();
        numeroBicicletas = contarLineas(informacionInicial, "(ElectricBike: ");
        salida.reset();
    }

    /** Restaura la consola después de cada prueba. */
    @After
    public void tearDown()
    {
        System.setOut(consola);
        captura.close();
    }

    /** La creación muestra bicicletas, cuatro estaciones y sus dieciséis docks. */
    @Test
    public void testCreation()
    {
        assertTrue(informacionInicial.contains("( Compañía EBBike Cáceres )"));
        assertTrue(numeroBicicletas > 0);
        assertEquals(4, contarLineas(informacionInicial, "(BikeStation: "));
        assertEquals(16, contarLineas(informacionInicial, "(Dock: "));
        assertTrue(informacionInicial.contains("( Simulation start )"));
    }

    /** Ejecutar la demo produce un estado por bicicleta y turno y el listado final. */
    @Test
    public void testRun()
    {
        demo.run();
        String texto = salida.toString();
        assertEquals(numeroBicicletas * EBikeDemo.MAXSTEPS, contarEstados(texto));
        assertTrue(texto.contains("(step: 0 - "));
        assertTrue(texto.contains("(step: 49 - "));
        assertTrue(texto.contains("( Final information )"));
    }

    /** Un paso hace actuar una vez a cada bicicleta, por orden de ID. */
    @Test
    public void testStep()
    {
        demo.step(0);
        String texto = salida.toString();
        assertEquals(numeroBicicletas, contarEstados(texto));
        assertTrue(texto.contains("EBCC0"));
        assertTrue(texto.contains("EBCC1"));
        assertTrue(texto.indexOf("EBCC0") < texto.indexOf("EBCC1"));
    }

    /** Un paso posterior al final sigue actuando por ID, aunque el listado final tenga otro orden. */
    @Test
    public void testStepAfterFinalReport()
    {
        demo.run();
        salida.reset();
        demo.step(EBikeDemo.MAXSTEPS);
        String texto = salida.toString();
        assertEquals(numeroBicicletas, contarEstados(texto));
        assertTrue(texto.contains("EBCC0"));
        assertTrue(texto.contains("EBCC1"));
        assertTrue(texto.indexOf("EBCC0") < texto.indexOf("EBCC1"));
    }

    /** Reiniciar reproduce tanto la información inicial como la simulación completa. */
    @Test
    public void testReset()
    {
        demo.run();
        String primeraEjecucion = salida.toString();
        salida.reset();
        demo.reset();
        assertEquals(informacionInicial, salida.toString());
        salida.reset();
        demo.run();
        assertEquals(primeraEjecucion, salida.toString());
    }

    /** El punto de entrada prepara y ejecuta una simulación completa. */
    @Test
    public void testMain()
    {
        EBikeDemo.main();
        String texto = salida.toString();
        assertTrue(texto.contains("( Simulation start )"));
        assertTrue(texto.contains("( Final information )"));
        assertEquals(numeroBicicletas * EBikeDemo.MAXSTEPS, contarEstados(texto));
    }

    /**
     * Cuenta líneas que empiezan por un texto, para distinguir los tipos de objetos.
     * @param texto Salida recogida de la consola.
     * @param inicio Principio de las líneas que se buscan.
     * @return Número de líneas encontradas.
     */
    private int contarLineas(String texto, String inicio)
    {
        int total = 0;
        for(String linea : texto.replace("\r", "").split("\n")) {
            if(linea.startsWith(inicio)) {
                total++;
            }
        }
        return total;
    }

    /**
     * Cuenta estados de bicicleta, sin contar los avisos de llegada o de recarga.
     * @param texto Salida de los turnos.
     * @return Número de estados mostrados.
     */
    private int contarEstados(String texto)
    {
        int total = 0;
        for(String linea : texto.replace("\r", "").split("\n")) {
            if(linea.startsWith("(step: ") && linea.contains("wh,")) {
                total++;
            }
        }
        return total;
    }
}
