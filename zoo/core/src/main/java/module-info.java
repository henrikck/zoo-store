module zoo.core {
    requires javafx.controls;
    requires transitive javafx.graphics;
    requires com.fasterxml.jackson.databind;
    requires com.fasterxml.jackson.core;
    requires com.fasterxml.jackson.annotation;
    requires org.apache.commons.io;

    exports zoo.core;
    exports zoo.core.utils;

    opens zoo.core to com.fasterxml.jackson.databind;
}
