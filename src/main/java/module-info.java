module org.openjfx {
    requires javafx.controls;
    requires transitive javafx.graphics;
    requires javafx.fxml;
    requires com.fasterxml.jackson.databind;
    requires org.apache.commons.io;
    requires com.fasterxml.jackson.annotation;
    opens zoo.ui to javafx.fxml;
    opens zoo.core to com.fasterxml.jackson.databind;
    exports zoo.ui;
}
