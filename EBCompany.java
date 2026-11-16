import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * Representa la compañía que gestiona las bicicletas suscritas y las estaciones de carga.
 * @author David J. Barnes and Michael Kölling
 * @author DP classes
 * @version 2026.10.13
 */
public class EBCompany
{
    /** Energía que consume una bicicleta en cada desplazamiento, en Wh. */
    public static final int MOVINGCOST = 5;

    private String name;
    private List<ElectricBike> subscribedBikes;
    private List<BikeStation> stations;

    /**
     * Crea una compañía con sus listas de bicicletas y estaciones vacías.
     * @param name Nombre de la compañía.
     */
    public EBCompany(String name)
    {
        this.name = name;
        this.subscribedBikes = new ArrayList<ElectricBike>();
        this.stations = new ArrayList<BikeStation>();
    }

    /**
     * Añade una bicicleta a la compañía.
     * @param nuevaBicicleta Bicicleta que se incorpora.
     */
    public void addElectricBike(ElectricBike nuevaBicicleta)
    {
        this.subscribedBikes.add(nuevaBicicleta);
    }

    /**
     * Añade una estación a la red de la compañía.
     * @param nuevaEstacion Estación que se incorpora.
     */
    public void addBikeStation(BikeStation nuevaEstacion)
    {
        this.stations.add(nuevaEstacion);
    }

    /**
     * Busca una estación por su identificador.
     * @param id Identificador que se busca.
     * @return Estación encontrada, o {@code null} si no existe.
     */
    public BikeStation getBikeStation(String id)
    {
        boolean hayCoincidencia = false;
        BikeStation estacionEncontrada = null;
        Iterator<BikeStation> iteradorEstaciones = this.stations.iterator();
        while(iteradorEstaciones.hasNext() && !hayCoincidencia) {
            BikeStation estacionActual = iteradorEstaciones.next();
            if(estacionActual.getId().equals(id)) {
                estacionEncontrada = estacionActual;
                hayCoincidencia = true;
            }
        }
        return estacionEncontrada;
    }

    /**
     * Busca una estación en una posición de la ciudad.
     * @param location Posición de la estación que se busca.
     * @return Estación encontrada, o {@code null} si no hay ninguna en esa posición.
     */
    public BikeStation getBikeStation(Location location)
    {
        boolean hayCoincidencia = false;
        BikeStation estacionEncontrada = null;
        int indiceEstacion = 0;
        while(indiceEstacion < this.stations.size() && !hayCoincidencia) {
            BikeStation estacionActual = this.stations.get(indiceEstacion);
            if(estacionActual.getLocation().equals(location)) {
                estacionEncontrada = estacionActual;
                hayCoincidencia = true;
            }
            indiceEstacion++;
        }
        return estacionEncontrada;
    }

    /**
     * Cuenta las estaciones que gestiona la compañía.
     * @return Número de estaciones.
     */
    public int getNumberOfStations()
    {
        return this.stations.size();
    }

    /**
     * Vacía las listas de bicicletas y estaciones de la compañía.
     */
    public void reset()
    {
        this.stations.clear();
        this.subscribedBikes.clear();
    }

    /**
     * Devuelve las estaciones gestionadas por la compañía.
     * @return Lista de estaciones.
     */
    public List<BikeStation> getStations()
    {
        return this.stations;
    }

    /**
     * Devuelve una copia de las bicicletas registradas en la compañía.
     * @return Bicicletas suscritas a la compañía.
     */
    public List<ElectricBike> getSubscribedBikes()
    {
        return new ArrayList<ElectricBike>(this.subscribedBikes);
    }

    /**
     * Devuelve el nombre de la compañía.
     * @return Nombre de la compañía.
     */
    public String getName()
    {
        return name;
    }

    /**
     * Cambia el nombre de la compañía.
     * @param name Nuevo nombre.
     */
    public void setName(String name)
    {
        this.name = name;
    }

}
