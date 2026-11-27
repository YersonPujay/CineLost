package cinelost.negocio;
import cinelost.modelo.*;
import cinelost.estructuras.*;
import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
public class GestorObjetos implements Serializable {
    private static final long serialVersionUID=1L;
    private ListaEnlazada<ObjetoPerdido> catalogo=new ListaEnlazada<>();
    private ArbolBusqueda indice=new ArbolBusqueda();
    private int correlativo;
    public String siguienteCodigo(){
        int n=correlativo+1;
        while(buscarPorCodigo(codigo(n))!=null) n++;
        return codigo(n);
    }
    private String codigo(int n){return String.format(Locale.ROOT,"OBJ-%06d",n);}
    private String obligatorio(String valor,String nombre){
        if(valor==null||valor.trim().isEmpty())
            throw new IllegalArgumentException("Complete "+nombre+".");
        return valor.trim();
    }
    private void validarFecha(LocalDate fecha){
        if(fecha==null||fecha.isAfter(LocalDate.now()))
            throw new IllegalArgumentException("La fecha debe ser válida y no futura.");
    }
    public ObjetoPerdido registrar(String descripcion,String categoria,String sede,
            String area,LocalDate fecha,String operador,String rutaFoto){
        descripcion=obligatorio(descripcion,"la descripción");
        categoria=obligatorio(categoria,"la categoría"); sede=obligatorio(sede,"la sede");
        area=obligatorio(area,"el área"); operador=obligatorio(operador,"el operador");
        validarFecha(fecha);
        String nuevoCodigo=siguienteCodigo();
        ObjetoPerdido o=new ObjetoPerdido(nuevoCodigo,descripcion,categoria,sede,area,fecha,
                operador,rutaFoto==null?"":rutaFoto.trim());
        indice.insertar(o); catalogo.agregar(o);
        correlativo=Integer.parseInt(nuevoCodigo.substring(4)); return o;
    }
    public ObjetoPerdido buscarPorCodigo(String codigo){return indice.buscar(codigo);}
    public List<ObjetoPerdido> listar(){return catalogo.aLista();}
    public List<ObjetoPerdido> filtrar(String descripcion,String sede,String categoria,
            LocalDate fecha,EstadoObjeto estado,String area){
        List<ObjetoPerdido> resultado=new ArrayList<>();
        String texto=descripcion==null?"":descripcion.trim().toLowerCase(Locale.ROOT);
        for(ObjetoPerdido o:catalogo.aLista()){
            if(!o.getDescripcion().toLowerCase(Locale.ROOT).contains(texto))continue;
            if(!coincide(sede,o.getSede())||!coincide(categoria,o.getCategoria())
                    ||!coincide(area,o.getArea()))continue;
            if(fecha!=null&&!fecha.equals(o.getFecha()))continue;
            if(estado!=null&&estado!=o.getEstado())continue;
            resultado.add(o);
        }
        return resultado;
    }
    private boolean coincide(String filtro,String dato){
        return filtro==null||filtro.trim().isEmpty()||filtro.trim().equalsIgnoreCase(dato);
    }
    // Devuelve una copia anterior para que el integrante 3 pueda registrar/deshacer la edición.
    public ObjetoPerdido editar(String codigo,String descripcion,String categoria,
            String area,LocalDate fecha,String rutaFoto){
        ObjetoPerdido o=buscarPorCodigo(codigo);
        if(o==null)throw new IllegalArgumentException("No existe el objeto.");
        if(o.getEstado()==EstadoObjeto.DEVUELTO)
            throw new IllegalArgumentException("No se puede editar un objeto devuelto.");
        descripcion=obligatorio(descripcion,"la descripción");
        categoria=obligatorio(categoria,"la categoría"); area=obligatorio(area,"el área");
        validarFecha(fecha); ObjetoPerdido anterior=o.copia();
        o.actualizarDatos(descripcion,categoria,area,fecha,rutaFoto==null?"":rutaFoto.trim());
        return anterior;
    }
    public List<ObjetoPerdido> ordenarPorInsercion(List<ObjetoPerdido> entrada,boolean porFecha){
        List<ObjetoPerdido> copia=new ArrayList<>(entrada);
        for(int i=1;i<copia.size();i++){
            ObjetoPerdido actual=copia.get(i); int j=i-1;
            while(j>=0&&comparar(copia.get(j),actual,porFecha)>0){
                copia.set(j+1,copia.get(j));j--;
            }
            copia.set(j+1,actual);
        }
        return copia;
    }
    private int comparar(ObjetoPerdido a,ObjetoPerdido b,boolean porFecha){
        if(porFecha){int c=a.getFecha().compareTo(b.getFecha());if(c!=0)return c;}
        return a.getCodigo().compareToIgnoreCase(b.getCodigo());
    }
    // Para el guardado del integrante 4: reconstruye catálogo e índice con las mismas referencias.
    public void cargarObjetos(List<ObjetoPerdido> objetos){
        if(objetos==null)throw new IllegalArgumentException("Lista de objetos nula.");
        ListaEnlazada<ObjetoPerdido> nueva=new ListaEnlazada<>();
        ArbolBusqueda nuevoIndice=new ArbolBusqueda(); int maximo=0;
        for(ObjetoPerdido o:objetos){
            if(o==null||o.getCodigo()==null||!o.getCodigo().matches("OBJ-[0-9]+"))
                throw new IllegalArgumentException("Registro o código inválido.");
            nuevoIndice.insertar(o);nueva.agregar(o);
            maximo=Math.max(maximo,Integer.parseInt(o.getCodigo().substring(4)));
        }
        catalogo=nueva;indice=nuevoIndice;correlativo=maximo;
    }
}
