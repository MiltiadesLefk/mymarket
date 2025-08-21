package gui;

import api.Order;
import api.Product;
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
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/**
 * @author George Lefkopoulos
 */
public class HistoryDialog extends JDialog {
    public HistoryDialog(JFrame master, Customer customer) {
        super(master, "History", true);

        JPanel topPanel = new JPanel(new GridLayout(0, 2, 20, 10));
        Border thickBorder = BorderFactory.createLineBorder(Color.BLACK, 1);
        TitledBorder titledBorder = BorderFactory.createTitledBorder(thickBorder, "History");
        topPanel.setBorder(titledBorder);

        add(topPanel, BorderLayout.PAGE_START);

        AbstractTableModel tableModel = new AbstractTableModel() {
            final String[] columnNames = {"Order ID", "Total Cost", "Date"};

            @Override
            public String getColumnName(int col) {
                return columnNames[col];
            }

            @Override
            public int getRowCount() {return customer.getHistory().size();}

            @Override
            public int getColumnCount() {
                return columnNames.length;
            }

            @Override
            public Class<?> getColumnClass(int columnIndex) {
                if (columnIndex == 0) return Integer.class;
                if (columnIndex == 1) return Double.class;
                return String.class;
            }

            @Override
            public Object getValueAt(int rowIndex, int columnIndex) {
                Order order = customer.getHistory().get(rowIndex);
                switch (columnIndex) {
                    case 0: return order.getId();
                    case 1: return order.getTotalCost() / 100.0;
                    case 2: return order.getDate().toString();
                    default: return null;
                }
            }
        };

        JPanel bottomPanel = new JPanel();

        JButton watchButton = new JButton("Εμφάνιση Παραγγελίας");
        bottomPanel.add(watchButton);

        add(bottomPanel, BorderLayout.PAGE_END);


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

        watchButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int viewRow = table.getSelectedRow();
                if (viewRow != -1) {
                    int modelRow = table.convertRowIndexToModel(viewRow);
                    new CartDialog(master, customer, modelRow);
                    tableModel.fireTableDataChanged();
                }
                else {
                    String errorMessage="Επέλεξε παραγγελία";
                    JOptionPane.showMessageDialog(null, errorMessage, "Σφάλμα", JOptionPane.WARNING_MESSAGE);
                }
            }
        });

        TableRowSorter<TableModel> sorter = new TableRowSorter<TableModel>(((AbstractTableModel) table.getModel()));


        pack();
        setLocation(master.getLocation().x + 50, master.getLocation().y + 50);
        setResizable(true);
        setVisible(true);
    }
}
