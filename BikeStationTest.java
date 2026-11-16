import static org.junit.Assert.*;
import org.junit.Before;
import org.junit.Test;

/** Prueba la ordenación, la elección de dock y los recuentos de una estación. */
public class BikeStationTest
{
    private BikeStation estacion;
    private Dock lento;
    private Dock caro;
    private Dock primero;
    private Dock segundo;
    private ElectricBike bicicleta;

    /** Prepara empates de velocidad y tarifa para comprobar los tres criterios. */
    @Before
    public void setUp()
    {
        estacion = new BikeStation("CC01", new Location(10, 5));
        lento = new Dock("A", 20, 0.4f);
        caro = new Dock("B", 40, 0.6f);
        primero = new Dock("C", 40, 0.2f);
        segundo = new Dock("D", 40, 0.2f);
        estacion.addDock(lento);
        estacion.addDock(segundo);
        estacion.addDock(caro);
        estacion.addDock(primero);
        bicicleta = new ElectricBike(new EBCompany("Pruebas"),
                new Location(10, 5), new Location(15, 5), "B1", 30);
    }

    /** Añadir docks mantiene velocidad descendente, tarifa ascendente e ID ascendente. */
    @Test
    public void testAddDock()
    {
        assertEquals(4, estacion.getDocks().size());
        assertSame(primero, estacion.getDocks().get(0));
        assertSame(segundo, estacion.getDocks().get(1));
        assertSame(caro, estacion.getDocks().get(2));
        assertSame(lento, estacion.getDocks().get(3));
    }

    /** La búsqueda salta los docks ocupados y conserva los criterios de orden. */
    @Test
    public void testGetFreeDock()
    {
        assertSame(primero, estacion.getFreeDock());
        primero.setFree(false);
        assertSame(segundo, estacion.getFreeDock());
        segundo.setFree(false);
        assertSame(caro, estacion.getFreeDock());
    }

    /** Si todos están ocupados, o no hay docks, la búsqueda devuelve null. */
    @Test
    public void testNoFreeDock()
    {
        for(Dock dock : estacion.getDocks()) {
            dock.setFree(false);
        }
        assertNull(estacion.getFreeDock());
        assertNull(new BikeStation("CC02", new Location(0, 0)).getFreeDock());
    }

    /** Las modificaciones de velocidad, tarifa e ID se reflejan en el orden. */
    @Test
    public void testOrderAfterChanges()
    {
        lento.setChargingSpeed(60);
        assertSame(lento, estacion.getFreeDock());
        lento.setChargingSpeed(40);
        lento.setChargingFee(0.2f);
        assertSame(lento, estacion.getDocks().get(0));
        lento.setIdDock("Z");
        assertSame(primero, estacion.getFreeDock());
        assertSame(lento, estacion.getDocks().get(2));
    }

    /** El total suma recargas de todos los docks, incluidas las repetidas. */
    @Test
    public void testGetCountChargesBikes()
    {
        assertEquals(0, estacion.getCountChargesBikes());
        primero.addEBRecharged(bicicleta);
        primero.addEBRecharged(bicicleta);
        lento.addEBRecharged(bicicleta);
        assertEquals(3, estacion.getCountChargesBikes());
    }

    /** Comprueba el formato de la estación y que sus docks aparecen ordenados. */
    @Test
    public void testToString()
    {
        String esperado = "(BikeStation: CC01, 0, 10-5)\n" + primero + "\n"
                + segundo + "\n" + caro + "\n" + lento;
        assertEquals(esperado, estacion.toString());
    }

    /** El constructor vacío deja preparada una lista sin docks. */
    @Test
    public void testEmptyCreation()
    {
        BikeStation vacia = new BikeStation();
        assertEquals("", vacia.getId());
        assertNull(vacia.getLocation());
        assertTrue(vacia.getDocks().isEmpty());
    }
}
