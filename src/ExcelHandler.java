import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.sql.*;

public class ExcelHandler {

    public static void importBooksFromExcel(String excelFilePath) {
        String jdbcURL = "jdbc:mysql://localhost:3306/librarydb";
        String username = System.getenv().getOrDefault("LIBRARY_DB_USER", "YOUR_USERNAME");
        String password = System.getenv().getOrDefault("LIBRARY_DB_PASSWORD", "YOUR_PASSWORD");

        try (FileInputStream fis = new FileInputStream(excelFilePath);
             Workbook workbook = new XSSFWorkbook(fis)) {

            Sheet sheet = workbook.getSheetAt(0);
            int rowCount = sheet.getPhysicalNumberOfRows();

            try (Connection connection = DriverManager.getConnection(jdbcURL, username, password)) {
                connection.setAutoCommit(false);

                String checkSql = "SELECT COUNT(*) FROM books WHERE book_id = ?";
                String insertSql = "INSERT INTO books (book_id, title, author, pages, genre, quantity, rafnumarasi) VALUES (?, ?, ?, ?, ?, ?, ?)";
                try (PreparedStatement checkStatement = connection.prepareStatement(checkSql);
                     PreparedStatement insertStatement = connection.prepareStatement(insertSql)) {

                    for (int i = 1; i < rowCount; i++) {
                        Row row = sheet.getRow(i);
                        if (row == null) continue;

                        Integer book_id = getCellIntegerValue(row.getCell(0));
                        String title = getCellStringValue(row.getCell(1));
                        String author = getCellStringValue(row.getCell(2));
                        Integer pages = getCellIntegerValue(row.getCell(3));
                        String genre = getCellStringValue(row.getCell(4));
                        Integer quantity = getCellIntegerValue(row.getCell(5));
                        String rafnumarasi = getCellStringValue(row.getCell(6));

                        if (book_id != null) {
                            checkStatement.setInt(1, book_id);
                            ResultSet rs = checkStatement.executeQuery();
                            rs.next();
                            int count = rs.getInt(1);
                            if (count == 0) {
                                insertStatement.setInt(1, book_id);
                                insertStatement.setString(2, title);
                                insertStatement.setString(3, author);
                                insertStatement.setInt(4, pages);
                                insertStatement.setString(5, genre);
                                insertStatement.setInt(6, quantity);
                                insertStatement.setString(7, rafnumarasi);
                                insertStatement.addBatch();
                            }
                        }
                    }

                    insertStatement.executeBatch();
                    connection.commit();
                }
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }

    private static Integer getCellIntegerValue(Cell cell) {
        if (cell == null) {
            return null;
        }
        switch (cell.getCellType()) {
            case NUMERIC:
                return (int) cell.getNumericCellValue();
            case STRING:
                try {
                    return Integer.parseInt(cell.getStringCellValue());
                } catch (NumberFormatException e) {
                    return null;
                }
            default:
                return null;
        }
    }

    private static String getCellStringValue(Cell cell) {
        if (cell == null) {
            return "";
        }
        switch (cell.getCellType()) {
            case STRING:
                return cell.getStringCellValue();
            case NUMERIC:
                return String.valueOf(cell.getNumericCellValue());
            case BOOLEAN:
                return String.valueOf(cell.getBooleanCellValue());
            case FORMULA:
                return cell.getCellFormula();
            default:
                return "";
        }
    }

    public static void importLoansFromExcel(String excelFilePath) {
        String jdbcURL = "jdbc:mysql://localhost:3306/librarydb";
        String username = System.getenv().getOrDefault("LIBRARY_DB_USER", "YOUR_USERNAME");
        String password = System.getenv().getOrDefault("LIBRARY_DB_PASSWORD", "YOUR_PASSWORD");

        try (FileInputStream fis = new FileInputStream(excelFilePath);
             Workbook workbook = new XSSFWorkbook(fis)) {

            Sheet sheet = workbook.getSheetAt(0);
            int rowCount = sheet.getPhysicalNumberOfRows();

            try (Connection connection = DriverManager.getConnection(jdbcURL, username, password)) {
                connection.setAutoCommit(false);

                String sql = "INSERT INTO loans (loan_id, book_id, borrower_name, loan_date, return_date) VALUES (?, ?, ?, ?, ?)";
                try (PreparedStatement statement = connection.prepareStatement(sql)) {

                    for (int i = 1; i < rowCount; i++) {
                        Row row = sheet.getRow(i);
                        if (row == null) continue;

                        int loan_id = (int) row.getCell(0).getNumericCellValue();
                        int book_id = (int) row.getCell(1).getNumericCellValue();
                        String borrower_name = row.getCell(2).getStringCellValue();
                        String loan_date = row.getCell(3).getStringCellValue();
                        String return_date = row.getCell(4).getStringCellValue();

                        statement.setInt(1, loan_id);
                        statement.setInt(2, book_id);
                        statement.setString(3, borrower_name);
                        statement.setString(4, loan_date);
                        statement.setString(5, return_date);

                        statement.addBatch();
                    }

                    statement.executeBatch();
                    connection.commit();
                }
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }

    public static void exportBooksToExcel(String excelFilePath) {
        String jdbcURL = "jdbc:mysql://localhost:3306/librarydb";
        String username = System.getenv().getOrDefault("LIBRARY_DB_USER", "YOUR_USERNAME");
        String password = System.getenv().getOrDefault("LIBRARY_DB_PASSWORD", "YOUR_PASSWORD");

        String sql = "SELECT * FROM books";

        try (Connection connection = DriverManager.getConnection(jdbcURL, username, password);
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery();
             Workbook workbook = new XSSFWorkbook()) {

            Sheet sheet = workbook.createSheet("Kitaplar");

            Row headerRow = sheet.createRow(0);
            headerRow.createCell(0).setCellValue("Kitap ID");
            headerRow.createCell(1).setCellValue("Kitap Adı");
            headerRow.createCell(2).setCellValue("Yazar Adı");
            headerRow.createCell(3).setCellValue("Sayfa Sayısı");
            headerRow.createCell(4).setCellValue("Tür");
            headerRow.createCell(5).setCellValue("Kitap Adedi");
            headerRow.createCell(6).setCellValue("Raf Numarası");

            int rowIndex = 1;

            while (resultSet.next()) {
                Row row = sheet.createRow(rowIndex++);
                row.createCell(0).setCellValue(resultSet.getInt("book_id"));
                row.createCell(1).setCellValue(resultSet.getString("title"));
                row.createCell(2).setCellValue(resultSet.getString("author"));
                row.createCell(3).setCellValue(resultSet.getInt("pages"));
                row.createCell(4).setCellValue(resultSet.getString("genre"));
                row.createCell(5).setCellValue(resultSet.getInt("quantity"));
                row.createCell(6).setCellValue(resultSet.getInt("rafnumarasi"));
            }

            try (FileOutputStream fos = new FileOutputStream(excelFilePath)) {
                workbook.write(fos);
            }

        } catch (SQLException | IOException ex) {
            ex.printStackTrace();
        }
    }

    public static void exportLoansToExcel(String excelFilePath) {
        String jdbcURL = "jdbc:mysql://localhost:3306/librarydb";
        String username = System.getenv().getOrDefault("LIBRARY_DB_USER", "YOUR_USERNAME");
        String password = System.getenv().getOrDefault("LIBRARY_DB_PASSWORD", "YOUR_PASSWORD");

        String sql = "SELECT * FROM loans";

        try (Connection connection = DriverManager.getConnection(jdbcURL, username, password);
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery();
             Workbook workbook = new XSSFWorkbook()) {

            Sheet sheet = workbook.createSheet("Ödünçler");

            Row headerRow = sheet.createRow(0);
            headerRow.createCell(0).setCellValue("Ödünç ID");
            headerRow.createCell(1).setCellValue("Kitap ID");
            headerRow.createCell(2).setCellValue(" Kiatbı Ödünç Alan Adı");
            headerRow.createCell(3).setCellValue("Ödünç Tarihi");
            headerRow.createCell(4).setCellValue("İade Tarihi");

            int rowIndex = 1;

            while (resultSet.next()) {
                Row row = sheet.createRow(rowIndex++);
                row.createCell(0).setCellValue(resultSet.getInt("loan_id"));
                row.createCell(1).setCellValue(resultSet.getInt("book_id"));
                row.createCell(2).setCellValue(resultSet.getString("borrower_name"));
                row.createCell(3).setCellValue(resultSet.getString("loan_date"));
                row.createCell(4).setCellValue(resultSet.getString("return_date"));
            }

            try (FileOutputStream fos = new FileOutputStream(excelFilePath)) {
                workbook.write(fos);
            }

        } catch (SQLException | IOException ex) {
            ex.printStackTrace();
        }
    }
}








