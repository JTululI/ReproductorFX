package utils;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import Model.Cancion;
/**
 *
 * @author ANIBAL
 */
public class LectorArchivos {
    // Método principal para iniciar la búsqueda
    public List<Cancion> cargarBiblioteca(String rutaRaiz) {
        List<Cancion> biblioteca = new ArrayList<>();
        File carpetaInicial = new File(rutaRaiz);

        if (carpetaInicial.exists() && carpetaInicial.isDirectory()) {
            buscarRecursivamente(carpetaInicial, biblioteca);
        }
        return biblioteca;
    }

    // El corazón del proceso: recursividad para subcarpetas 
    private void buscarRecursivamente(File carpeta, List<Cancion> lista) {
        File[] archivos = carpeta.listFiles();

        if (archivos != null) {
            for (File archivo : archivos) {
                if (archivo.isDirectory()) {
                    // Si es carpeta, entramos de nuevo (Recursión)
                    buscarRecursivamente(archivo, lista);
                } else if (archivo.getName().toLowerCase().endsWith(".mp3")) {
                    // Quitamos la extensión ".mp3" (los últimos 4 caracteres) del nombre
                    String nombreArchivo = archivo.getName();
                    String nombreSinExt = nombreArchivo.substring(0, nombreArchivo.length() - 4);

                    Cancion nuevaCancion = new Cancion(
                        nombreSinExt,               // Nombre limpio sin .mp3
                        "Artista Desconocido",      
                        "Álbum Desconocido", 
                        "Género Desconocido", 
                        0.0,                        
                        archivo.length(),           
                        archivo.getAbsolutePath(),  
                        2026                        
                    );
                    lista.add(nuevaCancion);
                }
            }
        }
    }
}
