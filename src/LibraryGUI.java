import javax.swing.*;
import java.awt.*;
import java.io.File;

public class LibraryGUI {
    private JFrame frame;
    private JPanel mainPanel;
    private CardLayout cardLayout;
    private JButton kitapÖdünçAlButton;
    private JButton iadeEdilenKitaplarıGösterButton;
    private JButton kitapEkleButton;
    private JButton kitapİadeEtButton;
    private JButton kitapGösterButton;
    private JButton excelİleBağlantıButton;

    public void createAndShowGUI() {
        frame = new JFrame("Kütüphane Yönetimi");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(800, 600);

        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);


        JPanel menuPanel = new JPanel(new GridBagLayout());
        menuPanel.setBackground(new Color(173, 216, 230));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);

        JButton loanButton = new JButton("Kitap Ödünç Al");
        JButton returnButton = new JButton("Kitap İade Et");
        JButton showBooksButton = new JButton("Kitapları Göster");
        JButton addBookButton = new JButton("Kitap Ekle");
        JButton showLoanedBooksButton = new JButton("Ödünç Alınan Kitapları Göster");
        JButton excelButton = new JButton("Excel ile Bağlantı");


        Color buttonColor = new Color(100, 149, 237);
        Color buttonTextColor = Color.WHITE;
        Font buttonFont = new Font("Arial", Font.BOLD, 14);

        JButton[] buttons = {loanButton, returnButton, showBooksButton, addBookButton, showLoanedBooksButton, excelButton};
        for (JButton button : buttons) {
            button.setBackground(buttonColor);
            button.setForeground(buttonTextColor);
            button.setFont(buttonFont);
        }

        gbc.gridx = 0;
        gbc.gridy = 0;
        menuPanel.add(loanButton, gbc);
        gbc.gridy++;
        menuPanel.add(returnButton, gbc);
        gbc.gridy++;
        menuPanel.add(showBooksButton, gbc);
        gbc.gridy++;
        menuPanel.add(addBookButton, gbc);
        gbc.gridy++;
        menuPanel.add(showLoanedBooksButton, gbc);
        gbc.gridy++;
        menuPanel.add(excelButton, gbc);


        loanButton.addActionListener(e -> cardLayout.show(mainPanel, "loanPanel"));
        returnButton.addActionListener(e -> cardLayout.show(mainPanel, "returnPanel"));
        showBooksButton.addActionListener(e -> cardLayout.show(mainPanel, "showBooksPanel"));
        addBookButton.addActionListener(e -> cardLayout.show(mainPanel, "addBookPanel"));
        showLoanedBooksButton.addActionListener(e -> cardLayout.show(mainPanel, "showLoanedBooksPanel"));
        excelButton.addActionListener(e -> cardLayout.show(mainPanel, "excelPanel"));


        mainPanel.add(menuPanel, "menuPanel");
        mainPanel.add(createLoanPanel(), "loanPanel");
        mainPanel.add(createReturnPanel(), "returnPanel");
        mainPanel.add(createShowBooksPanel(), "showBooksPanel");
        mainPanel.add(createAddBookPanel(), "addBookPanel");
        mainPanel.add(createShowLoanedBooksPanel(), "showLoanedBooksPanel");
        mainPanel.add(createExcelPanel(), "excelPanel");

        frame.add(mainPanel);
        cardLayout.show(mainPanel, "menuPanel");
        frame.setVisible(true);
    }

    private JPanel createLoanPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(new Color(240, 248, 255));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);

        gbc.gridx = 0;
        gbc.gridy = 0;
        panel.add(new JLabel("Kitap ID:"), gbc);
        JTextField bookIdField = new JTextField(20);
        gbc.gridx = 1;
        panel.add(bookIdField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        panel.add(new JLabel("Kitabı Ödünç Alan Ad Soyad:"), gbc);
        JTextField borrowerField = new JTextField(20);
        gbc.gridx = 1;
        panel.add(borrowerField, gbc);

        JButton loanButton = new JButton("Ödünç Al");
        JButton backButton = new JButton("Geri");
        Color buttonColor = new Color(100, 149, 237);
        Color buttonTextColor = Color.WHITE;
        Font buttonFont = new Font("Arial", Font.BOLD, 14);

        loanButton.setBackground(buttonColor);
        loanButton.setForeground(buttonTextColor);
        loanButton.setFont(buttonFont);
        backButton.setBackground(buttonColor);
        backButton.setForeground(buttonTextColor);
        backButton.setFont(buttonFont);

        gbc.gridx = 0;
        gbc.gridy = 2;
        panel.add(loanButton, gbc);

        gbc.gridx = 1;
        panel.add(backButton, gbc);

        loanButton.addActionListener(e -> {
            String bookIdStr = bookIdField.getText();
            String borrower = borrowerField.getText();

            try {
                int bookId = Integer.parseInt(bookIdStr);
                Database.borrowBook(bookId, borrower);
                JOptionPane.showMessageDialog(frame, "Kitap ödünç alındı: " + bookId + ", " + borrower);
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(frame, "Geçersiz Kitap ID: " + bookIdStr);
            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(frame, "Bir hata oluştu: " + ex.getMessage());
            }
        });

        backButton.addActionListener(e -> cardLayout.show(mainPanel, "menuPanel"));

        return panel;
    }

    private JPanel createReturnPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(new Color(240, 248, 255)); // Açık mavi arka plan rengi
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);

        gbc.gridx = 0;
        gbc.gridy = 0;
        panel.add(new JLabel("Kitap ID:"), gbc);
        JTextField bookIdField = new JTextField(20);
        gbc.gridx = 1;
        panel.add(bookIdField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        panel.add(new JLabel("Kitap İade Eden Ad Soyad:"), gbc);
        JTextField borrowerField = new JTextField(20);
        gbc.gridx = 1;
        panel.add(borrowerField, gbc);

        JButton returnButton = new JButton("İade Et");
        JButton backButton = new JButton("Geri");
        Color buttonColor = new Color(100, 149, 237);
        Color buttonTextColor = Color.WHITE;
        Font buttonFont = new Font("Arial", Font.BOLD, 14);

        returnButton.setBackground(buttonColor);
        returnButton.setForeground(buttonTextColor);
        returnButton.setFont(buttonFont);
        backButton.setBackground(buttonColor);
        backButton.setForeground(buttonTextColor);
        backButton.setFont(buttonFont);

        gbc.gridx = 0;
        gbc.gridy = 2;
        panel.add(returnButton, gbc);

        gbc.gridx = 1;
        panel.add(backButton, gbc);

        returnButton.addActionListener(e -> {
            String bookIdStr = bookIdField.getText();
            String borrower = borrowerField.getText();

            try {
                int bookId = Integer.parseInt(bookIdStr);
                Database.returnBook(bookId, borrower);
                JOptionPane.showMessageDialog(frame, "Kitap iade edildi: " + bookId + ", " + borrower);
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(frame, "Geçersiz Kitap ID: " + bookIdStr);
            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(frame, "Bir hata oluştu: " + ex.getMessage());
            }
        });

        backButton.addActionListener(e -> cardLayout.show(mainPanel, "menuPanel"));

        return panel;
    }

    private JPanel createShowBooksPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(240, 248, 255));


        Object[][] data = Database.getAllBooksData();
        String[] columnNames = {"Kitap ID", "Kitap Adı", "Yazar", "Sayfa Sayısı", "Kitap Türü", "Kitap Adedi", "Raf Numarası"};


        JTable table = new JTable(data, columnNames);
        JScrollPane scrollPane = new JScrollPane(table);
        panel.add(scrollPane, BorderLayout.CENTER);

        JButton backButton = new JButton("Geri");
        Color buttonColor = new Color(100, 149, 237);
        Color buttonTextColor = Color.WHITE;
        Font buttonFont = new Font("Arial", Font.BOLD, 14);

        backButton.setBackground(buttonColor);
        backButton.setForeground(buttonTextColor);
        backButton.setFont(buttonFont);

        panel.add(backButton, BorderLayout.SOUTH);

        backButton.addActionListener(e -> cardLayout.show(mainPanel, "menuPanel"));

        return panel;
    }


    private JPanel createAddBookPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0;
        gbc.gridy = 0;
        panel.add(new JLabel("Başlık:"), gbc);
        JTextField titleField = new JTextField(20);
        gbc.gridx = 1;
        panel.add(titleField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        panel.add(new JLabel("Yazar:"), gbc);
        JTextField authorField = new JTextField(20);
        gbc.gridx = 1;
        panel.add(authorField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        panel.add(new JLabel("Sayfa Sayısı:"), gbc);
        JTextField pagesField = new JTextField(20);
        gbc.gridx = 1;
        panel.add(pagesField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 3;
        panel.add(new JLabel("Tür:"), gbc);
        JTextField genreField = new JTextField(20);
        gbc.gridx = 1;
        panel.add(genreField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 4;
        panel.add(new JLabel("Miktar:"), gbc);
        JTextField quantityField = new JTextField(20);
        gbc.gridx = 1;
        panel.add(quantityField, gbc);

        JButton addButton = new JButton("Ekle");
        gbc.gridx = 0;
        gbc.gridy = 5;
        gbc.gridwidth = 1;
        panel.add(addButton, gbc);

        JButton backButton = new JButton("Geri");
        gbc.gridx = 1;
        panel.add(backButton, gbc);


        Color buttonColor = new Color(100, 149, 237);
        Color buttonTextColor = Color.WHITE;
        Font buttonFont = new Font("Arial", Font.BOLD, 14);

        addButton.setBackground(buttonColor);
        addButton.setForeground(buttonTextColor);
        addButton.setFont(buttonFont);
        backButton.setBackground(buttonColor);
        backButton.setForeground(buttonTextColor);
        backButton.setFont(buttonFont);

        addButton.addActionListener(e -> {
            String title = titleField.getText();
            String author = authorField.getText();
            String pagesStr = pagesField.getText();
            String genre = genreField.getText();
            String quantityStr = quantityField.getText();

            try {
                int pages = Integer.parseInt(pagesStr);
                int quantity = Integer.parseInt(quantityStr);

                Database.addBook(title, author, pages, genre, quantity);
                JOptionPane.showMessageDialog(frame, "Kitap eklendi: " + title + ", " + author + ", " + pages + ", " + genre + ", " + quantity);
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(frame, "Geçersiz sayfa sayısı veya miktar.");
            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(frame, "Bir hata oluştu: " + ex.getMessage());
            }
        });

        backButton.addActionListener(e -> cardLayout.show(mainPanel, "menuPanel"));

        return panel;
    }





    private JPanel createShowLoanedBooksPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(240, 248, 255));


        Object[][] data = Database.getLoanedBooksData();
        String[] columnNames = Database.getLoanedBooksColumnNames();


        if (data != null && columnNames != null) {
            JTable table = new JTable(data, columnNames);
            JScrollPane scrollPane = new JScrollPane(table);
            panel.add(scrollPane, BorderLayout.CENTER);
        } else {

            JTextArea errorArea = new JTextArea("No data available.");
            errorArea.setEditable(false);
            panel.add(new JScrollPane(errorArea), BorderLayout.CENTER);
        }

        JButton backButton = new JButton("Geri");
        Color buttonColor = new Color(100, 149, 237);
        Color buttonTextColor = Color.WHITE;
        Font buttonFont = new Font("Arial", Font.BOLD, 14);

        backButton.setBackground(buttonColor);
        backButton.setForeground(buttonTextColor);
        backButton.setFont(buttonFont);

        panel.add(backButton, BorderLayout.SOUTH);

        backButton.addActionListener(e -> cardLayout.show(mainPanel, "menuPanel"));

        return panel;
    }




    private JPanel createExcelPanel() {
        JPanel panel = new JPanel(new GridLayout(2, 2));
        JButton importButton = new JButton("Excel'den Veri Al");
        JButton exportButton = new JButton("Excel'e Veri Aktar");
        JButton backButton = new JButton("Geri");

        panel.add(importButton);
        panel.add(exportButton);
        panel.add(backButton);

        importButton.addActionListener(e -> {
            JFileChooser fileChooser = new JFileChooser();
            int option = fileChooser.showOpenDialog(frame);
            if (option == JFileChooser.APPROVE_OPTION) {
                File file = fileChooser.getSelectedFile();
                String filePath = file.getAbsolutePath();

                int choice = JOptionPane.showOptionDialog(
                        frame,
                        "Hangi veriyi import etmek istiyorsunuz?",
                        "Veri Seçimi",
                        JOptionPane.DEFAULT_OPTION,
                        JOptionPane.INFORMATION_MESSAGE,
                        null,
                        new Object[]{"Kitaplar", "Ödünçler"},
                        "Kitaplar"
                );
                if (choice == 0) {
                    ExcelHandler.importBooksFromExcel(filePath);
                } else if (choice == 1) {
                    ExcelHandler.importLoansFromExcel(filePath);
                }
            }
        });

        exportButton.addActionListener(e -> {
            JFileChooser fileChooser = new JFileChooser();
            int option = fileChooser.showSaveDialog(frame);
            if (option == JFileChooser.APPROVE_OPTION) {
                File file = fileChooser.getSelectedFile();
                String filePath = file.getAbsolutePath();

                int choice = JOptionPane.showOptionDialog(
                        frame,
                        "Hangi veriyi excel'e aktarmak istiyorsunuz?",
                        "Veri Seçimi",
                        JOptionPane.DEFAULT_OPTION,
                        JOptionPane.INFORMATION_MESSAGE,
                        null,
                        new Object[]{"Kitaplar", "Ödünçler"},
                        "Kitaplar"
                );
                if (choice == 0) {
                    ExcelHandler.exportBooksToExcel(filePath);
                } else if (choice == 1) {
                    ExcelHandler.exportLoansToExcel(filePath);
                }
            }
        });

        backButton.addActionListener(e -> cardLayout.show(mainPanel, "menuPanel"));

        return panel;
    }







    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            LibraryGUI gui = new LibraryGUI();
            gui.createAndShowGUI();
        });
    }
}









