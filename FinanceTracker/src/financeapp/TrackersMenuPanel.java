package financeapp;

import javax.swing.*;
import java.awt.*;

public class TrackersMenuPanel extends JPanel {

    public TrackersMenuPanel(MainFrame frame) {
        setLayout(new BorderLayout(10, 10));

        JLabel title = new JLabel("My Trackers", SwingConstants.CENTER);
        title.setFont(title.getFont().deriveFont(Font.BOLD, 18f));
        add(title, BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridLayout(2, 2, 20, 20));
        grid.setBorder(BorderFactory.createEmptyBorder(40, 40, 40, 40));

        JButton water = new JButton("Water Tracker");
        JButton sleep = new JButton("Sleep Tracker");
        JButton calories = new JButton("Calorie Tracker");
        JButton workout = new JButton("Workout Tracker");

        // privremeno - dok ne dodamo stranice
        water.addActionListener(e -> JOptionPane.showMessageDialog(this, "Water tracker page još nije dodana."));
        sleep.addActionListener(e -> JOptionPane.showMessageDialog(this, "Sleep tracker page još nije dodana."));
        calories.addActionListener(e -> JOptionPane.showMessageDialog(this, "Calorie tracker page još nije dodana."));
        workout.addActionListener(e -> JOptionPane.showMessageDialog(this, "Workout tracker page još nije dodana."));

        grid.add(water);
        grid.add(sleep);
        grid.add(calories);
        grid.add(workout);

        add(grid, BorderLayout.CENTER);

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton back = new JButton("Back");
        back.addActionListener(e -> frame.showPage("MENU"));
        bottom.add(back);

        add(bottom, BorderLayout.SOUTH);
    }
}
