import java.util.Comparator;

/**
 * Compara los docks por velocidad de carga, de menor a mayor.
 */
public class ComparatorChargeSpeed implements Comparator<Dock>
{
    /**
     * Compara las velocidades de carga de dos docks.
     * @param dockUno Primer dock.
     * @param dockDos Segundo dock.
     * @return Un valor negativo, cero o un valor positivo si el primero
     * tiene menor, igual o mayor velocidad que el segundo.
     */
    @Override
    public int compare(Dock dockUno, Dock dockDos)
    {
        int comparacion = 0;
        if(dockUno.getChargingSpeed() > dockDos.getChargingSpeed()) {
            comparacion = 1;
        }
        else if(dockUno.getChargingSpeed() < dockDos.getChargingSpeed()) {
            comparacion = -1;
        }
        return comparacion;
    }
}
