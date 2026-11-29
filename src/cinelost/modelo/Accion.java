package cinelost.modelo;

import java.io.Serializable;

public class Accion implements Serializable {

    private static final long serialVersionUID = 1L;

    public static final String EDICION = "Edición";
    public static final String DEVOLUCION = "Devolución";

    private final String tipo;
    private final ObjetoPerdido copiaObjeto;
    private final Reclamo reclamo;

    public Accion(String tipo, ObjetoPerdido copiaObjeto, Reclamo reclamo) {
        this.tipo = tipo;
        this.copiaObjeto = copiaObjeto;
        this.reclamo = reclamo;
    }

    public String getTipo() {
        return tipo;
    }

    public ObjetoPerdido getCopiaObjeto() {
        return copiaObjeto;
    }

    public Reclamo getReclamo() {
        return reclamo;
    }
}
