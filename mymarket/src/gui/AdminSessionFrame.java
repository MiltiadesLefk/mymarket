package gui;

import api.*;
import api.persons.Admin;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.TitledBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;

/**
 * @author George Lefkopoulos
 */
public class AdminSessionFrame extends JFrame {

    private ArrayList<Integer> rowOrder;
    private ArrayList<Integer> storedRowOrder;
    private boolean handleActionEventFlag;
    boolean outOfStockButtonPressed, bestSellingButtonPressed, deletedCheckBoxPressed;

    public AdminSessionFrame(SignInFrame signInFrame, Admin admin) {
        super("MyMarket");
        final HashMap<Integer, Product> products = admin.getInventory().getProducts();
        final HashSet<Category> categories = admin.getInventory().getCategories();
        outOfStockButtonPressed = false;
        bestSellingButtonPressed = false;

        setTitle("MyMarket");
        setSize(1000, 900);
        setResizable(true);
        Toolkit t = Toolkit.getDefaultToolkit();
        setLocation((t.getScreenSize().width - getWidth()) / 2, (t.getScreenSize().height - getHeight()) / 2);

        rowOrder = new ArrayList<>();
        storedRowOrder = new ArrayList<>();
        for (Integer i : products.keySet()) {
            if (!products.get(i).isDeleted()) {
                rowOrder.add(i);
            }
        }
        final JComboBox<String> categoryComboBox = new JComboBox<>();
        final JComboBox<String> subcategoryComboBox = new JComboBox<>();
        categoryComboBox.addItem("All categories");
        subcategoryComboBox.addItem("All subcategories");
        for (Category category: categories) {
            categoryComboBox.addItem(category.getCategoryName());
            for (Subcategory subcategory : category.getSubcategories()) {
                subcategoryComboBox.addItem(subcategory.getSubcategoryName());
            }
        }


        JPanel topPanel = new JPanel(new GridLayout(0, 2, 20, 10));
        Border thickBorder = BorderFactory.createLineBorder(Color.BLACK, 1);
        TitledBorder titledBorder = BorderFactory.createTitledBorder(thickBorder, admin.getUsername());
        topPanel.setBorder(titledBorder);
        topPanel.add(new JLabel("Filter by Category:"));
        topPanel.add(categoryComboBox);
        topPanel.add(new JLabel("Filter by Subcategory:"));
        topPanel.add(subcategoryComboBox);
        topPanel.add(new JLabel("Search for product:"));
        JTextField searchTextField = new JTextField(30);
        topPanel.add(searchTextField);
        JCheckBox deletedCheckBox = new JCheckBox("Show deleted products?", false);
        topPanel.add(deletedCheckBox);
        add(topPanel, BorderLayout.PAGE_START);

        AbstractTableModel tableModel = new AbstractTableModel() {
            final String[] columnNames = {"ID", "Title", "Description", "Price", "Times sold", "Stock", "Sold by item"};



            @Override
            public String getColumnName(int col) {
                return columnNames[col];
            }

            @Override
            public int getRowCount() {
                return rowOrder.size();
            }

            @Override
            public int getColumnCount() {
                return columnNames.length;
            }

            @Override
            public Class<?> getColumnClass(int columnIndex) {
                if (columnIndex == 0 || columnIndex == 4) return Integer.class;
                if (columnIndex == 3 || columnIndex == 5) return Double.class;
                if (columnIndex == 6) return Boolean.class;
                return String.class;
            }

            @Override
            public Object getValueAt(int rowIndex, int columnIndex) {
                Product product = products.get(rowOrder.get(rowIndex));
                switch (columnIndex) {
                    case 0: return product.getId();
                    case 1: return product.getTitle();
                    case 2: return product.getDescription();
                    case 3: return product.getPrice() / 100.0;
                    case 4: return product.getTimesSold();
                    case 5: {
                        if (isDeleted(rowIndex)) {
                            return null;
                        } else {
                            return admin.getInventory().getStock().get(rowOrder.get(rowIndex)) / 1000.0;
                        }
                    }
                    case 6: return !product.getSubcategory().getIsKg();
                    default: return null;
                }
            }

            @Override
            public void setValueAt(Object value, int rowIndex, int columnIndex) {
                String errorMessage = null;

                Product product = products.get(rowOrder.get(rowIndex));

                String oldId = String.valueOf(product.getId());
                String oldTitle = product.getTitle();
                String oldDescription = product.getDescription();
                String oldPrice = String.valueOf(product.getPrice());
                String oldStock = Integer.toString(admin.getInventory().getStock().get(rowOrder.get(rowIndex)));
                String oldSubcategory = product.getSubcategory().getSubcategoryName();
                boolean oldIsKg = product.getSubcategory().getIsKg();
                boolean oldIsDeleted = product.isDeleted();

                boolean productChanged = false;
                try {
                    //final String[] columnNames = {"ID", "Title", "Description", "Price", "Times sold", "Stock", "Sold by item"};
                    switch (columnIndex) {
                        case 1:
                            if (!value.toString().equals(oldTitle)) {
                                admin.editProduct(oldId, value.toString(), oldDescription, oldPrice, oldStock, oldSubcategory, oldIsKg, oldIsDeleted);
                                productChanged = true;
                            }
                            break;
                        case 2:
                            if (!value.toString().equals(oldDescription)) {
                                admin.editProduct(oldId, oldTitle, value.toString(), oldPrice, oldStock, oldSubcategory, oldIsKg, oldIsDeleted);
                                productChanged = true;
                            }
                            break;
                        case 3:
                            double priceAsDouble=(Double.parseDouble(value.toString())*100);
                            int priceAsInt=(int) priceAsDouble;

                            if (priceAsInt!=Integer.parseInt(oldPrice)) {
                                admin.editProduct(oldId, oldTitle, oldDescription, Integer.toString(priceAsInt), oldStock, oldSubcategory, oldIsKg, oldIsDeleted);
                                productChanged = true;
                            }
                            break;
                        case 5: {
                            double stockAsDouble=(Double.parseDouble(value.toString())*1000);
                            int stockAsInt=(int) stockAsDouble;

                            if (stockAsInt != Integer.parseInt(oldStock)) {
                                admin.editProduct(oldId, oldTitle, oldDescription, oldPrice, Integer.toString(stockAsInt), oldSubcategory, oldIsKg, oldIsDeleted);
                                productChanged = true;
                            }
                            break;
                        }
                        default: break;
                    }
                } catch (Exception exception) {
                    errorMessage = exception.getMessage();
                }

                if (errorMessage != null) {
                    JOptionPane.showMessageDialog(null, errorMessage, "Σφάλμα", JOptionPane.WARNING_MESSAGE);
                } else if (productChanged) {
                    JOptionPane.showMessageDialog(null, "Το προϊόν επεξεργάστηκε", "Προσθήκη", JOptionPane.INFORMATION_MESSAGE);
                    dispose();
                    new AdminSessionFrame(signInFrame, admin);
                }
            }

            @Override
            public  boolean isCellEditable(int rowIndex, int columnIndex) {
                if (columnIndex == 5) {
                    return !isDeleted(rowIndex);
                }
                return columnIndex != 0 && columnIndex != 4 && columnIndex != 6;
            }

            public boolean isDeleted(int rowIndex) {
                return products.get(rowOrder.get(rowIndex)).isDeleted();
            }
        };

        JTable table = new JTable(tableModel);
        table.setFillsViewportHeight(true);
        table.setAutoCreateRowSorter(true);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        TableColumn quantityColumn = table.getColumnModel().getColumn(5);
        quantityColumn.setCellEditor(new AdminSessionFrame.SpinnerEditor(admin));

        DefaultTableCellRenderer customRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);


