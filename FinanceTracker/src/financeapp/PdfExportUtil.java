package financeapp;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType1Font;

import java.io.File;
import java.time.LocalDateTime;
import java.util.ArrayList;

public class   PdfExportUtil {

    public static void exportWaterTracker(File outFile, User user, ArrayList<WaterEntry> entries) throws Exception {
        try (PDDocument doc = new PDDocument()) {
            PDPage page = new PDPage(PDRectangle.A4);
            doc.addPage(page);

            float margin = 50;
            float y = page.getMediaBox().getHeight() - margin;
            float leading = 16;

            try (PDPageContentStream cs = new PDPageContentStream(doc, page)) {

                // Title
                cs.beginText();
                cs.setFont(PDType1Font.HELVETICA_BOLD, 16);
                cs.newLineAtOffset(margin, y);
                cs.showText("Water Tracker Report");
                cs.endText();

                y -= leading * 2;

                // Header info
                cs.beginText();
                cs.setFont(PDType1Font.HELVETICA, 11);
                cs.newLineAtOffset(margin, y);
                cs.showText("User: " + safe(user.getUsername()) + " | Email: " + safe(user.getEmail()));
                cs.endText();

                y -= leading;

                cs.beginText();
                cs.setFont(PDType1Font.HELVETICA, 11);
                cs.newLineAtOffset(margin, y);
                cs.showText("Generated: " + LocalDateTime.now());
                cs.endText();

                y -= leading * 2;

                // Table header
                cs.beginText();
                cs.setFont(PDType1Font.HELVETICA_BOLD, 12);
                cs.newLineAtOffset(margin, y);
                cs.showText("Date");
                cs.newLineAtOffset(150, 0);
                cs.showText("ML");
                cs.endText();

                y -= leading;

                int total = 0;

                // Rows
                cs.setFont(PDType1Font.HELVETICA, 11);
                for (WaterEntry e : entries) {
                    if (y < margin + 80) {
                        // new page if near bottom
                        cs.close();
                        page = new PDPage(PDRectangle.A4);
                        doc.addPage(page);
                        y = page.getMediaBox().getHeight() - margin;
                        // start new content stream for the new page
                        // recursion not needed; just open a new stream
                        // (simpler: call helper that writes pages; but this is ok for small reports)
                        try (PDPageContentStream cs2 = new PDPageContentStream(doc, page)) {
                            writeEntriesOnPage(cs2, margin, y, leading, entries, total);
                        }
                        doc.save(outFile);
                        return;
                    }

                    total += e.getMl();

                    cs.beginText();
                    cs.setFont(PDType1Font.HELVETICA, 11);
                    cs.newLineAtOffset(margin, y);
                    cs.showText(e.getDate().toString());
                    cs.newLineAtOffset(150, 0);
                    cs.showText(String.valueOf(e.getMl()));
                    cs.endText();

                    y -= leading;
                }

                y -= leading;

                // Summary
                cs.beginText();
                cs.setFont(PDType1Font.HELVETICA_BOLD, 12);
                cs.newLineAtOffset(margin, y);
                cs.showText("Total ML: " + total);
                cs.endText();
            }

            doc.save(outFile);
        }
    }

