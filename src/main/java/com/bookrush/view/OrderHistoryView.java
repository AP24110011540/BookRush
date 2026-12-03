
package com.bookrush.view;

import com.bookrush.dao.OrderHistoryDAO;
import com.bookrush.model.User;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class OrderHistoryView {

    private final OrderHistoryDAO orderDAO =
            new OrderHistoryDAO();

    private VBox ordersContainer;

    private Label countLabel;
    private Label emptyLabel;

    private User currentUser;

    public void show(Stage stage, User user) {

        currentUser = user;

        // ================= HEADER =================

        Label logo = new Label("BOOKRUSH");

        logo.setStyle(
                "-fx-font-size: 26px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: white;"
        );

        Button backButton = new Button("BACK TO BOOKS");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox header = new HBox(
                20, logo, spacer, backButton
        );

        header.setAlignment(Pos.CENTER);
        header.setPadding(new Insets(18, 30, 18, 30));
        header.setStyle("-fx-background-color: #172B4D;");

        backButton.setOnAction(event ->
                new HomeView().show(stage, currentUser)
        );

        // ================= INTRODUCTION =================

        Label title = new Label("My Order History");

        title.setStyle(
                "-fx-font-size: 30px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #172B4D;"
        );

        Label subtitle = new Label(
                "All your purchased books in one place."
        );

        subtitle.setStyle(
                "-fx-font-size: 14px;" +
                "-fx-text-fill: #777777;"
        );

        VBox intro = new VBox(8, title, subtitle);

        // ================= ORDER COUNT =================

        countLabel = new Label();

        countLabel.setStyle(
                "-fx-font-size: 16px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #172B4D;"
        );

        // ================= EMPTY MESSAGE =================

        emptyLabel = new Label(
                "You haven't placed any orders yet. " +
                "Start exploring our collection!"
        );

        emptyLabel.setWrapText(true);

        emptyLabel.setStyle(
                "-fx-font-size: 16px;" +
                "-fx-text-fill: #777777;"
        );

        // ================= ORDERS CONTAINER =================

        ordersContainer = new VBox(22);

        ordersContainer.setPadding(
                new Insets(10, 0, 20, 0)
        );

        VBox orderSection = new VBox(
                18,
                countLabel,
                emptyLabel,
                ordersContainer
        );

        // ================= MAIN LAYOUT =================

        VBox content = new VBox(
                22,
                intro,
                orderSection
        );

        content.setPadding(new Insets(35));
        content.setMaxWidth(1100);

        VBox root = new VBox(header, content);

        root.setAlignment(Pos.TOP_CENTER);
        root.setStyle("-fx-background-color: #F6F1E8;");

        ScrollPane scrollPane = new ScrollPane(root);

        scrollPane.setFitToWidth(true);

        scrollPane.setStyle(
                "-fx-background: #F6F1E8;" +
                "-fx-background-color: #F6F1E8;"
        );

        Scene scene = new Scene(scrollPane, 1100, 750);

        scene.getStylesheets().add(
                getClass().getResource("/styles/bookrush.css")
                        .toExternalForm()
        );

        refreshOrders();

        stage.setTitle("BookRush - Order History");
        stage.setScene(scene);
        stage.show();
    }

    // ================= REFRESH ORDERS =================

    private void refreshOrders() {

        List<String[]> details =
                orderDAO.getOrderHistoryDetails(
                        currentUser.getUserId()
                );

        ordersContainer.getChildren().clear();

        // Group books belonging to the same order
        Map<String, List<String[]>> groupedOrders =
                new LinkedHashMap<>();

        for (String[] row : details) {

            String orderId = row[0];

            groupedOrders.computeIfAbsent(
                    orderId,
                    key -> new ArrayList<>()
            ).add(row);
        }

        countLabel.setText(
                "Total Orders: " + groupedOrders.size()
        );

        if (groupedOrders.isEmpty()) {

            emptyLabel.setVisible(true);
            emptyLabel.setManaged(true);

            return;
        }

        emptyLabel.setVisible(false);
        emptyLabel.setManaged(false);

        for (List<String[]> orderRows :
                groupedOrders.values()) {

            ordersContainer.getChildren().add(
                    createOrderCard(orderRows)
            );
        }
    }

    // ================= CREATE ORDER CARD =================

    private VBox createOrderCard(List<String[]> rows) {

        String[] order = rows.get(0);

        String orderId = order[0];
        String orderDate = order[1];
        String totalAmount = order[2];
        String status = order[3];

        VBox orderCard = new VBox(18);

        orderCard.setPadding(new Insets(22));

        orderCard.setStyle(
                "-fx-background-color: white;" +
                "-fx-background-radius: 12px;" +
                "-fx-border-color: #E5DED3;" +
                "-fx-border-radius: 12px;"
        );

        // ================= ORDER HEADER =================

        Label orderNumber = new Label(
                "ORDER #" + orderId
        );

        orderNumber.setStyle(
                "-fx-font-size: 19px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #172B4D;"
        );

        Label date = new Label(
                "Ordered on: " + orderDate
        );

        date.setWrapText(true);

        date.setStyle(
                "-fx-font-size: 12px;" +
                "-fx-text-fill: #777777;"
        );

        Label statusLabel = new Label(
                status == null ? "UNKNOWN" : status
        );

        statusLabel.setStyle(
                "-fx-background-color: #E1F2E5;" +
                "-fx-text-fill: #27834A;" +
                "-fx-font-weight: bold;" +
                "-fx-padding: 7px 13px;" +
                "-fx-background-radius: 15px;"
        );

        VBox orderInfo = new VBox(
                6,
                orderNumber,
                date
        );

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox orderHeader = new HBox(
                15,
                orderInfo,
                spacer,
                statusLabel
        );

        orderHeader.setAlignment(Pos.CENTER_LEFT);

        // ================= BOOKS IN THIS ORDER =================

        FlowPane booksGrid = new FlowPane();

        booksGrid.setHgap(18);
        booksGrid.setVgap(18);
        booksGrid.setAlignment(Pos.TOP_LEFT);

        for (String[] row : rows) {

            // LEFT JOIN can return an order without items
            if (row[4] == null || "0".equals(row[4])) {
                continue;
            }

            booksGrid.getChildren().add(
                    createOrderedBookCard(row)
            );
        }

        // ================= ORDER TOTAL =================

        Label totalLabel = new Label(
                "ORDER TOTAL: ₹" +
                        String.format(
                                "%.2f",
                                Double.parseDouble(totalAmount)
                        )
        );

        totalLabel.setStyle(
                "-fx-font-size: 21px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #172B4D;"
        );

        HBox totalSection = new HBox(totalLabel);

        totalSection.setAlignment(Pos.CENTER_RIGHT);
        totalSection.setPadding(new Insets(12, 0, 0, 0));

        orderCard.getChildren().addAll(
                orderHeader,
                new Separator(),
                booksGrid,
                new Separator(),
                totalSection
        );

        return orderCard;
    }

    // ================= ORDERED BOOK CARD =================

    private VBox createOrderedBookCard(String[] row) {

        String bookId = row[4];
        String bookTitle = row[5] == null
                ? "Book details unavailable" : row[5];

        String authorName = row[6] == null
                ? "" : row[6];

        int quantity = Integer.parseInt(row[7]);
        double price = Double.parseDouble(row[8]);

        String coverUrl = row[9];

        VBox card = new VBox(9);

        card.setPrefWidth(190);
        card.setMinWidth(175);
        card.setMaxWidth(190);

        card.setPadding(new Insets(12));
        card.setAlignment(Pos.TOP_CENTER);

        card.setStyle(
                "-fx-background-color: #FAF8F4;" +
                "-fx-background-radius: 10px;" +
                "-fx-border-color: #E5DED3;" +
                "-fx-border-radius: 10px;"
        );

        // ================= COVER =================

        StackPane imageArea = new StackPane();

        imageArea.setPrefHeight(170);
        imageArea.setMinHeight(170);
        imageArea.setMaxHeight(170);

        String[] colors = {
                "#D9A7A7",
                "#A8C5B5",
                "#B7B5D8",
                "#E8C28E",
                "#91B8CC",
                "#D6A6C8"
        };

        int id = Integer.parseInt(bookId);

        String coverColor = colors[
                Math.floorMod(id, colors.length)
        ];

        Label brand = new Label("BOOKRUSH");

        brand.setStyle(
                "-fx-text-fill: white;" +
                "-fx-font-size: 10px;" +
                "-fx-font-weight: bold;"
        );

        Label coverTitle = new Label(bookTitle);

        coverTitle.setWrapText(true);
        coverTitle.setAlignment(Pos.CENTER);

        coverTitle.setStyle(
                "-fx-text-fill: white;" +
                "-fx-font-size: 17px;" +
                "-fx-font-weight: bold;"
        );

        Label coverAuthor = new Label(authorName);

        coverAuthor.setWrapText(true);
        coverAuthor.setAlignment(Pos.CENTER);

        coverAuthor.setStyle(
                "-fx-text-fill: white;" +
                "-fx-font-size: 11px;"
        );

        VBox fallbackCover = new VBox(
                13,
                brand,
                coverTitle,
                coverAuthor
        );

        fallbackCover.setAlignment(Pos.CENTER);
        fallbackCover.setPadding(new Insets(12));

        fallbackCover.setStyle(
                "-fx-background-color: " + coverColor + ";" +
                "-fx-background-radius: 8px;"
        );

        ImageView coverView = new ImageView();

        coverView.setFitWidth(130);
        coverView.setFitHeight(160);
        coverView.setPreserveRatio(true);
        coverView.setSmooth(true);
        coverView.setVisible(false);

        if (coverUrl != null && !coverUrl.trim().isEmpty()) {

            try {

                Image image = new Image(
                        coverUrl.trim(),
                        130,
                        160,
                        true,
                        true,
                        true
                );

                coverView.setImage(image);

                image.progressProperty().addListener(
                        (observable, oldValue, newValue) -> {

                            if (newValue.doubleValue() >= 1.0
                                    && !image.isError()) {

                                coverView.setVisible(true);
                                fallbackCover.setVisible(false);
                            }
                        }
                );

                image.errorProperty().addListener(
                        (observable, oldValue, newValue) -> {

                            if (newValue) {

                                coverView.setVisible(false);
                                fallbackCover.setVisible(true);
                            }
                        }
                );

            } catch (Exception e) {
                fallbackCover.setVisible(true);
            }
        }

        imageArea.getChildren().addAll(
                fallbackCover,
                coverView
        );

        // ================= BOOK DETAILS =================

        Label title = new Label(bookTitle);

        title.setWrapText(true);
        title.setAlignment(Pos.CENTER);
        title.setMinHeight(40);

        title.setStyle(
                "-fx-font-size: 14px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #172B4D;"
        );

        Label author = new Label("by " + authorName);

        author.setWrapText(true);

        author.setStyle(
                "-fx-font-size: 11px;" +
                "-fx-text-fill: #777777;"
        );

        Label quantityLabel = new Label(
                "Quantity: " + quantity
        );

        quantityLabel.setStyle(
                "-fx-font-size: 12px;" +
                "-fx-text-fill: #555555;"
        );

        Label priceLabel = new Label(
                String.format("₹%.2f each", price)
        );

        priceLabel.setStyle(
                "-fx-font-size: 12px;" +
                "-fx-text-fill: #555555;"
        );

        Label subtotalLabel = new Label(
                String.format(
                        "₹%.2f",
                        price * quantity
                )
        );

        subtotalLabel.setStyle(
                "-fx-font-size: 16px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #172B4D;"
        );

        card.getChildren().addAll(
                imageArea,
                title,
                author,
                quantityLabel,
                priceLabel,
                subtotalLabel
        );

        return card;
    }
}
