import java.util.Comparator;

/**
 * Ordena los docks por su identificador. Se usa para resolver empates
 * cuando coinciden la velocidad y la tarifa de carga.
 * @author DP Clasess
 * @version 2026.10.13
 */
public class ComparatorDocksId implements Comparator<Dock>
{
    /**
     * Compara los identificadores de dos docks.
     * @param dockUno Primer dock.
     * @param dockDos Segundo dock.
     * @return Un valor negativo, cero o un valor positivo si el identificador
     * del primero va antes, es igual o va después del del segundo.
     */
    public int compare(Dock dockUno, Dock dockDos)
    {
        return dockUno.getIdDock().compareTo(dockDos.getIdDock());
    }
}
