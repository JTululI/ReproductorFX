package structures;

import Model.Cancion;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author ANIBAL
 */
public class ArbolABB {

    private NodoABB raiz;

    public ArbolABB() {
        this.raiz = null;
    }

    // ==========================================
    // 1. INSERCIÓN
    // ==========================================
    public void insertar(Cancion cancion) {
        raiz = insertarRecursivo(raiz, cancion);
    }

    private NodoABB insertarRecursivo(NodoABB nodo, Cancion cancion) {
        // Si el espacio está vacío, insertamos el nuevo nodo aquí
        if (nodo == null) {
            return new NodoABB(cancion);
        }

        // Comparamos el nombre de la canción a insertar con la del nodo actual
        int comparacion = cancion.getNombre().compareToIgnoreCase(nodo.cancion.getNombre());

        if (comparacion < 0) {
            // Es alfabéticamente menor, va a la rama izquierda
            nodo.izquierdo = insertarRecursivo(nodo.izquierdo, cancion);
        } else if (comparacion > 0) {
            // Es alfabéticamente mayor, va a la rama derecha
            nodo.derecho = insertarRecursivo(nodo.derecho, cancion);
        }
        // Si la comparación es 0 (mismo nombre exacto), no lo insertamos para evitar duplicados exactos en este índice, 
        // o podrías modificarlo para que vaya a la derecha si aceptas canciones con el mismo nombre.

        return nodo;
    }

    // ==========================================
    // 2. BÚSQUEDA
    // ==========================================
    public Cancion buscarPorNombre(String nombre) {
        NodoABB resultado = buscarRecursivo(raiz, nombre);
        return (resultado != null) ? resultado.cancion : null;
    }

    private NodoABB buscarRecursivo(NodoABB nodo, String nombreBuscado) {
        // Caso base: llegamos a una hoja vacía o el árbol está vacío
        if (nodo == null) {
            return null;
        }

        System.out.println("Comparando Buscado: [" + nombreBuscado + "] con el Nodo: [" + nodo.cancion.getNombre() + "]");

        int comparacion = nombreBuscado.compareToIgnoreCase(nodo.cancion.getNombre());

        if (comparacion == 0) {
            return nodo; // ¡Canción encontrada!
        } else if (comparacion < 0) {
            // El nombre buscado es menor, buscamos por la izquierda
            return buscarRecursivo(nodo.izquierdo, nombreBuscado);
        } else {
            // El nombre buscado es mayor, buscamos por la derecha
            return buscarRecursivo(nodo.derecho, nombreBuscado);
        }
    }

    // ==========================================
    // BÚSQUEDA PARCIAL (DEVUELVE LISTA)
    // ==========================================
    public java.util.List<Cancion> buscarTodasPorParteDelNombre(String fragmento) {
        List<Cancion> resultados = new ArrayList<>();
        buscarTodasParcialRecursivo(raiz, fragmento.toLowerCase(), resultados);
        return resultados;
    }

    private void buscarTodasParcialRecursivo(Object nodo, String fragmento, List<Cancion> resultados) {
        if (nodo == null) {
            return;
        }

        // Hacemos el cast dependiendo de si estás en NodoAVL o NodoABB
        // (Usa NodoAVL si estás en ArbolAVL, y NodoABB si estás en ArbolABB)
        NodoABB nodoActual = (NodoABB) nodo;

        if (nodoActual.cancion.getNombre().toLowerCase().contains(fragmento)) {
            resultados.add(nodoActual.cancion);
        }

        buscarTodasParcialRecursivo(nodoActual.izquierdo, fragmento, resultados);
        buscarTodasParcialRecursivo(nodoActual.derecho, fragmento, resultados);
    }
    
    // ==========================================
    // GENERACIÓN DE GRAFO (GRAPHVIZ - DOT)
    // ==========================================
    public String generarDOT() {
        if (raiz == null) return "digraph G { \"Árbol Vacío\"; }";
        StringBuilder sb = new StringBuilder();
        sb.append("digraph ABB {\n");
        sb.append("node [shape=box, style=filled, fillcolor=lightblue, fontname=\"Arial\"];\n");
        generarDOTRecursivo(raiz, sb);
        sb.append("}\n");
        return sb.toString();
    }

    private void generarDOTRecursivo(NodoABB nodo, StringBuilder sb) {
        if (nodo == null) return;
        
        // Limpiamos las comillas del nombre para que Graphviz no se confunda
        String nombreNodo = nodo.cancion.getNombre().replace("\"", "'");
        sb.append("  \"").append(nombreNodo).append("\";\n"); // Declarar el nodo
        
        if (nodo.izquierdo != null) {
            String nombreIzq = nodo.izquierdo.cancion.getNombre().replace("\"", "'");
            sb.append("  \"").append(nombreNodo).append("\" -> \"").append(nombreIzq).append("\" [label=\"Izq\"];\n");
            generarDOTRecursivo(nodo.izquierdo, sb);
        }
        if (nodo.derecho != null) {
            String nombreDer = nodo.derecho.cancion.getNombre().replace("\"", "'");
            sb.append("  \"").append(nombreNodo).append("\" -> \"").append(nombreDer).append("\" [label=\"Der\"];\n");
            generarDOTRecursivo(nodo.derecho, sb);
        }
    }
}
