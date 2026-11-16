import static org.junit.Assert.*;
import java.util.ArrayList;
import java.util.List;
import org.junit.Before;
import org.junit.Test;

/** Prueba los comparadores y los desempates utilizados en la simulación. */
public class ComparatorsTest
{
    private ElectricBike primeraBici;
    private ElectricBike segundaBici;
    private BikeStation primeraEstacion;
    private BikeStation segundaEstacion;
    private Dock primerDock;
    private Dock segundoDock;

    /** Prepara pares de objetos con IDs y valores distintos. */
    @Before
    public void setUp()
    {
        EBCompany compania = new EBCompany("Pruebas");
        primeraBici = new ElectricBike(compania, new Location(0, 0),
                new Location(2, 2), "EBCC0", 30);
        segundaBici = new ElectricBike(compania, new Location(0, 0),
                new Location(2, 2), "EBCC1", 30);
        primeraBici.setFinalStep(10);
        segundaBici.setFinalStep(5);
        primeraEstacion = new BikeStation("CC00", new Location(1, 1));
        segundaEstacion = new BikeStation("CC01", new Location(2, 2));
        primerDock = new Dock("A", 20, 0.2f);
        segundoDock = new Dock("B", 40, 0.4f);
    }

    /** Los IDs de estaciones se comparan en orden alfabético. */
    @Test
    public void testComparatorBikeStationId()
    {
        ComparatorBikeStationId comparador = new ComparatorBikeStationId();
        assertTrue(comparador.compare(primeraEstacion, segundaEstacion) < 0);
        assertTrue(comparador.compare(segundaEstacion, primeraEstacion) > 0);
        assertEquals(0, comparador.compare(primeraEstacion, primeraEstacion));
    }

    /** Los IDs de bicicletas se comparan en orden alfabético. */
    @Test
    public void testComparatorEBIdBike()
    {
        ComparatorEBIdBike comparador = new ComparatorEBIdBike();
        assertTrue(comparador.compare(primeraBici, segundaBici) < 0);
        assertTrue(comparador.compare(segundaBici, primeraBici) > 0);
        assertEquals(0, comparador.compare(primeraBici, primeraBici));
    }

    /** Los IDs de docks se comparan en orden alfabético. */
    @Test
    public void testComparatorDocksId()
    {
        ComparatorDocksId comparador = new ComparatorDocksId();
        assertTrue(comparador.compare(primerDock, segundoDock) < 0);
        assertTrue(comparador.compare(segundoDock, primerDock) > 0);
        assertEquals(0, comparador.compare(primerDock, primerDock));
    }

    /** La comparación de velocidad distingue menor, mayor e igualdad. */
    @Test
    public void testComparatorChargeSpeed()
    {
        ComparatorChargeSpeed comparador = new ComparatorChargeSpeed();
        assertTrue(comparador.compare(primerDock, segundoDock) < 0);
        assertTrue(comparador.compare(segundoDock, primerDock) > 0);
        segundoDock.setChargingSpeed(20);
        assertEquals(0, comparador.compare(primerDock, segundoDock));
    }

    /** La comparación de tarifa distingue menor, mayor e igualdad. */
    @Test
    public void testComparatorChargingFee()
    {
        ComparatorChargingFee comparador = new ComparatorChargingFee();
        assertTrue(comparador.compare(primerDock, segundoDock) < 0);
        assertTrue(comparador.compare(segundoDock, primerDock) > 0);
        segundoDock.setChargingFee(0.2f);
        assertEquals(0, comparador.compare(primerDock, segundoDock));
    }

    /** Las bicicletas que llegan antes tienen menor turno de llegada. */
    @Test
    public void testComparadorTurno()
    {
        ComparadorTurno comparador = new ComparadorTurno();
        assertTrue(comparador.compare(primeraBici, segundaBici) > 0);
        assertTrue(comparador.compare(segundaBici, primeraBici) < 0);
        primeraBici.setFinalStep(5);
        assertEquals(0, comparador.compare(primeraBici, segundaBici));
    }

    /** El comparador de recargas cuenta las entradas de los docks de cada estación. */
    @Test
    public void testComparatorBikesRecharged()
    {
        ComparatorBikesRecharged comparador = new ComparatorBikesRecharged();
        assertEquals(0, comparador.compare(primeraEstacion, segundaEstacion));
        segundaEstacion.addDock(segundoDock);
        segundoDock.addEBRecharged(primeraBici);
        assertTrue(comparador.compare(primeraEstacion, segundaEstacion) < 0);
        assertTrue(comparador.compare(segundaEstacion, primeraEstacion) > 0);
    }

    /** El listado final desempata llegadas por ID y deja las no llegadas al final. */
    @Test
    public void testBikeFinalOrder()
    {
        List<ElectricBike> bicicletas = new ArrayList<ElectricBike>();
        bicicletas.add(segundaBici);
        bicicletas.add(primeraBici);
        primeraBici.setFinalStep(5);
        bicicletas.sort(new ComparadorTurno().thenComparing(new ComparatorEBIdBike()));
        assertSame(primeraBici, bicicletas.get(0));
        primeraBici.setFinalStep(10000);
        bicicletas.sort(new ComparadorTurno().thenComparing(new ComparatorEBIdBike()));
        assertSame(segundaBici, bicicletas.get(0));
        assertSame(primeraBici, bicicletas.get(1));
    }

    /** Las estaciones se muestran por recargas descendentes y por ID al empatar. */
    @Test
    public void testStationFinalOrder()
    {
        primeraEstacion.addDock(primerDock);
        segundaEstacion.addDock(segundoDock);
        primerDock.addEBRecharged(primeraBici);
        segundoDock.addEBRecharged(segundaBici);
        List<BikeStation> estaciones = new ArrayList<BikeStation>();
        estaciones.add(segundaEstacion);
        estaciones.add(primeraEstacion);
        estaciones.sort(new ComparatorBikesRecharged().reversed()
                .thenComparing(new ComparatorBikeStationId()));
        assertSame(primeraEstacion, estaciones.get(0));
        segundoDock.addEBRecharged(primeraBici);
        estaciones.sort(new ComparatorBikesRecharged().reversed()
                .thenComparing(new ComparatorBikeStationId()));
        assertSame(segundaEstacion, estaciones.get(0));
    }
}
