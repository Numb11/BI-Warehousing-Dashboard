module com.mycompany.bidash {
    requires javafx.controls;
    requires javafx.fxml;
    requires com.google.gson;
    requires java.net.http;
    opens com.mycompany.bidash to javafx.fxml, com.google.gson;
    exports com.mycompany.bidash;
}
