package financeapp;

import org.bson.Document;
import org.bson.types.ObjectId;

import java.time.LocalDate;

public class WaterEntry {
    private ObjectId id;
    private ObjectId userId;
    private LocalDate date;
    private int ml;

    public WaterEntry(ObjectId id, ObjectId userId, LocalDate date, int ml) {
        this.id = id;
        this.userId = userId;
        this.date = date;
        this.ml = ml;
    }

    public WaterEntry(ObjectId userId, LocalDate date, int ml) {
        this(null, userId, date, ml);
    }

    public ObjectId getId() { return id; }
    public ObjectId getUserId() { return userId; }
    public LocalDate getDate() { return date; }
    public int getMl() { return ml; }

    public Document toDocument() {
        Document d = new Document();
        d.put("userId", userId);
        d.put("date", date.toString()); // "YYYY-MM-DD"
        d.put("ml", ml);
        return d;
    }

    public static WaterEntry fromDocument(Document d) {
        ObjectId id = d.getObjectId("_id");
        ObjectId userId = d.getObjectId("userId");
        LocalDate date = LocalDate.parse(d.getString("date"));
        int ml = d.getInteger("ml", 0);
        return new WaterEntry(id, userId, date, ml);
    }
}
