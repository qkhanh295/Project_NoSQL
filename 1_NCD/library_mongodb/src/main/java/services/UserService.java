package services;

import org.bson.Document;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;

import utils.Color;

public class UserService {

    private static final MongoCollection<Document> col = Database.users();

    public static boolean addUser(String username, String password, String role) {
        if (username.isEmpty() || password.isEmpty() || role.isEmpty()) return false;

        Document exists = col.find(Filters.eq("username", username)).first();
        if (exists != null) return false;

        Document user = new Document("username", username)
                .append("password", password)
                .append("role", role);

        col.insertOne(user);
        return true;
    }

    public static Document login(String username, String password) {
        return col.find(Filters.and(
                Filters.eq("username", username),
                Filters.eq("password", password)
        )).first();
    }

    public static void listUsers() {
        System.out.println(Color.CYAN + Color.BOLD + "\n===== USER LIST =====" + Color.RESET);

        System.out.printf(Color.YELLOW + Color.BOLD +
                "%-20s %-15s\n" + Color.RESET, "Username", "Role");

        System.out.println(Color.YELLOW + "----------------------------------------" + Color.RESET);

        for (Document d : col.find()) {
            String username = d.getString("username");
            String role = d.getString("role");

            System.out.print(Color.GREEN);
            System.out.printf("%-20s", username);
            System.out.print(Color.RESET);

            System.out.print(Color.BLUE);
            System.out.printf(" %-15s\n", role);
            System.out.print(Color.RESET);
        }
    }

    public static boolean deleteUser(String username) {
        Document ex = col.find(Filters.eq("username", username)).first();
        if (ex == null) return false;
        col.deleteOne(Filters.eq("username", username));
        return true;
    }
}
