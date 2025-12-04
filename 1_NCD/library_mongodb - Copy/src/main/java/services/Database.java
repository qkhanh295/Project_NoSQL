package services;

import org.bson.Document;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;

public class Database {

    private static final MongoClient client =
            MongoClients.create("mongodb://localhost:27017");

    private static final MongoDatabase db = client.getDatabase("LibraryDB");

    public static MongoCollection<Document> users() {
        return db.getCollection("users");
    }

    public static MongoCollection<Document> books() {
        return db.getCollection("books");
    }

    public static MongoCollection<Document> transactions() {
        return db.getCollection("transactions");
    }

    // Optional: helper to close client if needed
    public static void close() {
        client.close();
    }
}
