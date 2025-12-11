module com.example.librarymanagementsystem {
    requires javafx.controls;
    requires javafx.fxml;
    requires jakarta.mail;


    opens com.example.librarymanagementsystem to javafx.fxml;
    exports com.example.librarymanagementsystem;
    exports com.example.librarymanagementsystem.service;
    exports com.example.librarymanagementsystem.domain;
    exports com.example.librarymanagementsystem.app;
}