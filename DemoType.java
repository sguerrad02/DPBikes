/**
 * Define los tres escenarios de la simulación y cuántas bicicletas,
 * estaciones y docks se crean en cada uno.
 * @author DP classes
 * @version 2025.20.10
 */
public enum DemoType
{
    /** Escenario sencillo: 2 bicicletas, 4 estaciones y 4 docks por estación. */
    SIMPLE ("SIMPLE DEMO", 2, 4, 4),
    /** Escenario intermedio: 5 bicicletas, 4 estaciones y 4 docks por estación. */
    MEDIUM ("MEDIUM DEMO", 5, 4, 4),
    /** Escenario avanzado: 8 bicicletas, 4 estaciones y 4 docks por estación. */
    ADVANCED ("ADVANCED DEMO", 8, 4, 4);
    
    /** Nombre del escenario. */
    private String name;
    /** Número de bicicletas que se crean. */
    private int numBikesToCreate;
    /** Número de estaciones que se crean. */
    private int numStationsToCreate;
    /** Número de docks de cada estación. */
    private int numDocksToCreate;
    
    /**
     * Guarda el nombre y las cantidades de objetos del escenario.
     * @param name Nombre del escenario.
     * @param numBikesToCreate Número de bicicletas.
     * @param numStationsToCreate Número de estaciones.
     * @param numDocksToCreate Número de docks por estación.
     */
    DemoType(String name, int numBikesToCreate, int numStationsToCreate, int numDocksToCreate){
        this.name = name;
        this.numBikesToCreate = numBikesToCreate;
        this.numStationsToCreate = numStationsToCreate;
        this.numDocksToCreate = numDocksToCreate;
    }
    
    /**
     * Devuelve el nombre del escenario.
     * @return Nombre de la demo.
     */
    public String getName(){
        return name;
    }
    
    /**
     * Indica cuántas bicicletas se crean en este escenario.
     * @return Número de bicicletas.
     */
    public int getNumBikesToCreate(){
        return numBikesToCreate;
    }
    
    /**
     * Indica cuántas estaciones se crean en este escenario.
     * @return Número de estaciones.
     */
    public int getNumStationsToCreate(){
        return numStationsToCreate;
    }
    
    /**
     * Indica cuántos docks se crean en cada estación.
     * @return Número de docks por estación.
     */
    public int getNumDocksToCreate(){
        return numDocksToCreate;
    }
}
