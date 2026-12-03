
package com.bookrush.view;

import com.bookrush.dao.OrderDAO;
import com.bookrush.model.User;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

public class CheckoutView {

    private final OrderDAO orderDAO = new OrderDAO();

    public void show(Stage stage, User user) {

        // HEADER

        Label logo = new Label("BOOKRUSH");
        logo.setStyle(
                "-fx-font-size: 26px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: white;"
        );

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button backButton = new Button("BACK TO CART");

        HBox header = new HBox(20, logo, spacer, backButton);
        header.setAlignment(Pos.CENTER);
        header.setPadding(new Insets(18, 30, 18, 30));
        header.setStyle("-fx-background-color: #172B4D;");

        // INTRODUCTION

        Label title = new Label("Complete Your Order");
        title.setStyle(
                "-fx-font-size: 30px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #172B4D;"
        );

        Label subtitle = new Label(
                "Just a few more steps until your books arrive!"
        );
        subtitle.setStyle(
                "-fx-font-size: 14px;" +
                "-fx-text-fill: #777777;"
        );

        VBox intro = new VBox(8, title, subtitle);

        // DELIVERY CARD

        Label deliveryHeading = new Label("01  Delivery Details");
        deliveryHeading.setStyle(
                "-fx-font-size: 19px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #172B4D;"
        );

        Label addressLabel = new Label("Delivery Address");

        TextArea addressField = new TextArea();
        addressField.setPromptText(
                "Enter your complete delivery address"
        );
        addressField.setPrefRowCount(4);
        addressField.setWrapText(true);
        addressField.setMaxWidth(Double.MAX_VALUE);

        VBox deliveryCard = new VBox(
                12,
                deliveryHeading,
                addressLabel,
                addressField
        );

        deliveryCard.setPadding(new Insets(22));
        deliveryCard.setStyle(
                "-fx-background-color: white;" +
                "-fx-background-radius: 12px;"
        );

        // PAYMENT CARD

        Label paymentHeading = new Label("02  Payment Method");
        paymentHeading.setStyle(
                "-fx-font-size: 19px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #172B4D;"
        );

        Label paymentLabel = new Label(
                "Choose how you would like to pay"
        );

        ComboBox<String> paymentBox = new ComboBox<>();

        paymentBox.getItems().addAll(
                "Cash on Delivery",
                "UPI (Demo)"
        );

        paymentBox.setValue("Cash on Delivery");
        paymentBox.setMaxWidth(Double.MAX_VALUE);

        Label paymentNote = new Label(
                "UPI is currently a demonstration option. " +
                "No real payment is processed."
        );
        paymentNote.setWrapText(true);
        paymentNote.setStyle(
                "-fx-font-size: 12px;" +
                "-fx-text-fill: #777777;"
        );

        VBox paymentCard = new VBox(
                12,
                paymentHeading,
                paymentLabel,
                paymentBox,
                paymentNote
        );

        paymentCard.setPadding(new Insets(22));
        paymentCard.setStyle(
                "-fx-background-color: white;" +
                "-fx-background-radius: 12px;"
        );

        // MESSAGE

        Label message = new Label();
        message.setWrapText(true);
        message.setStyle("-fx-text-fill: #B94A48;");

        // ACTION BUTTONS

        Button placeOrderButton = new Button("CONFIRM AND PLACE ORDER");
        placeOrderButton.setMaxWidth(Double.MAX_VALUE);
        placeOrderButton.setStyle(
                "-fx-background-color: #E68A45;" +
                "-fx-text-fill: white;" +
                "-fx-font-size: 15px;" +
                "-fx-font-weight: bold;" +
                "-fx-padding: 14px;"
        );

        // PLACE ORDER EVENT

        placeOrderButton.setOnAction(event -> {

            String address = addressField.getText().trim();
            String paymentMethod = paymentBox.getValue();

            if (address.isBlank()) {
                message.setText(
                        "Please enter your complete delivery address."
                );
                return;
            }

            if (paymentMethod == null) {
                message.setText(
                        "Please select a payment method."
                );
                return;
            }

            placeOrderButton.setDisable(true);
            message.setText("Processing your order...");
            message.setStyle("-fx-text-fill: #172B4D;");

            boolean success = orderDAO.placeOrder(
                    user.getUserId(),
                    address,
                    paymentMethod
            );

            if (success) {

                Alert alert = new Alert(
                        Alert.AlertType.INFORMATION
                );

                alert.setTitle("Order Successful");
                alert.setHeaderText(
                        "Thank you for shopping with BookRush!"
                );
                alert.setContentText(
                        "Your order has been placed successfully."
                );

                alert.showAndWait();

                new HomeView().show(stage, user);

            } else {

                placeOrderButton.setDisable(false);

                message.setText(
                        "Order failed. Check your cart and stock, then try again."
                );
                message.setStyle("-fx-text-fill: #B94A48;");
            }
        });

        backButton.setOnAction(event ->
                new CartView().show(stage, user)
        );

        // MAIN LAYOUT

        VBox content = new VBox(
                20,
                intro,
                deliveryCard,
                paymentCard,
                message,
                placeOrderButton
        );

        content.setMaxWidth(650);
        content.setPadding(new Insets(30));

        VBox root = new VBox(header, content);
        root.setAlignment(Pos.TOP_CENTER);
        root.setStyle("-fx-background-color: #F6F1E8;");

        ScrollPane scrollPane = new ScrollPane(root);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle(
                "-fx-background: #F6F1E8;" +
                "-fx-background-color: #F6F1E8;"
        );

        Scene scene = new Scene(scrollPane, 950, 800);

        scene.getStylesheets().add(
                getClass().getResource("/styles/bookrush.css")
                        .toExternalForm()
        );

        stage.setTitle("BookRush - Checkout");
        stage.setScene(scene);
        stage.show();
    }
}
