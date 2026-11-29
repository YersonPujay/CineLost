package cinelost.modelo;

import java.io.Serializable;

public class Movimiento implements Serializable {

    private static final long serialVersionUID = 1L;

    private final String fechaHora;
    private final String tipo;
    private final String codigoObjeto;
    private final String operador;
    private final String detalle;

    public Movimiento(String fechaHora, String tipo, String codigoObjeto, String operador, String detalle) {
        this.fechaHora = fechaHora;
        this.tipo = tipo;
        this.codigoObjeto = codigoObjeto;
        this.operador = operador;
        this.detalle = detalle;
    }

    public String getFechaHora() {
        return fechaHora;
    }

    public String getTipo() {
        return tipo;
    }

    public String getCodigoObjeto() {
        return codigoObjeto;
    }

    public String getOperador() {
        return operador;
    }

    public String getDetalle() {
        return detalle;
    }
}
