module org.example.lavanderia {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires mysql.connector.j;

    opens org.example.lavanderia to javafx.fxml;
    opens org.example.lavanderia.controller to javafx.fxml;
    opens org.example.lavanderia.model to javafx.base;

    exports org.example.lavanderia;
}