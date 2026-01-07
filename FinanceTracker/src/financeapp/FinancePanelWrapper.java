package financeapp;

import javax.swing.*;
import java.awt.*;

public class FinancePanelWrapper extends JPanel {

    public FinancePanelWrapper(MainFrame frame) {
        setLayout(new BorderLayout());

        JPanel topBar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton back = new JButton("Back");
        back.addActionListener(e -> frame.showPage("MENU"));
        topBar.add(back);

        add(topBar, BorderLayout.NORTH);

        // ubacujemo formu
        FinanceTrackerForm financeForm = new FinanceTrackerForm();
        add(financeForm.getMainPanel(), BorderLayout.CENTER);
    }
}
