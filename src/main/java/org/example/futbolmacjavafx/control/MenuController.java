package org.example.futbolmacjavafx.control;

import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.layout.AnchorPane;

import java.io.IOException;
import java.net.URL;

public class MenuController {

    @FXML
    private AnchorPane contentArea;

    @FXML
    public void mostrarEquipos(ActionEvent actionEvent) {
        cargarVista("/equipo-view.fxml");
    }

    @FXML
    public void mostrarJugadores(ActionEvent actionEvent) {
        cargarVista("/jugador-view.fxml");
    }

    @FXML
    public void mostrarPaises(ActionEvent actionEvent) {
        cargarVista("/pais-view.fxml");
    }

    @FXML
    public void salir(ActionEvent actionEvent) {
        Platform.exit();
        System.exit(0);
    }

    private void cargarVista(String fxmlPath) {
        try {
            URL url = getClass().getResource(fxmlPath);
            if (url == null) {
                System.err.println("No se encontró el archivo FXML en: " + fxmlPath);
                return;
            }
            Parent node = FXMLLoader.load(url);

            AnchorPane.setTopAnchor(node, 0.0);
            AnchorPane.setBottomAnchor(node, 0.0);
            AnchorPane.setLeftAnchor(node, 0.0);
            AnchorPane.setRightAnchor(node, 0.0);

            contentArea.getChildren().setAll(node);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
