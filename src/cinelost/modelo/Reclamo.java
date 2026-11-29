package cinelost.modelo;

import java.io.Serializable;

public class Reclamo implements Serializable {

    private static final long serialVersionUID = 1L;

    public static final String PENDIENTE = "Pendiente";
    public static final String EN_ESPERA = "En espera";
    public static final String ENTREGADO = "Entregado";
    public static final String RECHAZADO = "Rechazado";

    private String codigoObjeto;
    private String codigoSolicitud;
    private final String nombre;
    private final String dni;
    private final String detalle;
    private final String fecha;
    private String telefono;
    private String sedeSolicitud;
    private String estado;
    private String entregadoPor;
    private String fechaEntrega;
    private String nombreReceptor;
    private String dniReceptor;
    private String motivoRechazo;

    public Reclamo(String codigoObjeto, String nombre, String dni,
                   String detalle, String fecha) {
        this(codigoObjeto, nombre, dni, detalle, fecha, PENDIENTE, "", "");
    }

    public Reclamo(String codigoObjeto, String nombre, String dni, String detalle,
                   String fecha, String estado, String entregadoPor, String fechaEntrega) {
        this.codigoObjeto = texto(codigoObjeto);
        this.nombre = nombre;
        this.dni = dni;
        this.detalle = detalle;
        this.fecha = fecha;
        this.estado = estado;
        this.entregadoPor = entregadoPor;
        this.fechaEntrega = fechaEntrega;
    }

    public Reclamo(String codigoObjeto, String nombre, String dni, String detalle,
                   String fecha, String telefono, String sedeSolicitud) {
        this(codigoObjeto, nombre, dni, detalle, fecha);
        this.telefono = texto(telefono);
        this.sedeSolicitud = texto(sedeSolicitud);
    }

    private static String texto(String valor) {
        return valor == null ? "" : valor.trim();
    }

    public String getCodigoSolicitud() { return texto(codigoSolicitud); }
    public String getCodigoObjeto() { return texto(codigoObjeto); }
    public String getNombre() { return nombre; }
    public String getDni() { return dni; }
    public String getDetalle() { return detalle; }
    public String getFecha() { return fecha; }
    public String getTelefono() { return texto(telefono); }
    public String getSedeSolicitud() { return texto(sedeSolicitud); }
    public String getEstado() { return estado; }
    public String getEntregadoPor() { return texto(entregadoPor); }
    public String getFechaEntrega() { return texto(fechaEntrega); }
    public String getNombreReceptor() { return texto(nombreReceptor); }
    public String getDniReceptor() { return texto(dniReceptor); }
    public String getMotivoRechazo() { return texto(motivoRechazo); }

    public void setEstado(String estado) { this.estado = estado; }
    public void setEntregadoPor(String operador) { this.entregadoPor = operador; }
    public void setFechaEntrega(String fecha) { this.fechaEntrega = fecha; }

    public void asignarCodigoSolicitud(String codigo) {
        String nuevo = texto(codigo);
        if (nuevo.isEmpty()) {
            throw new IllegalArgumentException("Falta el código de solicitud.");
        }
        if (!getCodigoSolicitud().isEmpty() && !getCodigoSolicitud().equals(nuevo)) {
            throw new IllegalStateException("Esta solicitud ya tiene un código.");
        }
        codigoSolicitud = nuevo;
    }

    public boolean tieneObjetoVinculado() {
        return !getCodigoObjeto().isEmpty();
    }

    public void ponerEnEspera() {
        if (!PENDIENTE.equals(estado) || tieneObjetoVinculado()) {
            throw new IllegalStateException(
                    "Solo puede esperar una solicitud pendiente sin objeto vinculado."
            );
        }
        estado = EN_ESPERA;
    }

    public void vincularObjeto(String codigo) {
        if ((!PENDIENTE.equals(estado) && !EN_ESPERA.equals(estado))
                || tieneObjetoVinculado()) {
            throw new IllegalStateException("Esta solicitud no admite otra vinculación.");
        }
        if (texto(codigo).isEmpty()) {
            throw new IllegalArgumentException("Ingresa el código del objeto.");
        }
        codigoObjeto = codigo.trim();
        estado = PENDIENTE;
    }

    public void registrarEntrega(String receptor, String documento,
                                 String operador, String fechaHora) {
        if (!PENDIENTE.equals(estado) || !tieneObjetoVinculado()) {
            throw new IllegalStateException("La entrega requiere un reclamo pendiente con objeto.");
        }
        if (texto(receptor).isEmpty()) {
            throw new IllegalArgumentException("Ingresa el nombre de quien recibe.");
        }
        if (!texto(documento).matches("[0-9]{8}")) {
            throw new IllegalArgumentException("El DNI del receptor debe tener 8 dígitos.");
        }
        if (texto(operador).isEmpty() || texto(fechaHora).isEmpty()) {
            throw new IllegalArgumentException("Falta el operador o la fecha de entrega.");
        }

        nombreReceptor = receptor.trim();
        dniReceptor = documento.trim();
        entregadoPor = operador.trim();
        fechaEntrega = fechaHora.trim();
        estado = ENTREGADO;
    }

    public void reabrirEntrega() {
        if (!ENTREGADO.equals(estado)) {
            throw new IllegalStateException("La solicitud no tiene una entrega vigente.");
        }
        nombreReceptor = "";
        dniReceptor = "";
        entregadoPor = "";
        fechaEntrega = "";
        estado = PENDIENTE;
    }

    public void registrarRechazo(String motivo) {
        if (!PENDIENTE.equals(estado) && !EN_ESPERA.equals(estado)) {
            throw new IllegalStateException("Este reclamo ya fue atendido.");
        }
        if (texto(motivo).isEmpty()) {
            throw new IllegalArgumentException("Escribe el motivo del rechazo.");
        }
        motivoRechazo = motivo.trim();
        estado = RECHAZADO;
    }
}