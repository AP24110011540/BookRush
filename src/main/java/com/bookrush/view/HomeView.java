
package com.bookrush.view;

import com.bookrush.dao.BookDAO;
import com.bookrush.dao.CategoryDAO;
import com.bookrush.dao.CartDAO;
import com.bookrush.dao.WishlistDAO;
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

public class HomeView {

    private final BookDAO bookDAO = new BookDAO();
    private User currentUser;
    private FlowPane bookGrid;
    private Map<Integer, String> categories;

    public void show(Stage stage, User user) {

        currentUser = user;

        // ================= HEADER =================

        Label logo = new Label("BOOKRUSH");
        logo.setStyle(
                "-fx-font-size: 27px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: white;"
        );

        Label userLabel = new Label("Welcome, " + currentUser.getName());
        userLabel.setStyle("-fx-text-fill: white; -fx-font-size: 14px;");

        Button cartButton = new Button("MY CART");
        Button wishlistButton = new Button("MY WISHLIST");
        Button historyButton = new Button("ORDER HISTORY");
        Button logoutButton = new Button("LOGOUT");

        HBox headerActions = new HBox(
                8, cartButton, wishlistButton, historyButton, logoutButton
        );
        headerActions.setAlignment(Pos.CENTER_RIGHT);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox header = new HBox(20, logo, spacer, userLabel, headerActions);
        header.setAlignment(Pos.CENTER);
        header.setPadding(new Insets(18, 25, 18, 25));
        header.setStyle("-fx-background-color: #172B4D;");

        // ================= HERO =================

        Label heroTitle = new Label("Find Your Next Favourite Book");
        heroTitle.setStyle(
                "-fx-font-size: 30px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #172B4D;"
        );

        Label heroSubtitle = new Label(
                "Explore stories, discover knowledge and enjoy reading."
        );
        heroSubtitle.setStyle(
                "-fx-font-size: 14px;" +
                "-fx-text-fill: #777777;"
        );

        VBox hero = new VBox(10, heroTitle, heroSubtitle);
        hero.setPadding(new Insets(28));
        hero.setStyle(
                "-fx-background-color: #F3DCC7;" +
                "-fx-background-radius: 12px;"
        );

        // ================= SEARCH AND FILTERS =================

        TextField searchField = new TextField();
        searchField.setPromptText("Search by book title or author...");
        searchField.setPrefHeight(40);

        Button searchButton = new Button("SEARCH");
        Button allBooksButton = new Button("ALL BOOKS");
        Button lowPriceButton = new Button("PRICE: LOW TO HIGH");
        Button highPriceButton = new Button("PRICE: HIGH TO LOW");

        ComboBox<String> categoryBox = new ComboBox<>();
        categoryBox.setPromptText("Select Category");
        categoryBox.setPrefWidth(180);
        categoryBox.setPrefHeight(40);

        categoryBox.getItems().add("All Categories");

        categories = new CategoryDAO().getAllCategories();
        categoryBox.getItems().addAll(categories.values());
        categoryBox.setValue("All Categories");

        HBox.setHgrow(searchField, Priority.ALWAYS);

        HBox searchBar = new HBox(
                12, searchField, searchButton, categoryBox
        );
        searchBar.setAlignment(Pos.CENTER);

        HBox filterBar = new HBox(
                12, allBooksButton, lowPriceButton, highPriceButton
        );
        filterBar.setAlignment(Pos.CENTER_LEFT);

        VBox filters = new VBox(12, searchBar, filterBar);
        filters.setPadding(new Insets(18));
        filters.setStyle(
                "-fx-background-color: white;" +
                "-fx-background-radius: 10px;"
        );

        // ================= BOOK COLLECTION =================

        Label heading = new Label("Explore Our Collection");
        heading.setStyle(
                "-fx-font-size: 24px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #172B4D;"
        );

        Label instruction = new Label(
                "Discover your next read from our handpicked collection."
        );
        instruction.setStyle("-fx-text-fill: #777777;");

        bookGrid = new FlowPane();
        bookGrid.setHgap(18);
        bookGrid.setVgap(22);
        bookGrid.setPadding(new Insets(10, 2, 20, 2));
        bookGrid.setAlignment(Pos.TOP_LEFT);

        Label emptyLabel = new Label("No books found. Try another search.");
        emptyLabel.setStyle(
                "-fx-font-size: 15px;" +
                "-fx-text-fill: #777777;"
        );

        StackPane gridContainer = new StackPane(bookGrid);
        gridContainer.setAlignment(Pos.TOP_LEFT);

        VBox collection = new VBox(
                8, heading, instruction, gridContainer
        );

        // ================= SEARCH EVENTS =================

        searchButton.setOnAction(event -> {
            categoryBox.setValue("All Categories");

            List<Book> results =
                    bookDAO.searchBooks(searchField.getText().trim());

            displayBooks(results, emptyLabel);
        });

        searchField.setOnAction(event -> searchButton.fire());

        allBooksButton.setOnAction(event -> {
            searchField.clear();
            categoryBox.setValue("All Categories");
            displayBooks(bookDAO.getAllBooks(), emptyLabel);
        });

        lowPriceButton.setOnAction(event -> {
            searchField.clear();
            categoryBox.setValue("All Categories");
            displayBooks(bookDAO.sortByPrice(true), emptyLabel);
        });

        highPriceButton.setOnAction(event -> {
            searchField.clear();
            categoryBox.setValue("All Categories");
            displayBooks(bookDAO.sortByPrice(false), emptyLabel);
        });

        categoryBox.setOnAction(event -> {

            String selected = categoryBox.getValue();

            if (selected == null ||
                    selected.equals("All Categories")) {

                displayBooks(bookDAO.getAllBooks(), emptyLabel);

            } else {

                int categoryId = categories.entrySet()
                        .stream()
                        .filter(entry ->
                                entry.getValue().equals(selected))
                        .map(Map.Entry::getKey)
                        .findFirst()
                        .orElse(-1);

                displayBooks(
                        bookDAO.filterByCategory(categoryId),
                        emptyLabel
                );
            }
        });

        // ================= NAVIGATION =================

        cartButton.setOnAction(event ->
                new CartView().show(stage, currentUser)
        );

        wishlistButton.setOnAction(event ->
                new WishlistView().show(stage, currentUser)
        );

        historyButton.setOnAction(event ->
                new OrderHistoryView().show(stage, currentUser)
        );

        logoutButton.setOnAction(event ->
                new LoginView().show(stage)
        );

        // ================= MAIN LAYOUT =================

        VBox content = new VBox(20, hero, filters, collection);
        content.setPadding(new Insets(25, 35, 35, 35));
        content.setFillWidth(true);

        VBox root = new VBox(header, content);
        root.setStyle("-fx-background-color: #F6F1E8;");

        ScrollPane scrollPane = new ScrollPane(root);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle(
                "-fx-background: #F6F1E8;" +
                "-fx-background-color: #F6F1E8;"
        );

        Scene scene = new Scene(scrollPane, 1200, 800);

        scene.getStylesheets().add(
                getClass().getResource("/styles/bookrush.css")
                        .toExternalForm()
        );

        stage.setTitle("BookRush - Discover Books");
        stage.setScene(scene);
        stage.show();

        displayBooks(bookDAO.getAllBooks(), emptyLabel);
    }