                if (isSelected) {
                    c.setBackground(new Color(173, 216, 230));
                }
                else {
                    if (products.get((int) table.getValueAt(row, 0)).isDeleted()) {
                        c.setBackground(Color.PINK);
                    } else {
                        c.setBackground(Color.WHITE);
                    }
                }
                if (column == 0 || column == 3 || column == 4 || column == 5) {
                    setHorizontalAlignment(SwingConstants.RIGHT);
                } else {
                    setHorizontalAlignment(SwingConstants.LEFT);
                }

                return c;
            }
        };

        DefaultTableCellRenderer checkboxRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                JCheckBox checkBox = new JCheckBox();
                checkBox.setSelected((Boolean) value);
                checkBox.setHorizontalAlignment(SwingConstants.CENTER);
                if (products.get((int)table.getValueAt(row, 0)).isDeleted()) {
                    checkBox.setBackground(Color.PINK);
                } else {
                    checkBox.setBackground(Color.WHITE);
                }
                return checkBox;
            }
        };

        for (int i = 0; i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(customRenderer);
        }
        table.getColumnModel().getColumn(6).setCellRenderer(checkboxRenderer);

        int[] widths = new int[]{30, 200, 300, 60, 60, 60, 60};
        for (int i = 0; i < widths.length; i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }

        add(new JScrollPane(table), BorderLayout.CENTER);

        handleActionEventFlag = true;
        categoryComboBox.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (!handleActionEventFlag) { return; }
                handleActionEventFlag = false;

                String filter = (String) categoryComboBox.getSelectedItem();
                if (filter == null) {return;}

                rowOrder = new ArrayList<>();
                for (Product product : products.values()) {
                    if (filter.equals("All categories") || product.getSubcategory().getCategory().getCategoryName().equals(filter)) {
                        if (deletedCheckBox.isSelected() || !product.isDeleted()) {
                            rowOrder.add(product.getId());
                        }
                    }
                }

                subcategoryComboBox.removeAllItems();
                if (!filter.equals("All categories")) {
                    subcategoryComboBox.addItem("All subcategories from " + filter);
                } else {
                    subcategoryComboBox.addItem("All subcategories");
                }

                for (Category category : categories) {
                    if (filter.equals("All categories") || category.getCategoryName().equals(filter)) {
                        for (Subcategory subcategory : category.getSubcategories()) {
                            subcategoryComboBox.addItem(subcategory.getSubcategoryName());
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

                tableModel.fireTableDataChanged();
                handleActionEventFlag = true;
            }
        });

        subcategoryComboBox.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (!handleActionEventFlag) { return; }
                handleActionEventFlag = false;

                String filter = (String) subcategoryComboBox.getSelectedItem();
                if (filter == null) {return;}

                if (filter.startsWith("All subcategories from")) {
                    handleActionEventFlag = true;
                    categoryComboBox.setSelectedItem(categoryComboBox.getSelectedItem());
                    return;
                }

                rowOrder = new ArrayList<>();
                for (Product product : products.values()) {
                    if (filter.equals("All subcategories") || product.getSubcategory().getSubcategoryName().equals(filter)) {
                        rowOrder.add(product.getId());
                    }
                }
                tableModel.fireTableDataChanged();
                handleActionEventFlag = true;
            }
        });

        TableRowSorter<TableModel> sorter = new TableRowSorter<>(table.getModel());
        searchTextField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                sorter.setRowFilter(RowFilter.regexFilter(searchTextField.getText()));
                table.setRowSorter(sorter);
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                sorter.setRowFilter(RowFilter.regexFilter(searchTextField.getText()));
                table.setRowSorter(sorter);
            }

            @Override
            public void changedUpdate(DocumentEvent e) {

            }
        });


        deletedCheckBox.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (deletedCheckBox.isSelected()) {
                    rowOrder = new ArrayList<>();
                    String filter = (String) categoryComboBox.getSelectedItem();
                    if (filter == null)  {return;}
                    for (Product product : products.values()) {
                        if (filter.equals("All categories") ||  product.getSubcategory().getCategory().getCategoryName().equals(filter)) {
                            rowOrder.add(product.getId());
                        }
                    }
                } else {
                    ArrayList<Integer> newRowOrder = new ArrayList<>();
                    for (Integer i : rowOrder) {
                        if (products.get(i).isDeleted() == deletedCheckBox.isSelected()) {
                            newRowOrder.add(i);
                        }
                    }
                    rowOrder = newRowOrder;
                }
                tableModel.fireTableDataChanged();
            }
        });

        JPanel bottomPanel = new JPanel();
        JButton addButton = new JButton("Προσθήκη προϊόντος");
        addButton.setPreferredSize(new Dimension(170, 25));
        bottomPanel.add(addButton);
        JButton editButton = new JButton("Διόρθωση προϊόντος");
        editButton.setPreferredSize(new Dimension(170, 25));
        bottomPanel.add(editButton);
        JButton deleteButton = new JButton();
        deleteButton.setText("Διαγραφή");
        deleteButton.setPreferredSize(new Dimension(170, 25));
        bottomPanel.add(deleteButton);
        JButton outOfStockButton = new JButton("Μη διαθέσιμα προϊόντα");
        outOfStockButton.setPreferredSize(new Dimension(170, 25));
        bottomPanel.add(outOfStockButton);
        JButton bestSellingButton = new JButton("Show best sellers");
        bestSellingButton.setPreferredSize(new Dimension(170, 25));
        bottomPanel.add(bestSellingButton);
        bestSellingButton.getHeight();
        add(bottomPanel, BorderLayout.PAGE_END);

        AdminSessionFrame self = this;

        addButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new ProductDialog(self, admin, null);
                if (outOfStockButtonPressed) {return;}
                if (Objects.equals(categoryComboBox.getSelectedItem(), "All categories")) {
                    categoryComboBox.setSelectedItem(categoryComboBox.getSelectedItem());
                } else {
                    subcategoryComboBox.setSelectedItem(subcategoryComboBox.getSelectedItem());
                }
                tableModel.fireTableDataChanged();
            }
        });

        editButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int viewRow = table.getSelectedRow();
                if (viewRow != -1) {
                    int id = rowOrder.get(table.convertRowIndexToModel(viewRow));
                    Product product = products.get(id);
                    new ProductDialog(self, admin, product);
                    tableModel.fireTableDataChanged();
                    new AdminSessionFrame(signInFrame, admin);
                    dispose();
                }
                else {
                    String errorMessage="Επέλεξε προϊόν";
                    JOptionPane.showMessageDialog(null, errorMessage, "Σφάλμα", JOptionPane.WARNING_MESSAGE);
                }
            }
        });

        deleteButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int viewRow = table.getSelectedRow();
                if (viewRow != -1) {
                    int modelRow = table.convertRowIndexToModel(viewRow);
                    admin.removeProduct(rowOrder.get(modelRow));
                    if (!deletedCheckBox.isSelected()) {
                        rowOrder.remove(modelRow);
                    } else {
                        deleteButton.setText("Διαγραφή");
                    }
                    tableModel.fireTableDataChanged();
                }
                else {
                    String errorMessage="Επέλεξε προϊόν";
                    JOptionPane.showMessageDialog(null, errorMessage, "Σφάλμα", JOptionPane.WARNING_MESSAGE);
                }
            }
        });

        outOfStockButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (bestSellingButtonPressed) {bestSellingButton.doClick();}

                String errorMessage = null;

                if (outOfStockButtonPressed) {
                    outOfStockButton.setText("Μη διαθέσιμα προϊόντα");
                    rowOrder = storedRowOrder;
                } else {
                    outOfStockButton.setText("Όλα τα προϊόντα");
                    storedRowOrder = rowOrder;
                    try {
                        rowOrder = admin.outOfStock();
                    } catch (Exception exception) {
                        errorMessage = exception.getMessage();
                    }
                }

                if (errorMessage!=null) {
                    JOptionPane.showMessageDialog(null, errorMessage, "Διαθεσιμότητα", JOptionPane.INFORMATION_MESSAGE);
                    outOfStockButton.setText("Μη διαθέσιμα προϊόντα");
                }
                else {
                    categoryComboBox.setEnabled(outOfStockButtonPressed);
                    subcategoryComboBox.setEnabled(outOfStockButtonPressed);
                    deletedCheckBox.setEnabled(outOfStockButtonPressed);
                    outOfStockButtonPressed = !outOfStockButtonPressed;
                    tableModel.fireTableDataChanged();
                }
            }
        });

        bestSellingButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (outOfStockButtonPressed) {outOfStockButton.doClick();}

                String errorMessage = null;

                if (bestSellingButtonPressed) {
                    bestSellingButton.setText("Best Sellers");
                    rowOrder = storedRowOrder;
                } else {
                    bestSellingButton.setText("Όλα τα προϊόντα");
                    storedRowOrder = rowOrder;
                    try {
                        rowOrder = admin.bestSelling();
                    } catch (Exception exception) {
                        errorMessage = exception.getMessage();
                    }
                }

                if (errorMessage != null) {
                    JOptionPane.showMessageDialog(null, errorMessage, "Best Sellers", JOptionPane.INFORMATION_MESSAGE);
                    bestSellingButton.setText("Best Sellers");
                }
                else {

                    categoryComboBox.setEnabled(bestSellingButtonPressed);
                    subcategoryComboBox.setEnabled(bestSellingButtonPressed);
                    deletedCheckBox.setEnabled(bestSellingButtonPressed);
                    bestSellingButtonPressed = !bestSellingButtonPressed;
                    if (bestSellingButtonPressed) {
                        deletedCheckBoxPressed = deletedCheckBox.isSelected();  // keep previous state;
                        deletedCheckBox.setSelected(true);
                    } else {
                        deletedCheckBox.setSelected(deletedCheckBoxPressed);
                    }
                    tableModel.fireTableDataChanged();
                }
            }
        });

        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = table.getSelectedRow();
                int column = table.getSelectedColumn();
                if (row != -1 && column != -1) {
                    int id =  Integer.parseInt(table.getValueAt(row, 0).toString());
                    if (admin.getInventory().getProducts().get(id).isDeleted()) {
                        deleteButton.setText("Επαναφορά");
                    } else {
                        deleteButton.setText("Διαγραφή");
                    }
                }
            }
        });

        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                super.windowClosing(e);
                int option = JOptionPane.showOptionDialog(null, "Είσαι σίγουρος;", "Έξοδος από τη συνεδρία", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE,null, new String[]{"Ναι", "Όχι"}, "Όχι");
                if (option == JOptionPane.YES_OPTION) {
                    dispose();
                    admin.logout();
                    signInFrame.setVisible(true);
                }
            }
        });

        setVisible(true);
    }

    class SpinnerEditor extends AbstractCellEditor implements TableCellEditor {
        private final JSpinner spinner;
        Admin admin;

        public SpinnerEditor(Admin admin) {
            spinner = new JSpinner();

            this.admin=admin;

            JComponent editor = spinner.getEditor();
            if (editor instanceof JSpinner.DefaultEditor) {
                ((JSpinner.DefaultEditor) editor).getTextField().addActionListener(e -> stopCellEditing());
            }
        }

        @Override
        public Object getCellEditorValue() {
            try {
                spinner.commitEdit();
            } catch (Exception e) {
                Toolkit.getDefaultToolkit().beep();
            }
            return spinner.getValue();
        }

        @Override
        public Component getTableCellEditorComponent(JTable table, Object value, boolean isSelected, int row, int column) {
            if (value instanceof Number) {
                spinner.setValue(value);
                SpinnerNumberModel model;
                if(admin.getInventory().getProducts().get(rowOrder.get(row)).getSubcategory().getIsKg()) {
                    double current=(double) admin.getInventory().getStock().get(rowOrder.get(row));
                    current /= 1000.0;
                    model = new SpinnerNumberModel(current, 0, Inventory.MAX_GRAMS / 1000.0, 0.1);
                }
                else {
                    int current= admin.getInventory().getStock().get(rowOrder.get(row));
                    current /= 1000;
                    model = new SpinnerNumberModel(current, 0, Inventory.MAX_ITEMS, 1);
                }
                spinner.setModel(model);
            } else {
                spinner.setValue(0.0);
            }
            return spinner;
        }

        @Override
        public boolean isCellEditable(EventObject e) {
            return true;
        }
    }
}