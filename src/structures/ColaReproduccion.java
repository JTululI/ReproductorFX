package structures;

import Model.Cancion;
/**
 *
 * @author ANIBAL
 */
public class ColaReproduccion {
    private Nodo<Cancion> frente;
    private Nodo<Cancion> fin;
    private int tamano;

    public ColaReproduccion() {
        this.frente = null;
        this.fin = null;
        this.tamano = 0;
    }

    // Agregar canción a la cola (Enqueue)
    public void encolar(Cancion cancion) {
        Nodo<Cancion> nuevoNodo = new Nodo<>(cancion);
        if (estaVacia()) {
            frente = nuevoNodo;
            fin = nuevoNodo;
        } else {
            fin.siguiente = nuevoNodo;
            fin = nuevoNodo;
        }
        tamano++;
    }

    // Extraer la canción que toca reproducir (Dequeue)
    public Cancion desencolar() {
        if (estaVacia()) {
            return null;
        }
        Cancion cancion = frente.dato;
        frente = frente.siguiente;
        if (frente == null) {
            fin = null;
        }
        tamano--;
        return cancion;
    }

    public boolean estaVacia() {
        return frente == null;
    }

    public int getTamano() {
        return tamano;
    }
}
