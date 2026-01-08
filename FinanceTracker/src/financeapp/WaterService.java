package financeapp;

import static com.mongodb.client.model.Updates.set;
import static com.mongodb.client.model.Updates.combine;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoCursor;
import com.mongodb.client.MongoDatabase;
import org.bson.Document;
import org.bson.types.ObjectId;

import java.time.LocalDate;
import java.util.ArrayList;

import static com.mongodb.client.model.Filters.and;
import static com.mongodb.client.model.Filters.eq;

public class WaterService {

    private final MongoCollection<Document> col;

    public WaterService() {
        MongoDatabase db = MongoDBConnection.getDatabase();
        col = db.getCollection("water_entries");
    }

    public void add(ObjectId userId, LocalDate date, int ml) {
        WaterEntry entry = new WaterEntry(userId, date, ml);
        col.insertOne(entry.toDocument());
    }

    public ArrayList<WaterEntry> getAllForUser(ObjectId userId) {
        ArrayList<WaterEntry> list = new ArrayList<>();
        try (MongoCursor<Document> cur = col.find(eq("userId", userId)).iterator()) {
            while (cur.hasNext()) {
                list.add(WaterEntry.fromDocument(cur.next()));
            }
        }
        return list;
    }

    public void delete(ObjectId entryId, ObjectId userId) {
        col.deleteOne(and(eq("_id", entryId), eq("userId", userId)));
    }

    public void update(ObjectId entryId, ObjectId userId, LocalDate date, int ml) {
        col.updateOne(
                and(eq("_id", entryId), eq("userId", userId)),
                combine(
                        set("date", date.toString()),
                        set("ml", ml)
                )
        );
    }


}
