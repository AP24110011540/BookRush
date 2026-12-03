
package com.bookrush.view;

import com.bookrush.dao.WishlistDAO;
import com.bookrush.dao.CartDAO;
import com.bookrush.model.Book;
import com.bookrush.model.User;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.util.List;

public class WishlistView {

    private final WishlistDAO wishlistDAO = new WishlistDAO();
    private final CartDAO cartDAO = new CartDAO();

    private FlowPane bookGrid;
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

        HBox header = new HBox(20, logo, spacer, backButton);
        header.setAlignment(Pos.CENTER);
        header.setPadding(new Insets(18, 30, 18, 30));
        header.setStyle("-fx-background-color: #172B4D;");

        backButton.setOnAction(event ->
                new HomeView().show(stage, currentUser)
        );

        // ================= INTRODUCTION =================

        Label title = new Label("My Wishlist ♡");
        title.setStyle(
                "-fx-font-size: 30px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #172B4D;"
        );

        Label subtitle = new Label(
                "Your favourite books, saved in one place."
        );
        subtitle.setStyle(
                "-fx-font-size: 14px;" +
                "-fx-text-fill: #777777;"
        );

        VBox intro = new VBox(8, title, subtitle);

        // ================= BOOK COUNT =================

        countLabel = new Label();
        countLabel.setStyle(
                "-fx-font-size: 15px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #172B4D;"
        );

        // ================= BOOK GRID =================

        bookGrid = new FlowPane();
        bookGrid.setHgap(20);
        bookGrid.setVgap(22);
        bookGrid.setPadding(new Insets(10, 2, 20, 2));
        bookGrid.setAlignment(Pos.TOP_LEFT);

        emptyLabel = new Label(
                "Your wishlist is empty. Explore our collection!"
        );
        emptyLabel.setWrapText(true);
        emptyLabel.setStyle(
                "-fx-font-size: 16px;" +
                "-fx-text-fill: #777777;"
        );

        VBox collection = new VBox(
                15, countLabel, emptyLabel, bookGrid
        );

        // ================= MAIN LAYOUT =================

        VBox content = new VBox(22, intro, collection);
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

        Scene scene = new Scene(scrollPane, 1050, 700);

        scene.getStylesheets().add(
                getClass().getResource("/styles/bookrush.css")
                        .toExternalForm()
        );

        stage.setTitle("BookRush - My Wishlist");
        stage.setScene(scene);
        stage.show();

