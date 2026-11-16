import static org.junit.Assert.*;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import org.junit.Before;
import org.junit.Test;

/** Prueba la batería, las rutas, las recargas y las acciones de una bicicleta. */
public class ElectricBikeTest
{
    private EBCompany compania;
    private ElectricBike bicicleta;
    private BikeStation estacion;
    private Dock dock;

    /** Prepara una bicicleta que necesita recargar en una estación alcanzable. */
    @Before
    public void setUp()
    {
        compania = new EBCompany("Pruebas");
        bicicleta = new ElectricBike(compania, new Location(0, 0),
                new Location(6, 0), "B1", 20);
        estacion = new BikeStation("CC01", new Location(2, 0));
        dock = new Dock("D1", 40, 0.25f);
        estacion.addDock(dock);
        compania.addElectricBike(bicicleta);
        compania.addBikeStation(estacion);
    }

    /** La creación deja la batería llena, los contadores a cero y la ruta sin calcular. */
    @Test
    public void testCreation()
    {
        assertEquals("B1", bicicleta.getIdBike());
        assertEquals(new Location(0, 0), bicicleta.getLocation());
        assertEquals(new Location(6, 0), bicicleta.getTargetLocation());
        assertEquals(20, bicicleta.getBatteryCapacity());
        assertEquals(20, bicicleta.getBatteryLevel());
        assertEquals(0, bicicleta.getIdleCount());
        assertEquals(0, bicicleta.getWsCharged());
        assertEquals(0, bicicleta.getChargesCount());
        assertEquals(0, bicicleta.getChargesCost(), 0.001f);
        assertTrue(bicicleta.getDocks().isEmpty());
        assertNull(bicicleta.getRechargingLocation());
        assertEquals(10000, bicicleta.getFinalStep());
    }

    /** Tener exactamente la energía necesaria permite llegar al destino. */
    @Test
    public void testEnoughBattery()
    {
        assertFalse(bicicleta.enoughBattery());
        bicicleta.setTargetLocation(new Location(4, 0));
        assertTrue(bicicleta.enoughBattery());
        bicicleta.reduceBatteryLevel();
        assertFalse(bicicleta.enoughBattery());
    }

    /** La ruta añade una parada cuando hace falta y la elimina si puede ir directamente. */
    @Test
    public void testCalculateRoute()
    {
        bicicleta.calculateRoute();
        assertEquals(new Location(2, 0), bicicleta.getRechargingLocation());
        bicicleta.setTargetLocation(new Location(3, 0));
        bicicleta.calculateRoute();
        assertNull(bicicleta.getRechargingLocation());
    }

    /** Elige el menor recorrido alcanzable, conserva el primer empate y descarta los inalcanzables. */
    @Test
    public void testCalculateRechargingPosition()
    {
        BikeStation desvio = new BikeStation("Desvio", new Location(1, 4));
        BikeStation inalcanzable = new BikeStation("Lejana", new Location(5, 0));
        BikeStation empate = new BikeStation("Empate", new Location(3, 0));
        compania.reset();
        compania.addBikeStation(desvio);
        compania.addBikeStation(inalcanzable);
        compania.addBikeStation(estacion);
        compania.addBikeStation(empate);
        bicicleta.calculateRechargingPosition();
        assertEquals(estacion.getLocation(), bicicleta.getRechargingLocation());

        compania.reset();
        compania.addBikeStation(desvio);
        compania.addBikeStation(inalcanzable);
        bicicleta.calculateRechargingPosition();
        assertEquals(desvio.getLocation(), bicicleta.getRechargingLocation());

        compania.reset();
        compania.addBikeStation(inalcanzable);
        bicicleta.calculateRechargingPosition();
        assertNull(bicicleta.getRechargingLocation());
    }

    /** Sin energía suficiente ni estaciones alcanzables, la bicicleta permanece inactiva. */
    @Test
    public void testNoReachableStation()
    {
        compania.reset();
        bicicleta.calculateRoute();
        bicicleta.act(0);
        assertNull(bicicleta.getRechargingLocation());
        assertEquals(new Location(0, 0), bicicleta.getLocation());
        assertEquals(20, bicicleta.getBatteryLevel());
        assertEquals(1, bicicleta.getIdleCount());
        assertEquals(10000, bicicleta.getFinalStep());
    }

    /** Puede recargar en la estación actual sin gastar batería en un movimiento inexistente. */
    @Test
    public void testRechargeAtCurrentStation()
    {
        bicicleta.setLocation(new Location(2, 0));
        bicicleta.reduceBatteryLevel();
        bicicleta.calculateRoute();
        assertEquals(new Location(2, 0), bicicleta.getRechargingLocation());
        bicicleta.act(0);
        assertEquals(new Location(2, 0), bicicleta.getLocation());
        assertEquals(20, bicicleta.getBatteryLevel());
        assertEquals(5, bicicleta.getWsCharged());
        assertEquals(1, bicicleta.getChargesCount());
        assertEquals(0, bicicleta.getIdleCount());
        assertNull(bicicleta.getRechargingLocation());
    }

