package cl.gym.controller;

import javafx.scene.control.Label;

/**
 * Muestra mensajes de colores en el área de mensajes de cada vista.
 */
final class Mensajes {

    private Mensajes() {
    }

    static void exito(Label etiqueta, String mensaje) {
        mostrar(etiqueta, mensaje, "#eef5ec", "#a9cfa1", "#1e4620");
    }

    static void info(Label etiqueta, String mensaje) {
        mostrar(etiqueta, mensaje, "#eef3f8", "#a8c1d9", "#1f3a56");
    }

    static void error(Label etiqueta, String mensaje) {
        mostrar(etiqueta, mensaje, "#fbeeee", "#e0a3a3", "#8a1f1f");
    }

    private static void mostrar(Label etiqueta, String mensaje, String fondo, String borde, String texto) {
        etiqueta.setStyle("-fx-padding: 8 10 8 10; -fx-background-color: " + fondo
                + "; -fx-border-color: " + borde + "; -fx-text-fill: " + texto + ";");
        etiqueta.setText(mensaje);
    }

}
