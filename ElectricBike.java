import java.util.List;
import java.util.ArrayList;

/**
 * Representa una bicicleta eléctrica que se desplaza por la ciudad hacia un destino
 * y puede pasar por estaciones para recargar su batería.
 * @author David J. Barnes and Michael Kölling
 * @author DP classes
 * @version 2026.10.13
 */
public class ElectricBike
{
    private String idBike;
    private EBCompany company;
    private Location location;
    private Location targetLocation;
    private Location rechargeLocation;
    private int idleCount;
    private int batteryCapacity;
    private int batteryLevel;
    private int wsCharged;
    private int chargesCount;
    private float chargesCost;
    private List<Dock> docks;
    private int finalStep;
    private boolean paradaSinDock;

    /**
     * Crea una bicicleta con la batería llena y sin recargas registradas.
     * @param company Compañía a la que pertenece. No debe ser {@code null}.
     * @param location Posición inicial. No debe ser {@code null}.
     * @param targetLocation Destino final. No debe ser {@code null}.
     * @param id Identificador de la bicicleta.
     * @param batteryCapacity Capacidad máxima de la batería, en Wh.
     */
    public ElectricBike(EBCompany company, Location location, Location targetLocation, String id, int batteryCapacity)
    {
        this.company = company;
        this.location = location;
        this.targetLocation = targetLocation;
        this.idBike = id;
        this.batteryCapacity = batteryCapacity;
        this.idleCount = 0;
        this.batteryLevel = batteryCapacity;
        this.wsCharged = 0;
        this.chargesCount = 0;
        this.chargesCost = 0;
        this.docks = new ArrayList<Dock>();
        this.finalStep = 10000;
        this.paradaSinDock = false;
        if(this.location.equals(this.targetLocation)) {
            this.finalStep = 0;
        }
        this.rechargeLocation = null;
    }

    /**
     * Devuelve el identificador de la bicicleta.
     * @return Identificador de la bicicleta.
     */
    public String getIdBike()
    {
        return this.idBike;
    }

    /**
     * Devuelve la posición actual de la bicicleta.
     * @return Posición en la ciudad.
     */
    public Location getLocation()
    {
        return this.location;
    }

    /**
     * Devuelve la capacidad máxima de la batería.
     * @return Capacidad de la batería en Wh.
     */
    public int getBatteryCapacity()
    {
        return this.batteryCapacity;
    }

    /**
     * Devuelve la carga que queda en la batería.
     * @return Nivel actual de batería en Wh.
     */
    public int getBatteryLevel()
    {
        return this.batteryLevel;
    }

    /**
     * Devuelve la energía total recibida en las recargas.
     * @return Wh cargados desde la creación de la bicicleta.
     */
    public int getWsCharged()
    {
        return this.wsCharged;
    }

    /**
     * Devuelve el número de recargas realizadas.
     * @return Contador de recargas de la bicicleta.
     */
    public int getChargesCount()
    {
        return this.chargesCount;
    }

    /**
     * Devuelve el coste acumulado de las recargas.
     * @return Importe total en euros.
     */
    public float getChargesCost()
    {
        return this.chargesCost;
    }

    /**
     * Devuelve los turnos que la bicicleta ha estado inactiva.
     * @return Contador de inactividad.
     */
    public int getIdleCount()
    {
        return this.idleCount;
    }

    /**
     * Devuelve una copia del historial de docks utilizados.
     * @return Docks en el orden de las recargas.
     */
    public List<Dock> getDocks()
    {
        return new ArrayList<Dock>(this.docks);
    }

    /**
     * Devuelve el turno en el que la bicicleta llegó a su destino.
     * @return Turno de llegada, o 10000 si todavía no ha llegado.
     */
    public int getFinalStep()
    {
        return this.finalStep;
    }

    /**
     * Cambia el turno guardado para la llegada de la bicicleta.
     * @param finalStep Turno de llegada, o 10000 si todavía no ha llegado.
     */
    public void setFinalStep(int finalStep)
    {
        this.finalStep = finalStep;
    }

    /**
     * Cambia la posición actual de la bicicleta.
     * @param location Nueva posición. No debe ser {@code null}.
     */
    public void setLocation(Location location)
    {
        this.location = location;
    }

    /**
     * Devuelve el destino final de la bicicleta.
     * @return Posición a la que se dirige.
     */
    public Location getTargetLocation()
    {
        return this.targetLocation;
    }

    /**
     * Devuelve la posición de la estación elegida para recargar.
     * @return Posición de recarga, o {@code null} si no hay una parada prevista.
     */
    public Location getRechargingLocation()
    {
        return rechargeLocation;
    }

