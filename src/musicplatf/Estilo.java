/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
// src/com/mycompany/musicplayer/Estilo.java
package musicplatf;



/**
 * POJO que representa un estilo musical (Rock, Pop, Electronic, etc.)
 */
public record Estilo(int id, String nombre, String descripcion, String imagenUrl) {}