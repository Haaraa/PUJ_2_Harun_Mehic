package financeapp;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoCursor;
import com.mongodb.client.MongoDatabase;
import org.bson.Document;
import org.bson.types.ObjectId;

import java.time.LocalDate;
import java.util.ArrayList;

import static com.mongodb.client.model.Filters.and;
import static com.mongodb.client.model.Filters.eq;
import static com.mongodb.client.model.Updates.combine;
import static com.mongodb.client.model.Updates.set;

public class MealService {

    private final MongoCollection<Document> col;

    public MealService() {
        MongoDatabase db = MongoDBConnection.getDatabase();
        col = db.getCollection("meal_entries");
    }

    public void add(ObjectId userId, LocalDate date, String meal, int calories, String note) {
        MealEntry entry = new MealEntry(null, userId, date, meal, calories, note);
        col.insertOne(entry.toDocument());
    }

    public ArrayList<MealEntry> getAllForUser(ObjectId userId) {
        ArrayList<MealEntry> list = new ArrayList<>();
        try (MongoCursor<Document> cur = col.find(eq("userId", userId)).iterator()) {
            while (cur.hasNext()) list.add(MealEntry.fromDocument(cur.next()));
        }
        return list;
    }

    public void update(ObjectId entryId, ObjectId userId, LocalDate date, String meal, int calories, String note) {
        col.updateOne(
                and(eq("_id", entryId), eq("userId", userId)),
                combine(
                        set("date", date.toString()),
                        set("meal", meal),
                        set("calories", calories),
                        set("note", note)
                )
        );
    }

    public void delete(ObjectId entryId, ObjectId userId) {
        col.deleteOne(and(eq("_id", entryId), eq("userId", userId)));
    }
}
