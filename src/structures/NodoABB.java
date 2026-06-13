package structures;

import Model.Cancion;

public class NodoABB {
    public Cancion cancion;
    public NodoABB izquierdo;
    public NodoABB derecho;
    
    public NodoABB(Cancion cancion){
        this.cancion = cancion;
        this.izquierdo = null;
        this.derecho = null;
    }
}
