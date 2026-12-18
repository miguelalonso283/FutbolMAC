package org.example.futbolmacjavafx.dao;

import org.example.futbolmacjavafx.modelo.Jugador;
import org.example.futbolmacjavafx.modelo.Pais;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

import static org.example.futbolmacjavafx.config.Conexion.conectar;
import static org.example.futbolmacjavafx.config.Conexion.desconectar;

public class PaisBD {

    public static List<Pais> consultarPaises() {
        List<Pais> paises = new ArrayList<>();
        ResultSet rs;
        try {
            Connection conexion = conectar();
            Statement st = conexion.createStatement();
            String sql = "SELECT id_pais, nombre_pais FROM pais ORDER BY nombre_pais";
            rs = st.executeQuery(sql);
            while (rs.next()) {
                Pais pais = new Pais();
                pais.setIdPais(rs.getInt(1));
                pais.setNombrePais(rs.getString(2));
                paises.add(pais);
            }
            desconectar();
        } catch (SQLException e) {
            System.out.println("Error al consultar países: " + e.getMessage());
        }
        return paises;
    }

    public static int insertarPais(Pais pais) {
        int resultado = 0;
        try {
            Connection conexion = conectar();
            String sql = "INSERT INTO pais (nombre_pais) VALUES (?)";
            PreparedStatement ps = conexion.prepareStatement(sql);
            ps.setString(1, pais.getNombrePais());

            resultado = ps.executeUpdate();
            desconectar();
        } catch (SQLException e) {
            System.out.println("Error al insertar país: " + e.getMessage());
        }
        return resultado;
    }

    public static int modificarPais(Pais pais) {
        int resultado = 0;
        try {
            Connection conexion = conectar();
            String sql = "UPDATE pais SET nombre_pais = ? WHERE id_pais = ?";
            PreparedStatement ps = conexion.prepareStatement(sql);
            ps.setString(1, pais.getNombrePais());
            ps.setInt(2, pais.getIdPais());

            resultado = ps.executeUpdate();
            desconectar();
        } catch (SQLException e) {
            System.out.println("Error al modificar país: " + e.getMessage());
        }
        return resultado;
    }

    public static int eliminarPais(int idPais) {
        int resultado = 0;
        try {
            Connection conexion = conectar();
            String sql = "DELETE FROM pais WHERE id_pais = ?";
            PreparedStatement ps = conexion.prepareStatement(sql);
            ps.setInt(1, idPais);

            resultado = ps.executeUpdate();
            desconectar();
        } catch (SQLException e) {
            System.out.println("Error al eliminar país: " + e.getMessage());
        }
        return resultado;
    }

    // Jugadores que tienen este país como nacionalidad (el JOIN de la relación muchos a muchos)
    public static List<Jugador> consultarJugadoresPorPais(int idPais) {
        List<Jugador> listaJugadores = new ArrayList<>();
        try {
            Connection conexion = conectar();
            String sql = "SELECT j.id_jugador, j.nombreJugador, j.apellidos FROM jugadores j " +
                    "INNER JOIN nacionalidad n ON j.id_jugador = n.jugador_id " +
                    "WHERE n.pais_id = ?";
            PreparedStatement ps = conexion.prepareStatement(sql);
            ps.setInt(1, idPais);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Jugador jugador = new Jugador();
                jugador.setIdJugador(rs.getInt(1));
                jugador.setNombreJugador(rs.getString(2));
                jugador.setApellidos(rs.getString(3));
                listaJugadores.add(jugador);
            }
            desconectar();
        } catch (SQLException e) {
            System.out.println("Error al consultar jugadores por país: " + e.getMessage());
        }
        return listaJugadores;
    }

    public static int asignarJugadorAPais(int idPais, int idJugador) {
        int resultado = 0;
        try {
            Connection conexion = conectar();
            String sql = "INSERT INTO nacionalidad (jugador_id, pais_id) VALUES (?, ?)";
            PreparedStatement ps = conexion.prepareStatement(sql);
            ps.setInt(1, idJugador);
            ps.setInt(2, idPais);

            resultado = ps.executeUpdate();
            desconectar();
        } catch (SQLException e) {
            System.out.println("Error al asignar jugador a país: " + e.getMessage());
        }
        return resultado;
    }

    public static int quitarJugadorDePais(int idPais, int idJugador) {
        int resultado = 0;
        try {
            Connection conexion = conectar();
            String sql = "DELETE FROM nacionalidad WHERE jugador_id = ? AND pais_id = ?";
            PreparedStatement ps = conexion.prepareStatement(sql);
            ps.setInt(1, idJugador);
            ps.setInt(2, idPais);

            resultado = ps.executeUpdate();
            desconectar();
        } catch (SQLException e) {
            System.out.println("Error al quitar jugador de país: " + e.getMessage());
        }
        return resultado;
    }
}
