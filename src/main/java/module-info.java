module cl.duoc.dulcemarea {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    opens cl.duoc.dulcemarea to javafx.fxml;
    opens cl.duoc.dulcemarea.controller to javafx.fxml;
    opens cl.duoc.dulcemarea.model to javafx.base;

    exports cl.duoc.dulcemarea;
    exports cl.duoc.dulcemarea.controller;
    exports cl.duoc.dulcemarea.model;
    exports cl.duoc.dulcemarea.dao;
    exports cl.duoc.dulcemarea.repository;
    exports cl.duoc.dulcemarea.conexion;
}
