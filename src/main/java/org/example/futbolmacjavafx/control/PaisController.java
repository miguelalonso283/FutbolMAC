package org.example.futbolmacjavafx.control;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.input.MouseEvent;
import org.example.futbolmacjavafx.dao.JugadorBD;
import org.example.futbolmacjavafx.dao.PaisBD;
import org.example.futbolmacjavafx.modelo.Jugador;
import org.example.futbolmacjavafx.modelo.Pais;

public class PaisController {

    @FXML
    private TableView<Pais> tablaPaises;
    @FXML
    private TableColumn<Pais, Integer> colId;
    @FXML
    private TableColumn<Pais, String> colNombre;

    @FXML
    private TableView<Jugador> tablaJugadoresDePais;
    @FXML
    private TableColumn<Jugador, Integer> colJugadorId;
    @FXML
    private TableColumn<Jugador, String> colJugadorNombre;
    @FXML
    private TableColumn<Jugador, String> colJugadorApellidos;

    @FXML
    private TextField txtNombre;

    @FXML
    private ComboBox<Jugador> comboJugadoresDisponibles;

    private int idPaisSeleccionado = 0;

    @FXML
    public void initialize() {
        colId.setCellValueFactory(new PropertyValueFactory<>("idPais"));
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombrePais"));

        colJugadorId.setCellValueFactory(new PropertyValueFactory<>("idJugador"));
        colJugadorNombre.setCellValueFactory(new PropertyValueFactory<>("nombreJugador"));
        colJugadorApellidos.setCellValueFactory(new PropertyValueFactory<>("apellidos"));

        cargarDatosTabla();
        cargarComboJugadores();
    }

    private void cargarDatosTabla() {
        ObservableList<Pais> paises = FXCollections.observableArrayList(PaisBD.consultarPaises());
        tablaPaises.setItems(paises);
    }

    private void cargarComboJugadores() {
        ObservableList<Jugador> jugadores = FXCollections.observableArrayList(JugadorBD.consultarJugadores());
        comboJugadoresDisponibles.setItems(jugadores);
    }

    // Los jugadores de un país se consultan al seleccionarlo (hay muchos países y no hace falta
    // lanzar una consulta por cada uno al abrir la pantalla)
    private void cargarJugadoresDelPais() {
        ObservableList<Jugador> jugadores = FXCollections.observableArrayList(
                PaisBD.consultarJugadoresPorPais(idPaisSeleccionado));
        tablaJugadoresDePais.setItems(jugadores);
    }

    @FXML
    public void seleccionarFila(MouseEvent mouseEvent) {
        Pais pais = tablaPaises.getSelectionModel().getSelectedItem();
        if (pais != null) {
            idPaisSeleccionado = pais.getIdPais();
            txtNombre.setText(pais.getNombrePais());
            cargarJugadoresDelPais();
        }
    }

    @FXML
    public void asignarJugador(ActionEvent actionEvent) {
        Jugador jugadorSeleccionado = comboJugadoresDisponibles.getValue();
        if (idPaisSeleccionado == 0 || jugadorSeleccionado == null) {
            aviso("Selecciona un país en la tabla y un jugador en la lista desplegable.");
            return;
        }
        if (PaisBD.asignarJugadorAPais(idPaisSeleccionado, jugadorSeleccionado.getIdJugador()) == 0) {
            aviso("No se pudo añadir. Puede que el jugador ya tenga esa nacionalidad.");
            return;
        }
        comboJugadoresDisponibles.setValue(null);
        cargarJugadoresDelPais();
    }

    @FXML
    public void quitarJugador(ActionEvent actionEvent) {
        Jugador jugador = tablaJugadoresDePais.getSelectionModel().getSelectedItem();
        if (idPaisSeleccionado == 0 || jugador == null) {
            aviso("Selecciona un país y, en la tabla de jugadores, el jugador que quieres quitar.");
            return;
        }
        PaisBD.quitarJugadorDePais(idPaisSeleccionado, jugador.getIdJugador());
        cargarJugadoresDelPais();
    }

    @FXML
    public void guardar(ActionEvent actionEvent) {
        if (!txtNombre.getText().trim().isEmpty()) {
            Pais pais = new Pais(0, txtNombre.getText().trim());
            if (PaisBD.insertarPais(pais) == 0) {
                aviso("No se pudo añadir. Puede que ese país ya exista.");
                return;
            }
            cargarDatosTabla();
            limpiarFormulario(actionEvent);
        }
    }

    @FXML
    public void modificar(ActionEvent actionEvent) {
        if (idPaisSeleccionado != 0 && !txtNombre.getText().trim().isEmpty()) {
            Pais pais = new Pais(idPaisSeleccionado, txtNombre.getText().trim());
            if (PaisBD.modificarPais(pais) == 0) {
                aviso("No se pudo actualizar. Puede que ya exista un país con ese nombre.");
                return;
            }
            cargarDatosTabla();
            limpiarFormulario(actionEvent);
        }
    }

    @FXML
    public void eliminar(ActionEvent actionEvent) {
        if (idPaisSeleccionado != 0) {
            if (PaisBD.eliminarPais(idPaisSeleccionado) == 0) {
                aviso("No se pudo eliminar. Puede que algún jugador tenga ese país como nacionalidad.");
                return;
            }
            cargarDatosTabla();
            limpiarFormulario(actionEvent);
        }
    }

    @FXML
    public void limpiarFormulario(ActionEvent actionEvent) {
        txtNombre.clear();
        idPaisSeleccionado = 0;
        tablaPaises.getSelectionModel().clearSelection();
        tablaJugadoresDePais.getItems().clear();
        comboJugadoresDisponibles.setValue(null);
    }

    private void aviso(String mensaje) {
        new Alert(Alert.AlertType.WARNING, mensaje).showAndWait();
    }
}
