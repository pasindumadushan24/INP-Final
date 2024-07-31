package lk.ijse;


import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import lk.ijse.Server.Server;


public class GroupChatApp extends Application {

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage primaryStage) throws Exception {
        // Start console-based server
        startServerInBackground();

        // Start first client
        startClient(1);

        // Start second client after a delay
        new Thread(() -> {
            try {
                Thread.sleep(1000);
                javafx.application.Platform.runLater(() -> {
                    try {
                        startClient(2);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                });
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }).start();
    }

    // Run server in background (console mode)
    private void startServerInBackground() {
        new Thread(() -> {
            try {
                Server.main(null);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }

    //  Start client UI
    private void startClient(int clientNumber) throws Exception {
        Parent root = FXMLLoader.load(getClass().getResource("/interfaces/ClientForm.fxml"));
        Stage stage = new Stage();
        stage.setTitle("Group Chat Client " + clientNumber);
        stage.setScene(new Scene(root));
        stage.setWidth(420);
        stage.setHeight(650);
        stage.setX(500 + ((clientNumber - 1) * 450));
        stage.setY(50);
        stage.setResizable(false);
        stage.show();
    }
}
