module org.example.trabajofinal {
    requires javafx.controls;
    requires javafx.fxml;


    opens org.example.trabajofinal to javafx.fxml;
    exports org.example.trabajofinal;
}