
package com.bookrush;

import com.bookrush.view.LoginView;
import javafx.application.Application;
import javafx.stage.Stage;

public class App extends Application {

    @Override
    public void start(Stage stage) {
        LoginView loginView = new LoginView();
        loginView.show(stage);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
