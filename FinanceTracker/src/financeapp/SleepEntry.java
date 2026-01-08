package financeapp;

import org.bson.Document;
import org.bson.types.ObjectId;

import java.time.LocalDate;

public class SleepEntry {
    private ObjectId id;
    private ObjectId userId;
    private LocalDate date;
    private double hours;
    private String note;

    public SleepEntry(ObjectId id, ObjectId userId, LocalDate date, double hours, String note) {
        this.id = id;
        this.userId = userId;
        this.date = date;
        this.hours = hours;
        this.note = note;
    }

    public ObjectId getId() { return id; }
    public ObjectId getUserId() { return userId; }
    public LocalDate getDate() { return date; }
    public double getHours() { return hours; }
    public String getNote() { return note; }

    public Document toDocument() {
        Document d = new Document();
        d.put("userId", userId);
        d.put("date", date.toString());
        d.put("hours", hours);
        d.put("note", note);
        return d;
    }

    public static SleepEntry fromDocument(Document d) {
        ObjectId id = d.getObjectId("_id");
        ObjectId userId = d.getObjectId("userId");
        LocalDate date = LocalDate.parse(d.getString("date"));
        double hours = ((Number) d.get("hours")).doubleValue();
        String note = d.getString("note");
        return new SleepEntry(id, userId, date, hours, note);
    }
}
