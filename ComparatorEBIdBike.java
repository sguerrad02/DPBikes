import java.util.Comparator;

/**
 * Ordena las bicicletas alfabéticamente por su identificador.
 * @author DP Clasess
 * @version 2026.10.13
 */
public class ComparatorEBIdBike implements Comparator<ElectricBike>
{
    /**
     * Compara los identificadores de dos bicicletas.
     * @param biciUno Primera bicicleta.
     * @param biciDos Segunda bicicleta.
     * @return Un valor negativo, cero o un valor positivo si el identificador
     * de la primera va antes, es igual o va después del de la segunda.
     */
    public int compare(ElectricBike biciUno, ElectricBike biciDos)
    {
        return biciUno.getIdBike().compareTo(biciDos.getIdBike());
    }
}
