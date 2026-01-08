package financeapp;

import org.bson.Document;
import org.bson.types.ObjectId;

import java.time.LocalDate;

public class MealEntry {
    private ObjectId id;
    private ObjectId userId;
    private LocalDate date;
    private String meal;
    private int calories;
    private String note;

    public MealEntry(ObjectId id, ObjectId userId, LocalDate date, String meal, int calories, String note) {
        this.id = id;
        this.userId = userId;
        this.date = date;
        this.meal = meal;
        this.calories = calories;
        this.note = note;
    }

    public ObjectId getId() { return id; }
    public ObjectId getUserId() { return userId; }
    public LocalDate getDate() { return date; }
    public String getMeal() { return meal; }
    public int getCalories() { return calories; }
    public String getNote() { return note; }

    public Document toDocument() {
        Document d = new Document();
        d.put("userId", userId);
        d.put("date", date.toString());
        d.put("meal", meal);
        d.put("calories", calories);
        d.put("note", note);
        return d;
    }

    public static MealEntry fromDocument(Document d) {
        ObjectId id = d.getObjectId("_id");
        ObjectId userId = d.getObjectId("userId");
        LocalDate date = LocalDate.parse(d.getString("date"));
        String meal = d.getString("meal");
        int calories = d.getInteger("calories", 0);
        String note = d.getString("note");
        return new MealEntry(id, userId, date, meal, calories, note);
    }
}
