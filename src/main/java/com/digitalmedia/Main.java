package com.digitalmedia;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

public class Main extends Application {

    @Override
    public void start(Stage stage) {

        Label welcome = new Label(
                "Welcome to Digital Media Studio!"
        );

        StackPane root = new StackPane(welcome);

        Scene scene = new Scene(root, 900, 600);

        stage.setTitle("Digital Media Editing & Publishing Studio");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
