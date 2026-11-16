import static org.junit.Assert.*;
import org.junit.Before;
import org.junit.Test;

/** Prueba las recargas, el historial y la información de un dock. */
public class DockTest
{
    private Dock dock;
    private ElectricBike bicicleta;

    /** Prepara un dock y una bicicleta nuevos para cada prueba. */
    @Before
    public void setUp()
    {
        EBCompany compania = new EBCompany("Pruebas");
        bicicleta = new ElectricBike(compania, new Location(0, 0),
                new Location(5, 0), "B1", 30);
        dock = new Dock("D1", 20, 0.25f);
    }

    /** La recarga cobra solo la energía que falta y guarda la bicicleta. */
    @Test
    public void testRecharge()
    {
        bicicleta.reduceBatteryLevel();
        bicicleta.reduceBatteryLevel();
        assertEquals(2.5f, dock.recharge(bicicleta), 0.001f);
        assertEquals(30, bicicleta.getBatteryLevel());
        assertEquals(2.5f, dock.getAmountCollected(), 0.001f);
        assertEquals(1, dock.getNumerEVRecharged());
        assertSame(bicicleta, dock.getBikesRecharged().get(0));
        assertTrue(dock.isFree());
    }

    /** Dos recargas de la misma bicicleta son dos entradas del historial. */
    @Test
    public void testRepeatedRecharges()
    {
        bicicleta.reduceBatteryLevel();
        assertEquals(1.25f, dock.recharge(bicicleta), 0.001f);
        bicicleta.reduceBatteryLevel();
        assertEquals(1.25f, dock.recharge(bicicleta), 0.001f);
        assertEquals(2.5f, dock.getAmountCollected(), 0.001f);
        assertEquals(2, dock.getNumerEVRecharged());
        assertSame(bicicleta, dock.getBikesRecharged().get(0));
        assertSame(bicicleta, dock.getBikesRecharged().get(1));
    }

    /** Comprueba el método que añade una bicicleta al historial. */
    @Test
    public void testAddEBRecharged()
    {
        dock.addEBRecharged(bicicleta);
        assertEquals(1, dock.getNumerEVRecharged());
        assertSame(bicicleta, dock.getBikesRecharged().get(0));
        assertEquals(0, dock.getAmountCollected(), 0.001f);
    }

    /** El recuento incluye cada recarga registrada, aunque sea de la misma bicicleta. */
    @Test
    public void testGetNumerEVRecharged()
    {
        assertEquals(0, dock.getNumerEVRecharged());
        dock.addEBRecharged(bicicleta);
        dock.addEBRecharged(bicicleta);
        assertEquals(2, dock.getNumerEVRecharged());
    }

    /** El resumen muestra los datos del dock y después su historial. */
    @Test
    public void testToString()
    {
        assertEquals("(Dock: D1, 20wh, 0.25€, 0, 0.0€)", dock.toString());
        bicicleta.reduceBatteryLevel();
        dock.recharge(bicicleta);
        assertEquals("(Dock: D1, 20wh, 0.25€, 1, 1.25€)\n" + bicicleta,
                dock.toString());
    }
}
