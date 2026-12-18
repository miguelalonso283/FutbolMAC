package org.example.futbolmacjavafx.dao;

import org.example.futbolmacjavafx.modelo.Equipo;
import org.example.futbolmacjavafx.modelo.Jugador;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

import static org.example.futbolmacjavafx.config.Conexion.conectar;
import static org.example.futbolmacjavafx.config.Conexion.desconectar;

public class EquipoBD {

    public static List<Equipo> consultarEquipos() {
        List<Equipo> equipos = new ArrayList<>();
        ResultSet rs;
        try {
            Connection conexion = conectar();
            Statement st = conexion.createStatement();
            String sql = "SELECT * FROM equipos";
            rs = st.executeQuery(sql);
            while (rs.next()) {
                Equipo equipo = new Equipo();
                equipo.setIdEquipo(rs.getInt(1));
                equipo.setNombreEquipo(rs.getString(2));
                equipo.setSiglas(rs.getString(3));
                equipo.setCiudad(rs.getString(4));
                equipo.setEstadio(rs.getString(5));
                equipo.setLiga(rs.getString(6));
                equipos.add(equipo);
            }
            desconectar();

            for (Equipo e : equipos) {
                e.setListaJugadores(consultarJugadoresPorEquipo(e.getIdEquipo()));
            }

        } catch (SQLException e) {
            System.out.println("Error al consultar equipos: " + e.getMessage());
        }
        return equipos;
    }

    public static List<Jugador> consultarJugadoresPorEquipo(int idEquipo) {
        List<Jugador> lista = new ArrayList<>();
        try {
            Connection conexion = conectar();
            String sql = "SELECT id_jugador, nombreJugador, apellidos, posicion, dorsal " +
                    "FROM jugadores WHERE equipo = ?";
            PreparedStatement ps = conexion.prepareStatement(sql);
            ps.setInt(1, idEquipo);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Jugador jugador = new Jugador();
                jugador.setIdJugador(rs.getInt("id_jugador"));
                jugador.setNombreJugador(rs.getString("nombreJugador"));
                jugador.setApellidos(rs.getString("apellidos"));
                jugador.setPosicion(rs.getString("posicion"));
                jugador.setDorsal(rs.getString("dorsal"));
                lista.add(jugador);
            }
            desconectar();
        } catch (SQLException e) {
            System.out.println("Error al consultar jugadores por equipo: " + e.getMessage());
        }
        return lista;
    }

    public static int insertarEquipo(Equipo equipo) {
        int resultado = 0;
        try {
            Connection conexion = conectar();
            String sql = "INSERT INTO equipos (nombre_equipo, siglas, ciudad, estadio, liga) VALUES (?, ?, ?, ?, ?)";
            PreparedStatement ps = conexion.prepareStatement(sql);
            ps.setString(1, equipo.getNombreEquipo());
            ps.setString(2, equipo.getSiglas());
            ps.setString(3, equipo.getCiudad());
            ps.setString(4, equipo.getEstadio());
            ps.setString(5, equipo.getLiga());

            resultado = ps.executeUpdate();
            desconectar();
        } catch (SQLException e) {
            System.out.println("Error al insertar equipo: " + e.getMessage());
        }
        return resultado;
    }

    public static int modificarEquipo(Equipo equipo) {
        int resultado = 0;
        try {
            Connection conexion = conectar();
            String sql = "UPDATE equipos SET nombre_equipo = ?, siglas = ?, ciudad = ?, estadio = ?, liga = ? " +
                    "WHERE id_equipo = ?";
            PreparedStatement ps = conexion.prepareStatement(sql);
            ps.setString(1, equipo.getNombreEquipo());
            ps.setString(2, equipo.getSiglas());
            ps.setString(3, equipo.getCiudad());
            ps.setString(4, equipo.getEstadio());
            ps.setString(5, equipo.getLiga());
            ps.setInt(6, equipo.getIdEquipo());

            resultado = ps.executeUpdate();
            desconectar();
        } catch (SQLException e) {
            System.out.println("Error al modificar equipo: " + e.getMessage());
        }
        return resultado;
    }

    public static int eliminarEquipo(int idEquipo) {
        int resultado = 0;
        try {
            Connection conexion = conectar();
            String sql = "DELETE FROM equipos WHERE id_equipo = ?";
            PreparedStatement ps = conexion.prepareStatement(sql);
            ps.setInt(1, idEquipo);

            resultado = ps.executeUpdate();
            desconectar();
        } catch (SQLException e) {
            System.out.println("Error al eliminar equipo: " + e.getMessage());
        }
        return resultado;
    }
}
