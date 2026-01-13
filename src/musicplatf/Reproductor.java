/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package musicplatf;

/**
 *
 * @author T
 */

import javax.sound.sampled.*;
import java.net.URL;

public class Reproductor {
    private static Reproductor instance;
    private Clip clip;

    private Reproductor() {}

    public static Reproductor getInstance() {
        if (instance == null) instance = new Reproductor();
        return instance;
    }

    public void reproducir(String idDrive) {
        detener();
        try {
            String url = "https://drive.google.com/uc?export=download&id=" + idDrive;
            AudioInputStream audioStream = AudioSystem.getAudioInputStream(new URL(url));
            clip = AudioSystem.getClip();
            clip.open(audioStream);
            clip.start();
        } catch (Exception e) {
            javax.swing.JOptionPane.showMessageDialog(null, "Error reproduciendo canción: " + e.getMessage());
        }
    }

    public void detener() {
        if (clip != null && clip.isRunning()) {
            clip.stop();
            clip.close();
        }
    }

    public void playPause() {
        if (clip != null) {
            if (clip.isRunning()) clip.stop();
            else clip.start();
        }
    }
}