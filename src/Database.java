import java.sql.*;
public class Database {
    private static final String URL = "jdbc:mysql://localhost:3306/librarydb";
    private static final String USER = System.getenv().getOrDefault("LIBRARY_DB_USER", "YOUR_USERNAME");
    private static final String PASSWORD = System.getenv().getOrDefault("LIBRARY_DB_PASSWORD", "YOUR_PASSWORD");

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    public static void addBook(String title, String author, int pages, String genre, int quantity) {
        String selectSql = "SELECT quantity FROM books WHERE title = ? AND author = ? AND pages = ? AND genre = ?";
        String insertSql = "INSERT INTO books (title, author, pages, genre, quantity) VALUES (?, ?, ?, ?, ?)";
        String updateSql = "UPDATE books SET quantity = quantity + ? WHERE title = ? AND author = ? AND pages = ? AND genre = ?";

        try (Connection conn = getConnection();
             PreparedStatement selectStmt = conn.prepareStatement(selectSql);
             PreparedStatement insertStmt = conn.prepareStatement(insertSql);
             PreparedStatement updateStmt = conn.prepareStatement(updateSql)) {


            selectStmt.setString(1, title);
            selectStmt.setString(2, author);
            selectStmt.setInt(3, pages);
            selectStmt.setString(4, genre);
            ResultSet rs = selectStmt.executeQuery();

            if (rs.next()) {

                updateStmt.setInt(1, quantity);
                updateStmt.setString(2, title);
                updateStmt.setString(3, author);
                updateStmt.setInt(4, pages);
                updateStmt.setString(5, genre);
                updateStmt.executeUpdate();
            } else {

                insertStmt.setString(1, title);
                insertStmt.setString(2, author);
                insertStmt.setInt(3, pages);
                insertStmt.setString(4, genre);
                insertStmt.setInt(5, quantity);
                insertStmt.executeUpdate();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }


    public static void borrowBook(int bookId, String borrowerName) {
        String query = "INSERT INTO loans (book_id, borrower_name, loan_date) VALUES (?, ?, CURDATE())";
        String updateQuery = "UPDATE books SET quantity = quantity - 1 WHERE book_id = ?";

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(query);
             PreparedStatement updateStmt = conn.prepareStatement(updateQuery)) {
            stmt.setInt(1, bookId);
            stmt.setString(2, borrowerName);
            stmt.executeUpdate();

            updateStmt.setInt(1, bookId);
            updateStmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }


    public static void returnBook(int bookId, String borrowerName) {
        String updateQuery = "UPDATE loans SET return_date = CURDATE() WHERE book_id = ? AND borrower_name = ?";

        String updateBookQuery = "UPDATE books SET quantity = quantity + 1 WHERE book_id = ?";


        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(updateQuery);
             PreparedStatement updateStmt = conn.prepareStatement(updateBookQuery)) {

            stmt.setInt(1, bookId);
            stmt.setString(2, borrowerName);
            int rowsUpdated = stmt.executeUpdate();


            if (rowsUpdated > 0) {
                updateStmt.setInt(1, bookId);
                updateStmt.executeUpdate();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static Object[][] getAllBooksData() {
        Object[][] data = null;
        String query = "SELECT * FROM books";

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement(ResultSet.TYPE_SCROLL_INSENSITIVE, ResultSet.CONCUR_READ_ONLY);
             ResultSet rs = stmt.executeQuery(query)) {


            rs.last();
            int rowCount = rs.getRow();
            rs.beforeFirst();


            int columnCount = rs.getMetaData().getColumnCount();

            data = new Object[rowCount][columnCount];
            int rowIndex = 0;

            while (rs.next()) {
                for (int colIndex = 1; colIndex <= columnCount; colIndex++) {
                    data[rowIndex][colIndex - 1] = rs.getObject(colIndex);
                }
                rowIndex++;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return data;
    }


    public static Object[][] getLoanedBooksData() {
        Object[][] data = null;
        String query = "SELECT loans.loan_id, books.book_id, books.quantity, books.title,  loans.borrower_name, loans.loan_date, loans.return_date " +
                "FROM loans JOIN books ON loans.book_id = books.book_id";

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement(ResultSet.TYPE_SCROLL_INSENSITIVE, ResultSet.CONCUR_READ_ONLY);
             ResultSet rs = stmt.executeQuery(query)) {


            int columnCount = rs.getMetaData().getColumnCount();


            rs.last();
            int rowCount = rs.getRow();
            rs.beforeFirst();

            data = new Object[rowCount][columnCount];
            int rowIndex = 0;

            while (rs.next()) {
                for (int colIndex = 1; colIndex <= columnCount; colIndex++) {
                    data[rowIndex][colIndex - 1] = rs.getObject(colIndex);
                }
                rowIndex++;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return data;
    }

    public static String[] getLoanedBooksColumnNames() {
        return new String[]{"Ödünç Alma ID",  "Kitap ID", "Raftaki Kitap Adedi" , "Kitap Adı" , "Ödünç Alan Adı Soyadı", "Ödünç Alma Tarihi", "Teslim Etme Tarihi" };
    }
}


