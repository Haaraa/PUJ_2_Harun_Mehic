package financeapp;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import org.bson.Document;
import org.mindrot.jbcrypt.BCrypt;

import static com.mongodb.client.model.Filters.eq;
import static com.mongodb.client.model.Filters.or;

public class AuthService {

    private final MongoCollection<Document> users;

    public AuthService() {
        MongoDatabase db = MongoDBConnection.getDatabase();
        users = db.getCollection("users");
    }

    public User register(String username, String email, String password) {
        if (username.length() < 3) throw new RuntimeException("Username prekratak");
        if (!email.contains("@")) throw new RuntimeException("Email nije validan");
        if (password.length() < 6) throw new RuntimeException("Password mora imati 6+ znakova");

        Document existing = users.find(
                or(eq("username", username), eq("email", email))
        ).first();

        if (existing != null)
            throw new RuntimeException("Korisnik već postoji");

        String hash = BCrypt.hashpw(password, BCrypt.gensalt(12));

        Document doc = new Document("username", username)
                .append("email", email)
                .append("passwordHash", hash);

        users.insertOne(doc);
        return User.fromDocument(doc);
    }

    public User login(String usernameOrEmail, String password) {
        Document d = users.find(
                or(eq("username", usernameOrEmail), eq("email", usernameOrEmail))
        ).first();

        if (d == null)
            throw new RuntimeException("Pogrešni podaci");

        if (!BCrypt.checkpw(password, d.getString("passwordHash")))
            throw new RuntimeException("Pogrešni podaci");

        return User.fromDocument(d);
    }
}
