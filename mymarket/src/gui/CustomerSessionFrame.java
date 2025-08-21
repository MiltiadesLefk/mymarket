package gui;

import api.Category;
import api.Product;
import api.Subcategory;
import api.persons.Customer;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.TitledBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.TableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.awt.event.*;
import java.util.*;

public class CustomerSessionFrame extends JFrame {

    private ArrayList<Integer> rowOrder;
    //    private ArrayList<Integer> storedRowOrder;
    private boolean handleActionEventFlag;
    public CustomerSessionFrame(SignInFrame signInFrame, Customer customer) {
        super("MyMarket");
        final HashMap<Integer, Product> products = customer.getInventory().getProducts();
        final HashSet<Category> categories = customer.getInventory().getCategories();

        rowOrder = new ArrayList<>();
//        storedRowOrder = new ArrayList<>();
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
        TitledBorder titledBorder = BorderFactory.createTitledBorder(thickBorder, customer.getUsername());
        topPanel.setBorder(titledBorder);
        topPanel.add(new JLabel("Filter by Category:"));
        topPanel.add(categoryComboBox);
        topPanel.add(new JLabel("Filter by Subcategory:"));
        topPanel.add(subcategoryComboBox);
        topPanel.add(new JLabel("Search for product:"));
        JTextField searchTextField = new JTextField(30);
        topPanel.add(searchTextField);
        add(topPanel, BorderLayout.PAGE_START);

        AbstractTableModel tableModel = new AbstractTableModel() {
            final String[] columnNames = {"ID", "Title", "Description", "Price"};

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
                if (columnIndex == 0) return Integer.class;
                if (columnIndex == 3) return Double.class;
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
                    default: return null;
                }
            }
        };

        JTable table = new JTable(tableModel);
        table.setFillsViewportHeight(true);
        table.setAutoCreateRowSorter(true);

        DefaultTableCellRenderer customRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);

                if (isSelected) {
                    c.setBackground(new Color(173, 216, 230));
                }
                else {
                    c.setBackground(Color.WHITE);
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
                checkBox.setBackground(Color.WHITE);
                return checkBox;
            }
        };

        for (int i = 0; i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(customRenderer);
        }

        int[] widths = new int[]{30, 200, 300, 60};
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
                        if (!product.isDeleted()) {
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
                    if (product.getSubcategory().getSubcategoryName().equals(filter)) {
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

        JPanel bottomPanel = new JPanel();
        JButton addButton = new JButton("Προσθήκη στο καλάθι");
        bottomPanel.add(addButton);

        JButton cartButton = new JButton();
        cartButton.setText("Προβολή καλαθιού");
        bottomPanel.add(cartButton);
        JButton historyButton = new JButton();
        historyButton.setText("Προβολή ιστορικού παραγγελιών");
        historyButton.setPreferredSize(new Dimension(230, 25));
        bottomPanel.add(historyButton);

        add(bottomPanel, BorderLayout.PAGE_END);

        CustomerSessionFrame self = this;

        addButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int viewRow = table.getSelectedRow();
                if (viewRow != -1) {
                    int id = rowOrder.get(table.convertRowIndexToModel(viewRow));
                    Product product = products.get(id);
                    new EditCartDialog(self, customer, product);
                    tableModel.fireTableDataChanged();
                    new CustomerSessionFrame(signInFrame, customer);
                    dispose();
                }
                else {
                    String errorMessage="Επίλεξε προϊόν";
                    JOptionPane.showMessageDialog(null, errorMessage, "Σφάλμα", JOptionPane.WARNING_MESSAGE);
                }
            }
        });

        cartButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new CartDialog(self, customer, -1);
            }
        });

        historyButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new HistoryDialog(self, customer);
            }
        });

        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = table.getSelectedRow();
                int column = table.getSelectedColumn();
                if (row != -1 && column != -1) {
                    int id =  Integer.parseInt(table.getValueAt(row, 0).toString());
                    if (customer.getCart().getPairOfOrder(id)==null) { //if product already exists in cart
                        addButton.setText("Προσθήκη στο καλάθι");
                    } else {
                        addButton.setText("Επεξεργασία από το καλάθι");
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
                    customer.logout();
                    signInFrame.setVisible(true);
                }
            }
        });

        pack();
        Toolkit t = Toolkit.getDefaultToolkit();
        setLocation((t.getScreenSize().width - getWidth()) / 2, (t.getScreenSize().height - getHeight()) / 2);
        setResizable(true);
        setVisible(true);
    }
}