package cinelost.estructuras;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
public class ListaEnlazada<T> implements Serializable {
    private static final long serialVersionUID=1L;
    private Nodo<T> primero, ultimo;
    private int tamanio;
    public void agregar(T dato){
        Nodo<T> nuevo=new Nodo<>(dato);
        if(primero==null) primero=nuevo; else ultimo.siguiente=nuevo;
        ultimo=nuevo; tamanio++;
    }
    public List<T> aLista(){
        List<T> copia=new ArrayList<>();
        for(Nodo<T> n=primero;n!=null;n=n.siguiente) copia.add(n.dato);
        return copia;
    }
    public int tamanio(){return tamanio;}

    public Nodo<T> getPrimero() {
    return primero;
    }
}