    /** Con la batería llena no se elige la estación actual para recargar de nuevo. */
    @Test
    public void testFullBatteryAtCurrentStation()
    {
        compania.reset();
        BikeStation actual = new BikeStation("Actual", new Location(0, 0));
        actual.addDock(new Dock("D0", 20, 0.25f));
        compania.addBikeStation(actual);
        bicicleta.calculateRoute();
        bicicleta.act(0);
        assertNull(bicicleta.getRechargingLocation());
        assertEquals(0, bicicleta.getChargesCount());
        assertEquals(1, bicicleta.getIdleCount());
    }

    /** La distancia se calcula desde la posición actual hasta el destino final. */
    @Test
    public void testDistanceToTheTargetLocation()
    {
        assertEquals(6, bicicleta.distanceToTheTargetLocation());
        bicicleta.setLocation(new Location(2, 1));
        assertEquals(4, bicicleta.distanceToTheTargetLocation());
    }

    /** Los Wh pendientes aumentan al consumir batería. */
    @Test
    public void testGetEmpty()
    {
        assertEquals(0, bicicleta.getEmpty());
        bicicleta.reduceBatteryLevel();
        assertEquals(5, bicicleta.getEmpty());
    }

    /** Cada desplazamiento consume 5 Wh y el nivel no baja de cero. */
    @Test
    public void testReduceBatteryLevel()
    {
        bicicleta.reduceBatteryLevel();
        assertEquals(15, bicicleta.getBatteryLevel());
        for(int paso = 0; paso < 4; paso++) {
            bicicleta.reduceBatteryLevel();
        }
        assertEquals(0, bicicleta.getBatteryLevel());
    }

    /** La carga completa recupera la capacidad sin modificarla. */
    @Test
    public void testRechargeFull()
    {
        bicicleta.reduceBatteryLevel();
        bicicleta.rechargeFull();
        assertEquals(20, bicicleta.getBatteryLevel());
        assertEquals(20, bicicleta.getBatteryCapacity());
        assertEquals(0, bicicleta.getEmpty());
    }

    /** La recarga actualiza energía, coste, contador e historiales de ambos objetos. */
    @Test
    public void testRecharge()
    {
        bicicleta.setLocation(estacion.getLocation());
        bicicleta.reduceBatteryLevel();
        bicicleta.reduceBatteryLevel();
        bicicleta.recharge(estacion, 7);
        assertEquals(20, bicicleta.getBatteryLevel());
        assertEquals(10, bicicleta.getWsCharged());
        assertEquals(1, bicicleta.getChargesCount());
        assertEquals(2.5f, bicicleta.getChargesCost(), 0.001f);
        assertSame(dock, bicicleta.getDocks().get(0));
        assertSame(bicicleta, dock.getBikesRecharged().get(0));
        assertEquals(2.5f, dock.getAmountCollected(), 0.001f);
        assertNull(bicicleta.getRechargingLocation());

        bicicleta.reduceBatteryLevel();
        bicicleta.recharge(estacion, 8);
        assertEquals(2, bicicleta.getChargesCount());
        assertEquals(15, bicicleta.getWsCharged());
        assertEquals(3.75f, bicicleta.getChargesCost(), 0.001f);
        assertEquals(2, bicicleta.getDocks().size());
        assertEquals(2, dock.getNumerEVRecharged());
    }

    /** El método de incremento suma una recarga cada vez. */
    @Test
    public void testIncrementCharges()
    {
        bicicleta.incrementCharges();
        bicicleta.incrementCharges();
        assertEquals(2, bicicleta.getChargesCount());
    }

    /** Los importes se acumulan conservando sus decimales. */
    @Test
    public void testIncrementChargesCost()
    {
        bicicleta.incrementChargesCost(0.25f);
        bicicleta.incrementChargesCost(0.5f);
        assertEquals(0.75f, bicicleta.getChargesCost(), 0.001f);
    }

    /** Al llegar guarda el turno y después permanece en el destino sin consumir. */
    @Test
    public void testActAtDestination()
    {
        bicicleta.setTargetLocation(new Location(1, 1));
        bicicleta.calculateRoute();
        bicicleta.act(3);
        assertEquals(new Location(1, 1), bicicleta.getLocation());
        assertEquals(15, bicicleta.getBatteryLevel());
        assertEquals(3, bicicleta.getFinalStep());
        bicicleta.act(4);
        assertEquals(1, bicicleta.getIdleCount());
        assertEquals(15, bicicleta.getBatteryLevel());
        assertEquals(3, bicicleta.getFinalStep());
    }

