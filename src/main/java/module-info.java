module com.masrofy {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.graphics;
    requires java.sql;
    requires org.xerial.sqlitejdbc;

    opens com.masrofy to javafx.fxml;
    opens com.masrofy.ui to javafx.fxml;

    exports com.masrofy;
    exports com.masrofy.ui;
    exports com.masrofy.model;
    exports com.masrofy.repository;
    exports com.masrofy.service;
}