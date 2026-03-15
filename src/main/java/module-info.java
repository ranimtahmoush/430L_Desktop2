module com.example.exchange {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.prefs;
    requires retrofit2;
    requires retrofit2.converter.gson;
    requires com.google.gson;

    exports com.example.exchange;
    exports com.example.model;

    opens com.example.exchange to javafx.fxml;
    opens com.example.exchange.login to javafx.fxml;
    opens com.example.exchange.register to javafx.fxml;
    opens com.example.exchange.rates to javafx.fxml;
    opens com.example.exchange.transactions to javafx.fxml;
    opens com.example.model to com.google.gson;
}
