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

public class WorkoutService {

    private final MongoCollection<Document> col;

    public WorkoutService() {
        MongoDatabase db = MongoDBConnection.getDatabase();
        col = db.getCollection("workout_entries");
    }

    public void add(ObjectId userId, LocalDate date, boolean didWorkout, String workoutType, int minutes, String note) {
        WorkoutEntry entry = new WorkoutEntry(null, userId, date, didWorkout, workoutType, minutes, note);
        col.insertOne(entry.toDocument());
    }

    public ArrayList<WorkoutEntry> getAllForUser(ObjectId userId) {
        ArrayList<WorkoutEntry> list = new ArrayList<>();
        try (MongoCursor<Document> cur = col.find(eq("userId", userId)).iterator()) {
            while (cur.hasNext()) list.add(WorkoutEntry.fromDocument(cur.next()));
        }
        return list;
    }

    public void update(ObjectId entryId, ObjectId userId, LocalDate date, boolean didWorkout, String workoutType, int minutes, String note) {
        col.updateOne(
                and(eq("_id", entryId), eq("userId", userId)),
                combine(
                        set("date", date.toString()),
                        set("didWorkout", didWorkout),
                        set("workoutType", workoutType),
                        set("minutes", minutes),
                        set("note", note)
                )
        );
    }

    public void delete(ObjectId entryId, ObjectId userId) {
        col.deleteOne(and(eq("_id", entryId), eq("userId", userId)));
    }
}