    // ================= DISPLAY BOOK CARDS =================

    private void displayBooks(List<Book> books, Label emptyLabel) {

        bookGrid.getChildren().clear();

        if (books == null || books.isEmpty()) {
            bookGrid.getChildren().add(emptyLabel);
            return;
        }

        for (Book book : books) {
            bookGrid.getChildren().add(createBookCard(book));
        }
    }

    // ================= CREATE INDIVIDUAL BOOK CARD =================

    private VBox createBookCard(Book book) {

        VBox card = new VBox(9);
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

        // ================= COLOURFUL BOOK COVER =================

        StackPane imageArea = new StackPane();
        imageArea.setPrefHeight(190);
        imageArea.setMinHeight(190);
        imageArea.setMaxHeight(190);

        String[] coverColors = {
                "#D9A7A7",
                "#A8C5B5",
                "#B7B5D8",
                "#E8C28E",
                "#91B8CC",
                "#D6A6C8"
        };

        String coverColor = coverColors[
                Math.floorMod(book.getBookId(), coverColors.length)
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

        Label bottomText = new Label("A STORY TO DISCOVER");
        bottomText.setStyle(
                "-fx-text-fill: white;" +
                "-fx-font-size: 9px;" +
                "-fx-font-weight: bold;"
        );

        VBox fallbackCover = new VBox(
                15, brand, coverTitle, coverAuthor, bottomText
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

                image.errorProperty().addListener(
                        (observable, oldValue, newValue) -> {
                            if (newValue) {
                                coverView.setVisible(false);
                                fallbackCover.setVisible(true);
                            }
                        }
                );

                image.progressProperty().addListener(
                        (observable, oldValue, newValue) -> {
                            if (newValue.doubleValue() >= 1.0
                                    && !image.isError()) {
                                coverView.setVisible(true);
                                fallbackCover.setVisible(false);
                            }
                        }
                );

            } catch (Exception e) {
                fallbackCover.setVisible(true);
            }
        }

        imageArea.getChildren().addAll(fallbackCover, coverView);

        // ================= BOOK DETAILS =================

        Label title = new Label(book.getTitle());
        title.setWrapText(true);
        title.setAlignment(Pos.CENTER);
        title.setMinHeight(42);
        title.setStyle(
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

        // ================= ACTION BUTTONS =================

        Button cartButton = new Button("ADD TO CART");
        cartButton.setMaxWidth(Double.MAX_VALUE);
        cartButton.setStyle(
                "-fx-background-color: #E68A45;" +
                "-fx-text-fill: white;"
        );
        cartButton.setDisable(book.getStock() <= 0);

        Button wishlistButton = new Button("♡ WISHLIST");
        wishlistButton.setMaxWidth(Double.MAX_VALUE);
        wishlistButton.setStyle(
                "-fx-background-color: #172B4D;" +
                "-fx-text-fill: white;"
        );

        Button reviewButton = new Button("BOOK REVIEWS");
        reviewButton.setMaxWidth(Double.MAX_VALUE);
        reviewButton.setStyle(
                "-fx-background-color: #EDE8DF;" +
                "-fx-text-fill: #172B4D;"
        );

        cartButton.setOnAction(event -> addBookToCart(book));

        wishlistButton.setOnAction(
                event -> addBookToWishlist(book)
        );

        reviewButton.setOnAction(event -> {
            Stage currentStage =
                    (Stage) reviewButton.getScene().getWindow();

            new ReviewView().show(currentStage, currentUser, book);
        });

        card.getChildren().addAll(
                imageArea,
                title,
                author,
                category,
                price,
                stock,
                cartButton,
                wishlistButton,
                reviewButton
        );

        return card;
    }

    // ================= ADD TO CART =================

    private void addBookToCart(Book selected) {

        TextInputDialog dialog = new TextInputDialog("1");
        dialog.setTitle("Add to Cart");
        dialog.setHeaderText("Add " + selected.getTitle());
        dialog.setContentText("Enter quantity:");

        dialog.showAndWait().ifPresent(input -> {

            try {
                int quantity = Integer.parseInt(input);

                if (quantity <= 0 || quantity > selected.getStock()) {
                    new Alert(
                            Alert.AlertType.WARNING,
                            "Enter a quantity between 1 and "
                                    + selected.getStock()
                    ).showAndWait();
                    return;
                }

                boolean added = new CartDAO().addToCart(
                        currentUser.getUserId(),
                        selected.getBookId(),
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
                        "Please enter a valid number."
                ).showAndWait();
            }
        });
    }

    // ================= ADD TO WISHLIST =================

    private void addBookToWishlist(Book selected) {

        boolean added = new WishlistDAO().addToWishlist(
                currentUser.getUserId(),
                selected.getBookId()
        );

        if (added) {
            new Alert(
                    Alert.AlertType.INFORMATION,
                    "Book added to wishlist!"
            ).showAndWait();
        } else {
            new Alert(
                    Alert.AlertType.WARNING,
                    "This book may already be in your wishlist."
            ).showAndWait();
        }
    }
}
