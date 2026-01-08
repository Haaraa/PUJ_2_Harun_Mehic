package financeapp;

import org.bson.types.ObjectId;

import javax.swing.*;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.time.LocalDate;
import java.util.ArrayList;

public class WaterTrackerPanel extends JPanel {

    private final WaterService waterService = new WaterService();

    private final JTextField tfDate = new JTextField(10);   // YYYY-MM-DD
    private final JTextField tfMl = new JTextField(6);      // npr 500

    private final DefaultTableModel model;
    private final JTable table;

    private ObjectId selectedEntryId = null;

    public WaterTrackerPanel(MainFrame frame) {
        setLayout(new BorderLayout(10, 10));

        // Top bar
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton back = new JButton("Back");
        back.addActionListener(e -> frame.showPage("TRACKERS_MENU"));
        top.add(back);

        JLabel title = new JLabel("Water Tracker");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 16f));
        top.add(title);

        add(top, BorderLayout.NORTH);

        // Table
        model = new DefaultTableModel(new Object[]{"ID", "Date", "ML"}, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        table = new JTable(model);
        table.getSelectionModel().setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        // sakrij ID kolonu
        table.getColumnModel().getColumn(0).setMinWidth(0);
        table.getColumnModel().getColumn(0).setMaxWidth(0);

        // kad selektuješ red -> popuni formu
        table.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) return;
            onRowSelected();
        });

        add(new JScrollPane(table), BorderLayout.CENTER);

        // Form + buttons
        JPanel bottom = new JPanel(new BorderLayout());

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
        form.add(new JLabel("ML:"));
        form.add(tfMl);

        form.add(btnAdd);
        form.add(btnUpdate);
        form.add(btnDelete);
        form.add(btnClear);
        form.add(btnExport);

        bottom.add(form, BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);

        refreshTable();
    }

    private void onRowSelected() {
        int row = table.getSelectedRow();
        if (row < 0) {
            selectedEntryId = null;
            return;
        }

        String idHex = (String) model.getValueAt(row, 0);
        String dateStr = (String) model.getValueAt(row, 1);
        int ml = Integer.parseInt(model.getValueAt(row, 2).toString());

        selectedEntryId = new ObjectId(idHex);
        tfDate.setText(dateStr);
        tfMl.setText(String.valueOf(ml));
    }

    private void onAdd() {
        User u = AppSession.getUser();
        if (u == null) {
            JOptionPane.showMessageDialog(this, "Not logged in.");
            return;
        }

        try {
            LocalDate date = LocalDate.parse(tfDate.getText().trim());
            int ml = Integer.parseInt(tfMl.getText().trim());
            if (ml <= 0) throw new IllegalArgumentException("ML must be > 0");

            waterService.add(u.getId(), date, ml);
            tfMl.setText("");
            clearSelection();
            refreshTable();

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    private void onUpdate() {
        User u = AppSession.getUser();
        if (u == null) {
            JOptionPane.showMessageDialog(this, "Not logged in.");
            return;
        }
        if (selectedEntryId == null) {
            JOptionPane.showMessageDialog(this, "Select a row first.");
            return;
        }

        try {
            LocalDate date = LocalDate.parse(tfDate.getText().trim());
            int ml = Integer.parseInt(tfMl.getText().trim());
            if (ml <= 0) throw new IllegalArgumentException("ML must be > 0");

            waterService.update(selectedEntryId, u.getId(), date, ml);

            clearSelection();
            refreshTable();

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    private void onDelete() {
        User u = AppSession.getUser();
        if (u == null) {
            JOptionPane.showMessageDialog(this, "Not logged in.");
            return;
        }
        if (selectedEntryId == null) {
            JOptionPane.showMessageDialog(this, "Select a row first.");
            return;
        }

        int ok = JOptionPane.showConfirmDialog(this, "Delete selected entry?", "Confirm",
                JOptionPane.YES_NO_OPTION);

        if (ok != JOptionPane.YES_OPTION) return;

        waterService.delete(selectedEntryId, u.getId());
        clearSelection();
        refreshTable();
    }

    private void clearSelection() {
        selectedEntryId = null;
        table.clearSelection();
        tfDate.setText(LocalDate.now().toString());
        tfMl.setText("");
    }

    private void refreshTable() {
        model.setRowCount(0);

        User u = AppSession.getUser();
        if (u == null) return;

        ArrayList<WaterEntry> list = waterService.getAllForUser(u.getId());
        for (WaterEntry we : list) {
            model.addRow(new Object[]{
                    we.getId().toHexString(),
                    we.getDate().toString(),
                    we.getMl()
            });
        }
    }

    private void onExportPdf() {
        User u = AppSession.getUser();
        if (u == null) {
            JOptionPane.showMessageDialog(this, "Not logged in.");
            return;
        }

        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Save Water Tracker PDF");
        chooser.setSelectedFile(new File("water-tracker.pdf"));

        int res = chooser.showSaveDialog(this);
        if (res != JFileChooser.APPROVE_OPTION) return;

        File file = chooser.getSelectedFile();
        if (!file.getName().toLowerCase().endsWith(".pdf")) {
            file = new File(file.getAbsolutePath() + ".pdf");
        }

        try {
            ArrayList<WaterEntry> list = waterService.getAllForUser(u.getId());
            PdfExportUtil.exportWaterTracker(file, u, list);
            JOptionPane.showMessageDialog(this, "Saved: " + file.getAbsolutePath());
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "PDF Error: " + ex.getMessage());
        }
    }
}
