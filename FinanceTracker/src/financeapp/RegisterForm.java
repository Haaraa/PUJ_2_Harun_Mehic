package financeapp;

import javax.swing.*;

public class RegisterForm extends JFrame {

    public RegisterForm() {
        setTitle("Register");
        setSize(300, 250);
        setLocationRelativeTo(null);

        JTextField tfUser = new JTextField();
        JTextField tfEmail = new JTextField();
        JPasswordField pfPass = new JPasswordField();
        JButton btnRegister = new JButton("Register");

        setLayout(new BoxLayout(getContentPane(), BoxLayout.Y_AXIS));
        add(new JLabel("Username"));
        add(tfUser);
        add(new JLabel("Email"));
        add(tfEmail);
        add(new JLabel("Password"));
        add(pfPass);
        add(btnRegister);

        AuthService auth = new AuthService();

        btnRegister.addActionListener(e -> {
            try {
                auth.register(
                        tfUser.getText(),
                        tfEmail.getText(),
                        new String(pfPass.getPassword())
                );
                JOptionPane.showMessageDialog(this, "Registracija uspješna!");
                new LoginForm().setVisible(true);
                dispose();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage());
            }
        });
    }
}
