package gui;

import api.Eshop;
import api.Session;
import api.persons.Admin;
import api.persons.Customer;
import api.persons.Person;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

public class SignInFrame extends JFrame {
    Eshop eshop = new Eshop();
    public SignInFrame() throws HeadlessException {
        setTitle("MyMarket");
        setResizable(false);

        JPanel centerJPanel = new JPanel(new GridLayout(2, 2, 20, 10));
        Border thickBorder = BorderFactory.createLineBorder(Color.BLACK, 1);
        TitledBorder titledBorder = BorderFactory.createTitledBorder(thickBorder, " Login ");
        centerJPanel.setBorder(titledBorder);
        add(centerJPanel, BorderLayout.CENTER);

        centerJPanel.add(new JLabel("Username:"));
        TextField usernameTextField = new TextField(20);
        centerJPanel.add(usernameTextField);
        centerJPanel.add(new JLabel(("Password:")));
        JPasswordField passwordField = new JPasswordField(20);
        centerJPanel.add(passwordField);

        JPanel bottomJPanel = new JPanel(new GridLayout(1, 2, 20, 10));
        JButton signInButton = new JButton("Sign in");
        bottomJPanel.add(signInButton);
        JButton signUpButton = new JButton("Sign up");
        bottomJPanel.add(signUpButton);
        add(bottomJPanel, BorderLayout.PAGE_END);

        ActionListener signInActionListener = new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (usernameTextField.getText().isBlank()) {
                    JOptionPane.showMessageDialog(null, "Username must not be blank", "Error", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                if (passwordField.getPassword().length == 0) {
                    JOptionPane.showMessageDialog(null, "Password must not be blank", "Error", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                if (!eshop.findPerson(usernameTextField.getText())) {
                    JOptionPane.showMessageDialog(null, "User does not exist", "Error", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                Person person = eshop.authenticatePerson(usernameTextField.getText(), String.valueOf(passwordField.getPassword()));
                if (person == null) {
                    JOptionPane.showMessageDialog(null, "Wrong password", "Error", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                Session session=new Session(eshop.getInventory(), person);
                usernameTextField.setText("");
                passwordField.setText("");
                setVisible(false);
                if (person.isAdmin()) {
                    showAdminSessionFrame(person);
                } else {
                    showCustomerSessionFrame(person);
                }
            }
        };

        signInButton.addActionListener(signInActionListener);
        usernameTextField.addActionListener(signInActionListener);
        passwordField.addActionListener(signInActionListener);

        signUpButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                setVisible(false);
                showSignUpFrame();
            }
        });

        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                super.windowClosing(e);
                int option = JOptionPane.showOptionDialog(null, "Είσαι σίγουρος;", "Έξοδος από το MyMarket", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE,null, new String[]{"Ναι", "Όχι"}, "Όχι");
                if (option == JOptionPane.YES_OPTION) {
                    eshop.terminate();
                    dispose();
                    System.exit(0);
                }
            }
        });

        pack();
        Toolkit t = Toolkit.getDefaultToolkit();
        setLocation((t.getScreenSize().width - getWidth()) / 2, (t.getScreenSize().height - getHeight()) / 2);
        setVisible(true);
    }

    private void showSignUpFrame() {
        SignUpFrame signUpFrame = new SignUpFrame(this, eshop);
    }

    private void showAdminSessionFrame(Person person) {
        AdminSessionFrame adminSessionFrame = new AdminSessionFrame(this, (Admin) person);
    }

    private void showCustomerSessionFrame(Person person) {
        CustomerSessionFrame customerSessionFrame = new CustomerSessionFrame(this, (Customer) person);
    }

}
