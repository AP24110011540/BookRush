
package com.bookrush.view;

import com.bookrush.dao.ReviewDAO;
import com.bookrush.model.Book;
import com.bookrush.model.User;

import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.beans.property.SimpleStringProperty;
import javafx.stage.Stage;

import java.util.List;

public class ReviewView {

    private final ReviewDAO reviewDAO = new ReviewDAO();

    public void show(Stage stage, User user, Book book) {

        // HEADER

        Label logo = new Label("BOOKRUSH");
        logo.setStyle(
                "-fx-font-size: 26px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: white;"
        );

        Button backButton = new Button("BACK TO BOOKS");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox header = new HBox(20, logo, spacer, backButton);
        header.setAlignment(Pos.CENTER);
        header.setPadding(new Insets(18, 30, 18, 30));
        header.setStyle("-fx-background-color: #172B4D;");

        // BOOK INFORMATION

        Label pageTitle = new Label("Book Reviews");
        pageTitle.setStyle(
                "-fx-font-size: 30px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #172B4D;"
        );

        Label subtitle = new Label(
                "Discover what readers think about this book."
        );
        subtitle.setStyle("-fx-text-fill: #777777;");

        Label bookName = new Label(book.getTitle());
        bookName.setStyle(
                "-fx-font-size: 23px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #172B4D;"
        );

        Label author = new Label("By " + book.getAuthor());
        author.setStyle(
                "-fx-font-size: 14px;" +
                "-fx-text-fill: #777777;"
        );

        VBox bookInfo = new VBox(7, bookName, author);
        bookInfo.setPadding(new Insets(20));
        bookInfo.setStyle(
                "-fx-background-color: #F3E5D5;" +
                "-fx-background-radius: 10px;"
        );

        // RATING SUMMARY

        Label averageLabel = new Label();

        averageLabel.setStyle(
                "-fx-font-size: 20px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #172B4D;"
        );

        // REVIEW FORM

        Label formTitle = new Label("Write Your Review");
        formTitle.setStyle(
                "-fx-font-size: 19px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #172B4D;"
        );

        Label ratingLabel = new Label("Select Your Rating");

        ComboBox<Integer> ratingBox = new ComboBox<>();
        ratingBox.getItems().addAll(1, 2, 3, 4, 5);
        ratingBox.setValue(5);
        ratingBox.setMaxWidth(180);

        Label commentLabel = new Label("Your Comments");

        TextArea commentField = new TextArea();
        commentField.setPromptText(
                "Share your thoughts about this book..."
        );
        commentField.setPrefRowCount(4);
        commentField.setWrapText(true);

        Button submitButton = new Button("SUBMIT REVIEW");
        submitButton.setStyle(
                "-fx-background-color: #E68A45;" +
                "-fx-text-fill: white;" +
                "-fx-font-weight: bold;"
        );

        Label message = new Label();
        message.setWrapText(true);

        // CUSTOMER REVIEWS TABLE

        Label reviewsTitle = new Label("What Readers Say");
        reviewsTitle.setStyle(
                "-fx-font-size: 21px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #172B4D;"
        );

        TableView<String[]> table = new TableView<>();

        TableColumn<String[], String> nameCol =
                new TableColumn<>("Customer");

        nameCol.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue()[0])
        );

        TableColumn<String[], String> ratingCol =
                new TableColumn<>("Rating");

        ratingCol.setCellValueFactory(data ->
                new SimpleStringProperty(
                        data.getValue()[1] + " / 5"
                )
        );

        TableColumn<String[], String> commentCol =
                new TableColumn<>("Review");

        commentCol.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue()[2])
        );

        TableColumn<String[], String> dateCol =
                new TableColumn<>("Date");

        dateCol.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue()[3])
        );

        table.getColumns().addAll(
                nameCol, ratingCol, commentCol, dateCol
        );

        table.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS
        );

        table.setPrefHeight(280);

        Label emptyLabel = new Label();
        emptyLabel.setStyle("-fx-text-fill: #777777;");

        // REFRESH REVIEWS

        Runnable refreshReviews = () -> {

            List<String[]> reviews =
                    reviewDAO.getReviews(book.getBookId());

            table.setItems(
                    FXCollections.observableArrayList(reviews)
            );

            averageLabel.setText(String.format(
                    "★  Average Rating: %.1f / 5",
                    reviewDAO.getAverageRating(book.getBookId())
            ));

            emptyLabel.setText(
                    reviews.isEmpty()
                    ? "No reviews yet. Be the first to review this book!"
                    : ""
            );
        };

        // SUBMIT REVIEW EVENT

        submitButton.setOnAction(event -> {

            String comment = commentField.getText().trim();

            if (ratingBox.getValue() == null) {
                message.setText("Please select a rating.");
                message.setStyle("-fx-text-fill: red;");
                return;
            }

            if (comment.isBlank()) {
                message.setText("Please write a review.");
                message.setStyle("-fx-text-fill: red;");
                return;
            }

            boolean success = reviewDAO.addReview(
                    user.getUserId(),
                    book.getBookId(),
                    ratingBox.getValue(),
                    comment
            );

            if (success) {
                message.setText(
                        "Your review was submitted successfully!"
                );
                message.setStyle("-fx-text-fill: #287A45;");

                commentField.clear();
                ratingBox.setValue(5);

                refreshReviews.run();

            } else {
                message.setText(
                        "Review failed. You may have already reviewed this book."
                );
                message.setStyle("-fx-text-fill: red;");
            }
        });

        backButton.setOnAction(event ->
                new HomeView().show(stage, user)
        );

        // FORM CARD

        VBox formCard = new VBox(
                12,
                formTitle,
                ratingLabel,
                ratingBox,
                commentLabel,
                commentField,
                submitButton,
                message
        );

        formCard.setPadding(new Insets(22));
        formCard.setStyle(
                "-fx-background-color: white;" +
                "-fx-background-radius: 12px;"
        );

        // REVIEWS CARD

        VBox reviewsCard = new VBox(
                15,
                reviewsTitle,
                averageLabel,
                table,
                emptyLabel
        );

        reviewsCard.setPadding(new Insets(22));
        reviewsCard.setStyle(
                "-fx-background-color: white;" +
                "-fx-background-radius: 12px;"
        );

        // MAIN CONTENT

        VBox content = new VBox(
                20,
                pageTitle,
                subtitle,
                bookInfo,
                formCard,
                reviewsCard
        );

        content.setPadding(new Insets(30));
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

        refreshReviews.run();

        Scene scene = new Scene(scrollPane, 1050, 750);

        scene.getStylesheets().add(
                getClass().getResource("/styles/bookrush.css")
                        .toExternalForm()
        );

        stage.setTitle("BookRush - Book Reviews");
        stage.setScene(scene);
        stage.show();
    }
}
