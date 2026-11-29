package cinelost.modelo;

import cinelost.estructuras.ListaEnlazada;

public class Area {
    private final String nombre;
    private final int x;
    private final int y;
    private final ListaEnlazada<Area> vecinas = new ListaEnlazada<>();

    public Area(String nombre, int x, int y) {
        this.nombre = nombre;
        this.x = x;
        this.y = y;
    }

    public String getNombre() {
        return nombre;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public ListaEnlazada<Area> getVecinas() {
        return vecinas;
    }
}
