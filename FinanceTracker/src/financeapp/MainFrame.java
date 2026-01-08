package financeapp;

import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel root = new JPanel(cardLayout);

    public MainFrame() {
        setTitle("Life Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(950, 600);
        setLocationRelativeTo(null);

        // Pages
        root.add(new MainMenuPanel(this), "MENU");
        root.add(new ProfilePanel(this), "PROFILE");
        root.add(new FinancePanelWrapper(this), "FINANCE");
        root.add(new TrackersMenuPanel(this), "TRACKERS_MENU");
        root.add(new WaterTrackerPanel(this), "WATER");
        root.add(new SleepTrackerPanel(this), "SLEEP");
        root.add(new MealTrackerPanel(this), "CALORIES");
        root.add(new WorkoutTrackerPanel(this), "WORKOUT");


        setContentPane(root);

        System.out.println("MainFrame: showing MENU");
        showPage("MENU");
    }

    public void showPage(String key) {
        cardLayout.show(root, key);
    }
}
