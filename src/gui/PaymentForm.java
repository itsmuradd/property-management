package gui;

import com.toedter.calendar.JDateChooser;
import dao.LeaseDAO;
import dao.PaymentDAO;
import enums.PaymentMethod;
import enums.PaymentStatus;
import model.Lease;
import model.Payment;
import util.DateUtil;
import util.UIUtil;
import util.ValidationUtil;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.util.Date;
import java.util.List;

public class PaymentForm extends JPanel {
    private PaymentDAO paymentDAO = new PaymentDAO();
    private LeaseDAO leaseDAO = new LeaseDAO();

    private JTextField txtId;
    private JComboBox<LeaseItem> comboLease;
    private JTextField txtAmount;
    private JDateChooser datePaymentChooser; // Visual Date Picker
    private JComboBox<PaymentMethod> comboMethod;
    private JTextField txtDescription;
    private JTextField txtSearch;

    // Radio buttons for Payment Status
    private JRadioButton rbPaid;
    private JRadioButton rbPending;
    private ButtonGroup statusGroup;

    private JTable tablePayments;
    private DefaultTableModel tableModel;

    private Runnable onDataChangedCallback;

    public static class LeaseItem {
        private Lease lease;
        public LeaseItem(Lease lease) { this.lease = lease; }
        public Lease getLease() { return lease; }
        @Override
        public String toString() {
            return "Lease #" + lease.getLeaseId() + " - " + lease.getPropertyName() + " (" + lease.getTenantName() + ")";
        }
    }

    public PaymentForm(Runnable onDataChangedCallback) {
        this.onDataChangedCallback = onDataChangedCallback;
        setLayout(new BorderLayout(15, 15));
        setBackground(UIUtil.BG_LIGHT);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        initComponents();
        loadLeasesToCombo();
        loadPaymentsToTable();
    }

