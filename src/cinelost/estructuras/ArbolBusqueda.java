package cinelost.estructuras;
import java.io.Serializable;
import cinelost.modelo.ObjetoPerdido;
public class ArbolBusqueda implements Serializable {
    private static final long serialVersionUID=1L;
    private NodoArbol raiz;
    public void insertar(ObjetoPerdido dato){
        if(raiz==null){raiz=new NodoArbol(dato);return;}
        NodoArbol actual=raiz;
        while(true){
            int c=dato.getCodigo().compareToIgnoreCase(actual.dato.getCodigo());
            if(c==0) throw new IllegalArgumentException("Código duplicado.");
            if(c<0){
                if(actual.izquierdo==null){actual.izquierdo=new NodoArbol(dato);return;}
                actual=actual.izquierdo;
            }else{
                if(actual.derecho==null){actual.derecho=new NodoArbol(dato);return;}
                actual=actual.derecho;
            }
        }
    }
    public ObjetoPerdido buscar(String codigo){
        if(codigo==null) return null;
        NodoArbol actual=raiz;
        while(actual!=null){
            int c=codigo.trim().compareToIgnoreCase(actual.dato.getCodigo());
            if(c==0) return actual.dato;
            actual=c<0?actual.izquierdo:actual.derecho;
        }
        return null;
    }
}
