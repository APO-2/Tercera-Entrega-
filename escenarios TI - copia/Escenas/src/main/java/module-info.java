module org.example.escenas {
    requires javafx.controls;
    requires javafx.fxml;

    requires org.controlsfx.controls;
    requires org.kordamp.bootstrapfx.core;
    requires java.desktop;

    opens org.example.escenas to javafx.fxml;
    exports org.example.escenas;
}