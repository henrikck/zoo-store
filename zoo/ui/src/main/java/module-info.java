module zoo.ui {
    requires javafx.controls;
    requires transitive javafx.graphics;
    requires javafx.fxml;
    opens zoo.ui to javafx.fxml;
    requires transitive zoo.core;
    requires zoo.persistance;
    requires okhttp3;
    requires com.fasterxml.jackson.databind;
    exports zoo.ui;
}
