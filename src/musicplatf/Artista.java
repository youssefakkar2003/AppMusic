// src/com/mycompany/musicplayer/Artista.java
package musicplatf;


/**
 * POJO que representa un artista o grupo musical
 */
public record Artista(int id, String nombre, String descripcion, String imagenUrl, int estiloId) {}