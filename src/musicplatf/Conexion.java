/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package musicplatf;

/**
 *
 * @author T
 */

import java.sql.*;
import java.util.ArrayList;

/**
 * Clase Singleton que gestiona la conexión a la base de datos MySQL online
 * y todas las consultas necesarias para la aplicación.
 */
public class Conexion {
    private static Conexion instance;
    private Connection conexion;

    private static final String URL = "jdbc:mysql://sql.freedb.tech:3306/freedb_mymusicdb"; // ejemplo
    private static final String USER = "freedb_alkdds";
    private static final String PASS = "4j3W$?wJ686&eJV";

    private Conexion() {
        try {
            conexion = DriverManager.getConnection(URL, USER, PASS);
            System.out.println("Conexión a base de datos exitosa");
        } catch (SQLException e) {
            javax.swing.JOptionPane.showMessageDialog(null,
                "No se pudo conectar a la base de datos online.\n" + e.getMessage(),
                "Error de conexión", javax.swing.JOptionPane.ERROR_MESSAGE);
        }
    }

    public static synchronized Conexion getInstance() {
        if (instance == null) {
            instance = new Conexion();
        }
        return instance;
    }

    public Connection getConnection() {
        return conexion;
    }

    // ====================== CONSULTAS ======================

    public ArrayList<Estilo> getEstilos() {
        ArrayList<Estilo> lista = new ArrayList<>();
        String sql = "SELECT * FROM estilos ORDER BY nombre";
        try (PreparedStatement ps = conexion.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(new Estilo(
                    rs.getInt("id"),
                    rs.getString("nombre"),
                    rs.getString("descripcion"),
                    rs.getString("imagen_url")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista;
    }

    public ArrayList<Artista> getArtistasPorEstilo(int idEstilo) {
        ArrayList<Artista> lista = new ArrayList<>();
        String sql = "SELECT * FROM artistas WHERE estilo_id = ? ORDER BY nombre";
        try (PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setInt(1, idEstilo);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(new Artista(
                        rs.getInt("id"),
                        rs.getString("nombre"),
                        rs.getString("descripcion"),
                        rs.getString("imagen_url"),
                        rs.getInt("estilo_id")
                    ));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista;
    }

    public ArrayList<Cancion> getCancionesPorArtista(int idArtista) {
        ArrayList<Cancion> lista = new ArrayList<>();
        String sql = """
            SELECT c.id, c.titulo, c.drive_id, a.nombre AS artista_nombre
            FROM canciones c
            JOIN artistas a ON c.artista_id = a.id
            WHERE c.artista_id = ?
            ORDER BY c.titulo
            """;
        try (PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setInt(1, idArtista);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(new Cancion(
                        rs.getInt("id"),
                        rs.getString("titulo"),
                        rs.getString("drive_id"),
                        rs.getString("artista_nombre")
                    ));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista;
    }
}