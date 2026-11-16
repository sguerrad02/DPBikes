import static org.junit.Assert.*;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

/**
 * Reúne las pruebas previstas para la distancia y los movimientos de {@link Location}.
 * @author David J. Barnes and Michael Kölling
 * @version 2016.02.29
 * @version 2026.10.13 DP classes (adaptado a Java 8+)
 */
public class LocationTest
{
    private Location centro;
    private Location[] vecinas;
    private Location[] lejanas;
    /**
     * Crea el objeto que agrupa las pruebas de Location.
     */
    public LocationTest()
    {
    }

    /**
     * Prepara los objetos necesarios antes de cada prueba.
     */
    @Before
    public void setUp()
    {
        centro = new Location(4, 4);
        vecinas = new Location[] {new Location(3, 3), new Location(3, 4),
                new Location(3, 5), new Location(4, 3), new Location(4, 5),
                new Location(5, 3), new Location(5, 4), new Location(5, 5)};
        lejanas = new Location[] {new Location(0, 0), new Location(0, 4),
                new Location(0, 8), new Location(4, 0), new Location(4, 8),
                new Location(8, 0), new Location(8, 4), new Location(8, 8)};
    }

    /**
     * Realiza la limpieza después de cada prueba.
     */
    @After
    public void tearDown()
    {
        // No hay recursos que liberar por ahora.
    }
    
    /**
     * Comprueba la distancia entre una posición central y varios puntos de su entorno.
     */
    @Test
    public void testDistance()
    {
        assertEquals(0, centro.distance(centro));
        for(Location vecina : vecinas) {
            assertEquals(1, centro.distance(vecina));
            assertEquals(1, vecina.distance(centro));
        }
        assertEquals(5, centro.distance(new Location(9, 1)));
        assertEquals(19, new Location(0, 0).distance(new Location(19, 19)));
    }
    
    /**
     * Comprueba el siguiente movimiento cuando el destino está a una casilla.
     */
    @Test
    public void testAdjacentLocations()
    {
        for(Location vecina : vecinas) {
            Location siguiente = centro.nextLocation(vecina);
            assertEquals(vecina, siguiente);
            assertEquals(1, centro.distance(siguiente));
            assertNotSame(centro, siguiente);
        }
        assertEquals(new Location(4, 4), centro);
    }
    
    /**
     * Comprueba el siguiente movimiento cuando el destino está a más de una casilla.
     */
    @Test
    public void testNonAdjacentLocations()
    {
        for(int indice = 0; indice < lejanas.length; indice++) {
            Location siguiente = centro.nextLocation(lejanas[indice]);
            assertEquals(4, centro.distance(lejanas[indice]));
            assertEquals(vecinas[indice], siguiente);
            assertEquals(3, siguiente.distance(lejanas[indice]));
        }
        assertEquals(new Location(4, 4), centro);
    }

    /** Comprueba que una posición que ya está en el destino no avanza. */
    @Test
    public void testNextLocationAtDestination()
    {
        Location siguiente = centro.nextLocation(new Location(4, 4));
        assertEquals(centro, siguiente);
        assertNotSame(centro, siguiente);
    }

    /** Compara posiciones por sus coordenadas, no por ser el mismo objeto. */
    @Test
    public void testEquals()
    {
        assertTrue(centro.equals(centro));
        assertTrue(centro.equals(new Location(4, 4)));
        assertFalse(centro.equals(new Location(4, 5)));
        assertFalse(centro.equals(null));
        assertFalse(centro.equals("4-4"));
    }

    /** Las posiciones iguales deben tener el mismo código hash. */
    @Test
    public void testHashCode()
    {
        assertEquals(centro.hashCode(), new Location(4, 4).hashCode());
    }

    /** Comprueba el formato utilizado para mostrar las coordenadas. */
    @Test
    public void testToString()
    {
        assertEquals("4-4", centro.toString());
    }
}
