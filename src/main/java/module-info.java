module GroupChatPasindu {
    requires javafx.controls;
    requires javafx.fxml;

    requires java.desktop;

    opens lk.ijse.controller to javafx.fxml;
    exports lk.ijse;
}