    public static void exportSleepTracker(File outFile, User user, ArrayList<SleepEntry> entries) throws Exception {
        try (PDDocument doc = new PDDocument()) {
            PDPage page = new PDPage(PDRectangle.A4);
            doc.addPage(page);

            float margin = 50;
            float y = page.getMediaBox().getHeight() - margin;
            float leading = 16;

            try (PDPageContentStream cs = new PDPageContentStream(doc, page)) {

                cs.beginText();
                cs.setFont(PDType1Font.HELVETICA_BOLD, 16);
                cs.newLineAtOffset(margin, y);
                cs.showText("Sleep Tracker Report");
                cs.endText();
                y -= leading * 2;

                cs.beginText();
                cs.setFont(PDType1Font.HELVETICA, 11);
                cs.newLineAtOffset(margin, y);
                cs.showText("User: " + safe(user.getUsername()) + " | Email: " + safe(user.getEmail()));
                cs.endText();
                y -= leading;

                cs.beginText();
                cs.setFont(PDType1Font.HELVETICA, 11);
                cs.newLineAtOffset(margin, y);
                cs.showText("Generated: " + LocalDateTime.now());
                cs.endText();
                y -= leading * 2;

                cs.beginText();
                cs.setFont(PDType1Font.HELVETICA_BOLD, 12);
                cs.newLineAtOffset(margin, y);
                cs.showText("Date");
                cs.newLineAtOffset(130, 0);
                cs.showText("Hours");
                cs.newLineAtOffset(80, 0);
                cs.showText("Note");
                cs.endText();
                y -= leading;

                double total = 0;

                for (SleepEntry e : entries) {
                    if (y < margin + 60) break;

                    total += e.getHours();

                    cs.beginText();
                    cs.setFont(PDType1Font.HELVETICA, 11);
                    cs.newLineAtOffset(margin, y);
                    cs.showText(e.getDate().toString());
                    cs.newLineAtOffset(130, 0);
                    cs.showText(String.format("%.1f", e.getHours()));
                    cs.newLineAtOffset(80, 0);
                    cs.showText(safe(e.getNote()));
                    cs.endText();

                    y -= leading;
                }

                y -= leading;

                cs.beginText();
                cs.setFont(PDType1Font.HELVETICA_BOLD, 12);
                cs.newLineAtOffset(margin, y);
                cs.showText("Total hours: " + String.format("%.1f", total));
                cs.endText();
            }

            doc.save(outFile);
        }
    }

    public static void exportMealTracker(File outFile, User user, ArrayList<MealEntry> entries) throws Exception {
        try (PDDocument doc = new PDDocument()) {
            PDPage page = new PDPage(PDRectangle.A4);
            doc.addPage(page);

            float margin = 50;
            float y = page.getMediaBox().getHeight() - margin;
            float leading = 16;

            try (PDPageContentStream cs = new PDPageContentStream(doc, page)) {

                cs.beginText();
                cs.setFont(PDType1Font.HELVETICA_BOLD, 16);
                cs.newLineAtOffset(margin, y);
                cs.showText("Meal / Calories Tracker Report");
                cs.endText();
                y -= leading * 2;

                cs.beginText();
                cs.setFont(PDType1Font.HELVETICA, 11);
                cs.newLineAtOffset(margin, y);
                cs.showText("User: " + safe(user.getUsername()) + " | Email: " + safe(user.getEmail()));
                cs.endText();
                y -= leading;

                cs.beginText();
                cs.setFont(PDType1Font.HELVETICA, 11);
                cs.newLineAtOffset(margin, y);
                cs.showText("Generated: " + LocalDateTime.now());
                cs.endText();
                y -= leading * 2;

                cs.beginText();
                cs.setFont(PDType1Font.HELVETICA_BOLD, 12);
                cs.newLineAtOffset(margin, y);
                cs.showText("Date");
                cs.newLineAtOffset(110, 0);
                cs.showText("Meal");
                cs.newLineAtOffset(170, 0);
                cs.showText("Calories");
                cs.newLineAtOffset(80, 0);
                cs.showText("Note");
                cs.endText();
                y -= leading;

                int total = 0;

                for (MealEntry e : entries) {
                    if (y < margin + 60) break;

                    total += e.getCalories();

                    cs.beginText();
                    cs.setFont(PDType1Font.HELVETICA, 10);
                    cs.newLineAtOffset(margin, y);
                    cs.showText(e.getDate().toString());
                    cs.newLineAtOffset(110, 0);
                    cs.showText(safe(e.getMeal()));
                    cs.newLineAtOffset(170, 0);
                    cs.showText(String.valueOf(e.getCalories()));
                    cs.newLineAtOffset(80, 0);
                    cs.showText(safe(e.getNote()));
                    cs.endText();

                    y -= leading;
                }

                y -= leading;

                cs.beginText();
                cs.setFont(PDType1Font.HELVETICA_BOLD, 12);
                cs.newLineAtOffset(margin, y);
                cs.showText("Total calories: " + total);
                cs.endText();
            }

            doc.save(outFile);
        }
    }


