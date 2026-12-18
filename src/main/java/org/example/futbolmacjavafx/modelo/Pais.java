package org.example.futbolmacjavafx.modelo;

import java.util.ArrayList;
import java.util.List;

public class Pais {
    private int idPais;
    private String nombrePais;
    private List<Jugador> listaJugadores;

    public Pais() {
        this.listaJugadores = new ArrayList<>();
    }

    public Pais(int idPais, String nombrePais) {
        this.idPais = idPais;
        this.nombrePais = nombrePais;
        this.listaJugadores = new ArrayList<>();
    }

    public int getIdPais() {
        return idPais;
    }

    public void setIdPais(int idPais) {
        this.idPais = idPais;
    }

    public String getNombrePais() {
        return nombrePais;
    }

    public void setNombrePais(String nombrePais) {
        this.nombrePais = nombrePais;
    }

    public List<Jugador> getListaJugadores() {
        return listaJugadores;
    }

    public void setListaJugadores(List<Jugador> listaJugadores) {
        this.listaJugadores = listaJugadores;
    }

    @Override
    public String toString() {
        return nombrePais;
    }
}
