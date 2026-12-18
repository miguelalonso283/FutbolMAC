package org.example.futbolmacjavafx.dao;

import org.example.futbolmacjavafx.modelo.Equipo;
import org.example.futbolmacjavafx.modelo.Jugador;
import org.example.futbolmacjavafx.modelo.Pais;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.example.futbolmacjavafx.config.Conexion.conectar;
import static org.example.futbolmacjavafx.config.Conexion.desconectar;

public class JugadorBD {

    public static List<Jugador> consultarJugadores() {
        List<Jugador> jugadores = new ArrayList<>();
        ResultSet rs;
        try {
            Connection conexion = conectar();
            Statement st = conexion.createStatement();
            String sql = "SELECT j.id_jugador, j.nombreJugador, j.apellidos, j.fech_nacimiento, " +
                    "j.posicion, j.dorsal, " +
                    "e.id_equipo, e.nombre_equipo, e.siglas, e.ciudad, e.estadio, e.liga " +
                    "FROM jugadores j LEFT JOIN equipos e ON j.equipo = e.id_equipo";
            rs = st.executeQuery(sql);
            while (rs.next()) {
                Jugador jugador = new Jugador();
                jugador.setIdJugador(rs.getInt("id_jugador"));
                jugador.setNombreJugador(rs.getString("nombreJugador"));
                jugador.setApellidos(rs.getString("apellidos"));

                Date fechaSql = rs.getDate("fech_nacimiento");
                jugador.setFechaNacimiento((fechaSql != null) ? fechaSql.toLocalDate() : null);

                jugador.setPosicion(rs.getString("posicion"));
                jugador.setDorsal(rs.getString("dorsal"));

                int idEquipo = rs.getInt("id_equipo");
                if (!rs.wasNull()) {   // jugador sin equipo -> equipo = null
                    jugador.setEquipo(new Equipo(idEquipo, rs.getString("nombre_equipo"),
                            rs.getString("siglas"), rs.getString("ciudad"),
                            rs.getString("estadio"), rs.getString("liga")));
                }
                jugadores.add(jugador);
            }
            desconectar();

            for (Jugador j : jugadores) {
                j.setListaPaises(consultarPaisesPorJugador(j.getIdJugador()));
            }

        } catch (SQLException e) {
            System.out.println("Error al consultar jugadores: " + e.getMessage());
        }
        return jugadores;
    }

    // Países de un jugador (el JOIN de la relación muchos a muchos)
    public static List<Pais> consultarPaisesPorJugador(int idJugador) {
        List<Pais> listaPaises = new ArrayList<>();
        try {
            Connection conexion = conectar();
            String sql = "SELECT p.id_pais, p.nombre_pais FROM pais p " +
                    "INNER JOIN nacionalidad n ON p.id_pais = n.pais_id " +
                    "WHERE n.jugador_id = ? ORDER BY p.nombre_pais";
            PreparedStatement ps = conexion.prepareStatement(sql);
            ps.setInt(1, idJugador);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Pais pais = new Pais();
                pais.setIdPais(rs.getInt("id_pais"));
                pais.setNombrePais(rs.getString("nombre_pais"));
                listaPaises.add(pais);
            }
            desconectar();
        } catch (SQLException e) {
            System.out.println("Error al consultar países por jugador: " + e.getMessage());
        }
        return listaPaises;
    }

    public static int insertarJugador(Jugador jugador) {
        int resultado = 0;
        try {
            Connection conexion = conectar();
            String sql = "INSERT INTO jugadores (nombreJugador, apellidos, fech_nacimiento, posicion, dorsal, equipo) " +
                    "VALUES (?, ?, ?, ?, ?, ?)";
            PreparedStatement ps = conexion.prepareStatement(sql);
            ps.setString(1, jugador.getNombreJugador());
            ps.setString(2, jugador.getApellidos());
            ps.setDate(3, fechaSql(jugador.getFechaNacimiento()));
            ps.setString(4, jugador.getPosicion());
            ps.setString(5, jugador.getDorsal());
            if (jugador.getEquipo() == null) {
                ps.setNull(6, Types.INTEGER);
            } else {
                ps.setInt(6, jugador.getEquipo().getIdEquipo());
            }

            resultado = ps.executeUpdate();
            desconectar();
        } catch (SQLException e) {
            System.out.println("Error al insertar jugador: " + e.getMessage());
        }
        return resultado;
    }

    public static int modificarJugador(Jugador jugador) {
        int resultado = 0;
        try {
            Connection conexion = conectar();
            String sql = "UPDATE jugadores SET nombreJugador = ?, apellidos = ?, fech_nacimiento = ?, " +
                    "posicion = ?, dorsal = ?, equipo = ? WHERE id_jugador = ?";
            PreparedStatement ps = conexion.prepareStatement(sql);
            ps.setString(1, jugador.getNombreJugador());
            ps.setString(2, jugador.getApellidos());
            ps.setDate(3, fechaSql(jugador.getFechaNacimiento()));
            ps.setString(4, jugador.getPosicion());
            ps.setString(5, jugador.getDorsal());
            if (jugador.getEquipo() == null) {
                ps.setNull(6, Types.INTEGER);
            } else {
                ps.setInt(6, jugador.getEquipo().getIdEquipo());
            }
            ps.setInt(7, jugador.getIdJugador());

            resultado = ps.executeUpdate();
            desconectar();
        } catch (SQLException e) {
            System.out.println("Error al modificar jugador: " + e.getMessage());
        }
        return resultado;
    }

    public static int eliminarJugador(int idJugador) {
        int resultado = 0;
        try {
            Connection conexion = conectar();

            // Primero sus nacionalidades (tabla intermedia), después el jugador
            PreparedStatement psNac = conexion.prepareStatement("DELETE FROM nacionalidad WHERE jugador_id = ?");
            psNac.setInt(1, idJugador);
            psNac.executeUpdate();

            PreparedStatement ps = conexion.prepareStatement("DELETE FROM jugadores WHERE id_jugador = ?");
            ps.setInt(1, idJugador);

            resultado = ps.executeUpdate();
            desconectar();
        } catch (SQLException e) {
            System.out.println("Error al eliminar jugador: " + e.getMessage());
        }
        return resultado;
    }

    private static Date fechaSql(LocalDate fecha) {
        return (fecha == null) ? null : Date.valueOf(fecha);
    }
}
