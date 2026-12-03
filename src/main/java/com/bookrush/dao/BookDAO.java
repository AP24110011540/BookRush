
package com.bookrush.dao;

import com.bookrush.database.DBConnection;
import com.bookrush.model.Book;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BookDAO {

    // 1. Display all books
    public List<Book> getAllBooks() {
        List<Book> books = new ArrayList<>();

        String sql = "SELECT b.*, c.category_name FROM books b " +
                     "LEFT JOIN categories c ON b.category_id = c.category_id";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                books.add(mapBook(rs));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return books;
    }

    // 2. Search by title or author
    public List<Book> searchBooks(String keyword) {
        List<Book> books = new ArrayList<>();

        String sql = "SELECT b.*, c.category_name FROM books b " +
                     "LEFT JOIN categories c ON b.category_id = c.category_id " +
                     "WHERE b.title LIKE ? OR b.author LIKE ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, "%" + keyword + "%");
            ps.setString(2, "%" + keyword + "%");

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    books.add(mapBook(rs));
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return books;
    }

    // 3. Filter by category
    public List<Book> filterByCategory(int categoryId) {
        List<Book> books = new ArrayList<>();

        String sql = "SELECT b.*, c.category_name FROM books b " +
                     "LEFT JOIN categories c ON b.category_id = c.category_id " +
                     "WHERE b.category_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, categoryId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    books.add(mapBook(rs));
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return books;
    }

    // 4. Sort by price
    public List<Book> sortByPrice(boolean ascending) {
        List<Book> books = new ArrayList<>();

        String order = ascending ? "ASC" : "DESC";

        String sql = "SELECT b.*, c.category_name FROM books b " +
                     "LEFT JOIN categories c ON b.category_id = c.category_id " +
                     "ORDER BY b.price " + order;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                books.add(mapBook(rs));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return books;
    }

    // 5. Add a book, including its cover image
    public boolean addBook(Book book) {

        String sql = "INSERT INTO books " +
                     "(title, author, isbn, category_id, description, " +
                     "price, stock, cover_image) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, book.getTitle());
            ps.setString(2, book.getAuthor());
            ps.setString(3, book.getIsbn());
            ps.setInt(4, book.getCategoryId());
            ps.setString(5, book.getDescription());
            ps.setDouble(6, book.getPrice());
            ps.setInt(7, book.getStock());
            ps.setString(8, book.getCoverImage());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // 6. Update a book, including its cover image
    public boolean updateBook(Book book) {

        String sql = "UPDATE books SET title=?, author=?, price=?, " +
                     "stock=?, category_id=?, description=?, cover_image=? " +
                     "WHERE book_id=?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, book.getTitle());
            ps.setString(2, book.getAuthor());
            ps.setDouble(3, book.getPrice());
            ps.setInt(4, book.getStock());
            ps.setInt(5, book.getCategoryId());
            ps.setString(6, book.getDescription());
            ps.setString(7, book.getCoverImage());
            ps.setInt(8, book.getBookId());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // 7. Delete a book
    public boolean deleteBook(int bookId) {

        String sql = "DELETE FROM books WHERE book_id=?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, bookId);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Convert database row into Book object
    private Book mapBook(ResultSet rs) throws SQLException {

        Book book = new Book(
                rs.getInt("book_id"),
                rs.getString("title"),
                rs.getString("author"),
                rs.getString("isbn"),
                rs.getInt("category_id"),
                rs.getString("category_name"),
                rs.getString("description"),
                rs.getDouble("price"),
                rs.getInt("stock")
        );

        book.setCoverImage(rs.getString("cover_image"));

        return book;
    }
}
