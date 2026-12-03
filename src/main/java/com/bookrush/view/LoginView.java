
package com.bookrush.view;

import com.bookrush.controller.LoginController;
import com.bookrush.model.User;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

public class LoginView {

    private final LoginController controller = new LoginController();

    public void show(Stage stage) {

        Label logo = new Label("BOOKRUSH");
        logo.setStyle(
                "-fx-font-size: 38px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #172B4D;"
        );

        Label subtitle = new Label("Your next chapter starts here");
        subtitle.setStyle(
                "-fx-font-size: 14px;" +
                "-fx-text-fill: #777777;"
        );

        Label heading = new Label("Welcome Back!");
        heading.setStyle(
                "-fx-font-size: 24px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #172B4D;"
        );

        Label emailLabel = new Label("Email Address");
        TextField emailField = new TextField();
        emailField.setPromptText("Enter your email");

        Label passwordLabel = new Label("Password");
        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Enter your password");

        Button loginButton = new Button("LOGIN");
        loginButton.setMaxWidth(Double.MAX_VALUE);
        loginButton.setStyle(
                "-fx-background-color: #172B4D;" +
                "-fx-text-fill: white;" +
                "-fx-font-size: 15px;" +
                "-fx-font-weight: bold;" +
                "-fx-padding: 12px;"
        );

        Button registerButton = new Button("CREATE NEW ACCOUNT");
        registerButton.setMaxWidth(Double.MAX_VALUE);
        registerButton.setStyle(
                "-fx-background-color: #E68A45;" +
                "-fx-text-fill: white;" +
                "-fx-font-weight: bold;"
        );

        Label footer = new Label("Discover books. Explore ideas. Grow every day.");
        footer.setStyle("-fx-text-fill: #777777;");

        loginButton.setOnAction(event -> {

            String email = emailField.getText();
            String password = passwordField.getText();

            if (email.isBlank() || password.isBlank()) {
                new Alert(
                        Alert.AlertType.WARNING,
                        "Please enter your email and password."
                ).showAndWait();
                return;
            }

            User user = controller.login(email, password);

            if (user != null) {

                if ("ADMIN".equals(user.getRole())) {
                    new AdminView().show(stage, user);
                } else {
                    new HomeView().show(stage, user);
                }

            } else {
                new Alert(
                        Alert.AlertType.ERROR,
                        "Invalid email or password."
                ).showAndWait();
            }
        });

        registerButton.setOnAction(event ->
                new RegisterView().show(stage)
        );

        VBox loginCard = new VBox(
                12,
                heading,
                emailLabel,
                emailField,
                passwordLabel,
                passwordField,
                loginButton,
                registerButton
        );

        loginCard.setAlignment(Pos.CENTER_LEFT);
        loginCard.setPadding(new Insets(30));
        loginCard.setMaxWidth(380);
        loginCard.setStyle(
                "-fx-background-color: white;" +
                "-fx-background-radius: 15px;"
        );

        VBox layout = new VBox(
                15,
                logo,
                subtitle,
                loginCard,
                footer
        );

        layout.setAlignment(Pos.CENTER);
        layout.setPadding(new Insets(35));
        layout.setStyle("-fx-background-color: #F6F1E8;");

        Scene scene = new Scene(layout, 900, 650);

        scene.getStylesheets().add(
                getClass().getResource("/styles/bookrush.css")
                        .toExternalForm()
        );

        stage.setTitle("BookRush - Login");
        stage.setScene(scene);
        stage.show();
    }
}
