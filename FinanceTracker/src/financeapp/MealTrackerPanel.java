package financeapp;

import org.bson.types.ObjectId;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.time.LocalDate;
import java.util.ArrayList;

public class MealTrackerPanel extends JPanel {

    private final MealService mealService = new MealService();

    private final JTextField tfDate = new JTextField(10);
    private final JTextField tfMeal = new JTextField(14);
    private final JTextField tfCalories = new JTextField(6);
    private final JTextField tfNote = new JTextField(16);

    private final DefaultTableModel model;
    private final JTable table;

    private ObjectId selectedEntryId = null;

    public MealTrackerPanel(MainFrame frame) {
        setLayout(new BorderLayout(10, 10));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton back = new JButton("Back");
        back.addActionListener(e -> frame.showPage("TRACKERS_MENU"));
        top.add(back);

        JLabel title = new JLabel("Meal / Calories Tracker");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 16f));
        top.add(title);
        add(top, BorderLayout.NORTH);

        model = new DefaultTableModel(new Object[]{"ID", "Date", "Meal", "Calories", "Note"}, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        table = new JTable(model);
        table.getSelectionModel().setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        table.getColumnModel().getColumn(0).setMinWidth(0);
        table.getColumnModel().getColumn(0).setMaxWidth(0);

        table.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) return;
            onRowSelected();
        });

        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT));
        form.setBorder(BorderFactory.createTitledBorder("Entry"));

        tfDate.setText(LocalDate.now().toString());

        JButton btnAdd = new JButton("Save");
        JButton btnUpdate = new JButton("Update");
        JButton btnDelete = new JButton("Delete");
        JButton btnClear = new JButton("Clear");
        JButton btnExport = new JButton("Export PDF");

        btnAdd.addActionListener(e -> onAdd());
        btnUpdate.addActionListener(e -> onUpdate());
        btnDelete.addActionListener(e -> onDelete());
        btnClear.addActionListener(e -> clearSelection());
        btnExport.addActionListener(e -> onExportPdf());

        form.add(new JLabel("Date:"));
        form.add(tfDate);
        form.add(new JLabel("Meal:"));
        form.add(tfMeal);
        form.add(new JLabel("Calories:"));
        form.add(tfCalories);
        form.add(new JLabel("Note:"));
        form.add(tfNote);

        form.add(btnAdd);
        form.add(btnUpdate);
        form.add(btnDelete);
        form.add(btnClear);
        form.add(btnExport);

        add(form, BorderLayout.SOUTH);

        refreshTable();
    }

    private void onRowSelected() {
        int row = table.getSelectedRow();
        if (row < 0) { selectedEntryId = null; return; }

        selectedEntryId = new ObjectId((String) model.getValueAt(row, 0));
        tfDate.setText((String) model.getValueAt(row, 1));
        tfMeal.setText((String) model.getValueAt(row, 2));
        tfCalories.setText(model.getValueAt(row, 3).toString());
        tfNote.setText(model.getValueAt(row, 4) == null ? "" : model.getValueAt(row, 4).toString());
    }

    private void onAdd() {
        User u = AppSession.getUser();
        if (u == null) { JOptionPane.showMessageDialog(this, "Not logged in."); return; }

        try {
            LocalDate date = LocalDate.parse(tfDate.getText().trim());
            String meal = tfMeal.getText().trim();
            int calories = Integer.parseInt(tfCalories.getText().trim());

            if (meal.isEmpty()) throw new IllegalArgumentException("Meal name is required.");
            if (calories <= 0) throw new IllegalArgumentException("Calories must be > 0.");

            mealService.add(u.getId(), date, meal, calories, tfNote.getText().trim());

            clearSelection();
            refreshTable();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    private void onUpdate() {
        User u = AppSession.getUser();
        if (u == null) { JOptionPane.showMessageDialog(this, "Not logged in."); return; }
        if (selectedEntryId == null) { JOptionPane.showMessageDialog(this, "Select a row first."); return; }

        try {
            LocalDate date = LocalDate.parse(tfDate.getText().trim());
            String meal = tfMeal.getText().trim();
            int calories = Integer.parseInt(tfCalories.getText().trim());

            if (meal.isEmpty()) throw new IllegalArgumentException("Meal name is required.");
            if (calories <= 0) throw new IllegalArgumentException("Calories must be > 0.");

            mealService.update(selectedEntryId, u.getId(), date, meal, calories, tfNote.getText().trim());

            clearSelection();
            refreshTable();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    private void onDelete() {
        User u = AppSession.getUser();
        if (u == null) { JOptionPane.showMessageDialog(this, "Not logged in."); return; }
        if (selectedEntryId == null) { JOptionPane.showMessageDialog(this, "Select a row first."); return; }

        int ok = JOptionPane.showConfirmDialog(this, "Delete selected entry?", "Confirm",
                JOptionPane.YES_NO_OPTION);
        if (ok != JOptionPane.YES_OPTION) return;

        mealService.delete(selectedEntryId, u.getId());
        clearSelection();
        refreshTable();
    }

    private void clearSelection() {
        selectedEntryId = null;
        table.clearSelection();
        tfDate.setText(LocalDate.now().toString());
        tfMeal.setText("");
        tfCalories.setText("");
        tfNote.setText("");
    }

    private void refreshTable() {
        model.setRowCount(0);
        User u = AppSession.getUser();
        if (u == null) return;

        ArrayList<MealEntry> list = mealService.getAllForUser(u.getId());
        for (MealEntry e : list) {
            model.addRow(new Object[]{
                    e.getId().toHexString(),
                    e.getDate().toString(),
                    e.getMeal(),
                    e.getCalories(),
                    e.getNote()
            });
        }
    }

    private void onExportPdf() {
        User u = AppSession.getUser();
        if (u == null) { JOptionPane.showMessageDialog(this, "Not logged in."); return; }

        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Save Meal Tracker PDF");
        chooser.setSelectedFile(new File("meal-tracker.pdf"));

        int res = chooser.showSaveDialog(this);
        if (res != JFileChooser.APPROVE_OPTION) return;

        File file = chooser.getSelectedFile();
        if (!file.getName().toLowerCase().endsWith(".pdf")) {
            file = new File(file.getAbsolutePath() + ".pdf");
        }

        try {
            ArrayList<MealEntry> list = mealService.getAllForUser(u.getId());
            PdfExportUtil.exportMealTracker(file, u, list);
            JOptionPane.showMessageDialog(this, "Saved: " + file.getAbsolutePath());
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "PDF Error: " + ex.getMessage());
        }
    }
}
