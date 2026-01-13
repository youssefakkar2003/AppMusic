/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package musicplatf;

/**
 *
 * @author T
 */


/**
 * POJO que representa una canción con su enlace directo a Google Drive
 */
public record Cancion(int id, String titulo, String idDrive, String artistaNombre) {}