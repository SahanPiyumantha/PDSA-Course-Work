package view;

import model.Prediction;
import model.Product;
import model.StockRequest;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionListener;
import java.util.List;

/**
 * VIEW: Swing window only. It never touches the Inventory model's logic.
 * It shows data it is given, exposes the user's input as text, and lets the
 * controller attach listeners to its buttons.
 */
public class MainView extends JFrame {

    // Products tab
    private final JTextField idField = new JTextField(8);
    private final JTextField nameField = new JTextField(14);
    private final JTextField priceField = new JTextField(8);
    private final JTextField qtyField = new JTextField(6);
    private final JTextField searchField = new JTextField(14);
    private final JButton addBtn = new JButton("Add Product");
    private final JButton updateBtn = new JButton("Update Stock");
    private final JButton deleteBtn = new JButton("Delete");
    private final JButton searchBtn = new JButton("Search");
    private final JButton showAllBtn = new JButton("Show All");
    private final DefaultTableModel productModel = table("ID", "Name", "Price (Rs.)", "Stock");
    private final JTable productTable = new JTable(productModel);

    // Requests & sales tab
    private final JTextField reqIdField = new JTextField(8);
    private final JTextField reqAmountField = new JTextField(6);
    private final JButton addReqBtn = new JButton("Add Request");
    private final JButton processReqBtn = new JButton("Process Next");
    private final DefaultTableModel pendingModel = table("Queue position", "Product ID", "Amount");
    private final JTextField saleIdField = new JTextField(8);
    private final JTextField saleUnitsField = new JTextField(6);
    private final JButton saleBtn = new JButton("Record Sale");

    // Low stock tab
    private final JTextField thresholdField = new JTextField("20", 6);
    private final JButton lowBtn = new JButton("Check Low Stock");
    private final DefaultTableModel lowModel = table("ID", "Name", "Stock");

    // Prediction tab
    private final JTextField leadField = new JTextField("7", 6);
    private final JTextField coverField = new JTextField("14", 6);
    private final JButton predictBtn = new JButton("Predict Restock");
    private final DefaultTableModel predModel =
            table("Priority", "Product", "Avg sales/day", "Stock lasts (days)", "Suggested order");

    private final JLabel statusLabel = new JLabel("Ready");

    public MainView() {
        super("Inventory & Stock Management System");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(820, 560);
        setLocationRelativeTo(null);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Products", buildProductsTab());
        tabs.addTab("Requests & Sales", buildRequestsTab());
        tabs.addTab("Low Stock Alert", buildLowStockTab());
        tabs.addTab("Restock Prediction", buildPredictionTab());

        statusLabel.setBorder(new EmptyBorder(4, 8, 4, 8));
        add(tabs, BorderLayout.CENTER);
        add(statusLabel, BorderLayout.SOUTH);

        // Clicking a row fills the form so Update / Delete are easy
        productTable.getSelectionModel().addListSelectionListener(e -> {
            int row = productTable.getSelectedRow();
            if (!e.getValueIsAdjusting() && row >= 0) {
                idField.setText(String.valueOf(productModel.getValueAt(row, 0)));
                nameField.setText(String.valueOf(productModel.getValueAt(row, 1)));
                priceField.setText(String.valueOf(productModel.getValueAt(row, 2)));
                qtyField.setText(String.valueOf(productModel.getValueAt(row, 3)));
            }
        });
    }

