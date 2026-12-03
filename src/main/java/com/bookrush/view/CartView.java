
package com.bookrush.view;

import com.bookrush.dao.CartDAO;
import com.bookrush.dao.BookDAO;
import com.bookrush.model.CartItem;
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
import java.util.Map;
import java.util.HashMap;

public class CartView {

    private final CartDAO cartDAO = new CartDAO();
    private final BookDAO bookDAO = new BookDAO();

    private FlowPane cartGrid;
    private Label totalLabel;
    private Label emptyLabel;
    private User currentUser;

    private Map<Integer, Book> bookDetails = new HashMap<>();

    public void show(Stage stage, User user) {

        currentUser = user;

        // ================= HEADER =================

        Label logo = new Label("BOOKRUSH");

        logo.setStyle(
                "-fx-font-size: 26px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: white;"
        );

        Button backButton = new Button("CONTINUE SHOPPING");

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

        Label title = new Label("My Shopping Cart");

        title.setStyle(
                "-fx-font-size: 30px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #172B4D;"
        );

        Label subtitle = new Label(
                "Your favourite books are waiting for you!"
        );

        subtitle.setStyle(
                "-fx-font-size: 14px;" +
                "-fx-text-fill: #777777;"
        );

        VBox intro = new VBox(8, title, subtitle);

        // ================= CART COUNT =================

        Label countLabel = new Label();

        countLabel.setStyle(
                "-fx-font-size: 15px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #172B4D;"
        );

        // ================= CART GRID =================

        cartGrid = new FlowPane();

        cartGrid.setHgap(20);
        cartGrid.setVgap(22);
        cartGrid.setPadding(new Insets(10, 2, 20, 2));
        cartGrid.setAlignment(Pos.TOP_LEFT);

        emptyLabel = new Label(
                "Your cart is empty. Explore our collection!"
        );

        emptyLabel.setWrapText(true);

        emptyLabel.setStyle(
                "-fx-font-size: 16px;" +
                "-fx-text-fill: #777777;"
        );

        VBox cartSection = new VBox(
                15,
                countLabel,
                emptyLabel,
                cartGrid
        );

        // ================= TOTAL SUMMARY =================

        totalLabel = new Label("TOTAL AMOUNT: ₹0.00");

        totalLabel.setStyle(
                "-fx-font-size: 23px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #172B4D;"
        );

        VBox summary = new VBox(10, totalLabel);

        summary.setAlignment(Pos.CENTER_RIGHT);
        summary.setPadding(new Insets(20));

        summary.setStyle(
                "-fx-background-color: #F3DCC7;" +
                "-fx-background-radius: 10px;"
        );

        // ================= ACTION BUTTONS =================

        Button clearButton = new Button("CLEAR CART");

        Button checkoutButton =
                new Button("PROCEED TO CHECKOUT");

        clearButton.setStyle(
                "-fx-background-color: #B94A48;" +
                "-fx-text-fill: white;" +
                "-fx-font-weight: bold;"
        );

        checkoutButton.setStyle(
                "-fx-background-color: #E68A45;" +
                "-fx-text-fill: white;" +
                "-fx-font-size: 14px;" +
                "-fx-font-weight: bold;" +
                "-fx-padding: 12px 22px;"
        );

        clearButton.setOnAction(event -> {

            List<CartItem> items =
                    cartDAO.getCartBooks(currentUser.getUserId());

            if (items.isEmpty()) {
                showMessage("Your cart is already empty.");
                return;
            }

            Alert confirm = new Alert(
                    Alert.AlertType.CONFIRMATION
            );

            confirm.setTitle("Clear Cart");
            confirm.setHeaderText("Remove all books?");
            confirm.setContentText(
                    "Are you sure you want to clear your cart?"
            );

            confirm.showAndWait().ifPresent(response -> {

                if (response == ButtonType.OK) {

                    if (cartDAO.clearCart(currentUser.getUserId())) {

                        refreshCart(countLabel);
                        showMessage("Cart cleared successfully.");

                    } else {
                        showMessage("Unable to clear cart.");
                    }
                }
            });
        });

        checkoutButton.setOnAction(event -> {

            List<CartItem> items =
                    cartDAO.getCartBooks(currentUser.getUserId());

            if (items.isEmpty()) {
                showMessage(
                        "Your cart is empty. Add books first."
                );
                return;
            }

            new CheckoutView().show(stage, currentUser);
        });

        HBox actions = new HBox(
                15,
                clearButton,
                checkoutButton
        );

        actions.setAlignment(Pos.CENTER_RIGHT);

        // ================= MAIN LAYOUT =================

        VBox content = new VBox(
                22,
                intro,
                cartSection,
                summary,
                actions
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

        // Load book cover details
        loadBookDetails();

        refreshCart(countLabel);

        stage.setTitle("BookRush - My Shopping Cart");
        stage.setScene(scene);
        stage.show();
    }

    // ================= LOAD BOOK DETAILS =================

    private void loadBookDetails() {

        bookDetails.clear();

        List<Book> books = bookDAO.getAllBooks();

        for (Book book : books) {
            bookDetails.put(book.getBookId(), book);
        }
    }

    // ================= REFRESH CART =================

    private void refreshCart(Label countLabel) {

        List<CartItem> items =
                cartDAO.getCartBooks(currentUser.getUserId());

        cartGrid.getChildren().clear();

        countLabel.setText(
                "Books in Cart: " + items.size()
        );

        if (items.isEmpty()) {

            emptyLabel.setVisible(true);
            emptyLabel.setManaged(true);

        } else {

            emptyLabel.setVisible(false);
            emptyLabel.setManaged(false);
        }

        double total = 0;

        for (CartItem item : items) {

            total += item.getSubtotal();

            cartGrid.getChildren().add(
                    createCartCard(item, countLabel)
            );
        }

        totalLabel.setText(
                String.format("TOTAL AMOUNT: ₹%.2f", total)
        );
    }

    // ================= CREATE CART CARD =================

    private VBox createCartCard(
            CartItem item,
            Label countLabel
    ) {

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

        // ================= BOOK COVER =================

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
                Math.floorMod(item.getBookId(), colors.length)
        ];

        Label brand = new Label("BOOKRUSH");

        brand.setStyle(
                "-fx-text-fill: white;" +
                "-fx-font-size: 11px;" +
                "-fx-font-weight: bold;"
        );

        Label coverTitle = new Label(item.getTitle());

        coverTitle.setWrapText(true);
        coverTitle.setAlignment(Pos.CENTER);

        coverTitle.setStyle(
                "-fx-text-fill: white;" +
                "-fx-font-size: 19px;" +
                "-fx-font-weight: bold;"
        );

        Label coverAuthor = new Label(item.getAuthor());

        coverAuthor.setWrapText(true);
        coverAuthor.setAlignment(Pos.CENTER);

        coverAuthor.setStyle(
                "-fx-text-fill: white;" +
                "-fx-font-size: 12px;"
        );

        VBox fallbackCover = new VBox(
                15,
                brand,
                coverTitle,
                coverAuthor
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

        Book book = bookDetails.get(item.getBookId());

        if (book != null) {

            String coverUrl = book.getCoverImage();

            if (coverUrl != null
                    && !coverUrl.trim().isEmpty()) {

                try {

                    Image image = new Image(
                            coverUrl.trim(),
                            145,
                            180,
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
        }

        imageArea.getChildren().addAll(
                fallbackCover,
                coverView
        );

        // ================= BOOK INFORMATION =================

        Label title = new Label(item.getTitle());

        title.setWrapText(true);
        title.setAlignment(Pos.CENTER);
        title.setMinHeight(42);

        title.setStyle(
                "-fx-font-size: 15px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #172B4D;"
        );

        Label author = new Label(
                "by " + item.getAuthor()
        );

        author.setWrapText(true);

        author.setStyle(
                "-fx-font-size: 12px;" +
                "-fx-text-fill: #777777;"
        );

        Label price = new Label(
                String.format("₹%.2f each", item.getPrice())
        );

        price.setStyle(
                "-fx-font-size: 14px;" +
                "-fx-text-fill: #172B4D;"
        );

        Label quantity = new Label(
                "Quantity: " + item.getQuantity()
        );

        quantity.setStyle(
                "-fx-font-size: 13px;" +
                "-fx-text-fill: #555555;"
        );

        Label subtotal = new Label(
                String.format(
                        "Subtotal: ₹%.2f",
                        item.getSubtotal()
                )
        );

        subtotal.setStyle(
                "-fx-font-size: 18px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #172B4D;"
        );

        // ================= REMOVE BUTTON =================

        Button removeButton = new Button("REMOVE FROM CART");

        removeButton.setMaxWidth(Double.MAX_VALUE);

        removeButton.setStyle(
                "-fx-background-color: #B94A48;" +
                "-fx-text-fill: white;" +
                "-fx-font-weight: bold;"
        );

        removeButton.setOnAction(event -> {

            boolean removed = cartDAO.removeFromCart(
                    currentUser.getUserId(),
                    item.getBookId()
            );

            if (removed) {

                refreshCart(countLabel);
                showMessage("Book removed from cart.");

            } else {

                showMessage("Unable to remove book.");
            }
        });

        card.getChildren().addAll(
                imageArea,
                title,
                author,
                price,
                quantity,
                subtotal,
                removeButton
        );

        return card;
    }

    // ================= MESSAGE =================

    private void showMessage(String message) {

        Alert alert = new Alert(
                Alert.AlertType.INFORMATION
        );

        alert.setContentText(message);
        alert.showAndWait();
    }
}
