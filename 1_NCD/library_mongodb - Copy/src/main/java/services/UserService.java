package services;

import org.bson.Document;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;

public class UserService {

    private static final MongoCollection<Document> col = Database.users();

    public static boolean addUser(String u, String p, String r) {
        if (u == null || u.isEmpty() || p == null || p.isEmpty() || r == null || r.isEmpty()) {
            return false;
        }
        Document exists = col.find(Filters.eq("username", u)).first();
        if (exists != null) return false;

        Document user = new Document()
                .append("username", u)
                .append("password", p)
                .append("role", r);

        col.insertOne(user);
        return true;
    }

    public static Document login(String u, String p) {
        return col.find(Filters.and(
                Filters.eq("username", u),
                Filters.eq("password", p)
        )).first();
    }

    public static void listUsers() {
        for (Document d : col.find()) {
            System.out.println(d.toJson());
        }
    }

    public static void deleteUser(String u) {
        col.deleteOne(Filters.eq("username", u));
    }
}
