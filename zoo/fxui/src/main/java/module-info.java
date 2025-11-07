module zoo.fxui {
    requires javafx.controls;
    requires transitive javafx.graphics;
    requires javafx.fxml;
    opens zoo.fxui to javafx.fxml;
    requires transitive zoo.core;
    requires zoo.persistance;
    requires okhttp3;
    requires com.fasterxml.jackson.databind;
    exports zoo.fxui;
}
