package gui;

import api.Product;
import api.persons.Customer;

import javax.swing.*;
import javax.swing.border.Border;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

public class EditCartDialog extends JDialog {

    public EditCartDialog(JFrame master, Customer customer, Product product) {
        super(master, true);

        boolean edit;
        if (customer.getCart().getPairOfOrder(product.getId())==null) {
            edit = false;
            setTitle("Προσθήκη προϊόντος");
        } else {
            setTitle("Επεξεργασία προϊόντος");
            edit = true;
        }

        JPanel leftPanel = new JPanel(new GridLayout(0,1, 20, 10));
        leftPanel.add(new JLabel("ID:"));
        leftPanel.add(new JLabel("Title:"));
        leftPanel.add(new JLabel("Description:"));
        leftPanel.add(new JLabel("Price:"));
        leftPanel.add(new JLabel("Category:"));
        leftPanel.add(new JLabel("Subcategory:"));

        JLabel quantityLabel;
        if(product.getSubcategory().getIsKg())
            quantityLabel = new JLabel(("<html>Wanted quantity (kg)<span style='color: red;'>*</span>:</html>: "));
        else
            quantityLabel = new JLabel(("<html>Wanted quantity (pieces)<span style='color: red;'>*</span>:</html>: "));

        leftPanel.add(quantityLabel);

        add(leftPanel, BorderLayout.LINE_START);

        JPanel centerPanel = new JPanel(new GridLayout(0,1, 20, 10));

        Border border = BorderFactory.createLineBorder(Color.BLACK, 1);
        JLabel idLabel = new JLabel();
        idLabel.setBorder(border);
        centerPanel.add(idLabel);
        JLabel titleLabel = new JLabel();
        titleLabel.setBorder(border);
        centerPanel.add(titleLabel);
        JLabel descriptionLabel=new JLabel();
        descriptionLabel.setBorder(border);
        centerPanel.add(descriptionLabel);
        JLabel priceLabel = new JLabel();
        priceLabel.setBorder(border);
        centerPanel.add(priceLabel);
        JLabel categoryLabel = new JLabel();
        categoryLabel.setBorder(border);
        centerPanel.add(categoryLabel);
        JLabel subcategoryLabel = new JLabel();
        subcategoryLabel.setBorder(border);
        centerPanel.add(subcategoryLabel);

        double initialQuantity;
        if (edit) {
            initialQuantity = customer.getCart().getPairOfOrder(product.getId()).getQuantity();
        }
        else {
            if (product.getSubcategory().getIsKg())
                initialQuantity=0.1;
            else
                initialQuantity=1;
        }

        SpinnerNumberModel quantityModel;
        if(product.getSubcategory().getIsKg())
            quantityModel = new SpinnerNumberModel(initialQuantity, 0.1, customer.getInventory().getStockOfProduct(product.getId())/100.0, 0.1);
        else
            quantityModel = new SpinnerNumberModel(initialQuantity, 1, customer.getInventory().getStockOfProduct(product.getId())/100.0, 1);

        JSpinner quantitySpinner = new JSpinner(quantityModel);

        centerPanel.add(quantitySpinner);

        add(centerPanel, BorderLayout.CENTER);

        idLabel.setText(String.valueOf(product.getId()));
        titleLabel.setText(product.getTitle());
        descriptionLabel.setText(product.getDescription());
        priceLabel.setText(String.valueOf(product.getPrice()/100.0));
        categoryLabel.setText(product.getSubcategory().getCategoryName());
        subcategoryLabel.setText(product.getSubcategory().getSubcategoryName());

        JPanel bottomPanel = new JPanel();
        String buttonString;
        if (edit) {buttonString = "Αποθήκευση αλλαγών";} else {buttonString = "Προσθήκη προϊόντος";}
        JButton okButton = new JButton(buttonString);
        bottomPanel.add(okButton);
        JButton cancelButton = new JButton("Ακύρωση");
        bottomPanel.add(cancelButton);
        add(bottomPanel, BorderLayout.PAGE_END);

        okButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String errorMessage = null;
                String quantity=null;

                if (!product.getSubcategory().getIsKg()) {
                    try {
                        double quantityAsDouble = Double.parseDouble(quantitySpinner.getValue().toString());
                        int quantityAsInt = (int) quantityAsDouble;
                        quantity = Integer.toString(quantityAsInt);
                    }
                    catch (NumberFormatException ex) {
                        errorMessage = "Απαιτείται ακέραια τιμή";
                    }
                } else {
                    try {
                        double quantityAsDouble = Double.parseDouble(quantitySpinner.getValue().toString());
                        quantity = Double.toString(quantityAsDouble);
                    } catch (NumberFormatException ex) {
                        errorMessage = "Μη αποδεκτή τιμή";
                    }
                }
                double quantityAsDouble=(Double.parseDouble(quantity)*100);
                int quantityAsInt=(int) quantityAsDouble;

                try {
                    customer.addToCart(product.getId(), Integer.toString(quantityAsInt));
                } catch (Exception exception) {
                    errorMessage = exception.getMessage();
                }

                if (errorMessage != null) {
                    JOptionPane.showMessageDialog(null, errorMessage, "Σφάλμα", JOptionPane.WARNING_MESSAGE);
                } else {
                    if (edit) {
                        dispose();
                    } else {
                        JOptionPane.showMessageDialog(null, "Το προϊόν προστέθηκε στο καλάθι", "Προσθήκη", JOptionPane.INFORMATION_MESSAGE);
                        dispose();
                    }
                }
            }
        });

        cancelButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int option = JOptionPane.showOptionDialog(null, "Είσαι σίγουρος; Όλες οι μη αποθηκευμένες αλλαγές θα χαθούν.", "Ακύρωση", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE,null, new String[]{"Ναι", "Όχι"}, "Όχι");
                if (option == JOptionPane.YES_OPTION) {dispose();}
            }
        });

        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                super.windowClosing(e);
                cancelButton.doClick();
            }
        });

        pack();
        setResizable(true);
        Toolkit t = Toolkit.getDefaultToolkit();
        setLocation((t.getScreenSize().width - getWidth()) / 2, (t.getScreenSize().height - getHeight()) / 2);
        setVisible(true);
    }
}