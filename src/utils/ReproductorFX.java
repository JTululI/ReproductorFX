package utils;

import java.io.File;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javax.swing.JProgressBar;
import javax.swing.SwingUtilities;
import java.util.function.BiConsumer;

public class ReproductorFX {
    private MediaPlayer mediaPlayer;
    private double volumenActual = 0.5;

    public void reproducir(String rutaArchivo, JProgressBar barraProgreso, Runnable alTerminar, java.util.function.BiConsumer<Double, Double> actualizadorTiempo) {
        try {
            File archivo = new File(rutaArchivo);
            String nuevaUri = archivo.toURI().toString();

            // 1. MAGIA: Verificar si es la misma canción que está pausada
            if (mediaPlayer != null && mediaPlayer.getMedia().getSource().equals(nuevaUri)) {
                if (mediaPlayer.getStatus() == MediaPlayer.Status.PAUSED) {
                    mediaPlayer.play();
                    return; // Salimos para no volver a cargarla desde cero
                }
            }

            // 2. DETENER la canción anterior ANTES de crear la nueva
            detener(); 

            // 3. Crear el nuevo reproductor con la nueva canción
            Media media = new Media(nuevaUri);
            mediaPlayer = new MediaPlayer(media);
            mediaPlayer.setVolume(volumenActual);

            // 4. Configurar qué hacer al terminar
            mediaPlayer.setOnEndOfMedia(() -> {
                if (alTerminar != null) {
                    SwingUtilities.invokeLater(alTerminar);
                }
            });

            // 5. Configurar el detector de errores
            mediaPlayer.setOnError(() -> {
                System.out.println("Error en archivo: " + rutaArchivo);
                System.out.println("Causa: " + mediaPlayer.getError().getMessage());
            });

            // 6. Conectar el tiempo de la canción con la barra de progreso Y etiquetas
            if (barraProgreso != null) {
                mediaPlayer.currentTimeProperty().addListener((observable, tiempoAnterior, tiempoActual) -> {
                    SwingUtilities.invokeLater(() -> {
                        double total = mediaPlayer.getTotalDuration().toMillis();
                        double actual = tiempoActual.toMillis();
                        if (total > 0) {
                            int porcentaje = (int) ((actual / total) * 100);
                            barraProgreso.setValue(porcentaje);
                        }
                        
                        // 🌟 ENVIAMOS LOS TIEMPOS A MAINFRAME
                        if (actualizadorTiempo != null) {
                            actualizadorTiempo.accept(actual, total);
                        }
                    });
                });
            }

            // 7. ¡Darle play!
            mediaPlayer.play();

        } catch (Exception e) {
            System.out.println("Error en JavaFX: " + e.getMessage());
        }
    }

    public void pausar() {
        if (mediaPlayer != null) {
            mediaPlayer.pause();
        }
    }

    public void detener() {
        if (mediaPlayer != null) {
            mediaPlayer.stop(); // stop() en JavaFX detiene Y resetea el tiempo interno a 0
        }
    }
    
    public void setVolumen(double volumen) {
        this.volumenActual = volumen;
        if (mediaPlayer != null) {
            mediaPlayer.setVolume(volumenActual);
        }
    }
    
    public void adelantarA(double porcentaje) {
        if (mediaPlayer != null && mediaPlayer.getStatus() != MediaPlayer.Status.UNKNOWN) {
            // Obtenemos la duración total de la canción
            javafx.util.Duration total = mediaPlayer.getTotalDuration();
            
            if (total.toMillis() > 0) {
                // Multiplicamos el total por el porcentaje (ej. 0.5 es la mitad)
                javafx.util.Duration nuevaPosicion = total.multiply(porcentaje);
                mediaPlayer.seek(nuevaPosicion); // ¡El reproductor salta a ese segundo!
            }
        }
    }
}