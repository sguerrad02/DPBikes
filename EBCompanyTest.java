import static org.junit.Assert.*;
import org.junit.Before;
import org.junit.Test;

/** Prueba las altas, las búsquedas y el reinicio de una compañía. */
public class EBCompanyTest
{
    private EBCompany compania;
    private BikeStation primera;
    private BikeStation segunda;
    private ElectricBike bicicleta;

    /** Crea objetos independientes antes de cada prueba. */
    @Before
    public void setUp()
    {
        compania = new EBCompany("Pruebas");
        primera = new BikeStation("CC01", new Location(1, 1));
        segunda = new BikeStation("CC02", new Location(2, 2));
        bicicleta = new ElectricBike(compania, new Location(0, 0),
                new Location(5, 5), "B1", 30);
    }

    /** La bicicleta añadida queda en la flota de la compañía. */
    @Test
    public void testAddElectricBike()
    {
        assertTrue(compania.getSubscribedBikes().isEmpty());
        compania.addElectricBike(bicicleta);
        assertEquals(1, compania.getSubscribedBikes().size());
        assertSame(bicicleta, compania.getSubscribedBikes().get(0));
    }

    /** La estación añadida queda disponible para las búsquedas. */
    @Test
    public void testAddBikeStation()
    {
        compania.addBikeStation(primera);
        assertEquals(1, compania.getNumberOfStations());
        assertSame(primera, compania.getStations().get(0));
    }

    /** El Iterator encuentra tanto la primera como la última estación por ID. */
    @Test
    public void testGetBikeStationById()
    {
        assertNull(compania.getBikeStation("CC01"));
        compania.addBikeStation(primera);
        compania.addBikeStation(segunda);
        assertSame(primera, compania.getBikeStation("CC01"));
        assertSame(segunda, compania.getBikeStation("CC02"));
        assertNull(compania.getBikeStation("CC99"));
    }

    /** La búsqueda por posición utiliza igualdad de coordenadas. */
    @Test
    public void testGetBikeStationByLocation()
    {
        assertNull(compania.getBikeStation(new Location(1, 1)));
        compania.addBikeStation(primera);
        compania.addBikeStation(segunda);
        assertSame(primera, compania.getBikeStation(new Location(1, 1)));
        assertSame(segunda, compania.getBikeStation(new Location(2, 2)));
        assertNull(compania.getBikeStation(new Location(9, 9)));
    }

    /** El recuento refleja las estaciones que se van añadiendo. */
    @Test
    public void testGetNumberOfStations()
    {
        assertEquals(0, compania.getNumberOfStations());
        compania.addBikeStation(primera);
        compania.addBikeStation(segunda);
        assertEquals(2, compania.getNumberOfStations());
    }

    /** Reiniciar vacía flota y estaciones y permite volver a prepararlas. */
    @Test
    public void testReset()
    {
        compania.addBikeStation(primera);
        compania.addElectricBike(bicicleta);
        compania.reset();
        assertEquals(0, compania.getNumberOfStations());
        assertTrue(compania.getSubscribedBikes().isEmpty());
        assertNull(compania.getBikeStation("CC01"));
        compania.addBikeStation(segunda);
        assertSame(segunda, compania.getBikeStation("CC02"));
    }
}
