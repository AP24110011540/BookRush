
package com.bookrush.view;

import com.bookrush.controller.LoginController;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class RegisterView {

    private final LoginController controller = new LoginController();

    public void show(Stage stage) {

        Label logo = new Label("BOOKRUSH");
        logo.setStyle(
                "-fx-font-size: 34px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #172B4D;"
        );

        Label subtitle = new Label("Join our world of stories and ideas");
        subtitle.setStyle("-fx-text-fill: #777777;");

        Label title = new Label("Create Your Account");
        title.setStyle(
                "-fx-font-size: 24px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #172B4D;"
        );

        TextField name = new TextField();
        name.setPromptText("Full Name");

        TextField email = new TextField();
        email.setPromptText("Email Address");

        PasswordField password = new PasswordField();
        password.setPromptText("Create Password");

        TextField phone = new TextField();
        phone.setPromptText("Phone Number");

        TextArea address = new TextArea();
        address.setPromptText("Delivery Address");
        address.setPrefRowCount(3);
        address.setWrapText(true);

        Button register = new Button("CREATE ACCOUNT");
        register.setMaxWidth(Double.MAX_VALUE);
        register.setStyle(
                "-fx-background-color: #E68A45;" +
                "-fx-text-fill: white;" +
                "-fx-font-weight: bold;" +
                "-fx-padding: 12px;"
        );

        Button back = new Button("BACK TO LOGIN");
        back.setMaxWidth(Double.MAX_VALUE);

        Label message = new Label();
        message.setWrapText(true);

        register.setOnAction(event -> {

            if (name.getText().isBlank()
                    || email.getText().isBlank()
                    || password.getText().isBlank()) {

                message.setText("Please fill in all required fields.");
                message.setStyle("-fx-text-fill: red;");
                return;
            }

            boolean success = controller.register(
                    name.getText(),
                    email.getText(),
                    password.getText(),
                    phone.getText(),
                    address.getText()
            );

            if (success) {
                message.setText("Account created successfully!");
                message.setStyle("-fx-text-fill: #287A45;");
                name.clear();
                email.clear();
                password.clear();
                phone.clear();
                address.clear();
            } else {
                message.setText(
                        "Registration failed. Check your details or email."
                );
                message.setStyle("-fx-text-fill: red;");
            }
        });

        back.setOnAction(event ->
                new LoginView().show(stage)
        );

        VBox card = new VBox(
                12,
                title,
                name,
                email,
                password,
                phone,
                address,
                register,
                back,
                message
        );

        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(28));
        card.setMaxWidth(410);
        card.setStyle(
                "-fx-background-color: white;" +
                "-fx-background-radius: 15px;"
        );

        VBox root = new VBox(
                10,
                logo,
                subtitle,
                card
        );

        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(25));
        root.setStyle("-fx-background-color: #F6F1E8;");

        Scene scene = new Scene(root, 900, 700);

        scene.getStylesheets().add(
                getClass().getResource("/styles/bookrush.css")
                        .toExternalForm()
        );

        stage.setTitle("BookRush - Create Account");
        stage.setScene(scene);
        stage.show();
    }
}
