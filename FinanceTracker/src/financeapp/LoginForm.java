package financeapp;

import javax.swing.*;

public class LoginForm extends JFrame {

    private JTextField tfUser;
    private JPasswordField pfPass;
    private JButton btnLogin;
    private JButton btnRegister;

    public LoginForm() {
        setTitle("Login");
        setSize(300, 200);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        tfUser = new JTextField();
        pfPass = new JPasswordField();
        btnLogin = new JButton("Login");
        btnRegister = new JButton("Register");

        setLayout(new BoxLayout(getContentPane(), BoxLayout.Y_AXIS));
        add(new JLabel("Username / Email"));
        add(tfUser);
        add(new JLabel("Password"));
        add(pfPass);
        add(btnLogin);
        add(btnRegister);

        AuthService auth = new AuthService();

        btnLogin.addActionListener(e -> {
            try {
                User u = auth.login(tfUser.getText(), new String(pfPass.getPassword()));
                AppSession.setUser(u);
                JFrame frame = new JFrame("Praćenje ličnih finansija");
                frame.setContentPane(new FinanceTrackerForm().getMainPanel());
                frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
                frame.setSize(700, 550);
                frame.setLocationRelativeTo(null);
                frame.setVisible(true);


                dispose();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage());
            }
        });

        btnRegister.addActionListener(e -> {
            new RegisterForm().setVisible(true);
            dispose();
        });
    }
}
