package com.mycompany.bidash;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * JavaFX App
 */
public class App extends Application {

    @Override
    public void start(Stage stage) throws IOException {
        Parent parent = FXMLLoader.load(getClass().getResource("primary.fxml"));
        Scene scene = new Scene(parent);
        scene.getStylesheets().add(App.class.getResource("Style.css").toExternalForm());
        
        stage.setScene(scene);
        stage.setTitle("Buisness Intelli Dash");
        stage.show();

}}