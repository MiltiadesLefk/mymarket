package gui;

import api.Category;
import api.Product;
import api.Subcategory;
import api.persons.Admin;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.HashSet;

/**
 * @author George Lefkopoulos
 */
public class ProductDialog extends JDialog {

    private Product newProduct;
    private boolean handleActionEventFlag;
    private String oldStockValue;

    public ProductDialog(JFrame master, Admin admin, Product product) {
        super(master, true);

        newProduct = product;
        boolean edit;
        if (product == null) {
            edit = false;
            setTitle("Προσθήκη προϊόντος");
        } else {
            setTitle("Διόρθωση προϊόντος");
            edit = true;
        }

        HashSet<Category> categories = admin.getInventory().getCategories();

        JPanel leftPanel = new JPanel(new GridLayout(0,1, 20, 10));
        leftPanel.add(new JLabel("ID:"));
        leftPanel.add(new JLabel("<html>Title<span style='color: red;'>*</span>:</html>"));
        leftPanel.add(new JLabel("Description:"));
        leftPanel.add(new JLabel("<html>Price<span style='color: red;'>*</span>:</html>"));
        JLabel stockLabel = new JLabel("<html>Stock<span style='color: red;'>*</span>:</html>");
        leftPanel.add(stockLabel);
        leftPanel.add(new JLabel("<html>Category<span style='color: red;'>*</span>:</html>"));
        leftPanel.add(new JLabel("<html>Subcategory<span style='color: red;'>*</span>:</html>: "));
        JLabel soldByItemLabel = new JLabel(("Sold by item"));
        leftPanel.add(soldByItemLabel);
        leftPanel.add(new JLabel("Deleted:"));
        add(leftPanel, BorderLayout.LINE_START);

        JPanel centerPanel = new JPanel(new GridLayout(0,1, 20, 10));
        JLabel idLabel=new JLabel();
        centerPanel.add(idLabel);
        JTextField titleTextField = new JTextField(30);
        centerPanel.add(titleTextField);
        JTextField descriptionTextField = new JTextField(30);
        centerPanel.add(descriptionTextField);
        JTextField priceTextField = new JTextField(30);
        centerPanel.add(priceTextField);
        JTextField stockTextField = new JTextField(30);
        centerPanel.add(stockTextField);
        JComboBox<String> categoryComboBox = new JComboBox<>();
        centerPanel.add(categoryComboBox);
        JComboBox<String> subcategoryComboBox = new JComboBox<>();
        if (!edit) {
            categoryComboBox.addItem(null);
            subcategoryComboBox.addItem(null);
        } else {
            subcategoryComboBox.addItem("Show all subcategories");
        }
        for (Category category : categories) {
            categoryComboBox.addItem(category.getCategoryName());
            if (!edit) {
                for (Subcategory subcategory : category.getSubcategories()) {
                    subcategoryComboBox.addItem(subcategory.getSubcategoryName());
                }
            } else {
                if (product.getSubcategory().getCategoryName().equals(category.getCategoryName()))
                    for (Subcategory subcategory : category.getSubcategories()) {
                        subcategoryComboBox.addItem(subcategory.getSubcategoryName());
                    }
                subcategoryComboBox.setRenderer(new DefaultListCellRenderer() {
                    @Override
                    public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                        Component c = super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);

                        if (value != null && value.toString().equals("Show all subcategories")) {
                            setForeground(Color.RED);
                        } else {
                            setForeground(Color.BLACK);
                        }

                        return c;
                    }
                });
            }
        }
        centerPanel.add(subcategoryComboBox);
        JCheckBox soldByItemCheckBox = new JCheckBox();
        centerPanel.add(soldByItemCheckBox);
        soldByItemCheckBox.setEnabled(false);
        JCheckBox deletedCheckBox = new JCheckBox();
        centerPanel.add(deletedCheckBox);
        add(centerPanel, BorderLayout.CENTER);

        if (edit) {
            idLabel.setText(Integer.toString(product.getId()));
            titleTextField.setText(product.getTitle());
            descriptionTextField.setText(product.getDescription());

            priceTextField.setText(String.valueOf(product.getPrice()/100.0));

            subcategoryComboBox.setSelectedItem(product.getSubcategory().getSubcategoryName());
            categoryComboBox.setSelectedItem(product.getSubcategory().getCategoryName());
            soldByItemCheckBox.setSelected(!product.getSubcategory().getIsKg());

            int stock = admin.getInventory().getStock().get(product.getId());
            if (soldByItemCheckBox.isSelected()) {
                stockTextField.setText(String.valueOf(stock / 1000));
            } else {
                Double stockAsDouble = stock / 1000.0;
                stockTextField.setText(String.valueOf(stockAsDouble));
            }

            deletedCheckBox.setSelected(product.isDeleted());
            stockTextField.setEditable(!product.isDeleted());

        } else {
            idLabel.setText(Integer.toString(admin.getInventory().getCounter()));
            soldByItemCheckBox.setSelected(true);
        }

        JPanel bottomPanel = new JPanel();
        String buttonString;
        if (edit) {buttonString = "Αποθήκευση αλλαγών";} else {buttonString = "Προσθήκη προϊόντος";}
        JButton okButton = new JButton(buttonString);
        bottomPanel.add(okButton);
        JButton cancelButton = new JButton("Ακύρωση");
        bottomPanel.add(cancelButton);
        add(bottomPanel, BorderLayout.PAGE_END);

        handleActionEventFlag = true;
        categoryComboBox.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String filter = (String) categoryComboBox.getSelectedItem();
                if (filter == null) {return;}

                if (!handleActionEventFlag) { return; }
                handleActionEventFlag = false;

                categoryComboBox.removeItem(null);
                subcategoryComboBox.removeAllItems();
                subcategoryComboBox.addItem("Show all subcategories");

                boolean firstSubcategory = true;
                for (Category category : categories) {
                    if (category.getCategoryName().equals(filter)) {
                        for (Subcategory subcategory : category.getSubcategories()) {
                            subcategoryComboBox.addItem(subcategory.getSubcategoryName());
                            if (firstSubcategory) {
                                subcategoryComboBox.setSelectedItem(subcategory.getSubcategoryName());
                                firstSubcategory = false;
                            }
                        }
                    }
                }
                subcategoryComboBox.setRenderer(new DefaultListCellRenderer() {
                    @Override
                    public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                        Component c = super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);

                        if (value != null && value.toString().equals("Show all subcategories")) {
                            setForeground(Color.RED);
                        } else {
                            setForeground(Color.BLACK);
                        }

                        return c;
                    }
                });
                handleActionEventFlag = true;
            }
        });

        subcategoryComboBox.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String filter = (String) subcategoryComboBox.getSelectedItem();
                if (filter == null) {return;}

                soldByItemCheckBox.setEnabled(false);
                soldByItemLabel.setText("Sold by item: ");
                if (!filter.equals("Show all subcategories")) {
                    for (Category category : categories) {
                        for (Subcategory subcategory : category.getSubcategories()) {
                            if (subcategory.getSubcategoryName().equals(filter)) {
                                Boolean soldByItem = subcategory.getIsKg();
                                if (soldByItem != null) {
                                    soldByItemCheckBox.setSelected(!subcategory.getIsKg());
                                } else {
                                    soldByItemLabel.setText("<html>Sold by item<span style='color: red;'>*</span>:</html>:");
                                    soldByItemCheckBox.setEnabled(true);
                                }
                            }
                        }
                    }
                }

                if (!handleActionEventFlag) { return; }
                handleActionEventFlag = false;

                if (filter.equals("Show all subcategories")) {
                    subcategoryComboBox.removeAllItems();
                    subcategoryComboBox.removeItem("Show all subcategories");
                    boolean firstCategory = true;
                    for (Category category : categories) {
                        for (Subcategory subcategory : category.getSubcategories()) {
                            subcategoryComboBox.addItem(subcategory.getSubcategoryName());
                            if (firstCategory) {
                                categoryComboBox.setSelectedItem(category.getCategoryName());
                                firstCategory = false;
                            }
                        }
                    }
                } else {
                    subcategoryComboBox.removeItem(null);
                    categoryComboBox.removeItem(null);
                    for (Category category : categories) {
                        for (Subcategory subcategory : category.getSubcategories()) {
                            if (subcategory.getSubcategoryName().equals(filter)) {
                                categoryComboBox.setSelectedItem(subcategory.getCategoryName());
                                break;
                            }
                        }
                    }
                }

                handleActionEventFlag = true;
            }
        });

        deletedCheckBox.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (deletedCheckBox.isSelected()) {
                    oldStockValue = stockTextField.getText();
                    stockLabel.setText("Stock:");
                    stockTextField.setText(null);
                    stockTextField.setEditable(false);
                } else {
                    stockLabel.setText("<html>Stock<span style='color: red;'>*</span>:</html>");
                    stockTextField.setText(oldStockValue);
                    stockTextField.setEditable(true);
                }
            }
        });
        deletedCheckBox.doClick();
        deletedCheckBox.doClick();

        okButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String errorMessage = null;
                String id = idLabel.getText();
                String title = titleTextField.getText();
                String description = descriptionTextField.getText();
                String price = priceTextField.getText();
                String stock = stockTextField.getText();
                String subcategory = (String) subcategoryComboBox.getSelectedItem();

                if (title.isBlank() || price.isBlank() || (!deletedCheckBox.isSelected() && stock.isBlank()) || subcategory == null) {
                    errorMessage = "Παρακαλώ συμπλήρωσε όλα τα απαιτούμενα πεδία";
                }


                int stockAsInt = -100;
                if (errorMessage == null) {
                    if (!deletedCheckBox.isSelected()) {
                        if (soldByItemCheckBox.isSelected()) {
                            try {
                                stockAsInt = Integer.parseInt(stock) * 1000;
                            } catch (NumberFormatException ex) {
                                errorMessage = "Παρακαλώ δώσε ακέραια τιμή";
                            }
                        } else {
                            stockAsInt = (int) (Double.parseDouble(stock) * 1000);
                        }
                    }
                }

                int priceAsInt = 0;
                if (errorMessage == null) {
                    try {
                        double priceAsDouble = (Double.parseDouble(price) * 100);
                        priceAsInt = (int) priceAsDouble;
                    } catch (NumberFormatException ex) {
                        errorMessage = "Μη αποδεκτή τιμή";
                    }
                }

                if (errorMessage == null) {
                    if (edit) {
                        try {
                            admin.editProduct(id, title, description, Integer.toString(priceAsInt), Integer.toString(stockAsInt), subcategory, !soldByItemCheckBox.isSelected(), deletedCheckBox.isSelected());
                        } catch (Exception exception) {
                            errorMessage = exception.getMessage();
                        }
                    } else {
                        try {
                            admin.addProduct(id, title, description, Integer.toString(priceAsInt), Integer.toString(stockAsInt), subcategory, !soldByItemCheckBox.isSelected(), deletedCheckBox.isSelected());
                        } catch (Exception exception) {
                            errorMessage = exception.getMessage();
                        }
                    }
                }

                if (errorMessage != null) {
                    JOptionPane.showMessageDialog(null, errorMessage, "Σφάλμα", JOptionPane.WARNING_MESSAGE);
                } else {
                    if (edit) {
                        dispose();
                    } else {
                        JOptionPane.showMessageDialog(null, "Το προϊόν προστέθηκε", "Προσθήκη", JOptionPane.INFORMATION_MESSAGE);
                        dispose();
                    }
                }

            }
        });

        cancelButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int option = JOptionPane.showOptionDialog(null, "Είσαι σίγουρος; Όλες οι μη αποθηκευμένες αλλαγές θα χαθούν.", "Ακύρωση", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE,null, new String[]{"Ναι", "Όχι"}, "Ναι");
                if (option == JOptionPane.YES_OPTION) {dispose();}
            }
        });

        ActionListener textFieldsListener = new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                okButton.doClick();
            }
        };

        titleTextField.addActionListener(textFieldsListener);
        priceTextField.addActionListener(textFieldsListener);
        descriptionTextField.addActionListener(textFieldsListener);
        stockTextField.addActionListener(textFieldsListener);

        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                super.windowClosing(e);
                cancelButton.doClick();
            }
        });

        setResizable(true);
        pack();
        Toolkit t = Toolkit.getDefaultToolkit();
        setLocation((t.getScreenSize().width - getWidth()) / 2, (t.getScreenSize().height - getHeight()) / 2);
        setVisible(true);
    }



}
