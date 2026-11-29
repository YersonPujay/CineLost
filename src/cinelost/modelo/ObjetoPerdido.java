package cinelost.modelo;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalTime;

public class ObjetoPerdido implements Serializable {

    private static final long serialVersionUID = 1L;

    private final String codigo;
    private String descripcion;
    private String categoria;
    private String sede;
    private String area;
    private String operador;
    private String rutaFoto;
    private LocalDate fecha;
    private LocalTime horaHallazgo;
    private EstadoObjeto estado;

    public ObjetoPerdido(String codigo, String descripcion, String categoria,
                         String sede, String area, LocalDate fecha,
                         String operador, String rutaFoto) {
        this.codigo = codigo;
        this.operador = operador;
        this.estado = EstadoObjeto.GUARDADO;
        actualizarDatos(descripcion, categoria, sede, area, fecha, null, rutaFoto);
    }

    public String getCodigo() { return codigo; }
    public String getDescripcion() { return descripcion; }
    public String getCategoria() { return categoria; }
    public String getSede() { return sede; }
    public String getArea() { return area; }
    public LocalDate getFecha() { return fecha; }
    public LocalTime getHoraHallazgo() { return horaHallazgo; }
    public String getOperador() { return operador; }
    public String getRutaFoto() { return rutaFoto; }
    public EstadoObjeto getEstado() { return estado; }

    public void setHoraHallazgo(LocalTime horaHallazgo) {
        this.horaHallazgo = horaHallazgo;
    }

    public void setEstado(EstadoObjeto estado) {
        if (estado == null) {
            throw new IllegalArgumentException("Selecciona un estado.");
        }
        this.estado = estado;
    }

    public void actualizarDatos(String descripcion, String categoria, String area,
                                LocalDate fecha, String rutaFoto) {
        actualizarDatos(descripcion, categoria, sede, area, fecha, horaHallazgo, rutaFoto);
    }

    public void actualizarDatos(String descripcion, String categoria, String sede,
                                String area, LocalDate fecha, LocalTime hora,
                                String rutaFoto) {
        this.descripcion = descripcion;
        this.categoria = categoria;
        this.sede = sede;
        this.area = area;
        this.fecha = fecha;
        this.horaHallazgo = hora;
        this.rutaFoto = rutaFoto == null ? "" : rutaFoto.trim();
    }

    public ObjetoPerdido copia() {
        ObjetoPerdido copia = new ObjetoPerdido(
                codigo, descripcion, categoria, sede, area, fecha, operador, rutaFoto
        );
        copia.horaHallazgo = horaHallazgo;
        copia.estado = estado;
        return copia;
    }
}