package services;

import org.bson.Document;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Updates;

public class BookService {

    private static final MongoCollection<Document> col = Database.books();

    public static boolean addBook(Document book) {
        if (book == null || book.getString("_id") == null) return false;
        Document exists = col.find(Filters.eq("_id", book.getString("_id"))).first();
        if (exists != null) return false;

        col.insertOne(book);
        return true;
    }

    public static void listBooks() {
        for (Document b : col.find()) {
            System.out.println(b.toJson());
        }
    }

    public static void deleteBook(String isbn) {
        col.deleteOne(Filters.eq("_id", isbn));
    }

    public static boolean borrowBook(String isbn, String username, String today, String dueDate) {
        Document book = col.find(Filters.eq("_id", isbn)).first();
        if (book == null) return false;
        Boolean available = book.getBoolean("isAvailable", true);
        Boolean borrowable = book.getBoolean("isBorrowable", true);
        if (!available || !borrowable) return false;

        col.updateOne(
                Filters.eq("_id", isbn),
                Updates.combine(
                        Updates.set("isAvailable", false),
                        Updates.set("borrowInfo",
                                new Document("borrower", username)
                                        .append("borrowDate", today)
                                        .append("dueDate", dueDate)
                        )
                )
        );

        Database.transactions().insertOne(
                new Document("username", username)
                        .append("isbn", isbn)
                        .append("borrowDate", today)
        );
        return true;
    }

    public static boolean returnBook(String isbn, String username, String today) {
        Document book = col.find(Filters.eq("_id", isbn)).first();
        if (book == null) return false;

        col.updateOne(
                Filters.eq("_id", isbn),
                Updates.combine(
                        Updates.set("isAvailable", true),
                        Updates.unset("borrowInfo")
                )
        );

        Database.transactions().updateOne(
                Filters.and(Filters.eq("isbn", isbn), Filters.eq("username", username)),
                Updates.set("returnDate", today)
        );
        return true;
    }
}
