package org.example.futbolmacjavafx.modelo;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Jugador {
    private int idJugador;
    private String nombreJugador;
    private String apellidos;
    private LocalDate fechaNacimiento;
    private String posicion;
    private String dorsal;
    private Equipo equipo;
    private List<Pais> listaPaises;

    public Jugador() {
        this.listaPaises = new ArrayList<>();
    }

    public Jugador(int idJugador, String nombreJugador, String apellidos, LocalDate fechaNacimiento,
                   String posicion, String dorsal, Equipo equipo) {
        this.idJugador = idJugador;
        this.nombreJugador = nombreJugador;
        this.apellidos = apellidos;
        this.fechaNacimiento = fechaNacimiento;
        this.posicion = posicion;
        this.dorsal = dorsal;
        this.equipo = equipo;
        this.listaPaises = new ArrayList<>();
    }

    public int getIdJugador() {
        return idJugador;
    }

    public void setIdJugador(int idJugador) {
        this.idJugador = idJugador;
    }

    public String getNombreJugador() {
        return nombreJugador;
    }

    public void setNombreJugador(String nombreJugador) {
        this.nombreJugador = nombreJugador;
    }

    public String getApellidos() {
        return apellidos;
    }

    public void setApellidos(String apellidos) {
        this.apellidos = apellidos;
    }

    public LocalDate getFechaNacimiento() {
        return fechaNacimiento;
    }

    public void setFechaNacimiento(LocalDate fechaNacimiento) {
        this.fechaNacimiento = fechaNacimiento;
    }

    public String getPosicion() {
        return posicion;
    }

    public void setPosicion(String posicion) {
        this.posicion = posicion;
    }

    public String getDorsal() {
        return dorsal;
    }

    public void setDorsal(String dorsal) {
        this.dorsal = dorsal;
    }

    public Equipo getEquipo() {
        return equipo;
    }

    public void setEquipo(Equipo equipo) {
        this.equipo = equipo;
    }

    public List<Pais> getListaPaises() {
        return listaPaises;
    }

    public void setListaPaises(List<Pais> listaPaises) {
        this.listaPaises = listaPaises;
    }

    @Override
    public String toString() {
        return nombreJugador + " " + apellidos;
    }
}
