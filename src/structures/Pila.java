package structures;

public class Pila<T> {
    private Nodo<T> tope;

    public Pila() {
        this.tope = null;
    }

    public void push(T dato) {
        Nodo<T> nuevo = new Nodo<>(dato);
        nuevo.siguiente = tope;
        tope = nuevo;
    }

    public T pop() {
        if (tope == null) return null;
        T dato = tope.dato;
        tope = tope.siguiente;
        return dato;
    }

    public boolean estaVacia() {
        return tope == null;
    }
}
