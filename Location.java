import java.util.Objects;

/**
 * Representa una posición de la ciudad mediante las coordenadas x e y.
 * @author David J. Barnes and Michael Kölling
 * @author DP classes
 * @version 2026.10.13
 */
public class Location
{
    private int x;
    private int y;

    /**
     * Crea una posición a partir de sus coordenadas.
     * @param x Coordenada de la fila. No puede ser negativa.
     * @param y Coordenada de la columna. No puede ser negativa.
     * @throws IllegalArgumentException Si alguna coordenada es negativa.
     */
    public Location(int x, int y)
    {
        if(x < 0) {
            throw new IllegalArgumentException(
                        "Negative x-coordinate: " + x);
        }
        if(y < 0) {
            throw new IllegalArgumentException(
                        "Negative y-coordinate: " + y);
        }
        this.x = x;
        this.y = y;
    }

    /**
     * Obtiene la siguiente posición hacia el destino con un paso recto o diagonal.
     * @param destino Posición hacia la que se avanza.
     * @return Una nueva posición más cercana, o con las mismas coordenadas si ya está en el destino.
     */
    public Location nextLocation(Location destino)
    {
        Location siguientePosicion = new Location(this.x, this.y);

        if(this.x < destino.x) {
            siguientePosicion.x++;
        }
        else if(this.x > destino.x) {
            siguientePosicion.x--;
        }

        if(this.y < destino.y) {
            siguientePosicion.y++;
        }
        else if(this.y > destino.y) {
            siguientePosicion.y--;
        }

        return siguientePosicion;
    }

    /**
     * Calcula la distancia tomando la mayor de las diferencias absolutas entre ambos ejes.
     * @param destination Posición de destino.
     * @return Número de desplazamientos necesarios para llegar.
     */
    public int distance(Location destination)
    {
        int destino1 = this.x - destination.x;
        int destino2 = this.y - destination.y;
        int destinoFinal;

        if(destino1 < 0)
            destino1 = 0 - destino1;

        if(destino2 < 0)
            destino2 = 0 - destino2;

        if(destino1 > destino2)
            destinoFinal = destino1;
        else
            destinoFinal = destino2;

        return destinoFinal;
    }

    /**
     * Comprueba si otro objeto representa una posición con las mismas coordenadas.
     * @param obj Objeto con el que se compara.
     * @return {@code true} si tiene la misma clase y las mismas coordenadas.
     */
    @Override
    public boolean equals(Object obj)
    {
        if (this == obj)
            return true;
        if (obj == null)
            return false;
        if (getClass() != obj.getClass())
            return false;
        Location otraPosicion = (Location) obj;
        return x == otraPosicion.x && y == otraPosicion.y;
    }

    /**
     * Devuelve las coordenadas separadas por un guion.
     * @return Posición con el formato x-y.
     */
    @Override
    public String toString()
    {
        return x + "-" + y;
    }

    /**
     * Calcula un código hash a partir de las dos coordenadas.
     * @return Código hash coherente con {@link #equals(Object)}.
     */
    @Override
    public int hashCode()
    {
        return Objects.hash(Integer.valueOf(x), Integer.valueOf(y));
    }

    /**
     * Devuelve la coordenada de la fila.
     * @return Valor de x.
     */
    public int getX()
    {
        return x;
    }

    /**
     * Devuelve la coordenada de la columna.
     * @return Valor de y.
     */
    public int getY()
    {
        return y;
    }
}