    /**
     * Cambia el destino final de la bicicleta.
     * @param location Nuevo destino. No debe ser {@code null}.
     */
    public void setTargetLocation(Location location)
    {
        this.targetLocation = location;
    }

    /**
     * Decide si la bicicleta puede ir directamente al destino o necesita buscar
     * una estación de recarga. Guarda la parada elegida en {@code rechargeLocation}.
     */
    public void calculateRoute()
    {
        if(!enoughBattery()) {
            calculateRechargingPosition();
        }
        else {
            this.rechargeLocation = null;
        }
    }

    /**
     * Devuelve la rutaPrevista prevista, incluyendo la estación intermedia cuando la hay.
     * @return Posición actual, parada opcional y destino, separados por flechas.
     */
    public String getStringRoute()
    {
        String rutaPrevista = this.location + " -> ";
        if(this.rechargeLocation != null) {
            rutaPrevista += this.rechargeLocation + " -> ";
        }
        rutaPrevista += this.targetLocation;
        return rutaPrevista;
    }

    /**
     * Comprueba si la batería alcanza para llegar al destino, con un consumo de 5 Wh por paso.
     * @return {@code true} si tiene energía suficiente; {@code false} en caso contrario.
     */
    public boolean enoughBattery()
    {
        return distanceToTheTargetLocation() * EBCompany.MOVINGCOST <= this.batteryLevel;
    }

    /**
     * Busca una estación alcanzable que dé el menor recorrido total hasta el destino.
     * En caso de empate conserva la primera analizada. Si no encuentra ninguna,
     * deja {@code rechargeLocation} a {@code null}.
     */
    public void calculateRechargingPosition()
    {
        List<BikeStation> estacionesCompania = this.company.getStations();
        int distanciaHastaEstacion;
        int distanciaHastaDestino;
        int menorRecorrido;
        BikeStation estacionElegida = null;
        BikeStation estacionCandidata;
        boolean hayEstacion = false;
        int indiceEstacion = 0;

        //Obtengo en "estacionElegida" la primera estación a la que puedo llegar.
        while(indiceEstacion < estacionesCompania.size() && !hayEstacion) {
            estacionCandidata = estacionesCompania.get(indiceEstacion);
            if(this.location.distance(estacionCandidata.getLocation()) * EBCompany.MOVINGCOST <= this.batteryLevel
                    && (!this.location.equals(estacionCandidata.getLocation())
                        || this.batteryLevel < this.batteryCapacity)) {
                hayEstacion = true;
                estacionElegida = estacionCandidata;
            }
            else {
                indiceEstacion++;
            }
        }

        //Si hay alguna que puedo alcanzar.
        if(hayEstacion) {
            //La obtenida en "estacionElegida" será la estacionElegida hasta ahora.
            distanciaHastaEstacion = this.location.distance(estacionElegida.getLocation());
            distanciaHastaDestino = estacionElegida.getLocation().distance(this.targetLocation);
            menorRecorrido = distanciaHastaEstacion + distanciaHastaDestino;

            for(; indiceEstacion < estacionesCompania.size(); indiceEstacion++) {
                estacionCandidata = estacionesCompania.get(indiceEstacion);
                distanciaHastaEstacion = this.location.distance(estacionCandidata.getLocation());
                distanciaHastaDestino = estacionCandidata.getLocation().distance(this.targetLocation);
                if(distanciaHastaEstacion * EBCompany.MOVINGCOST <= this.batteryLevel
                        && distanciaHastaEstacion + distanciaHastaDestino < menorRecorrido
                        && (!this.location.equals(estacionCandidata.getLocation())
                            || this.batteryLevel < this.batteryCapacity)) {
                    estacionElegida = estacionCandidata;
                    menorRecorrido = distanciaHastaEstacion + distanciaHastaDestino;
                }
            }

            this.rechargeLocation = estacionElegida.getLocation();
        }
        else {
            this.rechargeLocation = null;
        }
    }

    /**
     * Calcula cuántos desplazamientos hay desde la posición actual hasta el destino.
     * @return Distancia al destino final.
     */
    public int distanceToTheTargetLocation()
    {
        return this.location.distance(this.targetLocation);
    }

    /**
     * Calcula los Wh que faltan para llenar la batería.
     * @return Diferencia entre la capacidad y la carga actual.
     */
    public int getEmpty()
    {
        return this.batteryCapacity - this.batteryLevel;
    }

