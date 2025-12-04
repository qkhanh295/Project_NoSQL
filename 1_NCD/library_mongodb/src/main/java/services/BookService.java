package services;

import org.bson.Document;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Updates;

import utils.Color;

public class BookService {

    private static final MongoCollection<Document> col = Database.books();
    private static final MongoCollection<Document> trans = Database.transactions();

    public static boolean addBook(Document book) {
        if (book == null || !book.containsKey("_id")) return false;

        Document exists = col.find(Filters.eq("_id", book.getString("_id"))).first();
        if (exists != null) return false;

        col.insertOne(book);
        return true;
    }

    public static void listBooks() {
        System.out.println(Color.CYAN + Color.BOLD + "\n===== BOOK LIST =====" + Color.RESET);

        System.out.printf(Color.YELLOW + Color.BOLD +
                "%-12s %-25s %-20s %-15s %-10s %-10s\n" + Color.RESET,
                "ISBN", "Title", "Author", "Genre", "Type", "Available");

        System.out.println(Color.YELLOW +
                "-----------------------------------------------------------------------------------------" +
                Color.RESET);

        for (Document d : col.find()) {
            String isbn = d.getString("_id");
            String title = d.getString("title");
            String author = d.getString("author");
            String genre = d.getString("genre");
            String type = d.getString("bookType");
            boolean available = d.getBoolean("isAvailable", true);

            System.out.print(Color.PURPLE);
            System.out.printf("%-12s", isbn);
            System.out.print(Color.RESET);

            System.out.print(Color.GREEN);
            System.out.printf(" %-25s", title);
            System.out.print(Color.RESET);

            System.out.print(Color.BLUE);
            System.out.printf(" %-20s", author);
            System.out.print(Color.RESET);

            System.out.printf(" %-15s %-10s ",
                    genre, type);

            System.out.print(available ? Color.GREEN : Color.RED);
            System.out.printf("%-10s\n", available ? "YES" : "NO");
            System.out.print(Color.RESET);
        }
    }

    public static boolean deleteBook(String isbn) {
        Document b = col.find(Filters.eq("_id", isbn)).first();
        if (b == null) return false;
        col.deleteOne(Filters.eq("_id", isbn));
        return true;
    }

    public static boolean borrowBook(String isbn, String username, String borrowDate, String dueDate) {
        Document book = col.find(Filters.eq("_id", isbn)).first();
        if (book == null) return false;

        boolean available = book.getBoolean("isAvailable", true);
        boolean borrowable = book.getBoolean("isBorrowable", true);

        if (!available || !borrowable) return false;

        col.updateOne(Filters.eq("_id", isbn),
                Updates.combine(
                        Updates.set("isAvailable", false),
                        Updates.set("borrowInfo",
                                new Document("borrower", username)
                                        .append("borrowDate", borrowDate)
                                        .append("dueDate", dueDate)
                        )
                ));

        trans.insertOne(
                new Document("_id", "T" + System.currentTimeMillis())
                        .append("username", username)
                        .append("isbn", isbn)
                        .append("borrowDate", borrowDate)
                        .append("dueDate", dueDate)
                        .append("returned", false)
        );

        return true;
    }

    public static boolean returnBook(String isbn, String username, String returnDate) {
        Document book = col.find(Filters.eq("_id", isbn)).first();
        if (book == null) return false;

        Document activeTrans = trans.find(
                Filters.and(
                        Filters.eq("isbn", isbn),
                        Filters.eq("returned", false)
                )
        ).first();

        if (activeTrans == null) return false;

        if (!activeTrans.getString("username").equals(username)) {
            System.out.println(Color.RED + "You cannot return a book you did not borrow!" + Color.RESET);
            return false;
        }

        trans.updateOne(
                Filters.eq("_id", activeTrans.getString("_id")),
                Updates.combine(
                        Updates.set("returnDate", returnDate),
                        Updates.set("returned", true)
                )
        );

        col.updateOne(Filters.eq("_id", isbn),
                Updates.combine(
                        Updates.set("isAvailable", true),
                        Updates.unset("borrowInfo")
                ));

        return true;
    }

    public static void listBorrowedBooks() {
        System.out.println(Color.CYAN + Color.BOLD + "\n===== BORROWED BOOKS =====" + Color.RESET);

        System.out.printf(Color.YELLOW + Color.BOLD +
                "%-12s %-25s %-15s %-15s %-10s\n" + Color.RESET,
                "ISBN", "Title", "Borrower", "Borrow Date", "Type");

        System.out.println(Color.YELLOW +
                "----------------------------------------------------------------------------------" +
                Color.RESET);

        for (Document tr : trans.find(Filters.eq("returned", false))) {

            String isbn = tr.getString("isbn");
            String borrower = tr.getString("username");
            String borrowDate = tr.getString("borrowDate");

            Document book = col.find(Filters.eq("_id", isbn)).first();
            if (book == null) continue;

            String title = book.getString("title");
            String type = book.getString("bookType");

            System.out.print(Color.PURPLE);
            System.out.printf("%-12s", isbn);
            System.out.print(Color.RESET);

            System.out.print(Color.GREEN);
            System.out.printf(" %-25s", title);
            System.out.print(Color.RESET);

            System.out.print(Color.BLUE);
            System.out.printf(" %-15s", borrower);
            System.out.print(Color.RESET);

            System.out.printf(" %-15s %-10s\n",
                    borrowDate, type);
        }
    }
}