    /** Comprueba un recorrido completo con una recarga intermedia. */
    @Test
    public void testActWithRecharge()
    {
        bicicleta.calculateRoute();
        bicicleta.act(0);
        assertEquals(new Location(1, 0), bicicleta.getLocation());
        assertEquals(15, bicicleta.getBatteryLevel());
        bicicleta.act(1);
        assertEquals(new Location(2, 0), bicicleta.getLocation());
        assertEquals(20, bicicleta.getBatteryLevel());
        assertEquals(1, bicicleta.getChargesCount());
        assertEquals(10, bicicleta.getWsCharged());
        assertEquals(2.5f, bicicleta.getChargesCost(), 0.001f);
        for(int turno = 2; turno <= 5; turno++) {
            bicicleta.act(turno);
        }
        assertEquals(new Location(6, 0), bicicleta.getLocation());
        assertEquals(0, bicicleta.getBatteryLevel());
        assertEquals(5, bicicleta.getFinalStep());
    }

    /** La parada por falta de dock continúa aunque después se libere uno. */
    @Test
    public void testStopWithoutFreeDock()
    {
        dock.setFree(false);
        bicicleta.calculateRoute();
        bicicleta.act(0);
        bicicleta.act(1);
        dock.setFree(true);
        bicicleta.act(2);
        bicicleta.act(3);
        assertEquals(new Location(2, 0), bicicleta.getLocation());
        assertEquals(10, bicicleta.getBatteryLevel());
        assertEquals(2, bicicleta.getIdleCount());
        assertEquals(0, bicicleta.getChargesCount());
        assertEquals(10000, bicicleta.getFinalStep());
    }

    /** Una estación sin docks también provoca la parada definitiva. */
    @Test
    public void testStopAtEmptyStation()
    {
        compania.reset();
        compania.addBikeStation(new BikeStation("Vacia", new Location(2, 0)));
        bicicleta.calculateRoute();
        bicicleta.act(0);
        bicicleta.act(1);
        bicicleta.act(2);
        assertEquals(1, bicicleta.getIdleCount());
        assertEquals(0, bicicleta.getChargesCount());
        assertEquals(10, bicicleta.getBatteryLevel());
    }

    /** Una bicicleta creada en su destino ya tiene llegada en el turno cero. */
    @Test
    public void testCreationAtDestination()
    {
        ElectricBike llegada = new ElectricBike(compania, new Location(1, 1),
                new Location(1, 1), "B2", 20);
        llegada.act(7);
        assertEquals(0, llegada.getFinalStep());
        assertEquals(1, llegada.getIdleCount());
        assertEquals(20, llegada.getBatteryLevel());
    }

    /** La ruta escrita incluye la parada solo cuando está prevista. */
    @Test
    public void testGetStringRoute()
    {
        assertEquals("0-0 -> 6-0", bicicleta.getStringRoute());
        bicicleta.calculateRoute();
        assertEquals("0-0 -> 2-0 -> 6-0", bicicleta.getStringRoute());
        bicicleta.setTargetLocation(new Location(1, 1));
        bicicleta.calculateRoute();
        assertEquals("0-0 -> 1-1", bicicleta.getStringRoute());
    }

    /** Los docks utilizados se muestran en el orden en el que se recargó. */
    @Test
    public void testShowDocks()
    {
        bicicleta.setLocation(estacion.getLocation());
        bicicleta.reduceBatteryLevel();
        bicicleta.recharge(estacion, 0);
        dock.setFree(false);
        estacion.addDock(new Dock("D2", 20, 0.2f));
        bicicleta.reduceBatteryLevel();
        bicicleta.recharge(estacion, 1);
        ByteArrayOutputStream salida = new ByteArrayOutputStream();
        PrintStream consola = System.out;
        PrintStream captura = new PrintStream(salida);
        try {
            System.setOut(captura);
            bicicleta.showDocks();
        }
        finally {
            System.setOut(consola);
            captura.close();
        }
        assertEquals("(Dock: D1)" + System.lineSeparator()
                + "(Dock: D2)" + System.lineSeparator(), salida.toString());
    }

    /** El resumen conserva el formato con y sin parada de recarga. */
    @Test
    public void testToString()
    {
        assertEquals("(ElectricBike: B1, 20wh, 20wh, 0, 0.0€, 0, 0-0, 6-0)",
                bicicleta.toString());
        bicicleta.calculateRoute();
        assertEquals("(ElectricBike: B1, 20wh, 20wh, 0, 0.0€, 0, 0-0, 2-0, 6-0)",
                bicicleta.toString());
    }
}
