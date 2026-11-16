import java.util.ArrayList;
import java.util.List;
/**
 * Prepara los datos de la simulación y ejecuta los turnos de las bicicletas.
 * Los escenarios SIMPLE, MEDIUM y ADVANCED crean 2, 5 y 8 bicicletas,
 * respectivamente, con 4 estaciones y 4 docks por estación.
 * @author DP Clasess
 * @version 2026
 */
public class EBikeDemo
{

    /** Número de filas de la ciudad. */
    public static final int MAXX = 20;
    /** Número de columnas de la ciudad. */
    public static final int MAXY = 20;

    /** Número de turnos de la simulación. */
    public static final int MAXSTEPS = 50;

    /** Compañía que gestiona las bicicletas y las estaciones. */
    private EBCompany company;

    /**
     * Bicicletas que participan en la simulación y están registradas en la compañía.
     * @see ElectricBike
     */
    private List<ElectricBike> bikes;

    /**
     * Estaciones de carga disponibles en la ciudad.
     * @see BikeStation
     */
    private List<BikeStation> stations;

    /** Escenario seleccionado para crear los datos iniciales. */
    private static final DemoType DEMO=DemoType.SIMPLE;

    /**
     * Crea la compañía y las listas de la demo y prepara los datos mediante {@link #reset()}.
     */
    public EBikeDemo()
    {
        this.company = new EBCompany("EBBike");
        this.bikes = new ArrayList<ElectricBike>();
        this.stations = new ArrayList<BikeStation>();
        this.reset();
    }

    /**
     * Ejecuta los turnos de la simulación y muestra la información final.
     */
    public void run()
    {
        // Ejecuta los turnos de la simulación.
        // En cada turno, cada bicicleta realiza su acción.
        for(int turnoActual = 0; turnoActual < MAXSTEPS; turnoActual++) {
            step(turnoActual);
        }
        this.showFinalInfo();
    }

    /**
     * Hace que cada bicicleta realice su acción en el turno indicado, por ID ascendente.
     * @param step Número del turno actual.
     */
    public void step(int step)
    {
        this.bikes.sort(new ComparatorEBIdBike());
        for (ElectricBike bicicletaActual : bikes) {
            bicicletaActual.act(step);
        }
    }

    /**
     * Vacía los datos anteriores y vuelve a crear bicicletas, estaciones y docks.
     * También calcula las rutas y muestra la información inicial.
     */
    public void reset()
    {
        bikes.clear();
        stations.clear();
        this.company.reset();
        createElectricBikes();
        createStations();
        createDocks();
        configureRoutes();
        this.showInitialInfo();
    }

    /**
     * Crea las bicicletas del escenario seleccionado y las registra en la compañía.
     * Las ordena por identificador con {@link ComparatorEBIdBike}.
     */
    private void createElectricBikes()
    {
        Location [] posicionesIniciales = {new Location(10,13), new Location(8,4), new Location(8,4), new Location(15,10),
                                new Location(1,1), new Location(2,2), new Location(11,13), new Location(14,16)};
        Location [] destinosFinales = {new Location(1,1), new Location(19,19), new Location(12,17), new Location(4,4),
                                        new Location(1,10), new Location(5,5), new Location(8,7), new Location(19,19)};

        for (int indiceBici=0;indiceBici < DEMO.getNumBikesToCreate();indiceBici++){
            ElectricBike nuevaBicicleta = new ElectricBike(company, posicionesIniciales[indiceBici],destinosFinales[indiceBici],("EBCC"+indiceBici),(indiceBici+1)*15);
            this.bikes.add(nuevaBicicleta);
            this.company.addElectricBike(nuevaBicicleta);
        }
        this.bikes.sort(new ComparatorEBIdBike());

    }

