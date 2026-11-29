package cinelost.modelo;

import cinelost.estructuras.ListaEnlazada;
import java.util.List;

public class MapaSede {

    private final String sede;
    private final ListaEnlazada<Area> areas = new ListaEnlazada<>();

    public MapaSede(String sede) {
        this.sede = sede;
    }

    public String getSede() {
        return sede;
    }

    public ListaEnlazada<Area> getAreas() {
        return areas;
    }

    public void agregarArea(String nombre, int x, int y) {
        if (buscarArea(nombre) == null) {
            areas.agregar(new Area(nombre, x, y));
        }
    }

    public Area buscarArea(String nombre) {
        if (nombre == null) {
            return null;
        }

        String buscado = nombre.trim();

        for (Area area : areas.aLista()) {
            if (area.getNombre().equalsIgnoreCase(buscado)) {
                return area;
            }
        }

        return null;
    }

    public void conectar(String nombreA, String nombreB) {
        Area primera = buscarArea(nombreA);
        Area segunda = buscarArea(nombreB);

        if (primera == null || segunda == null) {
            throw new IllegalArgumentException(
                    "Ambas áreas deben existir antes de conectarlas."
            );
        }

        if (primera == segunda || primera.getVecinas().aLista().contains(segunda)) {
            return;
        }

        // Una conexión del mapa se puede recorrer en ambos sentidos.
        primera.getVecinas().agregar(segunda);
        segunda.getVecinas().agregar(primera);
    }

    public String[] getNombresAreas() {
        List<Area> lista = areas.aLista();
        String[] nombres = new String[lista.size()];

        for (int i = 0; i < lista.size(); i++) {
            nombres[i] = lista.get(i).getNombre();
        }

        return nombres;
    }
}