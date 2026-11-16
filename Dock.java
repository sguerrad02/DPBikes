import java.util.ArrayList;
import java.util.List;
/**
 * Representa un dock de carga situado en una {@link BikeStation}.
 * Guarda su velocidad, su tarifa, las bicicletas atendidas y la recaudación.
 * @author David J. Barnes and Michael Kölling
 * @author DP classes
 * @version 2026.10.13
 */
public class Dock
{
    private String idDock;
    private float chargingSpeed;
    private float chargingFee;
    private List<ElectricBike> bikesRecharged;
    private float amountCollected;
    private boolean free;

    /**
     * Crea un dock libre, sin recargas ni dinero recaudado.
     * @param id Identificador del dock.
     * @param speed Velocidad de carga.
     * @param fee Tarifa en euros por Wh.
     */
    public Dock(String id, int speed, float fee)
    {
        this.idDock = id;
        this.chargingSpeed = speed;
        this.chargingFee = fee;
        this.bikesRecharged = new ArrayList<ElectricBike>();
        this.amountCollected = 0;
        this.free = true;
    }

    /**
     * Devuelve los datos del dock y, a continuación, las bicicletas que ha recargado.
     * @return Resumen del dock con su historial de bicicletas.
     */
    @Override
    public String toString()
    {
        String textoVelocidad = "" + this.chargingSpeed;
        if(this.chargingSpeed == (int) this.chargingSpeed) {
            textoVelocidad = "" + (int) this.chargingSpeed;
        }
        String detalleDock = "(" + this.getClass().getName() + ": " + this.idDock + ", "
                + textoVelocidad + "wh, " + this.chargingFee + "€, "
                + this.bikesRecharged.size() + ", " + this.amountCollected + "€)";
        for (ElectricBike bicicletaCargada : bikesRecharged) {
            detalleDock += "\n" + bicicletaCargada;
        }
        return detalleDock;
    }

    /**
     * Cuenta las recargas registradas en el historial del dock.
     * @return Número de bicicletas registradas en el historial.
     */
    public int getNumerEVRecharged()
    {
        return this.bikesRecharged.size();
    }

    /**
     * Devuelve el dinero recaudado por el dock.
     * @return Recaudación acumulada en euros.
     */
    public float getAmountCollected()
    {
        return this.amountCollected;
    }

    /**
     * Devuelve una copia del historial de bicicletas recargadas.
     * @return Bicicletas en el orden en que se recargaron.
     */
    public List<ElectricBike> getBikesRecharged()
    {
        return new ArrayList<ElectricBike>(this.bikesRecharged);
    }

    /**
     * Llena la batería de una bicicleta, registra la recarga y suma su coste a la recaudación.
     * @param bicicleta Bicicleta que se recarga.
     * @return Coste de la recarga en euros.
     */
    public float recharge(ElectricBike bicicleta)
    {
        this.free = false;
        float importeRecarga = bicicleta.getEmpty() * this.chargingFee;
        bicicleta.rechargeFull();
        this.bikesRecharged.add(bicicleta);
        this.amountCollected += importeRecarga;
        this.free = true;
        return importeRecarga;
    }

    /**
     * Añade una bicicleta al historial de recargas del dock.
     * @param bicicleta Bicicleta que se registra.
     */
    public void addEBRecharged(ElectricBike bicicleta)
    {
        this.bikesRecharged.add(bicicleta);
    }

    /**
     * Devuelve la velocidad de carga del dock.
     * @return Velocidad de carga.
     */
    public float getChargingSpeed()
    {
        return chargingSpeed;
    }

    /**
     * Cambia la velocidad de carga del dock.
     * @param chargingSpeed Nueva velocidad de carga.
     */
    public void setChargingSpeed(float chargingSpeed)
    {
        this.chargingSpeed = chargingSpeed;
    }

    /**
     * Devuelve el precio de cargar un Wh en este dock.
     * @return Tarifa en euros por Wh.
     */
    public float getChargingFee()
    {
        return chargingFee;
    }

    /**
     * Cambia la tarifa de carga del dock.
     * @param chargingFee Nueva tarifa en euros por Wh.
     */
    public void setChargingFee(float chargingFee)
    {
        this.chargingFee = chargingFee;
    }

    /**
     * Indica si el dock está libre para realizar una recarga.
     * @return {@code true} si está libre; {@code false} si está ocupado.
     */
    public boolean isFree()
    {
        return free;
    }

    /**
     * Cambia la disponibilidad del dock.
     * @param free {@code true} para dejarlo libre; {@code false} para marcarlo como ocupado.
     */
    public void setFree(boolean free)
    {
        this.free = free;
    }

    /**
     * Devuelve el identificador del dock.
     * @return Identificador del dock.
     */
    public String getIdDock()
    {
        return idDock;
    }

    /**
     * Cambia el identificador del dock.
     * @param idDock Nuevo identificador.
     */
    public void setIdDock(String idDock)
    {
        this.idDock = idDock;
    }

}
