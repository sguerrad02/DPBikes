import java.util.Comparator;

/**
 * Compara los docks por tarifa de carga, de menor a mayor.
 */
public class ComparatorChargingFee implements Comparator<Dock>
{
    /**
     * Compara las tarifas de dos docks.
     * @param dockUno Primer dock.
     * @param dockDos Segundo dock.
     * @return Un valor negativo, cero o un valor positivo si el primero
     * tiene una tarifa menor, igual o mayor que el segundo.
     */
    @Override
    public int compare(Dock dockUno, Dock dockDos)
    {
        int comparacion = 0;
        if(dockUno.getChargingFee() > dockDos.getChargingFee()) {
            comparacion = 1;
        }
        else if(dockUno.getChargingFee() < dockDos.getChargingFee()) {
            comparacion = -1;
        }
        return comparacion;
    }
}
