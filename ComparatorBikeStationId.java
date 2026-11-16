import java.util.Comparator;

/**
 * Ordena las estaciones alfabéticamente por su identificador.
 * @author DP Clasess
 * @version 2026.10.13
 */
public class ComparatorBikeStationId implements Comparator<BikeStation>
{
    /**
     * Compara los identificadores de dos estaciones.
     * @param estacionUno Primera estación.
     * @param estacionDos Segunda estación.
     * @return Un valor negativo, cero o un valor positivo si el identificador
     * de la primera va antes, es igual o va después del de la segunda.
     */
    public int compare(BikeStation estacionUno, BikeStation estacionDos)
    {
        return estacionUno.getId().compareTo(estacionDos.getId());
    }
}
