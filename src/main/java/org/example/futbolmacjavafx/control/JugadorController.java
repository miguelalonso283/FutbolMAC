package org.example.futbolmacjavafx.control;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.input.MouseEvent;
import org.example.futbolmacjavafx.dao.EquipoBD;
import org.example.futbolmacjavafx.dao.JugadorBD;
import org.example.futbolmacjavafx.modelo.Equipo;
import org.example.futbolmacjavafx.modelo.Jugador;
import org.example.futbolmacjavafx.modelo.Pais;

import java.time.LocalDate;

public class JugadorController {

    @FXML
    private TableView<Jugador> tablaJugadores;
    @FXML
    private TableColumn<Jugador, Integer> colId;
    @FXML
    private TableColumn<Jugador, String> colNombre;
    @FXML
    private TableColumn<Jugador, String> colApellidos;
    @FXML
    private TableColumn<Jugador, LocalDate> colFecNac;
    @FXML
    private TableColumn<Jugador, String> colPosicion;
    @FXML
    private TableColumn<Jugador, String> colDorsal;
    @FXML
    private TableColumn<Jugador, Equipo> colEquipo;

    @FXML
    private TableView<Pais> tablaPaisesDelJugador;
    @FXML
    private TableColumn<Pais, Integer> colPaisId;
    @FXML
    private TableColumn<Pais, String> colPaisNombre;

    @FXML
    private TextField txtNombre;
    @FXML
    private TextField txtApellidos;
    @FXML
    private DatePicker dpFecNac;
    @FXML
    private TextField txtPosicion;
    @FXML
    private TextField txtDorsal;
    @FXML
    private ComboBox<Equipo> comboEquipos;

    private int idJugadorSeleccionado = 0;

    @FXML
    public void initialize() {
        colId.setCellValueFactory(new PropertyValueFactory<>("idJugador"));
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombreJugador"));
        colApellidos.setCellValueFactory(new PropertyValueFactory<>("apellidos"));
        colFecNac.setCellValueFactory(new PropertyValueFactory<>("fechaNacimiento"));
        colPosicion.setCellValueFactory(new PropertyValueFactory<>("posicion"));
        colDorsal.setCellValueFactory(new PropertyValueFactory<>("dorsal"));
        colEquipo.setCellValueFactory(new PropertyValueFactory<>("equipo"));

        colPaisId.setCellValueFactory(new PropertyValueFactory<>("idPais"));
        colPaisNombre.setCellValueFactory(new PropertyValueFactory<>("nombrePais"));

        cargarComboEquipos();
        cargarDatosTabla();
    }

    private void cargarComboEquipos() {
        ObservableList<Equipo> equipos = FXCollections.observableArrayList(EquipoBD.consultarEquipos());
        comboEquipos.setItems(equipos);
    }

    private void cargarDatosTabla() {
        ObservableList<Jugador> jugadores = FXCollections.observableArrayList(JugadorBD.consultarJugadores());
        tablaJugadores.setItems(jugadores);
    }

    @FXML
    public void guardar(ActionEvent actionEvent) {
        if (idJugadorSeleccionado != 0) {
            aviso("Ya hay un jugador seleccionado. Pulsa 'Modificar' o 'Limpiar' primero.");
            return;
        }

        if (!datosValidos()) {
            return;
        }

        Jugador jugador = new Jugador(
                0,
                txtNombre.getText().trim(),
                txtApellidos.getText().trim(),
                dpFecNac.getValue(),
                txtPosicion.getText().trim(),
                txtDorsal.getText().trim(),
                comboEquipos.getValue()
        );
        if (JugadorBD.insertarJugador(jugador) == 0) {
            aviso("No se pudo añadir el jugador. Revisa la consola para ver el motivo.");
            return;
        }
        cargarDatosTabla();
        limpiarFormulario(actionEvent);
    }

    @FXML
    public void modificar(ActionEvent actionEvent) {
        if (idJugadorSeleccionado != 0 && datosValidos()) {
            Jugador jugador = new Jugador(
                    idJugadorSeleccionado,
                    txtNombre.getText().trim(),
                    txtApellidos.getText().trim(),
                    dpFecNac.getValue(),
                    txtPosicion.getText().trim(),
                    txtDorsal.getText().trim(),
                    comboEquipos.getValue()
            );
            if (JugadorBD.modificarJugador(jugador) == 0) {
                aviso("No se pudo modificar el jugador. Revisa la consola para ver el motivo.");
                return;
            }
            cargarDatosTabla();
            limpiarFormulario(actionEvent);
        }
    }

    @FXML
    public void eliminar(ActionEvent actionEvent) {
        if (idJugadorSeleccionado != 0) {
            JugadorBD.eliminarJugador(idJugadorSeleccionado);
            cargarDatosTabla();
            limpiarFormulario(actionEvent);
        }
    }

    @FXML
    public void limpiarFormulario(ActionEvent actionEvent) {
        txtNombre.clear();
        txtApellidos.clear();
        dpFecNac.setValue(null);
        txtPosicion.clear();
        txtDorsal.clear();
        comboEquipos.setValue(null);
        idJugadorSeleccionado = 0;
        tablaJugadores.getSelectionModel().clearSelection();
        if (tablaPaisesDelJugador != null) {
            tablaPaisesDelJugador.getItems().clear();
        }
    }

    @FXML
    public void seleccionarFila(MouseEvent mouseEvent) {
        Jugador jugador = tablaJugadores.getSelectionModel().getSelectedItem();
        if (jugador != null) {
            idJugadorSeleccionado = jugador.getIdJugador();
            txtNombre.setText(jugador.getNombreJugador());
            txtApellidos.setText(jugador.getApellidos());
            dpFecNac.setValue(jugador.getFechaNacimiento());
            txtPosicion.setText(jugador.getPosicion() != null ? jugador.getPosicion() : "");
            txtDorsal.setText(jugador.getDorsal() != null ? jugador.getDorsal() : "");

            comboEquipos.setValue(null);
            if (jugador.getEquipo() != null) {
                for (Equipo e : comboEquipos.getItems()) {
                    if (e.getIdEquipo() == jugador.getEquipo().getIdEquipo()) {
                        comboEquipos.setValue(e);
                        break;
                    }
                }
            }
            ObservableList<Pais> paises = FXCollections.observableArrayList(jugador.getListaPaises());
            tablaPaisesDelJugador.setItems(paises);
        }
    }

    private boolean datosValidos() {
        if (txtNombre.getText().trim().isEmpty() || txtApellidos.getText().trim().isEmpty()) {
            aviso("Nombre y apellidos son obligatorios.");
            return false;
        }
        String dorsal = txtDorsal.getText().trim();
        if (!dorsal.isEmpty()) {
            try {
                Integer.parseInt(dorsal);
            } catch (NumberFormatException e) {
                aviso("El dorsal debe ser un número.");
                return false;
            }
        }
        return true;
    }

    private void aviso(String mensaje) {
        new Alert(Alert.AlertType.WARNING, mensaje).showAndWait();
    }
}
