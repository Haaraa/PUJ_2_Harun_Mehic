package financeapp;

import org.bson.types.ObjectId;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.time.LocalDate;
import java.util.ArrayList;

public class SleepTrackerPanel extends JPanel {

    private final SleepService sleepService = new SleepService();

    private final JTextField tfDate = new JTextField(10);
    private final JTextField tfHours = new JTextField(6);
    private final JTextField tfNote = new JTextField(20);

    private final DefaultTableModel model;
    private final JTable table;

    private ObjectId selectedEntryId = null;

    public SleepTrackerPanel(MainFrame frame) {
        setLayout(new BorderLayout(10, 10));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton back = new JButton("Back");
        back.addActionListener(e -> frame.showPage("TRACKERS_MENU"));
        top.add(back);

        JLabel title = new JLabel("Sleep Tracker");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 16f));
        top.add(title);
        add(top, BorderLayout.NORTH);

        model = new DefaultTableModel(new Object[]{"ID", "Date", "Hours", "Note"}, 0) {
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

        form.add(new JLabel("Date (YYYY-MM-DD):"));
        form.add(tfDate);
        form.add(new JLabel("Hours:"));
        form.add(tfHours);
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
        tfHours.setText(model.getValueAt(row, 2).toString());
        tfNote.setText(model.getValueAt(row, 3) == null ? "" : model.getValueAt(row, 3).toString());
    }

    private void onAdd() {
        User u = AppSession.getUser();
        if (u == null) { JOptionPane.showMessageDialog(this, "Not logged in."); return; }

        try {
            LocalDate date = LocalDate.parse(tfDate.getText().trim());
            double hours = Double.parseDouble(tfHours.getText().trim());
            if (hours <= 0 || hours > 24) throw new IllegalArgumentException("Hours must be between 0 and 24.");

            sleepService.add(u.getId(), date, hours, tfNote.getText().trim());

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
            double hours = Double.parseDouble(tfHours.getText().trim());
            if (hours <= 0 || hours > 24) throw new IllegalArgumentException("Hours must be between 0 and 24.");

            sleepService.update(selectedEntryId, u.getId(), date, hours, tfNote.getText().trim());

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

        sleepService.delete(selectedEntryId, u.getId());
        clearSelection();
        refreshTable();
    }

    private void clearSelection() {
        selectedEntryId = null;
        table.clearSelection();
        tfDate.setText(LocalDate.now().toString());
        tfHours.setText("");
        tfNote.setText("");
    }

    private void refreshTable() {
        model.setRowCount(0);
        User u = AppSession.getUser();
        if (u == null) return;

        ArrayList<SleepEntry> list = sleepService.getAllForUser(u.getId());
        for (SleepEntry e : list) {
            model.addRow(new Object[]{
                    e.getId().toHexString(),
                    e.getDate().toString(),
                    e.getHours(),
                    e.getNote()
            });
        }
    }

    private void onExportPdf() {
        User u = AppSession.getUser();
        if (u == null) { JOptionPane.showMessageDialog(this, "Not logged in."); return; }

        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Save Sleep Tracker PDF");
        chooser.setSelectedFile(new File("sleep-tracker.pdf"));

        int res = chooser.showSaveDialog(this);
        if (res != JFileChooser.APPROVE_OPTION) return;

        File file = chooser.getSelectedFile();
        if (!file.getName().toLowerCase().endsWith(".pdf")) {
            file = new File(file.getAbsolutePath() + ".pdf");
        }

        try {
            ArrayList<SleepEntry> list = sleepService.getAllForUser(u.getId());
            PdfExportUtil.exportSleepTracker(file, u, list);
            JOptionPane.showMessageDialog(this, "Saved: " + file.getAbsolutePath());
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "PDF Error: " + ex.getMessage());
        }
    }
}
