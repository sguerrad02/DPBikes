import java.util.List;
import java.util.ArrayList;
import java.util.Iterator;

/**
 * Representa una estación de bicicletas eléctricas con sus docks de carga.
 * @author DP classes
 * @version 2026.10.13
 */
public class BikeStation
{
    private String idStation;
    private Location location;
    private List<Dock> docks;

    /**
     * Crea una estación sin identificador, ubicación ni docks asignados.
     */
    public BikeStation()
    {
        this.idStation = "";
        this.location = null;
        this.docks = new ArrayList<Dock>();
    }

    /**
     * Crea una estación con su identificador, su ubicación y una lista de docks vacía.
     * @param id Identificador de la estación.
     * @param location Posición de la estación.
     */
    public BikeStation(String id, Location location)
    {
        this.idStation = id;
        this.location = location;
        this.docks = new ArrayList<Dock>();
    }

    /**
     * Devuelve la posición de la estación en la ciudad.
     * @return Ubicación de la estación.
     */
    public Location getLocation()
    {
        return this.location;
    }

    /**
     * Ordena los docks según los criterios de la estación y devuelve la lista.
     * @return Lista de docks de la estación.
     */
    public List<Dock> getDocks()
    {
        this.docks.sort(new ComparatorChargeSpeed().reversed()
                .thenComparing(new ComparatorChargingFee())
                .thenComparing(new ComparatorDocksId()));
        return this.docks;
    }

    /**
     * Busca el primer dock libre siguiendo el orden de la estación.
     * @return Dock libre, o {@code null} si todos están ocupados.
     */
    public Dock getFreeDock()
    {
        this.docks.sort(new ComparatorChargeSpeed().reversed()
                .thenComparing(new ComparatorChargingFee())
                .thenComparing(new ComparatorDocksId()));
        Dock dockLibre = null;
        boolean hayDockLibre = false;
        Iterator<Dock> iteradorDocks = docks.iterator();
        while(iteradorDocks.hasNext() && !hayDockLibre) {
            Dock dockActual = iteradorDocks.next();
            if(dockActual.isFree()) {
                dockLibre = dockActual;
                hayDockLibre = true;
            }
        }
        return dockLibre;
    }

    /**
     * Devuelve el identificador de la estación.
     * @return Identificador de la estación.
     */
    public String getId()
    {
        return this.idStation;
    }

    /**
     * Añade un dock y mantiene el orden por velocidad descendente,
     * tarifa ascendente e identificador ascendente.
     * @param nuevoDock Dock que se añade a la estación.
     */
    public void addDock(Dock nuevoDock)
    {
        this.docks.add(nuevoDock);
        this.docks.sort(new ComparatorChargeSpeed().reversed()
                .thenComparing(new ComparatorChargingFee())
                .thenComparing(new ComparatorDocksId()));
    }

    /**
     * Cambia la ubicación de la estación.
     * @param location Nueva posición. No debe ser {@code null}.
     */
    public void setLocation(Location location)
    {
        this.location = location;
    }

    /**
     * Suma las recargas registradas en los docks de la estación.
     * @return Número total de recargas realizadas.
     */
    public int getCountChargesBikes()
    {
        int totalRecargas = 0;
        for (Dock dockEstacion : docks) {
            totalRecargas += dockEstacion.getNumerEVRecharged();
        }
        return totalRecargas;
    }

    /**
     * Devuelve el resumen de la estación, seguido de sus docks y sus historiales.
     * @return Información de la estación y de sus puntos de carga.
     */
    @Override
    public String toString()
    {
        this.docks.sort(new ComparatorChargeSpeed().reversed()
                .thenComparing(new ComparatorChargingFee())
                .thenComparing(new ComparatorDocksId()));
        String detalleEstacion = "(" + this.getClass().getName() + ": " + this.idStation + ", "
                + this.getCountChargesBikes() + ", " + this.location + ")";
        for (Dock dockEstacion : docks) {
            detalleEstacion += "\n" + dockEstacion;
        }
        return detalleEstacion;
    }

}
