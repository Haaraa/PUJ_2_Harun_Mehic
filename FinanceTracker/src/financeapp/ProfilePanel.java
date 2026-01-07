package financeapp;

import javax.swing.*;
import java.awt.*;

public class ProfilePanel extends JPanel {

    public ProfilePanel(MainFrame frame) {
        setLayout(new BorderLayout(10, 10));

        JLabel title = new JLabel("Account Details", SwingConstants.CENTER);
        title.setFont(title.getFont().deriveFont(Font.BOLD, 18f));
        add(title, BorderLayout.NORTH);

        User u = AppSession.getUser();

        JPanel info = new JPanel(new GridLayout(3, 1, 10, 10));
        info.setBorder(BorderFactory.createEmptyBorder(40, 80, 40, 80));

        info.add(new JLabel("Username: " + (u != null ? u.getUsername() : "-")));
        info.add(new JLabel("Email: " + (u != null ? u.getEmail() : "-")));
        info.add(new JLabel("User ID: " + (u != null ? u.getId() : "-")));

        add(info, BorderLayout.CENTER);

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton back = new JButton("Back");
        JButton logout = new JButton("Logout");

        back.addActionListener(e -> frame.showPage("MENU"));

        logout.addActionListener(e -> {
            AppSession.setUser(null);
            // zatvori MainFrame i vrati na Login
            JFrame top = (JFrame) SwingUtilities.getWindowAncestor(this);
            new LoginForm().setVisible(true);
            if (top != null) top.dispose();
        });

        bottom.add(back);
        bottom.add(logout);

        add(bottom, BorderLayout.SOUTH);
    }
}
