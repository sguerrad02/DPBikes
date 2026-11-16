import java.util.Comparator;

/**
 * Compara las estaciones por número de recargas, de menor a mayor.
 */
public class ComparatorBikesRecharged implements Comparator<BikeStation>
{
    /**
     * Compara las recargas registradas en dos estaciones.
     * @param estacionUno Primera estación.
     * @param estacionDos Segunda estación.
     * @return Un valor negativo si la primera tiene menos recargas, cero
     * si tienen las mismas o un valor positivo si la primera tiene más.
     */
    @Override
    public int compare(BikeStation estacionUno, BikeStation estacionDos)
    {
        int comparacion = 0;
        if(estacionUno.getCountChargesBikes() > estacionDos.getCountChargesBikes()) {
            comparacion = 1;
        }
        else if(estacionUno.getCountChargesBikes() < estacionDos.getCountChargesBikes()) {
            comparacion = -1;
        }
        return comparacion;
    }
}
