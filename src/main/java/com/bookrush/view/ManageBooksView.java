
package com.bookrush.view;

import com.bookrush.dao.BookDAO;
import com.bookrush.dao.CategoryDAO;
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

import java.util.Map;

public class ManageBooksView {

    private final BookDAO bookDAO = new BookDAO();

    private final TableView<Book> table = new TableView<>();

    private TextField titleField;
    private TextField authorField;
    private TextField isbnField;
    private TextField priceField;
    private TextField stockField;
    private TextField coverImageField;
    private TextArea descriptionField;
    private ComboBox<String> categoryBox;

    private Map<Integer, String> categories;
    private User currentUser;

    public void show(Stage stage, User user) {

        currentUser = user;

        categories = new CategoryDAO().getAllCategories();

        // HEADER

        Label logo = new Label("BOOKRUSH");
        logo.setStyle(
                "-fx-font-size: 25px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: white;"
        );

        Label section = new Label("INVENTORY MANAGEMENT");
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

        // PAGE TITLE

        Label heading = new Label("Manage Books");
        heading.setStyle(
                "-fx-font-size: 29px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #172B4D;"
        );

        Label subtitle = new Label(
                "Add new books, update inventory and manage book details."
        );

        subtitle.setStyle("-fx-text-fill: #777777;");

        VBox intro = new VBox(8, heading, subtitle);

        // TABLE COLUMNS

        TableColumn<Book, String> idCol =
                new TableColumn<>("ID");

        idCol.setCellValueFactory(data ->
                new SimpleStringProperty(
                        String.valueOf(data.getValue().getBookId())
                )
        );

        TableColumn<Book, String> titleCol =
                new TableColumn<>("Book Title");

        titleCol.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().getTitle())
        );

        TableColumn<Book, String> authorCol =
                new TableColumn<>("Author");

        authorCol.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().getAuthor())
        );

        TableColumn<Book, String> categoryCol =
                new TableColumn<>("Category");

        categoryCol.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().getCategoryName())
        );

        TableColumn<Book, String> priceCol =
                new TableColumn<>("Price");

        priceCol.setCellValueFactory(data ->
                new SimpleStringProperty(
                        "₹" + data.getValue().getPrice()
                )
        );

        TableColumn<Book, String> stockCol =
                new TableColumn<>("Stock");

        stockCol.setCellValueFactory(data ->
                new SimpleStringProperty(
                        String.valueOf(data.getValue().getStock())
                )
        );

        table.getColumns().addAll(
                idCol, titleCol, authorCol,
                categoryCol, priceCol, stockCol
        );

        table.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS
        );

        table.setPrefHeight(280);

        loadBooks();

        // FORM FIELDS

        titleField = new TextField();
        titleField.setPromptText("Book title");

        authorField = new TextField();
        authorField.setPromptText("Author name");

        isbnField = new TextField();
        isbnField.setPromptText("ISBN");

        priceField = new TextField();
        priceField.setPromptText("Price (₹)");

        stockField = new TextField();
        stockField.setPromptText("Available stock");

        coverImageField = new TextField();
        coverImageField.setPromptText(
                "Paste book cover image URL"
        );

        descriptionField = new TextArea();
        descriptionField.setPromptText("Book description");
        descriptionField.setPrefRowCount(3);
        descriptionField.setWrapText(true);

        categoryBox = new ComboBox<>();
        categoryBox.setPromptText("Select category");
        categoryBox.setMaxWidth(Double.MAX_VALUE);

        categoryBox.getItems().addAll(categories.values());

        // FORM LAYOUT

        Label formTitle = new Label("Book Details");
        formTitle.setStyle(
                "-fx-font-size: 20px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #172B4D;"
        );

        GridPane form = new GridPane();
        form.setHgap(15);
        form.setVgap(12);

        form.add(new Label("Book Title"), 0, 0);
        form.add(titleField, 1, 0);

        form.add(new Label("Author"), 2, 0);
        form.add(authorField, 3, 0);

        form.add(new Label("ISBN"), 0, 1);
        form.add(isbnField, 1, 1);

        form.add(new Label("Category"), 2, 1);
        form.add(categoryBox, 3, 1);

        form.add(new Label("Price"), 0, 2);
        form.add(priceField, 1, 2);

        form.add(new Label("Stock"), 2, 2);
        form.add(stockField, 3, 2);

        form.add(new Label("Cover Image URL"), 0, 3);
        form.add(coverImageField, 1, 3, 3, 1);

        form.add(new Label("Description"), 0, 4);
        form.add(descriptionField, 1, 4, 3, 1);

        for (int i = 0; i < 4; i++) {
            ColumnConstraints col = new ColumnConstraints();
            col.setPercentWidth(25);
            form.getColumnConstraints().add(col);
        }

        // BUTTONS

        Button addButton = new Button("ADD BOOK");

        addButton.setStyle(
                "-fx-background-color: #287A45;" +
                "-fx-text-fill: white;"
        );

        Button updateButton = new Button("UPDATE BOOK");

        Button deleteButton = new Button("DELETE BOOK");

        deleteButton.setStyle(
                "-fx-background-color: #B84242;" +
                "-fx-text-fill: white;"
        );

        Button refreshButton = new Button("REFRESH");

        HBox actions = new HBox(
                12,
                addButton,
                updateButton,
                deleteButton,
                refreshButton
        );

        actions.setAlignment(Pos.CENTER_LEFT);

        VBox formCard = new VBox(
                18,
                formTitle,
                form,
                actions
        );

        formCard.setPadding(new Insets(22));
        formCard.setStyle(
                "-fx-background-color: white;" +
                "-fx-background-radius: 12px;"
        );

        // SELECT BOOK EVENT

        table.getSelectionModel()
                .selectedItemProperty()
                .addListener((obs, oldBook, selected) -> {

                    if (selected != null) {
                        fillForm(selected);
                    }
                });

        // ADD BOOK EVENT

        addButton.setOnAction(event -> addBook());

        // UPDATE BOOK EVENT

        updateButton.setOnAction(event -> updateBook());

        // DELETE BOOK EVENT

        deleteButton.setOnAction(event -> deleteBook());

        // REFRESH EVENT

        refreshButton.setOnAction(event -> {
            loadBooks();
            clearForm();
        });

        // BACK EVENT

        backButton.setOnAction(event ->
                new AdminView().show(stage, currentUser)
        );

        // MAIN LAYOUT

        VBox content = new VBox(
                22,
                intro,
                table,
                formCard
        );

        content.setPadding(new Insets(30));
        content.setMaxWidth(1200);

        VBox root = new VBox(header, content);
        root.setAlignment(Pos.TOP_CENTER);
        root.setStyle("-fx-background-color: #F6F1E8;");

        ScrollPane scrollPane = new ScrollPane(root);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle(
                "-fx-background: #F6F1E8;" +
                "-fx-background-color: #F6F1E8;"
        );

        Scene scene = new Scene(scrollPane, 1150, 850);

        scene.getStylesheets().add(
                getClass().getResource("/styles/bookrush.css")
                        .toExternalForm()
        );

        stage.setTitle("BookRush - Manage Books");
        stage.setScene(scene);
        stage.show();
    }

    // LOAD BOOKS

    private void loadBooks() {
        table.setItems(
                FXCollections.observableArrayList(
                        bookDAO.getAllBooks()
                )
        );
    }

    // FILL FORM WHEN SELECTING A BOOK

    private void fillForm(Book book) {

        titleField.setText(book.getTitle());
        authorField.setText(book.getAuthor());
        isbnField.setText(book.getIsbn());
        priceField.setText(String.valueOf(book.getPrice()));
        stockField.setText(String.valueOf(book.getStock()));

        descriptionField.setText(book.getDescription());

        coverImageField.setText(book.getCoverImage());

        categoryBox.setValue(book.getCategoryName());
    }

    // ADD BOOK

    private void addBook() {

        try {

            if (!validateForm()) {
                return;
            }

            Book book = new Book();

            book.setTitle(titleField.getText().trim());
            book.setAuthor(authorField.getText().trim());
            book.setIsbn(isbnField.getText().trim());
            book.setCategoryId(getCategoryId());
            book.setDescription(descriptionField.getText().trim());
            book.setPrice(Double.parseDouble(priceField.getText().trim()));
            book.setStock(Integer.parseInt(stockField.getText().trim()));
            book.setCoverImage(coverImageField.getText().trim());

            if (bookDAO.addBook(book)) {

                showInfo("Book added successfully!");

                loadBooks();
                clearForm();

            } else {
                showError("Could not add book. Check ISBN or database details.");
            }

        } catch (NumberFormatException e) {
            showError("Enter a valid price and stock quantity.");
        }
    }

    // UPDATE BOOK

    private void updateBook() {

        Book selected = table.getSelectionModel().getSelectedItem();

        if (selected == null) {
            showError("Please select a book to update.");
            return;
        }

        try {

            if (!validateForm()) {
                return;
            }

            selected.setTitle(titleField.getText().trim());
            selected.setAuthor(authorField.getText().trim());
            selected.setIsbn(isbnField.getText().trim());
            selected.setCategoryId(getCategoryId());
            selected.setDescription(descriptionField.getText().trim());
            selected.setPrice(Double.parseDouble(priceField.getText().trim()));
            selected.setStock(Integer.parseInt(stockField.getText().trim()));
            selected.setCoverImage(coverImageField.getText().trim());

            if (bookDAO.updateBook(selected)) {

                showInfo("Book updated successfully!");

                loadBooks();
                clearForm();

            } else {
                showError("Could not update book.");
            }

        } catch (NumberFormatException e) {
            showError("Enter a valid price and stock quantity.");
        }
    }

    // DELETE BOOK

    private void deleteBook() {

        Book selected = table.getSelectionModel().getSelectedItem();

        if (selected == null) {
            showError("Please select a book to delete.");
            return;
        }

        Alert confirmation = new Alert(
                Alert.AlertType.CONFIRMATION,
                "Delete " + selected.getTitle() + "?"
        );

        confirmation.showAndWait().ifPresent(response -> {

            if (response == ButtonType.OK) {

                if (bookDAO.deleteBook(selected.getBookId())) {

                    showInfo("Book deleted successfully!");

                    loadBooks();
                    clearForm();

                } else {
                    showError("Could not delete book.");
                }
            }
        });
    }

    // VALIDATE FORM

    private boolean validateForm() {

        if (titleField.getText().isBlank()
                || authorField.getText().isBlank()
                || priceField.getText().isBlank()
                || stockField.getText().isBlank()
                || categoryBox.getValue() == null) {

            showError("Please fill in all required fields.");
            return false;
        }

        double price = Double.parseDouble(priceField.getText().trim());
        int stock = Integer.parseInt(stockField.getText().trim());

        if (price < 0 || stock < 0) {
            showError("Price and stock cannot be negative.");
            return false;
        }

        return true;
    }

    // GET CATEGORY ID

    private int getCategoryId() {

        return categories.entrySet()
                .stream()
                .filter(entry ->
                        entry.getValue().equals(categoryBox.getValue()))
                .map(Map.Entry::getKey)
                .findFirst()
                .orElse(-1);
    }

    // CLEAR FORM

    private void clearForm() {

        titleField.clear();
        authorField.clear();
        isbnField.clear();
        priceField.clear();
        stockField.clear();
        coverImageField.clear();
        descriptionField.clear();
        categoryBox.setValue(null);

        table.getSelectionModel().clearSelection();
    }

    private void showInfo(String message) {
        new Alert(
                Alert.AlertType.INFORMATION,
                message
        ).showAndWait();
    }

    private void showError(String message) {
        new Alert(
                Alert.AlertType.WARNING,
                message
        ).showAndWait();
    }
}
