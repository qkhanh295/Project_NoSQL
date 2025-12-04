package app;

import java.time.LocalDate;
import java.util.Scanner;

import org.bson.Document;
import services.*;

public class Main {

    static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {

        System.out.println("=== LibraryNoSQL (MongoDB) ===");
        // ensure collections exist
        Database.users();
        Database.books();
        Database.transactions();

        while (true) {
            System.out.println("\n==== LOGIN ====");
            System.out.print("Username: ");
            String u = sc.nextLine().trim();
            System.out.print("Password: ");
            String p = sc.nextLine().trim();

            Document user = UserService.login(u, p);

            if (user == null) {
                System.out.println("Login failed! (username/password)");
                continue;
            }

            String role = user.getString("role");

            switch (role) {
                case "Admin":
                    runAdmin();
                    break;
                case "Librarian":
                    runLibrarian();
                    break;
                case "Reader":
                    runReader(u);
                    break;
                default:
                    System.out.println("Unknown role: " + role);
            }
        }
    }

    static void runAdmin() {
        while (true) {
            System.out.println("\n--- ADMIN MENU ---");
            System.out.println("1. Add User");
            System.out.println("2. List Users");
            System.out.println("3. Delete User");
            System.out.println("0. Logout");

            int c = Integer.parseInt(sc.nextLine());

            if (c == 1) {
                System.out.print("Username: ");
                String u = sc.nextLine();
                System.out.print("Password: ");
                String p = sc.nextLine();
                System.out.print("Role (Admin/Librarian/Reader): ");
                String r = sc.nextLine();

                if (UserService.addUser(u, p, r))
                    System.out.println("Added!");
                else
                    System.out.println("Failed! Username exists or fields empty.");
            } else if (c == 2) {
                UserService.listUsers();
            } else if (c == 3) {
                System.out.print("Username to delete: ");
                UserService.deleteUser(sc.nextLine());
            } else if (c == 0) return;
        }
    }

    static void runLibrarian() {
        while (true) {
            System.out.println("\n--- LIBRARIAN MENU ---");
            System.out.println("1. Add Book");
            System.out.println("2. List Books");
            System.out.println("3. Delete Book");
            System.out.println("0. Logout");

            int c = Integer.parseInt(sc.nextLine());

            if (c == 1) {
                System.out.print("ISBN: ");
                String isbn = sc.nextLine();
                System.out.print("Title: ");
                String t = sc.nextLine();
                System.out.print("Author: ");
                String a = sc.nextLine();
                System.out.print("Genre: ");
                String g = sc.nextLine();
                System.out.print("Type (Printed/EBook): ");
                String type = sc.nextLine();

                Document book = new Document("_id", isbn)
                        .append("title", t)
                        .append("author", a)
                        .append("genre", g)
                        .append("bookType", type)
                        .append("isAvailable", true)
                        .append("isBorrowable", type.equalsIgnoreCase("EBook") ? false : true);

                if (BookService.addBook(book))
                    System.out.println("Book added!");
                else
                    System.out.println("ISBN exists or invalid input!");
            } else if (c == 2) {
                BookService.listBooks();
            } else if (c == 3) {
                System.out.print("ISBN to delete: ");
                BookService.deleteBook(sc.nextLine());
            } else if (c == 0) return;
        }
    }

    static void runReader(String username) {
        while (true) {
            System.out.println("\n--- READER MENU ---");
            System.out.println("1. List Books");
            System.out.println("2. Borrow Book");
            System.out.println("3. Return Book");
            System.out.println("0. Logout");

            int c = Integer.parseInt(sc.nextLine());

            if (c == 1) BookService.listBooks();
            else if (c == 2) {
                System.out.print("ISBN: ");
                String isbn = sc.nextLine();
                String today = LocalDate.now().toString();
                String dueDate = LocalDate.now().plusDays(10).toString();
                boolean ok = BookService.borrowBook(isbn, username, today, dueDate);
                System.out.println(ok ? "Borrowed! Return by " + dueDate : "Failed! (not available / ebook)");
            } else if (c == 3) {
                System.out.print("ISBN: ");
                String isbn = sc.nextLine();
                String today = LocalDate.now().toString();
                boolean ok = BookService.returnBook(isbn, username, today);
                System.out.println(ok ? "Returned!" : "Failed!");
            } else if (c == 0) return;
        }
    }
}
