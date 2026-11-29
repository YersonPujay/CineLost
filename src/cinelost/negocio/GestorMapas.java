package cinelost.negocio;

import cinelost.modelo.MapaSede;

public class GestorMapas {

    private final MapaSede sanMiguel = crearMapaSanMiguel();
    private final MapaSede centroCivico = crearMapaCentroCivico();

    public MapaSede getMapa(String sede) {
        if (sede.equals("Centro Cívico")) {
            return centroCivico;
        }
        return sanMiguel;
    }

    private MapaSede crearMapaSanMiguel() {
        MapaSede mapa = new MapaSede("San Miguel");

        mapa.agregarArea("Entrada", 290, 330);
        mapa.agregarArea("Boletería", 110, 260);
        mapa.agregarArea("Dulcería", 470, 260);
        mapa.agregarArea("Hall principal", 290, 200);
        mapa.agregarArea("Baños", 110, 150);
        mapa.agregarArea("Patio de comidas", 470, 150);
        mapa.agregarArea("Sala 1", 110, 50);
        mapa.agregarArea("Sala 2", 290, 60);
        mapa.agregarArea("Sala 3", 470, 50);

        mapa.conectar("Entrada", "Boletería");
        mapa.conectar("Entrada", "Dulcería");
        mapa.conectar("Entrada", "Hall principal");
        mapa.conectar("Hall principal", "Boletería");
        mapa.conectar("Hall principal", "Dulcería");
        mapa.conectar("Hall principal", "Baños");
        mapa.conectar("Hall principal", "Patio de comidas");
        mapa.conectar("Hall principal", "Sala 1");
        mapa.conectar("Hall principal", "Sala 2");
        mapa.conectar("Hall principal", "Sala 3");

        return mapa;
    }

    private MapaSede crearMapaCentroCivico() {
        MapaSede mapa = new MapaSede("Centro Cívico");

        mapa.agregarArea("Entrada", 290, 330);
        mapa.agregarArea("Boletería", 120, 250);
        mapa.agregarArea("Dulcería", 460, 250);
        mapa.agregarArea("Hall principal", 290, 190);
        mapa.agregarArea("Baños", 120, 130);
        mapa.agregarArea("Patio de comidas", 460, 130);
        mapa.agregarArea("Sala 1", 150, 50);
        mapa.agregarArea("Sala 2", 430, 50);

        mapa.conectar("Entrada", "Boletería");
        mapa.conectar("Entrada", "Dulcería");
        mapa.conectar("Entrada", "Hall principal");
        mapa.conectar("Hall principal", "Boletería");
        mapa.conectar("Hall principal", "Dulcería");
        mapa.conectar("Hall principal", "Baños");
        mapa.conectar("Hall principal", "Patio de comidas");
        mapa.conectar("Hall principal", "Sala 1");
        mapa.conectar("Hall principal", "Sala 2");

        return mapa;
    }
}
