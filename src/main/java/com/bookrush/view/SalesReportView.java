
package com.bookrush.view;

import com.bookrush.database.DBConnection;
import com.bookrush.model.User;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.sql.*;

public class SalesReportView {

    private Label totalOrders;
    private Label totalSales;
    private Label averageOrder;
    private Label popularBook;

    public void show(Stage stage, User user) {

        // HEADER

        Label logo = new Label("BOOKRUSH");
        logo.setStyle(
                "-fx-font-size: 25px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: white;"
        );

        Label section = new Label("SALES ANALYTICS");
        section.setStyle(
                "-fx-text-fill: #F3DCC7;" +
                "-fx-font-weight: bold;"
        );

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button backButton = new Button("BACK TO DASHBOARD");

        HBox header = new HBox(
                20, logo, section, spacer, backButton
        );

        header.setAlignment(Pos.CENTER);
        header.setPadding(new Insets(18, 30, 18, 30));
        header.setStyle("-fx-background-color: #172B4D;");

        // PAGE INTRO

        Label title = new Label("Sales Report");
        title.setStyle(
                "-fx-font-size: 30px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #172B4D;"
        );

        Label subtitle = new Label(
                "Track orders, order values and your best-selling book."
        );
        subtitle.setStyle("-fx-text-fill: #777777;");

        VBox intro = new VBox(8, title, subtitle);

        // STATISTICS

        totalOrders = new Label("Loading...");
        totalSales = new Label("Loading...");
        averageOrder = new Label("Loading...");
        popularBook = new Label("Loading...");

        VBox ordersCard = createCard(
                "TOTAL ORDERS",
                totalOrders,
                "Number of non-cancelled orders"
        );

        VBox salesCard = createCard(
                "TOTAL ORDER VALUE",
                totalSales,
                "Value of non-cancelled orders"
        );

        VBox averageCard = createCard(
                "AVERAGE ORDER VALUE",
                averageOrder,
                "Average value per order"
        );

        VBox popularCard = createCard(
                "BEST-SELLING BOOK",
                popularBook,
                "Based on units sold"
        );

        GridPane statistics = new GridPane();
        statistics.setHgap(20);
        statistics.setVgap(20);

        statistics.add(ordersCard, 0, 0);
        statistics.add(salesCard, 1, 0);
        statistics.add(averageCard, 0, 1);
        statistics.add(popularCard, 1, 1);

        ColumnConstraints col1 = new ColumnConstraints();
        col1.setPercentWidth(50);

        ColumnConstraints col2 = new ColumnConstraints();
        col2.setPercentWidth(50);

        statistics.getColumnConstraints().addAll(col1, col2);

        // BUTTONS

        Button refreshButton = new Button("REFRESH REPORT");

        refreshButton.setStyle(
                "-fx-background-color: #E68A45;" +
                "-fx-text-fill: white;" +
                "-fx-font-weight: bold;"
        );

        refreshButton.setOnAction(event -> loadReport());

        backButton.setOnAction(event ->
                new AdminView().show(stage, user)
        );

        // CONTENT

        VBox content = new VBox(
                25,
                intro,
                statistics,
                refreshButton
        );

        content.setAlignment(Pos.TOP_LEFT);
        content.setPadding(new Insets(35));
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

        Scene scene = new Scene(scrollPane, 1050, 750);

        scene.getStylesheets().add(
                getClass().getResource("/styles/bookrush.css")
                        .toExternalForm()
        );

        stage.setTitle("BookRush - Sales Report");
        stage.setScene(scene);
        stage.show();

        loadReport();
    }

    // CREATE STATISTIC CARD

    private VBox createCard(
            String heading,
            Label value,
            String description) {

        Label headingLabel = new Label(heading);
        headingLabel.setStyle(
                "-fx-font-size: 12px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #777777;"
        );

        value.setStyle(
                "-fx-font-size: 23px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #172B4D;"
        );

        value.setWrapText(true);

        Label descriptionLabel = new Label(description);
        descriptionLabel.setStyle(
                "-fx-font-size: 12px;" +
                "-fx-text-fill: #888888;"
        );

        VBox card = new VBox(
                14,
                headingLabel,
                value,
                descriptionLabel
        );

        card.setPadding(new Insets(25));
        card.setMinHeight(155);
        card.setMaxWidth(Double.MAX_VALUE);
        card.setStyle(
                "-fx-background-color: white;" +
                "-fx-background-radius: 12px;"
        );

        return card;
    }

    // LOAD SALES REPORT

    private void loadReport() {

        String sql = """
                SELECT
                    COUNT(*) AS total_orders,
                    COALESCE(SUM(total_amount), 0) AS total_sales,
                    COALESCE(AVG(total_amount), 0) AS average_order
                FROM orders
                WHERE status != 'CANCELLED'
                """;

        String popularSQL = """
                SELECT b.title, SUM(oi.quantity) AS total_sold
                FROM order_items oi
                JOIN books b ON oi.book_id = b.book_id
                JOIN orders o ON oi.order_id = o.order_id
                WHERE o.status != 'CANCELLED'
                GROUP BY b.book_id, b.title
                ORDER BY total_sold DESC
                LIMIT 1
                """;

        try (Connection con = DBConnection.getConnection()) {

            // ORDER STATISTICS

            try (PreparedStatement ps = con.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    totalOrders.setText(
                            String.valueOf(
                                    rs.getInt("total_orders")
                            )
                    );

                    totalSales.setText(String.format(
                            "₹%.2f",
                            rs.getDouble("total_sales")
                    ));

                    averageOrder.setText(String.format(
                            "₹%.2f",
                            rs.getDouble("average_order")
                    ));
                }
            }

            // MOST POPULAR BOOK

            try (PreparedStatement ps =
                         con.prepareStatement(popularSQL);
                 ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    popularBook.setText(
                            rs.getString("title") +
                            "\n" +
                            rs.getInt("total_sold") +
                            " copies sold"
                    );

                } else {

                    popularBook.setText("No sales yet");
                }
            }

        } catch (SQLException e) {

            e.printStackTrace();

            new Alert(
                    Alert.AlertType.ERROR,
                    "Could not load sales report."
            ).showAndWait();
        }
    }
}
