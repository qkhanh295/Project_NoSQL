package app;

import java.time.LocalDate;

import org.bson.Document;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.Separator;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.TextInputDialog;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import services.BookService;
import services.Database;
import services.UserService;

public class Main extends Application {

    private Stage window;
    private Scene loginScene;

    private final Font fontMonospace = Font.font("Monospaced", 14);

    public static void main(String[] args) {
        System.out.println("Đang kết nối Database...");
        Database.users();
        Database.books();
        Database.transactions();
        
        launch(args);
    }

    @Override
    public void start(Stage primaryStage) {
        window = primaryStage;
        window.setTitle("Hệ thống Quản lý Thư viện");
        showLoginScene();
        window.show();
    }

    private void showLoginScene() {
        GridPane grid = new GridPane();
        grid.setAlignment(Pos.CENTER);
        grid.setVgap(10); grid.setHgap(10); grid.setPadding(new Insets(25));

        Label title = new Label("LIBRARY SYSTEM");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 24));

        TextField txtUser = new TextField(); txtUser.setPromptText("Username");
        PasswordField txtPass = new PasswordField(); txtPass.setPromptText("Password");

        Button btnLogin = new Button("Đăng Nhập");
        btnLogin.setStyle("-fx-background-color: #2196F3; -fx-text-fill: white; -fx-font-weight: bold;");
        
        Button btnExit = new Button("Thoát");
        btnExit.setStyle("-fx-background-color: #f44336; -fx-text-fill: white;");

        btnLogin.setOnAction(e -> {
            Document user = UserService.login(txtUser.getText(), txtPass.getText());
            if (user != null) {
                String role = user.getString("role");
                switch (role) {
                    case "Admin": showAdminDashboard(user.getString("username")); break;
                    case "Librarian": showLibrarianDashboard(user.getString("username")); break;
                    case "Reader": showReaderDashboard(user.getString("username")); break;
                    default: showAlert("Lỗi", "Role không hợp lệ");
                }
            } else {
                showAlert("Lỗi", "Sai thông tin đăng nhập!");
            }
        });
        btnExit.setOnAction(e -> window.close());

        grid.add(title, 0, 0, 2, 1);
        grid.add(new Label("User:"), 0, 1); grid.add(txtUser, 1, 1);
        grid.add(new Label("Pass:"), 0, 2); grid.add(txtPass, 1, 2);
        grid.add(new HBox(10, btnLogin, btnExit), 1, 3);

        loginScene = new Scene(grid, 400, 300);
        window.setScene(loginScene);
    }

    private void showAdminDashboard(String username) {
        BorderPane layout = new BorderPane();
        layout.setTop(createHeader("ADMIN DASHBOARD", username));

        TextArea display = createDisplayArea();

        VBox menu = new VBox(10);
        menu.setPadding(new Insets(10));
        menu.setStyle("-fx-background-color: #e0e0e0; -fx-pref-width: 180;");

        Button btnList = new Button("Danh sách User");
        Button btnAdd = new Button("Thêm User");
        Button btnDel = new Button("Xóa User");
        Button btnLogout = new Button("Đăng xuất");
        styleMenuButtons(btnList, btnAdd, btnDel, btnLogout);

        btnList.setOnAction(e -> {
            StringBuilder sb = new StringBuilder();
            sb.append(String.format("%-20s %-15s %-15s\n", "USERNAME", "PASSWORD", "ROLE"));
            sb.append("------------------------------------------------------\n");
            for (Document d : Database.getCollection("users").find()) {
                sb.append(String.format("%-20s %-15s %-15s\n",
                        d.getString("username"), d.getString("password"), d.getString("role")));
            }
            display.setText(sb.toString());
        });

        btnAdd.setOnAction(e -> showAddUserDialog(btnList));
        
        btnDel.setOnAction(e -> {
            TextInputDialog dialog = new TextInputDialog();
            dialog.setHeaderText("Nhập Username cần xóa:");
            dialog.showAndWait().ifPresent(u -> {
                if(UserService.deleteUser(u)) { showAlert("OK", "Đã xóa user " + u); btnList.fire(); }
                else showAlert("Lỗi", "Không tìm thấy user.");
            });
        });

        btnLogout.setOnAction(e -> window.setScene(loginScene));

        menu.getChildren().addAll(btnList, btnAdd, btnDel, new Separator(), btnLogout);
        layout.setLeft(menu);
        layout.setCenter(display);
        window.setScene(new Scene(layout, 800, 500));
    }

    private void showLibrarianDashboard(String username) {
        BorderPane layout = new BorderPane();
        layout.setTop(createHeader("LIBRARIAN DASHBOARD", username));

        TextArea display = createDisplayArea();

        VBox menu = new VBox(10);
        menu.setPadding(new Insets(10));
        menu.setStyle("-fx-background-color: #e0e0e0; -fx-pref-width: 180;");

        Button btnListBook = new Button("Kho Sách");
        Button btnAddBook = new Button("Thêm Sách");
        Button btnDelBook = new Button("Xóa Sách");
        Button btnBorrowed = new Button("Sách Đang Mượn");
        Button btnHistory = new Button("Lịch sử Giao dịch");
        Button btnLogout = new Button("Đăng xuất");
        styleMenuButtons(btnListBook, btnAddBook, btnDelBook, btnBorrowed, btnHistory, btnLogout);

        btnListBook.setOnAction(e -> {
            StringBuilder sb = new StringBuilder();
            sb.append(String.format("%-10s %-25s %-15s %-10s %-20s\n", "ISBN", "TITLE", "AUTHOR", "TYPE", "STATUS"));
            sb.append("------------------------------------------------------------------------------------------\n");
            
            for(Document d : Database.getCollection("books").find()) {
                boolean avail = d.getBoolean("isAvailable", true);
                boolean borrowable = d.getBoolean("isBorrowable", true);

                String status;
                if (!borrowable) status = "Chỉ đọc (E-Book)";
                else if (avail) status = "Có thể mượn";
                else status = "Đã được mượn";

                sb.append(String.format("%-10s %-25s %-15s %-10s %-20s\n",
                        d.getString("_id"), 
                        truncate(d.getString("title"), 24), 
                        truncate(d.getString("author"), 14),
                        d.getString("bookType"), 
                        status));
            }
            display.setText(sb.toString());
        });

        btnAddBook.setOnAction(e -> showAddBookDialog(btnListBook));

        btnDelBook.setOnAction(e -> {
            TextInputDialog dialog = new TextInputDialog();
            dialog.setHeaderText("Nhập ISBN cần xóa:");
            dialog.showAndWait().ifPresent(isbn -> {
                if(BookService.deleteBook(isbn)) { showAlert("OK", "Đã xóa sách: " + isbn); btnListBook.fire(); }
                else showAlert("Lỗi", "Không tìm thấy ISBN.");
            });
        });

        btnBorrowed.setOnAction(e -> {
            StringBuilder sb = new StringBuilder();

            sb.append(String.format("%-10s %-20s %-12s %-12s %-12s\n", "ISBN", "TÊN SÁCH", "NGƯỜI MƯỢN", "NGÀY MƯỢN", "HẠN TRẢ"));
            sb.append("----------------------------------------------------------------------------------\n");
            
            MongoCollection<Document> trans = Database.getCollection("transactions");
            MongoCollection<Document> books = Database.getCollection("books");

            for(Document d : trans.find(Filters.eq("returned", false))) {
                String isbn = d.getString("isbn");
                Document book = books.find(Filters.eq("_id", isbn)).first();
                String title = (book != null) ? book.getString("title") : "Unknown";

                String due = d.getString("dueDate");
                if(due == null) due = "N/A";

                sb.append(String.format("%-10s %-20s %-12s %-12s %-12s\n",
                        isbn, truncate(title, 20), d.getString("username"), d.getString("borrowDate"), due));
            }
            display.setText(sb.toString());
        });

        btnHistory.setOnAction(e -> {
            StringBuilder sb = new StringBuilder();
            sb.append("LỊCH SỬ MƯỢN TRẢ TOÀN HỆ THỐNG:\n");
            sb.append(String.format("%-10s %-22s %-12s %-12s %-12s\n", "ISBN", "TÊN SÁCH", "USER", "NGÀY MƯỢN", "NGÀY TRẢ"));
            sb.append("-----------------------------------------------------------------------------\n");

            MongoCollection<Document> trans = Database.getCollection("transactions");
            MongoCollection<Document> books = Database.getCollection("books");

            for(Document d : trans.find()) {
                String isbn = d.getString("isbn");
                Document book = books.find(Filters.eq("_id", isbn)).first();
                String title = (book != null) ? book.getString("title") : "(Sách đã xóa)";
                
                boolean returned = d.getBoolean("returned", false);
                String returnDate = returned ? d.getString("returnDate") : "---";

                sb.append(String.format("%-10s %-22s %-12s %-12s %-12s\n",
                        isbn, truncate(title, 20), d.getString("username"), d.getString("borrowDate"), returnDate));
            }
            display.setText(sb.toString());
        });

        btnLogout.setOnAction(e -> window.setScene(loginScene));

        menu.getChildren().addAll(btnListBook, btnAddBook, btnDelBook, new Separator(), btnBorrowed, btnHistory, new Separator(), btnLogout);
        layout.setLeft(menu);
        layout.setCenter(display);
        window.setScene(new Scene(layout, 950, 600));
    }

    private void showReaderDashboard(String username) {
        BorderPane layout = new BorderPane();
        layout.setTop(createHeader("READER DASHBOARD", username));

        TextArea display = createDisplayArea();

        VBox menu = new VBox(10);
        menu.setPadding(new Insets(10));
        menu.setStyle("-fx-background-color: #e0e0e0; -fx-pref-width: 180;");

        Button btnViewBooks = new Button("Xem Sách");
        Button btnBorrow = new Button("Mượn Sách");
        Button btnReturn = new Button("Trả Sách");
        Button btnMyBooks = new Button("Sách Đang Mượn");
        Button btnLogout = new Button("Đăng xuất");
        styleMenuButtons(btnViewBooks, btnBorrow, btnReturn, btnMyBooks, btnLogout);

        btnViewBooks.setOnAction(e -> {
            StringBuilder sb = new StringBuilder();
            sb.append(String.format("%-10s %-25s %-15s %-10s %-20s\n", "ISBN", "TITLE", "AUTHOR", "TYPE", "STATUS"));
            sb.append("------------------------------------------------------------------------------------------\n");
            for(Document d : Database.getCollection("books").find()) {
                boolean avail = d.getBoolean("isAvailable", true);
                boolean borrowable = d.getBoolean("isBorrowable", true);
                String status = !borrowable ? "Chỉ đọc (E-Book)" : (avail ? "Có thể mượn" : "Đã được mượn");

                sb.append(String.format("%-10s %-25s %-15s %-10s %-20s\n",
                        d.getString("_id"), truncate(d.getString("title"), 24), truncate(d.getString("author"), 14),
                        d.getString("bookType"), status));
            }
            display.setText(sb.toString());
        });

        btnBorrow.setOnAction(e -> {
            TextInputDialog dialog = new TextInputDialog();
            dialog.setTitle("Mượn Sách");
            dialog.setHeaderText("Nhập ISBN muốn mượn:");
            dialog.showAndWait().ifPresent(isbn -> {
                String today = LocalDate.now().toString();
                String due = LocalDate.now().plusDays(14).toString();
                
                if(BookService.borrowBook(isbn, username, today, due)) { 
                    String bookTitle = isbn;
                    Document book = Database.getCollection("books").find(Filters.eq("_id", isbn)).first();
                    if (book != null) bookTitle = book.getString("title");

                    showAlert("Thành công", "Đã mượn sách: " + bookTitle); 
                    btnViewBooks.fire(); 
                } else { 
                    showAlert("Thất bại", "Sách không tồn tại, đã hết, hoặc là E-Book.");
                }
            });
        });

        btnReturn.setOnAction(e -> {
            TextInputDialog dialog = new TextInputDialog();
            dialog.setTitle("Trả Sách");
            dialog.setHeaderText("Nhập ISBN muốn trả:");
            dialog.showAndWait().ifPresent(isbn -> {
                String today = LocalDate.now().toString();
                if(BookService.returnBook(isbn, username, today)) { 
                    String bookTitle = isbn;
                    Document book = Database.getCollection("books").find(Filters.eq("_id", isbn)).first();
                    if (book != null) bookTitle = book.getString("title");

                    showAlert("Thành công", "Đã trả sách: " + bookTitle); 
                    btnViewBooks.fire(); 
                }
                else showAlert("Thất bại", "Sai ISBN hoặc sách không phải do bạn mượn.");
            });
        });

        btnMyBooks.setOnAction(e -> {
            StringBuilder sb = new StringBuilder();
            sb.append(String.format("%-25s %-10s %-12s %-12s\n", "TÊN SÁCH", "ISBN", "NGÀY MƯỢN", "HẠN TRẢ"));
            sb.append("-----------------------------------------------------------------\n");
            
            MongoCollection<Document> trans = Database.getCollection("transactions");
            MongoCollection<Document> books = Database.getCollection("books");

            boolean found = false;
            for(Document d : trans.find(Filters.and(Filters.eq("username", username), Filters.eq("returned", false)))) {
                String isbn = d.getString("isbn");
                Document book = books.find(Filters.eq("_id", isbn)).first();
                String title = (book != null) ? book.getString("title") : "Unknown";
                
                String due = d.getString("dueDate");
                if(due == null) due = "N/A";

                sb.append(String.format("%-25s %-10s %-12s %-12s\n", truncate(title, 24), isbn, d.getString("borrowDate"), due));
                found = true;
            }
            if(!found) sb.append("(Bạn hiện không mượn cuốn sách nào)");
            display.setText(sb.toString());
        });

        btnLogout.setOnAction(e -> window.setScene(loginScene));

        menu.getChildren().addAll(btnViewBooks, btnBorrow, btnReturn, btnMyBooks, new Separator(), btnLogout);
        layout.setLeft(menu);
        layout.setCenter(display);
        window.setScene(new Scene(layout, 900, 600));
    }

    private void showAddUserDialog(Button refreshBtn) {
        Stage d = new Stage(); d.setTitle("Thêm User");
        GridPane g = new GridPane(); g.setPadding(new Insets(20)); g.setHgap(10); g.setVgap(10);
        
        TextField u = new TextField(); TextField p = new TextField();
        ComboBox<String> r = new ComboBox<>(); r.getItems().addAll("Admin", "Librarian", "Reader"); r.getSelectionModel().select(2);
        
        g.add(new Label("User:"), 0, 0); g.add(u, 1, 0);
        g.add(new Label("Pass:"), 0, 1); g.add(p, 1, 1);
        g.add(new Label("Role:"), 0, 2); g.add(r, 1, 2);
        
        Button btn = new Button("Lưu");
        btn.setOnAction(ev -> {
            if(UserService.addUser(u.getText(), p.getText(), r.getValue())) {
                showAlert("OK", "Thêm thành công"); d.close(); refreshBtn.fire();
            } else showAlert("Lỗi", "User đã tồn tại");
        });
        g.add(btn, 1, 3);
        d.setScene(new Scene(g, 300, 200)); d.show();
    }

    private void showAddBookDialog(Button refreshBtn) {
        Stage d = new Stage(); d.setTitle("Thêm Sách Mới");
        GridPane g = new GridPane(); g.setPadding(new Insets(20)); g.setHgap(10); g.setVgap(10);

        TextField isbn = new TextField(); TextField title = new TextField();
        TextField author = new TextField(); TextField genre = new TextField();
        ComboBox<String> type = new ComboBox<>(); type.getItems().addAll("Printed", "EBook"); type.getSelectionModel().selectFirst();

        g.add(new Label("ISBN:"), 0, 0); g.add(isbn, 1, 0);
        g.add(new Label("Title:"), 0, 1); g.add(title, 1, 1);
        g.add(new Label("Author:"), 0, 2); g.add(author, 1, 2);
        g.add(new Label("Genre:"), 0, 3); g.add(genre, 1, 3);
        g.add(new Label("Type:"), 0, 4); g.add(type, 1, 4);

        Button btn = new Button("Thêm Sách");
        btn.setOnAction(ev -> {
            boolean isPrinted = type.getValue().equals("Printed");
            Document book = new Document("_id", isbn.getText())
                .append("title", title.getText())
                .append("author", author.getText())
                .append("genre", genre.getText())
                .append("bookType", type.getValue())
                .append("isAvailable", true)
                .append("isBorrowable", isPrinted);
            
            if(BookService.addBook(book)) {
                showAlert("OK", "Đã thêm sách!"); d.close(); refreshBtn.fire();
            } else showAlert("Lỗi", "ISBN đã tồn tại hoặc lỗi dữ liệu");
        });

        g.add(btn, 1, 5);
        d.setScene(new Scene(g, 350, 300)); d.show();
    }

    private HBox createHeader(String title, String user) {
        HBox hbox = new HBox();
        hbox.setPadding(new Insets(15));
        hbox.setAlignment(Pos.CENTER_LEFT);
        hbox.setStyle("-fx-background-color: #333;");
        
        Label lbl = new Label(title + " | User: " + user);
        lbl.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        lbl.setStyle("-fx-text-fill: white;");
        
        hbox.getChildren().add(lbl);
        return hbox;
    }

    private TextArea createDisplayArea() {
        TextArea t = new TextArea();
        t.setEditable(false);
        t.setFont(fontMonospace);
        t.setText("Chào mừng! Chọn chức năng bên trái.");
        return t;
    }

    private void styleMenuButtons(Button... buttons) {
        for (Button b : buttons) {
            b.setMaxWidth(Double.MAX_VALUE);
            b.setPadding(new Insets(10));
            b.setStyle("-fx-alignment: CENTER-LEFT;");
        }
    }

    private void showAlert(String title, String content) {
        Alert a = new Alert(Alert.AlertType.INFORMATION);
        a.setTitle(title); a.setHeaderText(null); a.setContentText(content);
        a.showAndWait();
    }
    
    private String truncate(String s, int len) {
        if (s == null) return "";
        if (s.length() > len) return s.substring(0, len - 3) + "...";
        return s;
    }
}