        refreshWishlist();
    }

    // ================= REFRESH WISHLIST =================

    private void refreshWishlist() {

        List<Book> books =
                wishlistDAO.getWishlist(currentUser.getUserId());

        bookGrid.getChildren().clear();

        countLabel.setText("Saved Books: " + books.size());

        if (books.isEmpty()) {
            emptyLabel.setVisible(true);
            emptyLabel.setManaged(true);
            return;
        }

        emptyLabel.setVisible(false);
        emptyLabel.setManaged(false);

        for (Book book : books) {
            bookGrid.getChildren().add(createBookCard(book));
        }
    }

    // ================= BOOK CARD =================

    private VBox createBookCard(Book book) {

        VBox card = new VBox(10);
        card.setPrefWidth(245);
        card.setMinWidth(220);
        card.setMaxWidth(245);
        card.setPadding(new Insets(14));
        card.setAlignment(Pos.TOP_CENTER);

        card.setStyle(
                "-fx-background-color: white;" +
                "-fx-background-radius: 12px;" +
                "-fx-border-color: #E5DED3;" +
                "-fx-border-radius: 12px;"
        );

        // ================= COLOURFUL COVER =================

        StackPane imageArea = new StackPane();
        imageArea.setPrefHeight(190);
        imageArea.setMinHeight(190);
        imageArea.setMaxHeight(190);

        String[] colors = {
                "#D9A7A7",
                "#A8C5B5",
                "#B7B5D8",
                "#E8C28E",
                "#91B8CC",
                "#D6A6C8"
        };

        String coverColor = colors[
                Math.floorMod(book.getBookId(), colors.length)
        ];

        Label brand = new Label("BOOKRUSH");
        brand.setStyle(
                "-fx-text-fill: white;" +
                "-fx-font-size: 11px;" +
                "-fx-font-weight: bold;"
        );

        Label coverTitle = new Label(book.getTitle());
        coverTitle.setWrapText(true);
        coverTitle.setAlignment(Pos.CENTER);
        coverTitle.setStyle(
                "-fx-text-fill: white;" +
                "-fx-font-size: 20px;" +
                "-fx-font-weight: bold;"
        );

        Label coverAuthor = new Label(book.getAuthor());
        coverAuthor.setWrapText(true);
        coverAuthor.setAlignment(Pos.CENTER);
        coverAuthor.setStyle(
                "-fx-text-fill: white;" +
                "-fx-font-size: 12px;"
        );

        VBox fallbackCover = new VBox(
                15, brand, coverTitle, coverAuthor
        );

        fallbackCover.setAlignment(Pos.CENTER);
        fallbackCover.setPadding(new Insets(15));
        fallbackCover.setStyle(
                "-fx-background-color: " + coverColor + ";" +
                "-fx-background-radius: 10px;"
        );

        ImageView coverView = new ImageView();
        coverView.setFitWidth(145);
        coverView.setFitHeight(180);
        coverView.setPreserveRatio(true);
        coverView.setSmooth(true);
        coverView.setVisible(false);

        String coverUrl = book.getCoverImage();

        if (coverUrl != null && !coverUrl.trim().isEmpty()) {

            try {

                Image image = new Image(
                        coverUrl.trim(), 145, 180, true, true, true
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
                fallbackCover, coverView
        );

        // ================= BOOK DETAILS =================

        Label bookTitle = new Label(book.getTitle());
        bookTitle.setWrapText(true);
        bookTitle.setAlignment(Pos.CENTER);
        bookTitle.setMinHeight(42);
        bookTitle.setStyle(
                "-fx-font-size: 15px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #172B4D;"
        );

        Label author = new Label("by " + book.getAuthor());
        author.setWrapText(true);
        author.setStyle(
                "-fx-font-size: 12px;" +
                "-fx-text-fill: #777777;"
        );

        Label category = new Label(
                book.getCategoryName() == null
                        ? "Uncategorized"
                        : book.getCategoryName()
        );

        category.setStyle(
                "-fx-background-color: #F3DCC7;" +
                "-fx-text-fill: #8B4E25;" +
                "-fx-padding: 5px 10px;" +
                "-fx-background-radius: 12px;" +
                "-fx-font-size: 11px;"
        );

        Label price = new Label(
                "₹" + String.format("%.2f", book.getPrice())
        );

        price.setStyle(
                "-fx-font-size: 19px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #172B4D;"
        );

        Label stock = new Label(
                book.getStock() > 0
                        ? "In Stock: " + book.getStock()
                        : "Out of Stock"
        );

        stock.setStyle(
                book.getStock() > 0
                        ? "-fx-text-fill: #27834A; -fx-font-size: 12px;"
                        : "-fx-text-fill: #C0392B; -fx-font-size: 12px;"
        );

        // ================= ADD TO CART =================

        Button cartButton = new Button("ADD TO CART");
        cartButton.setMaxWidth(Double.MAX_VALUE);
        cartButton.setDisable(book.getStock() <= 0);

        cartButton.setStyle(
                "-fx-background-color: #E68A45;" +
                "-fx-text-fill: white;" +
                "-fx-font-weight: bold;"
        );

        cartButton.setOnAction(event -> {

            TextInputDialog dialog = new TextInputDialog("1");
            dialog.setTitle("Add to Cart");
            dialog.setHeaderText("Add " + book.getTitle());
            dialog.setContentText("Enter quantity:");

            dialog.showAndWait().ifPresent(input -> {

                try {

                    int quantity = Integer.parseInt(input);

                    if (quantity <= 0 || quantity > book.getStock()) {
                        new Alert(
                                Alert.AlertType.WARNING,
                                "Enter a quantity between 1 and "
                                        + book.getStock()
                        ).showAndWait();
                        return;
                    }

                    boolean added = cartDAO.addToCart(
                            currentUser.getUserId(),
                            book.getBookId(),
                            quantity
                    );

                    if (added) {
                        new Alert(
                                Alert.AlertType.INFORMATION,
                                "Book added to cart successfully!"
                        ).showAndWait();
                    } else {
                        new Alert(
                                Alert.AlertType.ERROR,
                                "Could not add book. Check available stock."
                        ).showAndWait();
                    }

                } catch (NumberFormatException e) {

                    new Alert(
                            Alert.AlertType.WARNING,
                            "Please enter a valid quantity."
                    ).showAndWait();
                }
            });
        });

        // ================= REMOVE FROM WISHLIST =================

        Button removeButton = new Button("♡ REMOVE");
        removeButton.setMaxWidth(Double.MAX_VALUE);

        removeButton.setStyle(
                "-fx-background-color: #172B4D;" +
                "-fx-text-fill: white;" +
                "-fx-font-weight: bold;"
        );

        removeButton.setOnAction(event -> {

            boolean removed = wishlistDAO.removeFromWishlist(
                    currentUser.getUserId(),
                    book.getBookId()
            );

            if (removed) {
                refreshWishlist();
            } else {
                new Alert(
                        Alert.AlertType.ERROR,
                        "Unable to remove this book."
                ).showAndWait();
            }
        });

        card.getChildren().addAll(
                imageArea,
                bookTitle,
                author,
                category,
                price,
                stock,
                cartButton,
                removeButton
        );

        return card;
    }
}
