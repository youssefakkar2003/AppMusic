package musicplatf;

import javax.sound.sampled.*;
import java.io.BufferedInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Clase para reproducir audio MP3 desde URL en un hilo separado.
 * Utiliza javax.sound.sampled para streaming.
 */
public class ReproductorAudio {
    private AudioInputStream audioStream;
    private SourceDataLine line;
    private ExecutorService executor;
    private boolean reproduciendo = false;

    /**
     * Reproduce una canción desde URL.
     * @param urlMp3 URL de Google Drive.
     */
    public void reproducir(String urlMp3) {
        if (reproduciendo) detener();
        executor = Executors.newSingleThreadExecutor();
        executor.submit(() -> {
            try {
                // Abrir stream desde URL
                URL url = new URL(urlMp3);
                InputStream inputStream = url.openStream();
                BufferedInputStream bufferedStream = new BufferedInputStream(inputStream);

                // Decodificar MP3 (requiere soporte; usar JavaSound para WAV/MP3 básico)
                audioStream = AudioSystem.getAudioInputStream(bufferedStream);
                AudioFormat format = audioStream.getFormat();
                DataLine.Info info = new DataLine.Info(SourceDataLine.class, format);
                line = (SourceDataLine) AudioSystem.getLine(info);
                line.open(format);
                line.start();

                reproduciendo = true;
                byte[] buffer = new byte[4096];
                int bytesRead;
                while ((bytesRead = audioStream.read(buffer)) != -1 && reproduciendo) {
                    line.write(buffer, 0, bytesRead);
                }
                detener();
            } catch (IOException | UnsupportedAudioFileException | LineUnavailableException e) {
                System.err.println("Error al reproducir: " + e.getMessage());
            }
        });
    }

    /**
     * Detiene la reproducción.
     */
    public void detener() {
        reproduciendo = false;
        if (line != null) {
            line.drain();
            line.close();
        }
        if (audioStream != null) {
            try {
                audioStream.close();
            } catch (IOException e) {
                // Ignorar
            }
        }
        if (executor != null) executor.shutdownNow();
    }

    /**
     * Verifica si está reproduciendo.
     * @return true si está activo.
     */
    public boolean isReproduciendo() {
        return reproduciendo;
    }
}