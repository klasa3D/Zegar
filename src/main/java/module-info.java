module com.example.zadanie {
    requires javafx.controls;
    requires javafx.fxml;
    requires com.google.gson;

    requires org.controlsfx.controls;
    requires org.kordamp.bootstrapfx.core;

    opens com.example.zadanie to javafx.fxml, com.google.gson;
    exports com.example.zadanie;
}