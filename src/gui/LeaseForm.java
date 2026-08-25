package gui;

import com.toedter.calendar.JDateChooser;
import dao.LeaseDAO;
import dao.PropertyDAO;
import dao.TenantDAO;
import enums.LeaseStatus;
import model.Lease;
import model.Property;
import model.Tenant;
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

public class LeaseForm extends JPanel {
    private LeaseDAO leaseDAO = new LeaseDAO();
    private PropertyDAO propertyDAO = new PropertyDAO();
    private TenantDAO tenantDAO = new TenantDAO();

    private JTextField txtId;
    private JComboBox<PropertyItem> comboProperty;
    private JComboBox<TenantItem> comboTenant;

    // Visual Date Pickers (Requirement 5 & 16)
    private JDateChooser dateStartChooser;
    private JDateChooser dateEndChooser;

    private JTextField txtRent;
    private JTextField txtDeposit;
    private JComboBox<LeaseStatus> comboStatus;
    private JTextField txtSearch;

    private JTable tableLeases;
    private DefaultTableModel tableModel;

    private Runnable onDataChangedCallback;

    // Helper item classes for ComboBox key-value mapping
    public static class PropertyItem {
        private Property property;
        public PropertyItem(Property property) { this.property = property; }
        public Property getProperty() { return property; }
        @Override
        public String toString() {
            return property.getPropertyName() + " (ID: " + property.getPropertyId() + " - $" + property.getMonthlyRent() + ")";
        }
    }

    public static class TenantItem {
        private Tenant tenant;
        public TenantItem(Tenant tenant) { this.tenant = tenant; }
        public Tenant getTenant() { return tenant; }
        @Override
        public String toString() {
            return tenant.getFullName() + " (ID: " + tenant.getTenantId() + ")";
        }
    }

    public LeaseForm(Runnable onDataChangedCallback) {
        this.onDataChangedCallback = onDataChangedCallback;
        setLayout(new BorderLayout(15, 15));
        setBackground(UIUtil.BG_LIGHT);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        initComponents();
        loadPropertiesAndTenantsToCombos();
        loadLeasesToTable();
    }

