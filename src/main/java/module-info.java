module com.example.graphssuse {
    requires javafx.controls;
    requires javafx.fxml;


    opens com.example.graphssuse to javafx.fxml;
    exports com.example.graphssuse;
}