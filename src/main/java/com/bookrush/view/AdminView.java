
package com.bookrush.view;

import com.bookrush.model.User;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

public class AdminView {

    public void show(Stage stage, User user) {

        // HEADER

        Label logo = new Label("BOOKRUSH");
        logo.setStyle(
                "-fx-font-size: 27px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: white;"
        );

        Label adminTag = new Label("ADMIN PANEL");
        adminTag.setStyle(
                "-fx-font-size: 13px;" +
                "-fx-text-fill: #F3DCC7;" +
                "-fx-font-weight: bold;"
        );

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button logoutButton = new Button("LOGOUT");
        logoutButton.setStyle(
                "-fx-background-color: #C65D45;" +
                "-fx-text-fill: white;" +
                "-fx-font-weight: bold;"
        );

        HBox header = new HBox(
                20, logo, adminTag, spacer, logoutButton
        );

        header.setAlignment(Pos.CENTER);
        header.setPadding(new Insets(18, 30, 18, 30));
        header.setStyle("-fx-background-color: #172B4D;");

        // WELCOME SECTION

        Label welcome = new Label(
                "Welcome, " + user.getName() + "!"
        );

        welcome.setStyle(
                "-fx-font-size: 30px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #172B4D;"
        );

        Label subtitle = new Label(
                "Manage your bookstore, monitor orders and track sales."
        );

        subtitle.setStyle(
                "-fx-font-size: 15px;" +
                "-fx-text-fill: #777777;"
        );

        VBox introduction = new VBox(10, welcome, subtitle);

        // MANAGEMENT CARDS

        VBox booksCard = createCard(
                "01",
                "Manage Books",
                "Add new books, update book details, prices and stock, or remove books."
        );

        VBox ordersCard = createCard(
                "02",
                "View Orders",
                "View customer orders and manage their order status."
        );

        VBox salesCard = createCard(
                "03",
                "Sales Report",
                "Monitor total orders, order values and popular books."
        );

        // CARD BUTTONS

        Button manageBooksButton =
                new Button("MANAGE BOOKS");

        Button viewOrdersButton =
                new Button("VIEW ORDERS");

        Button salesButton =
                new Button("VIEW SALES REPORT");

        styleActionButton(manageBooksButton);
        styleActionButton(viewOrdersButton);
        styleActionButton(salesButton);

        manageBooksButton.setOnAction(event ->
                new ManageBooksView().show(stage, user)
        );

        viewOrdersButton.setOnAction(event ->
                new ViewOrdersView().show(stage, user)
        );

        salesButton.setOnAction(event ->
                new SalesReportView().show(stage, user)
        );

        booksCard.getChildren().add(manageBooksButton);
        ordersCard.getChildren().add(viewOrdersButton);
        salesCard.getChildren().add(salesButton);

        // CARD LAYOUT

        GridPane cards = new GridPane();
        cards.setHgap(20);
        cards.setVgap(20);

        cards.add(booksCard, 0, 0);
        cards.add(ordersCard, 1, 0);
        cards.add(salesCard, 0, 1, 2, 1);

        ColumnConstraints col1 = new ColumnConstraints();
        col1.setPercentWidth(50);

        ColumnConstraints col2 = new ColumnConstraints();
        col2.setPercentWidth(50);

        cards.getColumnConstraints().addAll(col1, col2);

        // FOOTER

        Label footer = new Label(
                "BOOKRUSH  |  ADMINISTRATOR CONTROL PANEL"
        );

        footer.setStyle(
                "-fx-font-size: 12px;" +
                "-fx-text-fill: #888888;"
        );

        // MAIN CONTENT

        VBox content = new VBox(
                28,
                introduction,
                cards,
                footer
        );

        content.setPadding(new Insets(40));
        content.setMaxWidth(1000);

        VBox root = new VBox(header, content);
        root.setAlignment(Pos.TOP_CENTER);
        root.setStyle("-fx-background-color: #F6F1E8;");

        ScrollPane scrollPane = new ScrollPane(root);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle(
                "-fx-background: #F6F1E8;" +
                "-fx-background-color: #F6F1E8;"
        );

        // EVENTS

        logoutButton.setOnAction(event ->
                new LoginView().show(stage)
        );

        Scene scene = new Scene(scrollPane, 1050, 700);

        scene.getStylesheets().add(
                getClass().getResource("/styles/bookrush.css")
                        .toExternalForm()
        );

        stage.setTitle("BookRush - Admin Dashboard");
        stage.setScene(scene);
        stage.show();
    }

    private VBox createCard(
            String number,
            String heading,
            String description) {

        Label numberLabel = new Label(number);
        numberLabel.setStyle(
                "-fx-font-size: 14px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #E68A45;"
        );

        Label title = new Label(heading);
        title.setStyle(
                "-fx-font-size: 21px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #172B4D;"
        );

        Label details = new Label(description);
        details.setWrapText(true);
        details.setMinHeight(55);
        details.setStyle(
                "-fx-font-size: 13px;" +
                "-fx-text-fill: #777777;"
        );

        VBox card = new VBox(
                15,
                numberLabel,
                title,
                details
        );

        card.setPadding(new Insets(25));
        card.setMinHeight(200);
        card.setStyle(
                "-fx-background-color: white;" +
                "-fx-background-radius: 12px;"
        );

        return card;
    }

    private void styleActionButton(Button button) {
        button.setMaxWidth(Double.MAX_VALUE);
        button.setStyle(
                "-fx-background-color: #172B4D;" +
                "-fx-text-fill: white;" +
                "-fx-font-weight: bold;" +
                "-fx-padding: 12px;" +
                "-fx-background-radius: 7px;"
        );
    }
}