    private void initComponents() {
        // Form Panel (Left Card)
        JPanel formCard = UIUtil.createCardPanel();
        formCard.setLayout(new BorderLayout(10, 10));
        formCard.setPreferredSize(new Dimension(380, 0));

        JLabel lblFormTitle = new JLabel("Lease Agreement");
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

        // Lease ID
        gbc.gridx = 0; gbc.gridy = row++;
        fieldsPanel.add(new JLabel("Lease ID:"), gbc);
        txtId = new JTextField();
        txtId.setEditable(false);
        txtId.setFont(UIUtil.FONT_BODY);
        gbc.gridy = row++;
        fieldsPanel.add(txtId, gbc);

        // Select Property ComboBox
        gbc.gridy = row++;
        fieldsPanel.add(new JLabel("Property *"), gbc);
        comboProperty = new JComboBox<>();
        comboProperty.setFont(UIUtil.FONT_BODY);
        comboProperty.addActionListener(e -> {
            PropertyItem selected = (PropertyItem) comboProperty.getSelectedItem();
            if (selected != null) {
                txtRent.setText(String.valueOf(selected.getProperty().getMonthlyRent()));
            }
        });
        gbc.gridy = row++;
        fieldsPanel.add(comboProperty, gbc);

        // Select Tenant ComboBox
        gbc.gridy = row++;
        fieldsPanel.add(new JLabel("Tenant *"), gbc);
        comboTenant = new JComboBox<>();
        comboTenant.setFont(UIUtil.FONT_BODY);
        gbc.gridy = row++;
        fieldsPanel.add(comboTenant, gbc);

        // Lease Start Date (Date Picker)
        gbc.gridy = row++;
        fieldsPanel.add(new JLabel("Start Date (Date Picker) *"), gbc);
        dateStartChooser = new JDateChooser();
        dateStartChooser.setDateFormatString("yyyy-MM-dd");
        dateStartChooser.setFont(UIUtil.FONT_BODY);
        dateStartChooser.setDate(new Date());
        gbc.gridy = row++;
        fieldsPanel.add(dateStartChooser, gbc);

        // Lease End Date (Date Picker)
        gbc.gridy = row++;
        fieldsPanel.add(new JLabel("End Date (Date Picker) *"), gbc);
        dateEndChooser = new JDateChooser();
        dateEndChooser.setDateFormatString("yyyy-MM-dd");
        dateEndChooser.setFont(UIUtil.FONT_BODY);
        // Default 1 year from now
        dateEndChooser.setDate(DateUtil.toUtilDate(LocalDate.now().plusYears(1)));
        gbc.gridy = row++;
        fieldsPanel.add(dateEndChooser, gbc);

        // Monthly Rent
        gbc.gridy = row++;
        fieldsPanel.add(new JLabel("Monthly Rent ($) *"), gbc);
        txtRent = new JTextField();
        txtRent.setFont(UIUtil.FONT_BODY);
        gbc.gridy = row++;
        fieldsPanel.add(txtRent, gbc);

        // Security Deposit
        gbc.gridy = row++;
        fieldsPanel.add(new JLabel("Security Deposit ($) *"), gbc);
        txtDeposit = new JTextField();
        txtDeposit.setFont(UIUtil.FONT_BODY);
        gbc.gridy = row++;
        fieldsPanel.add(txtDeposit, gbc);

        // Lease Status
        gbc.gridy = row++;
        fieldsPanel.add(new JLabel("Lease Status *"), gbc);
        comboStatus = new JComboBox<>(LeaseStatus.values());
        comboStatus.setFont(UIUtil.FONT_BODY);
        gbc.gridy = row++;
        fieldsPanel.add(comboStatus, gbc);

        formCard.add(fieldsPanel, BorderLayout.CENTER);

        // Buttons Panel
        JPanel buttonsPanel = new JPanel(new GridLayout(2, 2, 8, 8));
        buttonsPanel.setOpaque(false);
        buttonsPanel.setBorder(BorderFactory.createEmptyBorder(15, 0, 0, 0));

        JButton btnAdd = UIUtil.createPrimaryButton("Add Lease");
        JButton btnUpdate = UIUtil.createSuccessButton("Update");
        JButton btnDelete = UIUtil.createDangerButton("Delete");
        JButton btnClear = UIUtil.createSecondaryButton("Clear");

        btnAdd.addActionListener(e -> addLease());
        btnUpdate.addActionListener(e -> updateLease());
        btnDelete.addActionListener(e -> deleteLease());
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

        JLabel lblSearch = new JLabel("Search Leases:");
        lblSearch.setFont(UIUtil.FONT_BOLD);
        txtSearch = new JTextField();
        txtSearch.setFont(UIUtil.FONT_BODY);

        JButton btnSearch = UIUtil.createPrimaryButton("Search");
        JButton btnRefresh = UIUtil.createSecondaryButton("Refresh");

        btnSearch.addActionListener(e -> searchLeases());
        btnRefresh.addActionListener(e -> {
            txtSearch.setText("");
            loadLeasesToTable();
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
        String[] columns = {"ID", "Property", "Tenant", "Start Date", "End Date", "Rent ($)", "Deposit ($)", "Status"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tableLeases = new JTable(tableModel);
        UIUtil.styleTable(tableLeases);

        tableLeases.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                populateFormFromSelectedRow();
            }
        });

        JScrollPane scrollPane = new JScrollPane(tableLeases);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        tableCard.add(scrollPane, BorderLayout.CENTER);

        add(tableCard, BorderLayout.CENTER);
    }

    public void loadPropertiesAndTenantsToCombos() {
        comboProperty.removeAllItems();
        comboTenant.removeAllItems();

        List<Property> properties = propertyDAO.getAllProperties();
        for (Property p : properties) {
            comboProperty.addItem(new PropertyItem(p));
        }

        List<Tenant> tenants = tenantDAO.getAllTenants();
        for (Tenant t : tenants) {
            comboTenant.addItem(new TenantItem(t));
        }
    }

