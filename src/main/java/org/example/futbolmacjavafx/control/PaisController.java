package org.example.futbolmacjavafx.control;

import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.input.MouseEvent;
import javafx.stage.FileChooser;
import org.example.futbolmacjavafx.dao.PaisDB;
import org.example.futbolmacjavafx.modelo.Pais;
import org.example.futbolmacjavafx.util.CsvImportador;

import java.io.File;
import java.io.IOException;

public class PaisController {

    @FXML private TableView<Pais> tablaPais;
    @FXML private TableColumn<Pais, Integer> colIdPais;
    @FXML private TableColumn<Pais, String> colNombrePais;
    @FXML private TextField txtNombrePais;

    public void initialize() {
        colIdPais.setCellValueFactory(new PropertyValueFactory<>("idPais"));
        colNombrePais.setCellValueFactory(new PropertyValueFactory<>("nombrePais"));
        cargarDatosTabla();
    }

    private void cargarDatosTabla() {
        tablaPais.setItems(FXCollections.observableArrayList(PaisDB.consultarPaises()));
    }

    public void guardar(ActionEvent actionEvent) {
        String nombre = txtNombrePais.getText().trim();
        if (nombre.isEmpty()) {
            aviso("Escribe el nombre del país.");
            return;
        }
        if (PaisDB.insertarPais(new Pais(0, nombre)) == 0) {
            aviso("No se pudo añadir. Puede que ese país ya exista.");
            return;
        }
        cargarDatosTabla();
        limpiar();
    }

    public void modificar(ActionEvent actionEvent) {
        Pais seleccionado = tablaPais.getSelectionModel().getSelectedItem();
        String nombre = txtNombrePais.getText().trim();
        if (seleccionado == null) {
            aviso("Selecciona un país de la tabla.");
            return;
        }
        if (nombre.isEmpty()) {
            aviso("El nombre no puede estar vacío.");
            return;
        }
        if (PaisDB.modificarPais(new Pais(seleccionado.getIdPais(), nombre)) == 0) {
            aviso("No se pudo actualizar. Puede que ya exista un país con ese nombre.");
            return;
        }
        cargarDatosTabla();
        limpiar();
    }

    public void eliminar(ActionEvent actionEvent) {
        Pais seleccionado = tablaPais.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            aviso("Selecciona un país de la tabla.");
            return;
        }
        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION,
                "¿Eliminar " + seleccionado.getNombrePais() + "?");
        if (confirmacion.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) {
            return;
        }
        if (PaisDB.eliminarPais(seleccionado.getIdPais()) == 0) {
            aviso("No se pudo eliminar. Puede que algún jugador tenga ese país como nacionalidad.");
            return;
        }
        cargarDatosTabla();
        limpiar();
    }

    public void limpiarFormulario(ActionEvent actionEvent) {
        limpiar();
    }

    public void seleccionarFila(MouseEvent mouseEvent) {
        Pais seleccionado = tablaPais.getSelectionModel().getSelectedItem();
        if (seleccionado != null) {
            txtNombrePais.setText(seleccionado.getNombrePais());
        }
    }

    private void limpiar() {
        txtNombrePais.clear();
        tablaPais.getSelectionModel().clearSelection();
    }

    private void aviso(String mensaje) {
        new Alert(Alert.AlertType.WARNING, mensaje).showAndWait();
    }

    public void importarCsv(ActionEvent actionEvent) {
        FileChooser fc = new FileChooser();
        fc.setTitle("Selecciona el CSV");
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV", "*.csv"));
        File fichero = fc.showOpenDialog(tablaPais.getScene().getWindow());
        if (fichero == null) return;

        try {
            int[] r = CsvImportador.importarPaises(fichero, "NOMPAIS"); // 0 = columna del nombre
            new Alert(Alert.AlertType.INFORMATION,
                    "Insertados: " + r[0] + "\nOmitidos (vacíos o repetidos): " + r[1]).showAndWait();
            cargarDatosTabla();
        } catch (IOException e) {
            aviso("No se pudo leer el fichero: " + e.getMessage());
        }
    }
}