    public static void exportWorkoutTracker(File outFile, User user, ArrayList<WorkoutEntry> entries) throws Exception {
        try (PDDocument doc = new PDDocument()) {
            PDPage page = new PDPage(PDRectangle.A4);
            doc.addPage(page);

            float margin = 50;
            float y = page.getMediaBox().getHeight() - margin;
            float leading = 16;

            try (PDPageContentStream cs = new PDPageContentStream(doc, page)) {

                cs.beginText();
                cs.setFont(PDType1Font.HELVETICA_BOLD, 16);
                cs.newLineAtOffset(margin, y);
                cs.showText("Workout Tracker Report");
                cs.endText();
                y -= leading * 2;

                cs.beginText();
                cs.setFont(PDType1Font.HELVETICA, 11);
                cs.newLineAtOffset(margin, y);
                cs.showText("User: " + safe(user.getUsername()) + " | Email: " + safe(user.getEmail()));
                cs.endText();
                y -= leading;

                cs.beginText();
                cs.setFont(PDType1Font.HELVETICA, 11);
                cs.newLineAtOffset(margin, y);
                cs.showText("Generated: " + LocalDateTime.now());
                cs.endText();
                y -= leading * 2;

                cs.beginText();
                cs.setFont(PDType1Font.HELVETICA_BOLD, 12);
                cs.newLineAtOffset(margin, y);
                cs.showText("Date");
                cs.newLineAtOffset(110, 0);
                cs.showText("Did Workout");
                cs.newLineAtOffset(90, 0);
                cs.showText("Type");
                cs.newLineAtOffset(140, 0);
                cs.showText("Minutes");
                cs.endText();
                y -= leading;

                int workoutDays = 0;
                int totalMinutes = 0;

                for (WorkoutEntry e : entries) {
                    if (y < margin + 60) break;

                    if (e.isDidWorkout()) {
                        workoutDays++;
                        totalMinutes += e.getMinutes();
                    }

                    cs.beginText();
                    cs.setFont(PDType1Font.HELVETICA, 10);
                    cs.newLineAtOffset(margin, y);
                    cs.showText(e.getDate().toString());
                    cs.newLineAtOffset(110, 0);
                    cs.showText(e.isDidWorkout() ? "YES" : "NO");
                    cs.newLineAtOffset(90, 0);
                    cs.showText(safe(e.getWorkoutType()));
                    cs.newLineAtOffset(140, 0);
                    cs.showText(String.valueOf(e.getMinutes()));
                    cs.endText();

                    y -= leading;
                }

                y -= leading;

                cs.beginText();
                cs.setFont(PDType1Font.HELVETICA_BOLD, 12);
                cs.newLineAtOffset(margin, y);
                cs.showText("Workout days: " + workoutDays + " | Total minutes: " + totalMinutes);
                cs.endText();
            }

            doc.save(outFile);
        }
    }


    // fallback for very long lists (optional simple helper)
    private static void writeEntriesOnPage(PDPageContentStream cs, float margin, float startY,
                                           float leading, ArrayList<WaterEntry> entries, int totalSoFar) throws Exception {
        float y = startY;

        cs.beginText();
        cs.setFont(PDType1Font.HELVETICA_BOLD, 16);
        cs.newLineAtOffset(margin, y);
        cs.showText("Water Tracker Report (continued)");
        cs.endText();

        y -= leading * 2;

        cs.beginText();
        cs.setFont(PDType1Font.HELVETICA_BOLD, 12);
        cs.newLineAtOffset(margin, y);
        cs.showText("Date");
        cs.newLineAtOffset(150, 0);
        cs.showText("ML");
        cs.endText();

        y -= leading;

        int total = totalSoFar;

        for (WaterEntry e : entries) {
            if (y < margin + 60) break;
            total += e.getMl();

            cs.beginText();
            cs.setFont(PDType1Font.HELVETICA, 11);
            cs.newLineAtOffset(margin, y);
            cs.showText(e.getDate().toString());
            cs.newLineAtOffset(150, 0);
            cs.showText(String.valueOf(e.getMl()));
            cs.endText();

            y -= leading;
        }

        y -= leading;

        cs.beginText();
        cs.setFont(PDType1Font.HELVETICA_BOLD, 12);
        cs.newLineAtOffset(margin, y);
        cs.showText("Total ML (partial): " + total);
        cs.endText();
    }

    private static String safe(String s) {
        return s == null ? "" : s;
    }
}
