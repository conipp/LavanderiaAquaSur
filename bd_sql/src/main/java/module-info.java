module org.example.bd_sql {
    requires javafx.controls;
    requires javafx.fxml;


    opens org.example.bd_sql to javafx.fxml;
    exports org.example.bd_sql;
}