package cinelost.estructuras;
import java.io.Serializable;
import cinelost.modelo.ObjetoPerdido;
public class NodoArbol implements Serializable {
    private static final long serialVersionUID=1L;
    ObjetoPerdido dato; NodoArbol izquierdo,derecho;
    public NodoArbol(ObjetoPerdido dato){this.dato=dato;}
}
