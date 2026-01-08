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

public class SleepService {

    private final MongoCollection<Document> col;

    public SleepService() {
        MongoDatabase db = MongoDBConnection.getDatabase();
        col = db.getCollection("sleep_entries");
    }

    public void add(ObjectId userId, LocalDate date, double hours, String note) {
        SleepEntry entry = new SleepEntry(null, userId, date, hours, note);
        col.insertOne(entry.toDocument());
    }

    public ArrayList<SleepEntry> getAllForUser(ObjectId userId) {
        ArrayList<SleepEntry> list = new ArrayList<>();
        try (MongoCursor<Document> cur = col.find(eq("userId", userId)).iterator()) {
            while (cur.hasNext()) list.add(SleepEntry.fromDocument(cur.next()));
        }
        return list;
    }

    public void update(ObjectId entryId, ObjectId userId, LocalDate date, double hours, String note) {
        col.updateOne(
                and(eq("_id", entryId), eq("userId", userId)),
                combine(
                        set("date", date.toString()),
                        set("hours", hours),
                        set("note", note)
                )
        );
    }

    public void delete(ObjectId entryId, ObjectId userId) {
        col.deleteOne(and(eq("_id", entryId), eq("userId", userId)));
    }
}
