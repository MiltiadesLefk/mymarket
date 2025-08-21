package gui;

import api.Product;
import api.persons.Customer;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.TitledBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.EventObject;

public class CartDialog extends JDialog {
    public CartDialog(JFrame master, Customer customer, int historyOrderIndex) {
        super(master, "Cart", true);

        JPanel topPanel = new JPanel(new GridLayout(0, 2, 20, 10));
        Border thickBorder = BorderFactory.createLineBorder(Color.BLACK, 1);
        TitledBorder titledBorder = BorderFactory.createTitledBorder(thickBorder, "Cart");
        topPanel.setBorder(titledBorder);
        topPanel.add(new JLabel("Search for product:"));
        JTextField searchTextField = new JTextField(30);
        topPanel.add(searchTextField);

        JLabel totalCostLabel;
        if (historyOrderIndex == -1)
            totalCostLabel = new JLabel("Total cost: " + customer.getCart().getTotalCost() / 100.0 + "€");
        else
            totalCostLabel = new JLabel("Total cost: " + customer.getHistory().get(historyOrderIndex).getTotalCost() / 100.0 + "€");
        topPanel.add(totalCostLabel);

        JLabel dateLabel = new JLabel();
        if (historyOrderIndex == -1) {
            if (customer.getCart().getDate() != null)
                dateLabel.setText("Last date edited: " + customer.getCart().getDate().toString());
            else
                dateLabel.setText("Last date edited: " + "Not Edited Yet");
        } else
            dateLabel.setText("Date ordered: " + customer.getHistory().get(historyOrderIndex).getDate());
        topPanel.add(dateLabel);

        add(topPanel, BorderLayout.PAGE_START);


        AbstractTableModel tableModel = new AbstractTableModel() {
            final String[] columnNames = {"ID", "Title", "Description", "Price", "Quantity", "Total Cost"};

            @Override
            public String getColumnName(int col) {
                return columnNames[col];
            }

            @Override
            public int getRowCount() {
                if (historyOrderIndex == -1)
                    return customer.getCart().getOrder().size();
                return customer.getHistory().get(historyOrderIndex).getOrder().size();
            }

            @Override
            public int getColumnCount() {
                return columnNames.length;
            }

            @Override
            public Class<?> getColumnClass(int columnIndex) {
                if (columnIndex == 0) return Integer.class;
                if (columnIndex == 3 || columnIndex == 4 || columnIndex == 5) return Double.class;
                return String.class;
            }

            @Override
            public Object getValueAt(int rowIndex, int columnIndex) {
                double quantity;
                Product product;
                if (historyOrderIndex == -1) {
                    product = customer.getCart().getOrder().get(rowIndex).getProduct();
                    quantity = customer.getCart().getOrder().get(rowIndex).getQuantity();
                } else {
                    product = customer.getHistory().get(historyOrderIndex).getOrder().get(rowIndex).getProduct();
                    quantity = customer.getHistory().get(historyOrderIndex).getOrder().get(rowIndex).getQuantity();
                }
                switch (columnIndex) {
                    case 0: return product.getId();
                    case 1: return product.getTitle();
                    case 2: return product.getDescription();
                    case 3: return product.getPrice() / 100.0;
                    case 4:
                        if (product.getSubcategory().getIsKg())
                            return quantity / 100.0;
                        return quantity / 100;
                    case 5:
                        if(historyOrderIndex==-1)
                            return customer.getCart().getPairOfOrder(product.getId()).getCost() / 100.0;
                        else
                            return customer.getHistory().get(historyOrderIndex).getPairOfOrder(product.getId()).getCost() / 100.0;
                    default: return null;
                }
            }

            @Override
            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return columnIndex == 4;
            }

            @Override
            public void setValueAt(Object value, int rowIndex, int columnIndex) {
                String errorMessage = null;

                int oldQuantity = customer.getCart().getOrder().get(rowIndex).getQuantity();

                double quantityAsDouble=(Double.parseDouble(value.toString())*100);
                int quantityAsInt=(int) quantityAsDouble;

                boolean productChanged = false;
                try {
                    if (oldQuantity!=quantityAsInt) {
                        customer.addToCart(customer.getCart().getOrder().get(rowIndex).getProduct().getId(), Integer.toString(quantityAsInt));
                        productChanged = true;
                    }
                } catch (Exception exception) {
                    errorMessage = exception.getMessage();
                }

                if (errorMessage != null) {
                    JOptionPane.showMessageDialog(null, errorMessage, "Σφάλμα", JOptionPane.WARNING_MESSAGE);
                } else if (productChanged) {
                    totalCostLabel.setText("Total cost:" + customer.getCart().getTotalCost() / 100.0 + "€");
                    dateLabel.setText("Last date edited: " + customer.getCart().getDate().toString());
                    JOptionPane.showMessageDialog(null, "Η ποσότητα επεξεργάστηκε", "Προσθήκη", JOptionPane.INFORMATION_MESSAGE);
                }
            }
        };

