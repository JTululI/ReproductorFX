/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package structures;

import Model.Cancion;

/**
 *
 * @author ANIBAL
 */
public class ListaDoble {
    private Nodo<Cancion> cabeza;
    private Nodo<Cancion> cola;
    private int tamano;

    public ListaDoble() {
        this.cabeza = null;
        this.cola = null;
        this.tamano = 0;
    }

    // Insertar al final (útil al cargar la biblioteca)
    public void insertarAlFinal(Cancion cancion) {
        Nodo<Cancion> nuevoNodo = new Nodo<>(cancion);
        if (cabeza == null) {
            cabeza = nuevoNodo;
            cola = nuevoNodo;
        } else {
            cola.siguiente = nuevoNodo;
            nuevoNodo.anterior = cola;
            cola = nuevoNodo;
        }
        tamano++;
    }

    // Obtener la cabeza para iniciar la reproducción
    public Nodo<Cancion> getCabeza() {
        return cabeza;
    }

    public int getTamano() {
        return tamano;
    }
    
    // Método para eliminar un nodo específico de la lista
    public void eliminarPorNombre(String nombre) {
        Nodo<Cancion> aux = cabeza;
        while (aux != null) {
            if (aux.dato.getNombre().equals(nombre)) {
                // Si hay un nodo anterior, su siguiente ahora es el que le sigue a aux
                if (aux.anterior != null) {
                    aux.anterior.siguiente = aux.siguiente;
                } else {
                    // Si no hay anterior, significa que estamos borrando la cabeza
                    cabeza = aux.siguiente; 
                }
                
                // Si hay un nodo siguiente, su anterior ahora es el que está antes de aux
                if (aux.siguiente != null) {
                    aux.siguiente.anterior = aux.anterior;
                } else {
                    // Si no hay siguiente, estamos borrando la cola
                    cola = aux.anterior;
                }
                tamano--;
                break; // Terminamos porque ya lo borramos
            }
            aux = aux.siguiente;
        }
    }
}
