package structures;

import Model.Cancion;
import java.util.ArrayList;
import java.util.List;

public class ArbolAVL {

    private NodoAVL raiz;

    public ArbolAVL() {
        this.raiz = null;
    }

    private int obtenerAltura(NodoAVL nodo) {
        return (nodo == null) ? 0 : nodo.altura;
    }

    // Calcular el factor de equilibrio: diferencia de alturas entre izquierda y derecha
    private int obtenerBalance(NodoAVL nodo) {
        return (nodo == null) ? 0 : obtenerAltura(nodo.izquierdo) - obtenerAltura(nodo.derecho);
    }

    // ==========================================
    // ROTACIONES DE BALANCEO
    // ==========================================
    // Rotación a la derecha (Caso Izquierda-Izquierda)
    private NodoAVL rotarDerecha(NodoAVL y) {
        NodoAVL x = y.izquierdo;
        NodoAVL T2 = x.derecho;

        // Efectuar rotación
        x.derecho = y;
        y.izquierdo = T2;

        // Actualizar alturas
        y.altura = Math.max(obtenerAltura(y.izquierdo), obtenerAltura(y.derecho)) + 1;
        x.altura = Math.max(obtenerAltura(x.izquierdo), obtenerAltura(x.derecho)) + 1;

        return x; // Nueva raíz del subárbol
    }

    // Rotación a la izquierda (Caso Derecha-Derecha)
    private NodoAVL rotarIzquierda(NodoAVL x) {
        NodoAVL y = x.derecho;
        NodoAVL T2 = y.izquierdo;

        // Efectuar rotación
        y.izquierdo = x;
        x.derecho = T2;

        // Actualizar alturas
        x.altura = Math.max(obtenerAltura(x.izquierdo), obtenerAltura(x.derecho)) + 1;
        y.altura = Math.max(obtenerAltura(y.izquierdo), obtenerAltura(y.derecho)) + 1;

        return y; // Nueva raíz del subárbol
    }

    // ==========================================
    // INSERCIÓN CON BALANCEO AUTOMÁTICO
    // ==========================================
    public void insertar(Cancion cancion) {
        raiz = insertarRecursivo(raiz, cancion);
    }

    private NodoAVL insertarRecursivo(NodoAVL nodo, Cancion cancion) {
        // 1. Inserción normal de un ABB
        if (nodo == null) {
            return new NodoAVL(cancion);
        }

        int comparacion = cancion.getNombre().compareToIgnoreCase(nodo.cancion.getNombre());

        if (comparacion < 0) {
            nodo.izquierdo = insertarRecursivo(nodo.izquierdo, cancion);
        } else if (comparacion > 0) {
            nodo.derecho = insertarRecursivo(nodo.derecho, cancion);
        } else {
            return nodo; // No se permiten duplicados exactos
        }

        // 2. Actualizar la altura de este nodo ancestro
        nodo.altura = 1 + Math.max(obtenerAltura(nodo.izquierdo), obtenerAltura(nodo.derecho));

        // 3. Obtener el factor de balance para verificar si se desbalanceó
        int balance = obtenerBalance(nodo);

        // Si el nodo se desbalancea, existen 4 casos:
        // Caso Izquierda-Izquierda
        if (balance > 1 && cancion.getNombre().compareToIgnoreCase(nodo.izquierdo.cancion.getNombre()) < 0) {
            return rotarDerecha(nodo);
        }

        // Caso Derecha-Derecha
        if (balance < -1 && cancion.getNombre().compareToIgnoreCase(nodo.derecho.cancion.getNombre()) > 0) {
            return rotarIzquierda(nodo);
        }

        // Caso Izquierda-Derecha (Rotación doble)
        if (balance > 1 && cancion.getNombre().compareToIgnoreCase(nodo.izquierdo.cancion.getNombre()) > 0) {
            nodo.izquierdo = rotarIzquierda(nodo.izquierdo);
            return rotarDerecha(nodo);
        }

        // Caso Derecha-Izquierda (Rotación doble)
        if (balance < -1 && cancion.getNombre().compareToIgnoreCase(nodo.derecho.cancion.getNombre()) < 0) {
            nodo.derecho = rotarDerecha(nodo.derecho);
            return rotarIzquierda(nodo);
        }

        return nodo; // Retorna el puntero del nodo sin cambios si ya está balanceado
    }

    // ==========================================
    // BÚSQUEDA
    // ==========================================
    public Cancion buscarPorNombre(String nombre) {
        NodoAVL resultado = buscarRecursivo(raiz, nombre);
        return (resultado != null) ? resultado.cancion : null;
    }

    private NodoAVL buscarRecursivo(NodoAVL nodo, String nombreBuscado) {
        if (nodo == null) {
            return null;
        }

        int comparacion = nombreBuscado.compareToIgnoreCase(nodo.cancion.getNombre());

        if (comparacion == 0) {
            return nodo;
        } else if (comparacion < 0) {
            return buscarRecursivo(nodo.izquierdo, nombreBuscado);
        } else {
            return buscarRecursivo(nodo.derecho, nombreBuscado);
        }
    }

    // ==========================================
    // BÚSQUEDA PARCIAL (DEVUELVE LISTA)
    // ==========================================
    public List<Cancion> buscarTodasPorParteDelNombre(String fragmento) {
        List<Cancion> resultados = new ArrayList<>();
        buscarTodasParcialRecursivo(raiz, fragmento.toLowerCase(), resultados);
        return resultados;
    }

    private void buscarTodasParcialRecursivo(NodoAVL nodo, String fragmento, java.util.List<Cancion> resultados) {
        if (nodo == null) {
            return;
        }

        // Si el nombre contiene el fragmento, lo añadimos a la lista
        if (nodo.cancion.getNombre().toLowerCase().contains(fragmento)) {
            resultados.add(nodo.cancion);
        }

        // Buscamos por la izquierda y por la derecha
        buscarTodasParcialRecursivo(nodo.izquierdo, fragmento, resultados);
        buscarTodasParcialRecursivo(nodo.derecho, fragmento, resultados);
    }
    
    // ==========================================
    // GENERACIÓN DE GRAFO (GRAPHVIZ - DOT)
    // ==========================================
    public String generarDOT() {
        if (raiz == null) return "digraph G { \"Árbol Vacío\"; }";
        StringBuilder sb = new StringBuilder();
        sb.append("digraph AVL {\n");
        sb.append("node [shape=box, style=filled, fillcolor=lightgreen, fontname=\"Arial\"];\n"); // Color diferente para el AVL
        generarDOTRecursivo(raiz, sb);
        sb.append("}\n");
        return sb.toString();
    }

    private void generarDOTRecursivo(NodoAVL nodo, StringBuilder sb) {
        if (nodo == null) return;
        
        String nombreNodo = nodo.cancion.getNombre().replace("\"", "'");
        sb.append("  \"").append(nombreNodo).append("\";\n"); 
        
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