    private void initComponents() {
        // Form Panel (Left Card)
        JPanel formCard = UIUtil.createCardPanel();
        formCard.setLayout(new BorderLayout(10, 10));
        formCard.setPreferredSize(new Dimension(380, 0));

        JLabel lblFormTitle = new JLabel("Rent Payment Record");
        lblFormTitle.setFont(UIUtil.FONT_TITLE);
        lblFormTitle.setForeground(UIUtil.PRIMARY);
        lblFormTitle.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        formCard.add(lblFormTitle, BorderLayout.NORTH);

        JPanel fieldsPanel = new JPanel(new GridBagLayout());
        fieldsPanel.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.weightx = 1.0;

        int row = 0;

        // Payment ID
        gbc.gridx = 0; gbc.gridy = row++;
        fieldsPanel.add(new JLabel("Payment ID:"), gbc);
        txtId = new JTextField();
        txtId.setEditable(false);
        txtId.setFont(UIUtil.FONT_BODY);
        gbc.gridy = row++;
        fieldsPanel.add(txtId, gbc);

        // Select Lease ComboBox
        gbc.gridy = row++;
        fieldsPanel.add(new JLabel("Lease Agreement *"), gbc);
        comboLease = new JComboBox<>();
        comboLease.setFont(UIUtil.FONT_BODY);
        comboLease.addActionListener(e -> {
            LeaseItem item = (LeaseItem) comboLease.getSelectedItem();
            if (item != null) {
                txtAmount.setText(String.valueOf(item.getLease().getMonthlyRent()));
            }
        });
        gbc.gridy = row++;
        fieldsPanel.add(comboLease, gbc);

        // Payment Amount
        gbc.gridy = row++;
        fieldsPanel.add(new JLabel("Payment Amount ($) *"), gbc);
        txtAmount = new JTextField();
        txtAmount.setFont(UIUtil.FONT_BODY);
        gbc.gridy = row++;
        fieldsPanel.add(txtAmount, gbc);

        // Payment Date (Date Picker)
        gbc.gridy = row++;
        fieldsPanel.add(new JLabel("Payment Date (Date Picker) *"), gbc);
        datePaymentChooser = new JDateChooser();
        datePaymentChooser.setDateFormatString("yyyy-MM-dd");
        datePaymentChooser.setFont(UIUtil.FONT_BODY);
        datePaymentChooser.setDate(new Date());
        gbc.gridy = row++;
        fieldsPanel.add(datePaymentChooser, gbc);

        // Payment Method
        gbc.gridy = row++;
        fieldsPanel.add(new JLabel("Payment Method *"), gbc);
        comboMethod = new JComboBox<>(PaymentMethod.values());
        comboMethod.setFont(UIUtil.FONT_BODY);
        gbc.gridy = row++;
        fieldsPanel.add(comboMethod, gbc);

        // Payment Status (Radio Buttons)
        gbc.gridy = row++;
        fieldsPanel.add(new JLabel("Payment Status *"), gbc);

        JPanel radioPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 0));
        radioPanel.setOpaque(false);
        rbPaid = new JRadioButton("Paid");
        rbPending = new JRadioButton("Pending");

        rbPaid.setFont(UIUtil.FONT_BODY);
        rbPending.setFont(UIUtil.FONT_BODY);
        rbPaid.setSelected(true);

        statusGroup = new ButtonGroup();
        statusGroup.add(rbPaid);
        statusGroup.add(rbPending);

        radioPanel.add(rbPaid);
        radioPanel.add(rbPending);

        gbc.gridy = row++;
        fieldsPanel.add(radioPanel, gbc);

        // Description
        gbc.gridy = row++;
        fieldsPanel.add(new JLabel("Description / Notes"), gbc);
        txtDescription = new JTextField();
        txtDescription.setFont(UIUtil.FONT_BODY);
        gbc.gridy = row++;
        fieldsPanel.add(txtDescription, gbc);

        formCard.add(fieldsPanel, BorderLayout.CENTER);

        // Buttons Panel
        JPanel buttonsPanel = new JPanel(new GridLayout(2, 2, 8, 8));
        buttonsPanel.setOpaque(false);
        buttonsPanel.setBorder(BorderFactory.createEmptyBorder(15, 0, 0, 0));

        JButton btnAdd = UIUtil.createPrimaryButton("Record Payment");
        JButton btnUpdate = UIUtil.createSuccessButton("Update");
        JButton btnDelete = UIUtil.createDangerButton("Delete");
        JButton btnClear = UIUtil.createSecondaryButton("Clear");

        btnAdd.addActionListener(e -> addPayment());
        btnUpdate.addActionListener(e -> updatePayment());
        btnDelete.addActionListener(e -> deletePayment());
        btnClear.addActionListener(e -> clearFields());

        buttonsPanel.add(btnAdd);
        buttonsPanel.add(btnUpdate);
        buttonsPanel.add(btnDelete);
        buttonsPanel.add(btnClear);

        formCard.add(buttonsPanel, BorderLayout.SOUTH);
        add(formCard, BorderLayout.WEST);

        // Table Panel (Right Card)
        JPanel tableCard = UIUtil.createCardPanel();
        tableCard.setLayout(new BorderLayout(10, 10));

        // Search Header
        JPanel searchPanel = new JPanel(new BorderLayout(10, 0));
        searchPanel.setOpaque(false);

        JLabel lblSearch = new JLabel("Search Payments:");
        lblSearch.setFont(UIUtil.FONT_BOLD);
        txtSearch = new JTextField();
        txtSearch.setFont(UIUtil.FONT_BODY);

        JButton btnSearch = UIUtil.createPrimaryButton("Search");
        JButton btnRefresh = UIUtil.createSecondaryButton("Refresh");

        btnSearch.addActionListener(e -> searchPayments());
        btnRefresh.addActionListener(e -> {
            txtSearch.setText("");
            loadPaymentsToTable();
        });

        JPanel searchBtnBox = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 0));
        searchBtnBox.setOpaque(false);
        searchBtnBox.add(btnSearch);
        searchBtnBox.add(btnRefresh);

        searchPanel.add(lblSearch, BorderLayout.WEST);
        searchPanel.add(txtSearch, BorderLayout.CENTER);
        searchPanel.add(searchBtnBox, BorderLayout.EAST);

        tableCard.add(searchPanel, BorderLayout.NORTH);

        // JTable initialization
        String[] columns = {"ID", "Lease Details", "Amount ($)", "Payment Date", "Method", "Status", "Description"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tablePayments = new JTable(tableModel);
        UIUtil.styleTable(tablePayments);

        tablePayments.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                populateFormFromSelectedRow();
            }
        });

        JScrollPane scrollPane = new JScrollPane(tablePayments);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        tableCard.add(scrollPane, BorderLayout.CENTER);

        add(tableCard, BorderLayout.CENTER);
    }

    private PaymentStatus getSelectedStatus() {
        return rbPaid.isSelected() ? PaymentStatus.PAID : PaymentStatus.PENDING;
    }

    private void setSelectedStatus(PaymentStatus status) {
        if (status == PaymentStatus.PAID) rbPaid.setSelected(true);
        else rbPending.setSelected(true);
    }

    public void loadLeasesToCombo() {
        comboLease.removeAllItems();
        List<Lease> leases = leaseDAO.getAllLeases();
        for (Lease l : leases) {
            comboLease.addItem(new LeaseItem(l));
        }
    }

    private void loadPaymentsToTable() {
        tableModel.setRowCount(0);
        List<Payment> payments = paymentDAO.getAllPayments();
        for (Payment p : payments) {
            tableModel.addRow(new Object[]{
                    p.getPaymentId(),
                    p.getLeaseInfo(),
                    String.format("%.2f", p.getAmount()),
                    DateUtil.format(p.getPaymentDate()),
                    p.getPaymentMethod(),
                    p.getStatus(),
                    p.getDescription() != null ? p.getDescription() : ""
            });
        }
    }

    private void searchPayments() {
        String query = txtSearch.getText().trim();
        if (query.isEmpty()) {
            loadPaymentsToTable();
            return;
        }

        tableModel.setRowCount(0);
        List<Payment> payments = paymentDAO.searchPayments(query);
        for (Payment p : payments) {
            tableModel.addRow(new Object[]{
                    p.getPaymentId(),
                    p.getLeaseInfo(),
                    String.format("%.2f", p.getAmount()),
                    DateUtil.format(p.getPaymentDate()),
                    p.getPaymentMethod(),
                    p.getStatus(),
                    p.getDescription() != null ? p.getDescription() : ""
            });
        }
    }

    private void addPayment() {
        LeaseItem leaseItem = (LeaseItem) comboLease.getSelectedItem();
        String amountStr = txtAmount.getText().trim();
        Date paymentDateUtil = datePaymentChooser.getDate();
        PaymentMethod method = (PaymentMethod) comboMethod.getSelectedItem();
        PaymentStatus status = getSelectedStatus();
        String desc = txtDescription.getText().trim();

        if (leaseItem == null) {
            JOptionPane.showMessageDialog(this, "Please select an existing lease.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!ValidationUtil.isPositiveDouble(amountStr)) {
            JOptionPane.showMessageDialog(this, "Payment amount must be greater than 0.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (paymentDateUtil == null) {
            JOptionPane.showMessageDialog(this, "Payment date is required.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        double amount = Double.parseDouble(amountStr);
        LocalDate paymentDate = DateUtil.toLocalDate(paymentDateUtil);

        Payment payment = new Payment(leaseItem.getLease().getLeaseId(), amount, paymentDate, method, status, desc);

        if (paymentDAO.addPayment(payment)) {
            JOptionPane.showMessageDialog(this, "Payment recorded successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            clearFields();
            loadPaymentsToTable();
            if (onDataChangedCallback != null) onDataChangedCallback.run();
        } else {
            JOptionPane.showMessageDialog(this, "Unable to record payment.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updatePayment() {
        String idStr = txtId.getText().trim();
        if (idStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please select a payment from the table to update.", "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int id = Integer.parseInt(idStr);
        LeaseItem leaseItem = (LeaseItem) comboLease.getSelectedItem();
        String amountStr = txtAmount.getText().trim();
        Date paymentDateUtil = datePaymentChooser.getDate();
        PaymentMethod method = (PaymentMethod) comboMethod.getSelectedItem();
        PaymentStatus status = getSelectedStatus();
        String desc = txtDescription.getText().trim();

        if (leaseItem == null || paymentDateUtil == null || !ValidationUtil.isPositiveDouble(amountStr)) {
            JOptionPane.showMessageDialog(this, "Please check entered payment details.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        double amount = Double.parseDouble(amountStr);
        LocalDate paymentDate = DateUtil.toLocalDate(paymentDateUtil);

        Payment payment = new Payment(id, leaseItem.getLease().getLeaseId(), leaseItem.toString(), amount, paymentDate, method, status, desc);

        if (paymentDAO.updatePayment(payment)) {
            JOptionPane.showMessageDialog(this, "Payment record updated successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            clearFields();
            loadPaymentsToTable();
            if (onDataChangedCallback != null) onDataChangedCallback.run();
        } else {
            JOptionPane.showMessageDialog(this, "Unable to update payment record.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deletePayment() {
        String idStr = txtId.getText().trim();
        if (idStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please select a payment from the table to delete.", "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete this payment record?\nThis action cannot be undone.",
                "Confirm Deletion",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            int id = Integer.parseInt(idStr);
            if (paymentDAO.deletePayment(id)) {
                JOptionPane.showMessageDialog(this, "Payment record deleted successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                clearFields();
                loadPaymentsToTable();
                if (onDataChangedCallback != null) onDataChangedCallback.run();
            } else {
                JOptionPane.showMessageDialog(this, "Unable to delete payment record.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void populateFormFromSelectedRow() {
        int selectedRow = tablePayments.getSelectedRow();
        if (selectedRow >= 0) {
            int paymentId = (int) tableModel.getValueAt(selectedRow, 0);
            txtId.setText(String.valueOf(paymentId));
            txtAmount.setText(tableModel.getValueAt(selectedRow, 2).toString());

            String dateStr = tableModel.getValueAt(selectedRow, 3).toString();
            LocalDate ld = DateUtil.parse(dateStr);
            if (ld != null) {
                datePaymentChooser.setDate(DateUtil.toUtilDate(ld));
            }

            Object methodObj = tableModel.getValueAt(selectedRow, 4);
            if (methodObj instanceof PaymentMethod) {
                comboMethod.setSelectedItem(methodObj);
            }

            Object statusObj = tableModel.getValueAt(selectedRow, 5);
            if (statusObj instanceof PaymentStatus) {
                setSelectedStatus((PaymentStatus) statusObj);
            }

            Object descObj = tableModel.getValueAt(selectedRow, 6);
            txtDescription.setText(descObj != null ? descObj.toString() : "");
        }
    }

    public void clearFields() {
        txtId.setText("");
        if (comboLease.getItemCount() > 0) comboLease.setSelectedIndex(0);
        txtAmount.setText("");
        datePaymentChooser.setDate(new Date());
        comboMethod.setSelectedIndex(0);
        rbPaid.setSelected(true);
        txtDescription.setText("");
        tablePayments.clearSelection();
    }

    public void refreshData() {
        loadLeasesToCombo();
        loadPaymentsToTable();
    }
}