    /**
     * Crea las estaciones y las registra en la compañía.
     * Las ordena por identificador con {@link ComparatorBikeStationId}.
     */
    private void createStations()
    {
        Location [] posicionesEstaciones = {new Location(10,5), new Location(10,11), new Location(14,16), new Location(8,4)};

        for (int indiceEstacion=0;indiceEstacion<DEMO.getNumStationsToCreate();indiceEstacion++){
            BikeStation nuevaEstacion = new BikeStation("CC0" + indiceEstacion,posicionesEstaciones[indiceEstacion]);
            company.addBikeStation(nuevaEstacion);
            stations.add(nuevaEstacion);
        }

        this.stations.sort(new ComparatorBikeStationId());
    }

    /**
     * Crea los docks de cada estación y los ordena por velocidad descendente,
     * tarifa ascendente e identificador ascendente.
     */
    private void createDocks()
    {
        for (BikeStation estacionActual : stations){
            for (int indiceDock=0;indiceDock<DEMO.getNumDocksToCreate();indiceDock++){
                // Crea los docks con distintas velocidades y tarifas según el índice indiceDock.
                Dock nuevoDock = new Dock(estacionActual.getId() + "_00" + indiceDock,((indiceDock+1)*20),((indiceDock+1)*0.20f));
                estacionActual.addDock(nuevoDock);
            }
            estacionActual.getDocks().sort(new ComparatorChargeSpeed().reversed()
                    .thenComparing(new ComparatorChargingFee())
                    .thenComparing(new ComparatorDocksId()));
        }
    }

    /**
     * Calcula la ruta inicial de cada bicicleta y si necesita una parada para recargar.
     */
    private void configureRoutes()
    {
        for (ElectricBike bicicletaActual : bikes) {
            bicicletaActual.calculateRoute();
        }
    }

    /**
     * Muestra el nombre de la compañía, las bicicletas y las estaciones con sus docks.
     */
    private void showInitialInfo()
    {
        System.out.println("( Compañía " + this.company.getName() + " Cáceres )");
        System.out.println("(-------------------)");
        System.out.println("( Electric Bikes )");
        System.out.println("(-------------------)");

        this.bikes.sort(new ComparatorEBIdBike());
        for (ElectricBike bicicletaActual : bikes) {
            System.out.println(bicicletaActual);
        }

        System.out.println("(-------------------)");
        System.out.println("( Bike Stations )");
        System.out.println("(-------------------)");

        this.stations.sort(new ComparatorBikeStationId());
        for (BikeStation estacionActual : stations) {
            System.out.println(estacionActual);
        }

        System.out.println("(------------------)");
        System.out.println("( Simulation start )");
        System.out.println("(------------------)");
    }

    /**
     * Muestra las bicicletas por turno de llegada e identificador, junto con sus docks.
     * Las estaciones aparecen por recargas descendentes e identificador, con sus historiales.
     * Usa {@link ComparadorTurno} y {@link ComparatorBikesRecharged} para ordenar las listas.
     */
    private void showFinalInfo()
    {

        System.out.println("(-------------------)");
        System.out.println("( Final information )");
        System.out.println("(-------------------)");

        System.out.println("(-------------------)");
        System.out.println("( Electric Bikes )");
        System.out.println("(-------------------)");

        this.bikes.sort(new ComparadorTurno().thenComparing(new ComparatorEBIdBike()));
        for (ElectricBike bicicletaActual : bikes) {
            System.out.println(bicicletaActual);
            bicicletaActual.showDocks();
        }

        System.out.println("(-------------------)");
        System.out.println("( Bike Stations )");
        System.out.println("(-------------------)");

        this.stations.sort(new ComparatorBikesRecharged().reversed()
                .thenComparing(new ComparatorBikeStationId()));
        for (BikeStation estacionActual : this.stations) {
            System.out.println(estacionActual);
        }
    }

    /**
     * Crea una simulacion y ejecuta la simulación.
     */
    public static void main()
    {
        EBikeDemo simulacion = new EBikeDemo();
        simulacion.run();
    }
}
