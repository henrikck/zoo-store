module zoo.persistance {
    requires com.fasterxml.jackson.core;
    requires transitive com.fasterxml.jackson.databind;
    requires com.fasterxml.jackson.annotation;

    requires transitive zoo.core;

    exports zoo.persistance;
}
