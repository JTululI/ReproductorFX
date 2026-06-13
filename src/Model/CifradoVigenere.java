package Model;

public class CifradoVigenere {

    // Método para cifrar
    public static String cifrar(String texto, String clave) {
        StringBuilder resultado = new StringBuilder();
        clave = clave.toUpperCase();
        int j = 0;
        
        for (int i = 0; i < texto.length(); i++) {
            char c = texto.charAt(i);
            // Ciframos solo caracteres imprimibles básicos para evitar romper el formato del archivo
            if (c >= 32 && c <= 126) {
                int textoFila = c - 32;
                int claveColumna = clave.charAt(j % clave.length()) - 32;
                int caracterCifrado = (textoFila + claveColumna) % 95 + 32;
                resultado.append((char) caracterCifrado);
                j++;
            } else {
                resultado.append(c); // Si es un salto de línea o tabulación, se deja igual
            }
        }
        return resultado.toString();
    }

    // Método para descifrar
    public static String descifrar(String textoCifrado, String clave) {
        StringBuilder resultado = new StringBuilder();
        clave = clave.toUpperCase();
        int j = 0;
        
        for (int i = 0; i < textoCifrado.length(); i++) {
            char c = textoCifrado.charAt(i);
            if (c >= 32 && c <= 126) {
                int textoFila = c - 32;
                int claveColumna = clave.charAt(j % clave.length()) - 32;
                int caracterDescifrado = (textoFila - claveColumna + 95) % 95 + 32;
                resultado.append((char) caracterDescifrado);
                j++;
            } else {
                resultado.append(c);
            }
        }
        return resultado.toString();
    }
}