        JButton removeButton = null;
        JButton orderButton = null;
        if (historyOrderIndex == -1) {
            JPanel bottomPanel = new JPanel();
            removeButton = new JButton("Αφαίρεση από καλάθι");
            bottomPanel.add(removeButton);

            orderButton = new JButton("Παραγγελία καλαθιού");
            bottomPanel.add(orderButton);

            add(bottomPanel, BorderLayout.PAGE_END);
        }


        JTable table = new JTable(tableModel);
        table.setFillsViewportHeight(true);
        table.setAutoCreateRowSorter(true);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);


        TableColumn quantityColumn = table.getColumnModel().getColumn(4);
        quantityColumn.setCellEditor(new SpinnerEditor(customer));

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

                setHorizontalAlignment(SwingConstants.RIGHT);
                return c;
            }
        };
        for (int i = 0; i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(customRenderer);
        }


        int viewRow = table.getSelectedRow();
        if (viewRow != -1) { // Ensure a row is selected
            int modelRow = table.convertRowIndexToModel(viewRow); // Translate view row to model row
            Object value = tableModel.getValueAt(modelRow, 0); // Access data in the model
            System.out.println("Selected ID: " + value);
        }

        add(new JScrollPane(table), BorderLayout.CENTER);

        if(historyOrderIndex==-1) {
            removeButton.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    int viewRow = table.getSelectedRow();
                    if (viewRow != -1) {
                        int modelRow = table.convertRowIndexToModel(viewRow);
                        customer.removeFromCart(modelRow);
                        totalCostLabel.setText("Total cost:" + customer.getCart().getTotalCost() / 100.0 + "€");
                        dateLabel.setText("Last date edited: " + customer.getCart().getDate().toString());
                        quantityColumn.setCellEditor(null);
                        tableModel.fireTableDataChanged();
                    } else {
                        String errorMessage = "Επίλεξε προϊόν";
                        JOptionPane.showMessageDialog(null, errorMessage, "Σφάλμα", JOptionPane.WARNING_MESSAGE);
                    }
                }
            });

            orderButton.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    String errorMessage=null;
                    try {
                        customer.submitOrder();
                    }catch (Exception exception) {
                        errorMessage = exception.getMessage();
                    }

                    if (errorMessage != null) {
                        JOptionPane.showMessageDialog(null, errorMessage, "Σφάλμα", JOptionPane.WARNING_MESSAGE);
                    }
                    else {
                        JOptionPane.showMessageDialog(null, "Η παραγγελία έγινε επιτυχώς", "Παραγγελία", JOptionPane.INFORMATION_MESSAGE);
                        dispose();
                        tableModel.fireTableDataChanged();
                    }
                }
            });
        }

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

        pack();
        setLocation(master.getLocation().x + 50, master.getLocation().y + 50);
        setResizable(true);
        setVisible(true);
    }

    class SpinnerEditor extends AbstractCellEditor implements TableCellEditor {
        private final JSpinner spinner;
        Customer customer;

        public SpinnerEditor(Customer customer) {
            spinner = new JSpinner();
            this.customer=customer;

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
                if(customer.getCart().getOrder().get(row).getProduct().getSubcategory().getIsKg())
                    model = new SpinnerNumberModel( customer.getCart().getOrder().get(row).getQuantity() / 100.0, 0.1, 10000.0, 0.1);
                else
                    model = new SpinnerNumberModel(customer.getCart().getOrder().get(row).getQuantity() / 100, 1, 10000, 1);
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