    // ------------------------------------------------------------ layout
    private JPanel buildProductsTab() {
        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT));
        form.add(new JLabel("ID")); form.add(idField);
        form.add(new JLabel("Name")); form.add(nameField);
        form.add(new JLabel("Price")); form.add(priceField);
        form.add(new JLabel("Stock")); form.add(qtyField);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttons.add(addBtn); buttons.add(updateBtn); buttons.add(deleteBtn);
        buttons.add(new JLabel("   Search ID / name:")); buttons.add(searchField);
        buttons.add(searchBtn); buttons.add(showAllBtn);

        JPanel top = new JPanel(new GridLayout(2, 1));
        top.add(form); top.add(buttons);

        JPanel p = new JPanel(new BorderLayout(6, 6));
        p.setBorder(new EmptyBorder(8, 8, 8, 8));
        p.add(top, BorderLayout.NORTH);
        p.add(new JScrollPane(productTable), BorderLayout.CENTER);
        return p;
    }

    private JPanel buildRequestsTab() {
        JPanel req = new JPanel(new FlowLayout(FlowLayout.LEFT));
        req.setBorder(BorderFactory.createTitledBorder("Stock requests (queue, first in first out)"));
        req.add(new JLabel("Product ID")); req.add(reqIdField);
        req.add(new JLabel("Amount")); req.add(reqAmountField);
        req.add(addReqBtn); req.add(processReqBtn);

        JPanel sale = new JPanel(new FlowLayout(FlowLayout.LEFT));
        sale.setBorder(BorderFactory.createTitledBorder("Record today's sale (feeds the prediction)"));
        sale.add(new JLabel("Product ID")); sale.add(saleIdField);
        sale.add(new JLabel("Units sold")); sale.add(saleUnitsField);
        sale.add(saleBtn);

        JPanel top = new JPanel(new GridLayout(2, 1));
        top.add(req); top.add(sale);

        JPanel p = new JPanel(new BorderLayout(6, 6));
        p.setBorder(new EmptyBorder(8, 8, 8, 8));
        p.add(top, BorderLayout.NORTH);
        p.add(new JScrollPane(new JTable(pendingModel)), BorderLayout.CENTER);
        return p;
    }

    private JPanel buildLowStockTab() {
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(new JLabel("Alert when stock is below")); top.add(thresholdField); top.add(lowBtn);
        JPanel p = new JPanel(new BorderLayout(6, 6));
        p.setBorder(new EmptyBorder(8, 8, 8, 8));
        p.add(top, BorderLayout.NORTH);
        p.add(new JScrollPane(new JTable(lowModel)), BorderLayout.CENTER);
        return p;
    }

    private JPanel buildPredictionTab() {
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(new JLabel("Supplier lead time (days)")); top.add(leadField);
        top.add(new JLabel("Days of stock to hold")); top.add(coverField);
        top.add(predictBtn);
        JPanel p = new JPanel(new BorderLayout(6, 6));
        p.setBorder(new EmptyBorder(8, 8, 8, 8));
        p.add(top, BorderLayout.NORTH);
        p.add(new JScrollPane(new JTable(predModel)), BorderLayout.CENTER);
        return p;
    }

    private static DefaultTableModel table(String... columns) {
        return new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
    }

    // ---------------------------------------------- input (read by controller)
    public String getIdInput() { return idField.getText(); }
    public String getNameInput() { return nameField.getText(); }
    public String getPriceInput() { return priceField.getText().trim(); }
    public String getQtyInput() { return qtyField.getText().trim(); }
    public String getSearchInput() { return searchField.getText(); }
    public String getRequestIdInput() { return reqIdField.getText(); }
    public String getRequestAmountInput() { return reqAmountField.getText().trim(); }
    public String getSaleIdInput() { return saleIdField.getText(); }
    public String getSaleUnitsInput() { return saleUnitsField.getText().trim(); }
    public String getThresholdInput() { return thresholdField.getText().trim(); }
    public String getLeadTimeInput() { return leadField.getText().trim(); }
    public String getCoverDaysInput() { return coverField.getText().trim(); }

    public void clearProductForm() {
        idField.setText(""); nameField.setText(""); priceField.setText(""); qtyField.setText("");
        productTable.clearSelection();
    }

    // -------------------------------------------- output (called by controller)
    public void showProducts(List<Product> products) {
        productModel.setRowCount(0);
        for (Product p : products)
            productModel.addRow(new Object[]{p.getId(), p.getName(), String.format("%.2f", p.getPrice()), p.getQuantity()});
    }

    public void showPendingRequests(List<StockRequest> requests) {
        pendingModel.setRowCount(0);
        int pos = 1;
        for (StockRequest r : requests)
            pendingModel.addRow(new Object[]{pos++, r.getProductId(), r.getAmount()});
    }

    public void showLowStock(List<Product> products) {
        lowModel.setRowCount(0);
        for (Product p : products)
            lowModel.addRow(new Object[]{p.getId(), p.getName(), p.getQuantity()});
    }

    public void showPredictions(List<Prediction> predictions) {
        predModel.setRowCount(0);
        int rank = 1;
        for (Prediction p : predictions)
            predModel.addRow(new Object[]{rank++, p.getProduct().getName(),
                    String.format("%.1f", p.getAvgDailySales()),
                    String.format("%.1f", p.getDaysLeft()), p.getSuggestedOrder()});
    }

    public void setStatus(String message) { statusLabel.setText(message); }

    public void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    // ------------------------------- listener hooks (controller attaches here)
    public void onAdd(ActionListener l) { addBtn.addActionListener(l); }
    public void onUpdate(ActionListener l) { updateBtn.addActionListener(l); }
    public void onDelete(ActionListener l) { deleteBtn.addActionListener(l); }
    public void onSearch(ActionListener l) { searchBtn.addActionListener(l); }
    public void onShowAll(ActionListener l) { showAllBtn.addActionListener(l); }
    public void onAddRequest(ActionListener l) { addReqBtn.addActionListener(l); }
    public void onProcessRequest(ActionListener l) { processReqBtn.addActionListener(l); }
    public void onRecordSale(ActionListener l) { saleBtn.addActionListener(l); }
    public void onLowStock(ActionListener l) { lowBtn.addActionListener(l); }
    public void onPredict(ActionListener l) { predictBtn.addActionListener(l); }
}
