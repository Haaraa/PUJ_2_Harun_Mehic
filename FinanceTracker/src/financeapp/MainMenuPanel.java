package financeapp;

import javax.swing.*;
import java.awt.*;

public class MainMenuPanel extends JPanel {

    public MainMenuPanel(MainFrame frame) {
        setLayout(new BorderLayout(10, 10));

        JLabel title = new JLabel("Life Management System - Main Menu", SwingConstants.CENTER);
        title.setFont(title.getFont().deriveFont(Font.BOLD, 20f));
        add(title, BorderLayout.NORTH);

        JPanel center = new JPanel(new GridLayout(1, 3, 20, 20));
        center.setBorder(BorderFactory.createEmptyBorder(40, 40, 40, 40));

        JButton btnProfile = new JButton("View Profile");
        JButton btnFinance = new JButton("Financeapp");
        JButton btnTrackers = new JButton("My Trackers");

        btnProfile.setPreferredSize(new Dimension(200, 120));
        btnFinance.setPreferredSize(new Dimension(200, 120));
        btnTrackers.setPreferredSize(new Dimension(200, 120));

        btnProfile.addActionListener(e -> frame.showPage("PROFILE"));
        btnFinance.addActionListener(e -> frame.showPage("FINANCE"));
        btnTrackers.addActionListener(e -> frame.showPage("TRACKERS_MENU"));

        center.add(btnProfile);
        center.add(btnFinance);
        center.add(btnTrackers);

        add(center, BorderLayout.CENTER);
    }
}
