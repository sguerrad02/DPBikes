import java.util.Comparator;

/**
 * Ordena las bicicletas por turno de llegada, de menor a mayor.
 */
public class ComparadorTurno implements Comparator<ElectricBike>
{
    /**
     * Compara el turno de llegada de dos bicicletas.
     * @param biciUno Primera bicicleta.
     * @param biciDos Segunda bicicleta.
     * @return Un valor negativo si la primera llegó antes, cero si llegaron
     * en el mismo turno o un valor positivo si la segunda llegó antes.
     */
    @Override
    public int compare(ElectricBike biciUno, ElectricBike biciDos)
    {
        int comparacion = 0;
        if(biciUno.getFinalStep() > biciDos.getFinalStep()) {
            comparacion = 1;
        }
        else if(biciUno.getFinalStep() < biciDos.getFinalStep()) {
            comparacion = -1;
        }
        return comparacion;
    }
}
