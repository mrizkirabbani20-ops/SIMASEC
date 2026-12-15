package com.mycompany.simasec.Core;

import javafx.application.Application;
import javafx.stage.Stage;

/**
 * Entry point aplikasi desktop JavaFX SIMASEC.
 */
public class App extends Application {

    @Override
    public void start(Stage stage) {
        NavigationManager nav = NavigationManager.getInstance();
        nav.init(stage);
        nav.showLogin();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
