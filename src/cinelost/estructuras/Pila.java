package cinelost.estructuras;

import java.io.Serializable;

public class Pila<T> implements Serializable {

    private static final long serialVersionUID = 1L;
    private Nodo<T> tope;
    private int tamano;

    public void push(T dato) {
        Nodo<T> nuevo = new Nodo<>(dato);
        nuevo.setSiguiente(tope);
        tope = nuevo;
        tamano++;
    }

    public T pop() {
        if (tope == null) {
            return null;
        }

        T dato = tope.getDato();
        tope = tope.getSiguiente();
        tamano--;
        return dato;
    }

    public T verTope() {
        if (tope == null) {
            return null;
        }
        return tope.getDato();
    }

    public int getTamano() {
        return tamano;
    }

    public boolean estaVacia() {
        return tope == null;
    }
}
