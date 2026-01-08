package financeapp;

import org.bson.types.ObjectId;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.time.LocalDate;
import java.util.ArrayList;

public class WorkoutTrackerPanel extends JPanel {

    private final WorkoutService workoutService = new WorkoutService();

    private final JTextField tfDate = new JTextField(10);
    private final JCheckBox cbDidWorkout = new JCheckBox("Did workout today?");
    private final JTextField tfType = new JTextField(14);
    private final JTextField tfMinutes = new JTextField(6);
    private final JTextField tfNote = new JTextField(16);

    private final DefaultTableModel model;
    private final JTable table;

    private ObjectId selectedEntryId = null;

    public WorkoutTrackerPanel(MainFrame frame) {
        setLayout(new BorderLayout(10, 10));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton back = new JButton("Back");
        back.addActionListener(e -> frame.showPage("TRACKERS_MENU"));
        top.add(back);

        JLabel title = new JLabel("Workout Tracker");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 16f));
        top.add(title);
        add(top, BorderLayout.NORTH);

        model = new DefaultTableModel(new Object[]{"ID", "Date", "DidWorkout", "Type", "Minutes", "Note"}, 0) {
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
        cbDidWorkout.setSelected(true);

        // enable/disable type & minutes depending on checkbox
        cbDidWorkout.addActionListener(e -> toggleFields());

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
        form.add(cbDidWorkout);
        form.add(new JLabel("Type:"));
        form.add(tfType);
        form.add(new JLabel("Minutes:"));
        form.add(tfMinutes);
        form.add(new JLabel("Note:"));
        form.add(tfNote);

        form.add(btnAdd);
        form.add(btnUpdate);
        form.add(btnDelete);
        form.add(btnClear);
        form.add(btnExport);

        add(form, BorderLayout.SOUTH);

        toggleFields();
        refreshTable();
    }

    private void toggleFields() {
        boolean enabled = cbDidWorkout.isSelected();
        tfType.setEnabled(enabled);
        tfMinutes.setEnabled(enabled);

        if (!enabled) {
            tfType.setText("");
            tfMinutes.setText("0");
        }
    }

    private void onRowSelected() {
        int row = table.getSelectedRow();
        if (row < 0) { selectedEntryId = null; return; }

        selectedEntryId = new ObjectId((String) model.getValueAt(row, 0));
        tfDate.setText((String) model.getValueAt(row, 1));

        boolean did = Boolean.parseBoolean(model.getValueAt(row, 2).toString());
        cbDidWorkout.setSelected(did);

        tfType.setText(model.getValueAt(row, 3) == null ? "" : model.getValueAt(row, 3).toString());
        tfMinutes.setText(model.getValueAt(row, 4).toString());
        tfNote.setText(model.getValueAt(row, 5) == null ? "" : model.getValueAt(row, 5).toString());

        toggleFields();
    }

    private void onAdd() {
        User u = AppSession.getUser();
        if (u == null) { JOptionPane.showMessageDialog(this, "Not logged in."); return; }

        try {
            LocalDate date = LocalDate.parse(tfDate.getText().trim());
            boolean didWorkout = cbDidWorkout.isSelected();

            String type = tfType.getText().trim();
            int minutes = Integer.parseInt(tfMinutes.getText().trim());

            if (!didWorkout) {
                type = "";
                minutes = 0;
            } else {
                if (type.isEmpty()) throw new IllegalArgumentException("Workout type is required.");
                if (minutes <= 0) throw new IllegalArgumentException("Minutes must be > 0.");
            }

            workoutService.add(u.getId(), date, didWorkout, type, minutes, tfNote.getText().trim());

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
            boolean didWorkout = cbDidWorkout.isSelected();

            String type = tfType.getText().trim();
            int minutes = Integer.parseInt(tfMinutes.getText().trim());

            if (!didWorkout) {
                type = "";
                minutes = 0;
            } else {
                if (type.isEmpty()) throw new IllegalArgumentException("Workout type is required.");
                if (minutes <= 0) throw new IllegalArgumentException("Minutes must be > 0.");
            }

            workoutService.update(selectedEntryId, u.getId(), date, didWorkout, type, minutes, tfNote.getText().trim());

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

        workoutService.delete(selectedEntryId, u.getId());
        clearSelection();
        refreshTable();
    }

    private void clearSelection() {
        selectedEntryId = null;
        table.clearSelection();
        tfDate.setText(LocalDate.now().toString());
        cbDidWorkout.setSelected(true);
        tfType.setText("");
        tfMinutes.setText("");
        tfNote.setText("");
        toggleFields();
    }

    private void refreshTable() {
        model.setRowCount(0);
        User u = AppSession.getUser();
        if (u == null) return;

        ArrayList<WorkoutEntry> list = workoutService.getAllForUser(u.getId());
        for (WorkoutEntry e : list) {
            model.addRow(new Object[]{
                    e.getId().toHexString(),
                    e.getDate().toString(),
                    e.isDidWorkout(),
                    e.getWorkoutType(),
                    e.getMinutes(),
                    e.getNote()
            });
        }
    }

    private void onExportPdf() {
        User u = AppSession.getUser();
        if (u == null) { JOptionPane.showMessageDialog(this, "Not logged in."); return; }

        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Save Workout Tracker PDF");
        chooser.setSelectedFile(new File("workout-tracker.pdf"));

        int res = chooser.showSaveDialog(this);
        if (res != JFileChooser.APPROVE_OPTION) return;

        File file = chooser.getSelectedFile();
        if (!file.getName().toLowerCase().endsWith(".pdf")) {
            file = new File(file.getAbsolutePath() + ".pdf");
        }

        try {
            ArrayList<WorkoutEntry> list = workoutService.getAllForUser(u.getId());
            PdfExportUtil.exportWorkoutTracker(file, u, list);
            JOptionPane.showMessageDialog(this, "Saved: " + file.getAbsolutePath());
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "PDF Error: " + ex.getMessage());
        }
    }
}
