package org.example.futbolmacjavafx.control;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.input.MouseEvent;
import org.example.futbolmacjavafx.dao.EquipoBD;
import org.example.futbolmacjavafx.modelo.Equipo;
import org.example.futbolmacjavafx.modelo.Jugador;

public class EquipoController {

    @FXML
    private TableView<Equipo> tablaEquipos;
    @FXML
    private TableColumn<Equipo, Integer> colId;
    @FXML
    private TableColumn<Equipo, String> colNombre;
    @FXML
    private TableColumn<Equipo, String> colSiglas;
    @FXML
    private TableColumn<Equipo, String> colCiudad;
    @FXML
    private TableColumn<Equipo, String> colEstadio;
    @FXML
    private TableColumn<Equipo, String> colLiga;

    @FXML
    private TableView<Jugador> tablaJugadoresDelEquipo;
    @FXML
    private TableColumn<Jugador, Integer> colJugadorId;
    @FXML
    private TableColumn<Jugador, String> colJugadorNombre;
    @FXML
    private TableColumn<Jugador, String> colJugadorApellidos;
    @FXML
    private TableColumn<Jugador, String> colJugadorPosicion;
    @FXML
    private TableColumn<Jugador, String> colJugadorDorsal;

    @FXML
    private TextField txtNombre;
    @FXML
    private TextField txtSiglas;
    @FXML
    private TextField txtCiudad;
    @FXML
    private TextField txtEstadio;
    @FXML
    private TextField txtLiga;

    private int idEquipoSeleccionado = 0;

    @FXML
    public void initialize() {
        colId.setCellValueFactory(new PropertyValueFactory<>("idEquipo"));
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombreEquipo"));
        colSiglas.setCellValueFactory(new PropertyValueFactory<>("siglas"));
        colCiudad.setCellValueFactory(new PropertyValueFactory<>("ciudad"));
        colEstadio.setCellValueFactory(new PropertyValueFactory<>("estadio"));
        colLiga.setCellValueFactory(new PropertyValueFactory<>("liga"));

        colJugadorId.setCellValueFactory(new PropertyValueFactory<>("idJugador"));
        colJugadorNombre.setCellValueFactory(new PropertyValueFactory<>("nombreJugador"));
        colJugadorApellidos.setCellValueFactory(new PropertyValueFactory<>("apellidos"));
        colJugadorPosicion.setCellValueFactory(new PropertyValueFactory<>("posicion"));
        colJugadorDorsal.setCellValueFactory(new PropertyValueFactory<>("dorsal"));

        cargarDatosTabla();
    }

    private void cargarDatosTabla() {
        ObservableList<Equipo> lista = FXCollections.observableArrayList(EquipoBD.consultarEquipos());
        tablaEquipos.setItems(lista);
    }

    @FXML
    public void guardar(ActionEvent actionEvent) {
        if (!txtNombre.getText().trim().isEmpty()) {
            Equipo equipo = new Equipo(0, txtNombre.getText().trim(), txtSiglas.getText().trim(),
                    txtCiudad.getText().trim(), txtEstadio.getText().trim(), txtLiga.getText().trim());
            if (EquipoBD.insertarEquipo(equipo) == 0) {
                aviso("No se pudo añadir el equipo. Revisa la consola para ver el motivo.");
                return;
            }
            cargarDatosTabla();
            limpiarFormulario(actionEvent);
        }
    }

    @FXML
    public void modificar(ActionEvent actionEvent) {
        if (idEquipoSeleccionado != 0 && !txtNombre.getText().trim().isEmpty()) {
            Equipo equipo = new Equipo(idEquipoSeleccionado, txtNombre.getText().trim(), txtSiglas.getText().trim(),
                    txtCiudad.getText().trim(), txtEstadio.getText().trim(), txtLiga.getText().trim());
            if (EquipoBD.modificarEquipo(equipo) == 0) {
                aviso("No se pudo modificar el equipo. Revisa la consola para ver el motivo.");
                return;
            }
            cargarDatosTabla();
            limpiarFormulario(actionEvent);
        }
    }

    @FXML
    public void eliminar(ActionEvent actionEvent) {
        if (idEquipoSeleccionado != 0) {
            if (EquipoBD.eliminarEquipo(idEquipoSeleccionado) == 0) {
                aviso("No se pudo eliminar el equipo. Puede que todavía tenga jugadores asociados.");
                return;
            }
            cargarDatosTabla();
            limpiarFormulario(actionEvent);
        }
    }

    @FXML
    public void limpiarFormulario(ActionEvent actionEvent) {
        txtNombre.clear();
        txtSiglas.clear();
        txtCiudad.clear();
        txtEstadio.clear();
        txtLiga.clear();
        idEquipoSeleccionado = 0;
        tablaEquipos.getSelectionModel().clearSelection();
        if (tablaJugadoresDelEquipo != null) {
            tablaJugadoresDelEquipo.getItems().clear();
        }
    }

    @FXML
    public void seleccionarFila(MouseEvent mouseEvent) {
        Equipo equipo = tablaEquipos.getSelectionModel().getSelectedItem();
        if (equipo != null) {
            idEquipoSeleccionado = equipo.getIdEquipo();
            txtNombre.setText(equipo.getNombreEquipo());
            txtSiglas.setText(equipo.getSiglas());
            txtCiudad.setText(equipo.getCiudad());
            txtEstadio.setText(equipo.getEstadio());
            txtLiga.setText(equipo.getLiga());
            ObservableList<Jugador> jugadores = FXCollections.observableArrayList(equipo.getListaJugadores());
            tablaJugadoresDelEquipo.setItems(jugadores);
        }
    }

    private void aviso(String mensaje) {
        new Alert(Alert.AlertType.WARNING, mensaje).showAndWait();
    }
}