    /**
     * Deja la batería cargada hasta su capacidad máxima.
     */
    public void rechargeFull()
    {
        this.batteryLevel = this.batteryCapacity;
    }

    /**
     * Recarga en el primer dockElegido libre de la estación, registra los datos y recalcula la ruta.
     * Si no hay un dockElegido libre, deja la bicicleta parada hasta el final de la simulación.
     * @param station Estación en la que se encuentra la bicicleta.
     * @param step Número del turno actual.
     */
    public void recharge(BikeStation station, int step)
    {
        Dock dockElegido = station.getFreeDock();
        if(dockElegido != null) {
            int energiaRecargada = getEmpty();
            this.wsCharged += energiaRecargada;
            float importeRecarga = dockElegido.recharge(this);
            this.chargesCost += importeRecarga;
            this.docks.add(dockElegido);
            this.chargesCount++;
            calculateRoute();
            System.out.println("(step: " + step + " - " + this.getClass().getName() + ": "
                    + this.idBike + " recharges: " + energiaRecargada + "wh at dock: " + dockElegido.getIdDock()
                    + " with cost: " + importeRecarga + "€ ********)");
        }
        else {
            this.paradaSinDock = true;
        }
    }

    /**
     * Incrementa el contador de recargas de la bicicleta.
     */
    public void incrementCharges()
    {
        this.chargesCount++;
    }

    /**
     * Suma un importe al coste acumulado de las recargas.
     * @param cost Importe que se añade, en euros.
     */
    public void incrementChargesCost(float cost)
    {
        this.chargesCost += cost;
    }

    /**
     * Realiza la acción del turno y muestra el estado de la bicicleta.
     * Puede avanzar, recargar o permanecer inactiva según la ruta y la batería.
     * @param step Número del turno actual.
     */
    public void act(int step)
    {
        Location proximaPosicion = null;
        if(this.location.equals(this.targetLocation) || this.paradaSinDock) {
            this.idleCount++;
            System.out.println("(step: " + step + " - " + this.toString().replace("(", ""));
        }
        else {
            if(this.rechargeLocation == null) {
                if(!this.enoughBattery()) {
                    this.idleCount++;
                    System.out.println("(step: " + step + " - " + this.toString().replace("(", ""));
                }
                else {
                    proximaPosicion = this.location.nextLocation(this.targetLocation);
                    this.location = proximaPosicion;
                    reduceBatteryLevel();
                    if(proximaPosicion.equals(this.targetLocation)) {
                        System.out.println("(step: " + step + " - "
                                + this.getClass().getSimpleName() + ": "
                                + this.idBike + " at target destination ********)");
                        this.finalStep = step;
                    }
                    System.out.println("(step: " + step + " - " + this.toString().replace("(", ""));
                }
            }
            else {
                if(!this.location.equals(this.rechargeLocation)) {
                    proximaPosicion = this.location.nextLocation(this.rechargeLocation);
                    this.location = proximaPosicion;
                    reduceBatteryLevel();
                }
                if(this.location.equals(this.rechargeLocation)) {
                    this.recharge(this.company.getBikeStation(this.location), step);
                }
                System.out.println("(step: " + step + " - " + this.toString().replace("(", ""));
            }
        }
    }

    /**
     * Resta el consumo de un desplazamiento, definido en {@link EBCompany#MOVINGCOST}.
     * La batería no queda por debajo de cero.
     */
    public void reduceBatteryLevel()
    {
        this.batteryLevel -= EBCompany.MOVINGCOST;
        if(this.batteryLevel < 0) {
            this.batteryLevel = 0;
        }
    }

    /**
     * Muestra los identificadores de los docks utilizados, en el orden de las recargas.
     */
    public void showDocks()
    {
        for(Dock dockUtilizado : docks) {
            System.out.println("(Dock: " + dockUtilizado.getIdDock() + ")");
        }
    }

    /**
     * Devuelve el estado de la bicicleta: batería, recargas, coste, inactividad y posiciones.
     * @return Resumen de la bicicleta con su destino y la parada intermedia, si existe.
     */
    @Override
    public String toString()
    {
        String detalleBicicleta = "(" + this.getClass().getName() + ": " + this.idBike + ", "
                + this.batteryCapacity + "wh, " + this.batteryLevel + "wh, "
                + this.chargesCount + ", " + this.chargesCost + "€, "
                + this.idleCount + ", " + this.location + ", ";
        if(this.rechargeLocation != null) {
            detalleBicicleta += this.rechargeLocation + ", ";
        }
        detalleBicicleta += this.targetLocation + ")";
        return detalleBicicleta;
    }

}