    private void loadLeasesToTable() {
        tableModel.setRowCount(0);
        List<Lease> leases = leaseDAO.getAllLeases();
        for (Lease l : leases) {
            tableModel.addRow(new Object[]{
                    l.getLeaseId(),
                    l.getPropertyName(),
                    l.getTenantName(),
                    DateUtil.format(l.getStartDate()),
                    DateUtil.format(l.getEndDate()),
                    String.format("%.2f", l.getMonthlyRent()),
                    String.format("%.2f", l.getSecurityDeposit()),
                    l.getStatus()
            });
        }
    }

    private void searchLeases() {
        String query = txtSearch.getText().trim();
        if (query.isEmpty()) {
            loadLeasesToTable();
            return;
        }

        tableModel.setRowCount(0);
        List<Lease> leases = leaseDAO.searchLeases(query);
        for (Lease l : leases) {
            tableModel.addRow(new Object[]{
                    l.getLeaseId(),
                    l.getPropertyName(),
                    l.getTenantName(),
                    DateUtil.format(l.getStartDate()),
                    DateUtil.format(l.getEndDate()),
                    String.format("%.2f", l.getMonthlyRent()),
                    String.format("%.2f", l.getSecurityDeposit()),
                    l.getStatus()
            });
        }
    }

    private void addLease() {
        PropertyItem propItem = (PropertyItem) comboProperty.getSelectedItem();
        TenantItem tenantItem = (TenantItem) comboTenant.getSelectedItem();
        Date startDateUtil = dateStartChooser.getDate();
        Date endDateUtil = dateEndChooser.getDate();
        String rentStr = txtRent.getText().trim();
        String depositStr = txtDeposit.getText().trim();
        LeaseStatus status = (LeaseStatus) comboStatus.getSelectedItem();

        if (propItem == null) {
            JOptionPane.showMessageDialog(this, "Please select a property.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (tenantItem == null) {
            JOptionPane.showMessageDialog(this, "Please select a tenant.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (startDateUtil == null || endDateUtil == null) {
            JOptionPane.showMessageDialog(this, "Both start date and end date are required.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        LocalDate startDate = DateUtil.toLocalDate(startDateUtil);
        LocalDate endDate = DateUtil.toLocalDate(endDateUtil);

        if (!ValidationUtil.isValidDateRange(startDate, endDate)) {
            JOptionPane.showMessageDialog(this, "End Date must be after Start Date.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!ValidationUtil.isPositiveDouble(rentStr)) {
            JOptionPane.showMessageDialog(this, "Monthly rent must be greater than 0.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!ValidationUtil.isNonNegativeDouble(depositStr)) {
            JOptionPane.showMessageDialog(this, "Security deposit cannot be negative.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        double rent = Double.parseDouble(rentStr);
        double deposit = Double.parseDouble(depositStr);

        Lease lease = new Lease(propItem.getProperty().getPropertyId(), tenantItem.getTenant().getTenantId(),
                startDate, endDate, rent, deposit, status);

        if (leaseDAO.addLease(lease)) {
            JOptionPane.showMessageDialog(this, "Lease agreement added successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            clearFields();
            loadLeasesToTable();
            if (onDataChangedCallback != null) onDataChangedCallback.run();
        } else {
            JOptionPane.showMessageDialog(this, "Unable to save lease agreement.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateLease() {
        String idStr = txtId.getText().trim();
        if (idStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please select a lease from the table to update.", "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int id = Integer.parseInt(idStr);
        PropertyItem propItem = (PropertyItem) comboProperty.getSelectedItem();
        TenantItem tenantItem = (TenantItem) comboTenant.getSelectedItem();
        Date startDateUtil = dateStartChooser.getDate();
        Date endDateUtil = dateEndChooser.getDate();
        String rentStr = txtRent.getText().trim();
        String depositStr = txtDeposit.getText().trim();
        LeaseStatus status = (LeaseStatus) comboStatus.getSelectedItem();

        if (propItem == null || tenantItem == null || startDateUtil == null || endDateUtil == null) {
            JOptionPane.showMessageDialog(this, "Please fill in all required fields.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        LocalDate startDate = DateUtil.toLocalDate(startDateUtil);
        LocalDate endDate = DateUtil.toLocalDate(endDateUtil);

        if (!ValidationUtil.isValidDateRange(startDate, endDate)) {
            JOptionPane.showMessageDialog(this, "End Date must be after Start Date.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!ValidationUtil.isPositiveDouble(rentStr) || !ValidationUtil.isNonNegativeDouble(depositStr)) {
            JOptionPane.showMessageDialog(this, "Invalid rent or security deposit amounts.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Lease lease = new Lease(id, propItem.getProperty().getPropertyId(), tenantItem.getTenant().getTenantId(),
                propItem.getProperty().getPropertyName(), tenantItem.getTenant().getFullName(),
                startDate, endDate, Double.parseDouble(rentStr), Double.parseDouble(depositStr), status);

        if (leaseDAO.updateLease(lease)) {
            JOptionPane.showMessageDialog(this, "Lease updated successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            clearFields();
            loadLeasesToTable();
            if (onDataChangedCallback != null) onDataChangedCallback.run();
        } else {
            JOptionPane.showMessageDialog(this, "Unable to update lease.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteLease() {
        String idStr = txtId.getText().trim();
        if (idStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please select a lease from the table to delete.", "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete this lease record?\nThis action cannot be undone.",
                "Confirm Deletion",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            int id = Integer.parseInt(idStr);
            if (leaseDAO.deleteLease(id)) {
                JOptionPane.showMessageDialog(this, "Lease deleted successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                clearFields();
                loadLeasesToTable();
                if (onDataChangedCallback != null) onDataChangedCallback.run();
            } else {
                JOptionPane.showMessageDialog(this, "Unable to delete lease record.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void populateFormFromSelectedRow() {
        int selectedRow = tableLeases.getSelectedRow();
        if (selectedRow >= 0) {
            int leaseId = (int) tableModel.getValueAt(selectedRow, 0);
            Lease lease = leaseDAO.getLeaseById(leaseId);
            if (lease != null) {
                txtId.setText(String.valueOf(lease.getLeaseId()));

                // Select property in combo
                for (int i = 0; i < comboProperty.getItemCount(); i++) {
                    if (comboProperty.getItemAt(i).getProperty().getPropertyId() == lease.getPropertyId()) {
                        comboProperty.setSelectedIndex(i);
                        break;
                    }
                }

                // Select tenant in combo
                for (int i = 0; i < comboTenant.getItemCount(); i++) {
                    if (comboTenant.getItemAt(i).getTenant().getTenantId() == lease.getTenantId()) {
                        comboTenant.setSelectedIndex(i);
                        break;
                    }
                }

                dateStartChooser.setDate(DateUtil.toUtilDate(lease.getStartDate()));
                dateEndChooser.setDate(DateUtil.toUtilDate(lease.getEndDate()));

                txtRent.setText(String.valueOf(lease.getMonthlyRent()));
                txtDeposit.setText(String.valueOf(lease.getSecurityDeposit()));
                comboStatus.setSelectedItem(lease.getStatus());
            }
        }
    }

    public void clearFields() {
        txtId.setText("");
        if (comboProperty.getItemCount() > 0) comboProperty.setSelectedIndex(0);
        if (comboTenant.getItemCount() > 0) comboTenant.setSelectedIndex(0);
        dateStartChooser.setDate(new Date());
        dateEndChooser.setDate(DateUtil.toUtilDate(LocalDate.now().plusYears(1)));
        txtRent.setText("");
        txtDeposit.setText("");
        comboStatus.setSelectedIndex(0);
        tableLeases.clearSelection();
    }

    public void refreshData() {
        loadPropertiesAndTenantsToCombos();
        loadLeasesToTable();
    }
}
