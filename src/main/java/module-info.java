module org.example.java_lab2_280117 {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.swing;
    requires java.logging;

    opens org.example.java_lab2_280117 to javafx.fxml;
    exports org.example.java_lab2_280117;
}