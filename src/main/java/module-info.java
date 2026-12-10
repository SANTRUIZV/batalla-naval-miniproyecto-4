/**
 * Módulo de la aplicación Batalla Naval.
 */
module com.example.batallanaval {
    requires javafx.controls;
    requires javafx.fxml;

    opens com.example.batallanaval to javafx.fxml;
    exports com.example.batallanaval;

    // Agregar cada línea cuando el paquete tenga su primera clase
    // (Java no deja exportar un paquete vacío):
    // exports com.example.batallanaval.model.board;
    // exports com.example.batallanaval.model.exceptions;
    // exports com.example.batallanaval.model.game;
    // exports com.example.batallanaval.model.machine;
    // exports com.example.batallanaval.model.persistence;
    // exports com.example.batallanaval.view;
    // exports com.example.batallanaval.view.shapes;
    // exports com.example.batallanaval.view.alert;
    // opens com.example.batallanaval.controller to javafx.fxml;
    // exports com.example.batallanaval.controller;
}
