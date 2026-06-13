package structures;

import Model.Cancion;

public class NodoAVL {
    public Cancion cancion;
    public NodoAVL izquierdo;
    public NodoAVL derecho;
    public int altura;
    
    public NodoAVL(Cancion cancion){
        this.cancion = cancion;
        this.izquierdo = null;
        this.derecho = null;
        this.altura = 1;
    }
}
