module org.openjfx {
    requires javafx.controls;
    requires transitive javafx.graphics;
    requires javafx.fxml;
    opens zoo.ui to javafx.fxml;
    exports zoo.ui;
}
