package cl.gym.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Tab;

/**
 * Ventana principal con las pestañas Clientes y Membresías.
 * Cada pestaña es una vista con su propio controlador (se incluyen con fx:include).
 */
public class MainController {

    @FXML private Tab tabMembresias;

    // JavaFX inyecta aquí el controlador de la vista incluida con fx:id="vistaMembresias"
    @FXML private MembresiasController vistaMembresiasController;

    @FXML
    private void initialize() {
        // Al entrar a la pestaña Membresías se actualiza la lista de clientes y de membresías
        tabMembresias.setOnSelectionChanged(e -> {
            if (tabMembresias.isSelected()) {
                vistaMembresiasController.recargar();
            }
        });
    }
}

