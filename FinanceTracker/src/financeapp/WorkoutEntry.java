package financeapp;

import org.bson.Document;
import org.bson.types.ObjectId;

import java.time.LocalDate;

public class WorkoutEntry {
    private ObjectId id;
    private ObjectId userId;
    private LocalDate date;
    private boolean didWorkout;
    private String workoutType;
    private int minutes;
    private String note;

    public WorkoutEntry(ObjectId id, ObjectId userId, LocalDate date,
                        boolean didWorkout, String workoutType, int minutes, String note) {
        this.id = id;
        this.userId = userId;
        this.date = date;
        this.didWorkout = didWorkout;
        this.workoutType = workoutType;
        this.minutes = minutes;
        this.note = note;
    }

    public ObjectId getId() { return id; }
    public ObjectId getUserId() { return userId; }
    public LocalDate getDate() { return date; }
    public boolean isDidWorkout() { return didWorkout; }
    public String getWorkoutType() { return workoutType; }
    public int getMinutes() { return minutes; }
    public String getNote() { return note; }

    public Document toDocument() {
        Document d = new Document();
        d.put("userId", userId);
        d.put("date", date.toString());
        d.put("didWorkout", didWorkout);
        d.put("workoutType", workoutType);
        d.put("minutes", minutes);
        d.put("note", note);
        return d;
    }

    public static WorkoutEntry fromDocument(Document d) {
        ObjectId id = d.getObjectId("_id");
        ObjectId userId = d.getObjectId("userId");
        LocalDate date = LocalDate.parse(d.getString("date"));
        boolean didWorkout = d.getBoolean("didWorkout", false);
        String workoutType = d.getString("workoutType");
        int minutes = d.getInteger("minutes", 0);
        String note = d.getString("note");
        return new WorkoutEntry(id, userId, date, didWorkout, workoutType, minutes, note);
    }
}
