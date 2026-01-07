package financeapp;

import org.bson.Document;
import org.bson.types.ObjectId;

public class User {

    private ObjectId id;
    private String username;
    private String email;

    public User(ObjectId id, String username, String email) {
        this.id = id;
        this.username = username;
        this.email = email;
    }

    public ObjectId getId() { return id; }
    public String getUsername() { return username; }
    public String getEmail() { return email; }

    public static User fromDocument(Document d) {
        return new User(
                d.getObjectId("_id"),
                d.getString("username"),
                d.getString("email")
        );
    }
}
