module org.example.lavanderia {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires mysql.connector.j;

    opens org.example.et_lavanderia_aquasur_moralespavon to javafx.fxml;
    opens org.example.et_lavanderia_aquasur_moralespavon.controller to javafx.fxml;
    opens org.example.et_lavanderia_aquasur_moralespavon.model to javafx.base;

    exports org.example.et_lavanderia_aquasur_moralespavon;
}