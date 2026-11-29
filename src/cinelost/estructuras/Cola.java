package cinelost.estructuras;

import java.io.Serializable;

public class Cola<T> implements Serializable {

    private static final long serialVersionUID = 1L;
    private Nodo<T> frente;
    private Nodo<T> fin;
    private int tamano;

    public void encolar(T dato) {
        Nodo<T> nuevo = new Nodo<>(dato);

        if (frente == null) {
            frente = nuevo;
        } else {
            fin.setSiguiente(nuevo);
        }

        fin = nuevo;
        tamano++;
    }

    public T desencolar() {
        if (frente == null) {
            return null;
        }

        T dato = frente.getDato();
        frente = frente.getSiguiente();

        if (frente == null) {
            fin = null;
        }

        tamano--;
        return dato;
    }

    public T verFrente() {
        if (frente == null) {
            return null;
        }
        return frente.getDato();
    }

    public Nodo<T> getFrente() {
        return frente;
    }

    public int getTamano() {
        return tamano;
    }

    public boolean estaVacia() {
        return frente == null;
    }
}
