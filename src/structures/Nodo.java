/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package structures;

/**
 *
 * @author ANIBAL
 */
public class Nodo<T> {
    public T dato;
    public Nodo<T> siguiente;
    public Nodo<T> anterior; // Se usa para Lista Doble y Circular

    public Nodo(T dato) {
        this.dato = dato;
        this.siguiente = null;
        this.anterior = null;
    }
}
