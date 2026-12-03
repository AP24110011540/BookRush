
package com.bookrush.view;

import com.bookrush.database.DBConnection;
import com.bookrush.model.User;

import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.beans.property.SimpleStringProperty;
import javafx.stage.Stage;

import java.sql.*;

public class ViewOrdersView {

    private final TableView<String[]> table = new TableView<>();

    private final ComboBox<String> statusBox =
            new ComboBox<>(FXCollections.observableArrayList(
                    "PENDING",
                    "CONFIRMED",
                    "SHIPPED",
                    "DELIVERED",
                    "CANCELLED"
            ));

    private Label countLabel;

    public void show(Stage stage, User user) {

        // HEADER

        Label logo = new Label("BOOKRUSH");
        logo.setStyle(
                "-fx-font-size: 25px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: white;"
        );

        Label section = new Label("ORDER MANAGEMENT");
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

        // INTRODUCTION

        Label title = new Label("Customer Orders");
        title.setStyle(
                "-fx-font-size: 30px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #172B4D;"
        );

        Label subtitle = new Label(
                "View customer purchases and manage order progress."
        );
        subtitle.setStyle("-fx-text-fill: #777777;");

        VBox intro = new VBox(8, title, subtitle);

        // ORDERS TABLE

        TableColumn<String[], String> idCol =
                new TableColumn<>("Order ID");

        idCol.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue()[0])
        );

        TableColumn<String[], String> customerCol =
                new TableColumn<>("Customer");

        customerCol.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue()[1])
        );

        TableColumn<String[], String> dateCol =
                new TableColumn<>("Order Date");

        dateCol.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue()[2])
        );

        TableColumn<String[], String> totalCol =
                new TableColumn<>("Total Amount");

        totalCol.setCellValueFactory(data ->
                new SimpleStringProperty(
                        "₹" + data.getValue()[3]
                )
        );

        TableColumn<String[], String> statusCol =
                new TableColumn<>("Order Status");

        statusCol.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue()[4])
        );

        table.getColumns().addAll(
                idCol, customerCol, dateCol,
                totalCol, statusCol
        );

        table.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS
        );

        table.setPrefHeight(370);

        // ORDER COUNT

        countLabel = new Label();
        countLabel.setStyle(
                "-fx-font-size: 15px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #172B4D;"
        );

        // STATUS MANAGEMENT

        Label statusTitle = new Label("Update Order Status");
        statusTitle.setStyle(
                "-fx-font-size: 19px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #172B4D;"
        );

        Label statusLabel = new Label(
                "Select an order from the table, then choose its new status."
        );

        statusBox.setPromptText("Choose order status");
        statusBox.setMaxWidth(280);

        Button updateButton = new Button("UPDATE STATUS");

        updateButton.setStyle(
                "-fx-background-color: #287A45;" +
                "-fx-text-fill: white;" +
                "-fx-font-weight: bold;"
        );

        Button refreshButton = new Button("REFRESH ORDERS");

        HBox statusActions = new HBox(
                15, statusBox, updateButton, refreshButton
        );

        statusActions.setAlignment(Pos.CENTER_LEFT);

        VBox statusCard = new VBox(
                13,
                statusTitle,
                statusLabel,
                statusActions
        );

        statusCard.setPadding(new Insets(22));
        statusCard.setStyle(
                "-fx-background-color: white;" +
                "-fx-background-radius: 12px;"
        );

        // LOAD ORDERS

        loadOrders();

        // SELECT ORDER EVENT

        table.getSelectionModel()
                .selectedItemProperty()
                .addListener((obs, oldValue, selected) -> {

                    if (selected != null) {
                        statusBox.setValue(selected[4]);
                    }
                });

        // UPDATE STATUS EVENT

        updateButton.setOnAction(event -> updateStatus());

        // REFRESH EVENT

        refreshButton.setOnAction(event -> {
            loadOrders();
            statusBox.setValue(null);
        });

        // BACK EVENT

        backButton.setOnAction(event ->
                new AdminView().show(stage, user)
        );

        // TABLE CARD

        VBox tableCard = new VBox(
                15,
                new Label("All Customer Orders"),
                table,
                countLabel
        );

        tableCard.setPadding(new Insets(22));
        tableCard.setStyle(
                "-fx-background-color: white;" +
                "-fx-background-radius: 12px;"
        );

        // MAIN CONTENT

        VBox content = new VBox(
                22,
                intro,
                tableCard,
                statusCard
        );

        content.setPadding(new Insets(30));
        content.setMaxWidth(1150);

        VBox root = new VBox(header, content);
        root.setAlignment(Pos.TOP_CENTER);
        root.setStyle("-fx-background-color: #F6F1E8;");

        ScrollPane scrollPane = new ScrollPane(root);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle(
                "-fx-background: #F6F1E8;" +
                "-fx-background-color: #F6F1E8;"
        );

        Scene scene = new Scene(scrollPane, 1100, 800);

        scene.getStylesheets().add(
                getClass().getResource("/styles/bookrush.css")
                        .toExternalForm()
        );

        stage.setTitle("BookRush - Customer Orders");
        stage.setScene(scene);
        stage.show();
    }

    // UPDATE ORDER STATUS

    private void updateStatus() {

        String[] selected =
                table.getSelectionModel().getSelectedItem();

        if (selected == null) {
            showAlert("Please select an order first.");
            return;
        }

        String newStatus = statusBox.getValue();

        if (newStatus == null) {
            showAlert("Please select a status.");
            return;
        }

        String sql = """
                UPDATE orders
                SET status = ?
                WHERE order_id = ?
                """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, newStatus);
            ps.setInt(2, Integer.parseInt(selected[0]));

            int result = ps.executeUpdate();

            if (result > 0) {

                new Alert(
                        Alert.AlertType.INFORMATION,
                        "Order status updated successfully!"
                ).showAndWait();

                loadOrders();
                statusBox.setValue(null);
            }

        } catch (SQLException e) {
            e.printStackTrace();
            showAlert("Could not update order status.");
        }
    }

    // LOAD CUSTOMER ORDERS

    private void loadOrders() {

        String sql = """
                SELECT o.order_id, u.name,
                       o.order_date, o.total_amount, o.status
                FROM orders o
                JOIN users u ON o.user_id = u.user_id
                ORDER BY o.order_date DESC
                """;

        var orders =
                FXCollections.<String[]>observableArrayList();

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                orders.add(new String[]{
                        String.valueOf(rs.getInt("order_id")),
                        rs.getString("name"),
                        String.valueOf(rs.getTimestamp("order_date")),
                        String.valueOf(rs.getDouble("total_amount")),
                        rs.getString("status")
                });
            }

            table.setItems(orders);

            countLabel.setText(
                    "Total Customer Orders: " + orders.size()
            );

        } catch (SQLException e) {
            e.printStackTrace();
            showAlert("Could not load customer orders.");
        }
    }

    private void showAlert(String message) {
        new Alert(
                Alert.AlertType.WARNING,
                message
        ).showAndWait();
    }
}
