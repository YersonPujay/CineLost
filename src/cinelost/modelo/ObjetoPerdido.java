package cinelost.modelo;
import java.io.Serializable;
import java.time.LocalDate;
public class ObjetoPerdido implements Serializable {
    private static final long serialVersionUID = 1L;
    private final String codigo;
    private String descripcion, categoria, sede, area, operador, rutaFoto;
    private LocalDate fecha;
    private EstadoObjeto estado;
    public ObjetoPerdido(String codigo, String descripcion, String categoria,
            String sede, String area, LocalDate fecha, String operador, String rutaFoto) {
        this.codigo=codigo; this.descripcion=descripcion; this.categoria=categoria;
        this.sede=sede; this.area=area; this.fecha=fecha; this.operador=operador;
        this.rutaFoto=rutaFoto; this.estado=EstadoObjeto.GUARDADO;
    }
    public String getCodigo(){return codigo;}
    public String getDescripcion(){return descripcion;}
    public String getCategoria(){return categoria;}
    public String getSede(){return sede;}
    public String getArea(){return area;}
    public LocalDate getFecha(){return fecha;}
    public String getOperador(){return operador;}
    public String getRutaFoto(){return rutaFoto;}
    public EstadoObjeto getEstado(){return estado;}
    public void setEstado(EstadoObjeto estado){
        if(estado==null) throw new IllegalArgumentException("Seleccione un estado.");
        this.estado=estado;
    }
    public void actualizarDatos(String descripcion,String categoria,String area,
            LocalDate fecha,String rutaFoto){
        this.descripcion=descripcion; this.categoria=categoria; this.area=area;
        this.fecha=fecha; this.rutaFoto=rutaFoto;
    }
    public ObjetoPerdido copia(){
        ObjetoPerdido o=new ObjetoPerdido(codigo,descripcion,categoria,sede,area,fecha,operador,rutaFoto);
        o.estado=estado; return o;
    }
}
