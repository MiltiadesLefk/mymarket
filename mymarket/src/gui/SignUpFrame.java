package gui;

import api.Eshop;
import api.persons.Person;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

/**
 * @author George Lefkopoulos
 */
public class SignUpFrame extends JFrame {

    public SignUpFrame(SignInFrame signInFrame, Eshop eshop) {
        setTitle("Sign Up");
        setResizable(false);

        JPanel centerJPanel = new JPanel(new GridLayout(5, 2, 20, 10));
        Border thickBorder = BorderFactory.createLineBorder(Color.BLACK, 1);
        TitledBorder titledBorder = BorderFactory.createTitledBorder(thickBorder, " New user ");
        centerJPanel.setBorder(titledBorder);
        add(centerJPanel, BorderLayout.CENTER);

        centerJPanel.add(new JLabel("<html>Username<span style='color: red;'>*</span>:</html>"));
        TextField usernameTextField = new TextField(20);
        centerJPanel.add(usernameTextField);
        centerJPanel.add(new JLabel(("<html>Password<span style='color: red;'>*</span>:</html>")));
        JPasswordField passwordField = new JPasswordField(20);
        centerJPanel.add(passwordField);
        centerJPanel.add(new JLabel(("<html>Verify password<span style='color: red;'>*</span>:</html>")));
        JPasswordField passwordVerifyField = new JPasswordField(20);
        centerJPanel.add(passwordVerifyField);
        centerJPanel.add(new JLabel("<html>First name<span style='color: red;'>*</span>:</html>"));
        TextField firstNameTextField = new TextField(20);
        centerJPanel.add(firstNameTextField);
        centerJPanel.add(new JLabel("<html>Surname<span style='color: red;'>*</span>:</html>"));
        TextField surnameTextField = new TextField(20);
        centerJPanel.add(surnameTextField);

        JPanel bottomJPanel = new JPanel(new FlowLayout());
        JButton signUpButton = new JButton("Sign up");
        bottomJPanel.add(signUpButton);
        add(bottomJPanel, BorderLayout.PAGE_END);

        ActionListener signUpActionListener = new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (usernameTextField.getText().isBlank()
                        || passwordField.getPassword().length == 0
                        || passwordVerifyField.getPassword().length == 0
                        || firstNameTextField.getText().isBlank()
                        || surnameTextField.getText().isBlank()) {
                    JOptionPane.showMessageDialog(null, "Παρακαλώ συμπλήρωσε όλα τα πεδία", "Σφάλμα", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                if (!String.valueOf(passwordField.getPassword()).equals(String.valueOf(passwordVerifyField.getPassword()))) {
                    JOptionPane.showMessageDialog(null, "Οι κωδικοί δεν είναι ίδιοι", "Σφάλμα", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                if (!eshop.createUser(firstNameTextField.getText(), surnameTextField.getText(), usernameTextField.getText(), String.valueOf(passwordField.getPassword()))) {
                    JOptionPane.showMessageDialog(null, "Το όνομα χρήστη χρησιμοποιείται", "Σφάλμα", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                JOptionPane.showMessageDialog(null, "Καλώς όρισες " + usernameTextField.getText(), "Προσθήκη νέου χρήστη", JOptionPane.INFORMATION_MESSAGE);
                dispose();
                signInFrame.setVisible(true);
            }
        };

        signUpButton.addActionListener(signUpActionListener);
        usernameTextField.addActionListener(signUpActionListener);
        passwordField.addActionListener(signUpActionListener);
        passwordVerifyField.addActionListener(signUpActionListener);
        firstNameTextField.addActionListener(signUpActionListener);
        surnameTextField.addActionListener(signUpActionListener);

        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                super.windowClosing(e);
                dispose();
                signInFrame.setVisible(true);
            }
        });

        pack();
        Toolkit t = Toolkit.getDefaultToolkit();
        setLocation((t.getScreenSize().width - getWidth()) / 2, (t.getScreenSize().height - getHeight()) / 2);
        setVisible(true);
    }
}
