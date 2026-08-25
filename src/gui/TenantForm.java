package gui;

import dao.TenantDAO;
import model.Tenant;
import util.UIUtil;
import util.ValidationUtil;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

public class TenantForm extends JPanel {
    private TenantDAO tenantDAO = new TenantDAO();

    private JTextField txtId;
    private JTextField txtName;
    private JTextField txtPhone;
    private JTextField txtEmail;
    private JTextField txtAddress;
    private JTextField txtIdentification;
    private JTextField txtSearch;

    private JTable tableTenants;
    private DefaultTableModel tableModel;

    private Runnable onDataChangedCallback;

    public TenantForm(Runnable onDataChangedCallback) {
        this.onDataChangedCallback = onDataChangedCallback;
        setLayout(new BorderLayout(15, 15));
        setBackground(UIUtil.BG_LIGHT);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        initComponents();
        loadTenantsToTable();
    }

    private void initComponents() {
        // Form Panel (Left Card)
        JPanel formCard = UIUtil.createCardPanel();
        formCard.setLayout(new BorderLayout(10, 10));
        formCard.setPreferredSize(new Dimension(380, 0));

        JLabel lblFormTitle = new JLabel("Tenant Information");
        lblFormTitle.setFont(UIUtil.FONT_TITLE);
        lblFormTitle.setForeground(UIUtil.PRIMARY);
        lblFormTitle.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        formCard.add(lblFormTitle, BorderLayout.NORTH);

        JPanel fieldsPanel = new JPanel(new GridBagLayout());
        fieldsPanel.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.weightx = 1.0;

        int row = 0;

        // Tenant ID
        gbc.gridx = 0; gbc.gridy = row++;
        fieldsPanel.add(new JLabel("Tenant ID:"), gbc);
        txtId = new JTextField();
        txtId.setEditable(false);
        txtId.setFont(UIUtil.FONT_BODY);
        gbc.gridy = row++;
        fieldsPanel.add(txtId, gbc);

        // Full Name
        gbc.gridy = row++;
        fieldsPanel.add(new JLabel("Full Name *"), gbc);
        txtName = new JTextField();
        txtName.setFont(UIUtil.FONT_BODY);
        gbc.gridy = row++;
        fieldsPanel.add(txtName, gbc);

        // Phone Number
        gbc.gridy = row++;
        fieldsPanel.add(new JLabel("Phone Number *"), gbc);
        txtPhone = new JTextField();
        txtPhone.setFont(UIUtil.FONT_BODY);
        gbc.gridy = row++;
        fieldsPanel.add(txtPhone, gbc);

        // Email
        gbc.gridy = row++;
        fieldsPanel.add(new JLabel("Email Address *"), gbc);
        txtEmail = new JTextField();
        txtEmail.setFont(UIUtil.FONT_BODY);
        gbc.gridy = row++;
        fieldsPanel.add(txtEmail, gbc);

        // Address
        gbc.gridy = row++;
        fieldsPanel.add(new JLabel("Address *"), gbc);
        txtAddress = new JTextField();
        txtAddress.setFont(UIUtil.FONT_BODY);
        gbc.gridy = row++;
        fieldsPanel.add(txtAddress, gbc);

        // Identification Number
        gbc.gridy = row++;
        fieldsPanel.add(new JLabel("National ID / ID Number *"), gbc);
        txtIdentification = new JTextField();
        txtIdentification.setFont(UIUtil.FONT_BODY);
        gbc.gridy = row++;
        fieldsPanel.add(txtIdentification, gbc);

        formCard.add(fieldsPanel, BorderLayout.CENTER);

        // Buttons Panel
        JPanel buttonsPanel = new JPanel(new GridLayout(2, 2, 8, 8));
        buttonsPanel.setOpaque(false);
        buttonsPanel.setBorder(BorderFactory.createEmptyBorder(15, 0, 0, 0));

        JButton btnAdd = UIUtil.createPrimaryButton("Add Tenant");
        JButton btnUpdate = UIUtil.createSuccessButton("Update");
        JButton btnDelete = UIUtil.createDangerButton("Delete");
        JButton btnClear = UIUtil.createSecondaryButton("Clear");

        btnAdd.addActionListener(e -> addTenant());
        btnUpdate.addActionListener(e -> updateTenant());
        btnDelete.addActionListener(e -> deleteTenant());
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

        // Search Panel
        JPanel searchPanel = new JPanel(new BorderLayout(10, 0));
        searchPanel.setOpaque(false);

        JLabel lblSearch = new JLabel("Search Tenants:");
        lblSearch.setFont(UIUtil.FONT_BOLD);
        txtSearch = new JTextField();
        txtSearch.setFont(UIUtil.FONT_BODY);

        JButton btnSearch = UIUtil.createPrimaryButton("Search");
        JButton btnRefresh = UIUtil.createSecondaryButton("Refresh");

        btnSearch.addActionListener(e -> searchTenants());
        btnRefresh.addActionListener(e -> {
            txtSearch.setText("");
            loadTenantsToTable();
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
        String[] columns = {"ID", "Full Name", "Phone", "Email", "Address", "ID / National ID"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tableTenants = new JTable(tableModel);
        UIUtil.styleTable(tableTenants);

        tableTenants.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                populateFormFromSelectedRow();
            }
        });

        JScrollPane scrollPane = new JScrollPane(tableTenants);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        tableCard.add(scrollPane, BorderLayout.CENTER);

        add(tableCard, BorderLayout.CENTER);
    }

    private void loadTenantsToTable() {
        tableModel.setRowCount(0);
        List<Tenant> tenants = tenantDAO.getAllTenants();
        for (Tenant t : tenants) {
            tableModel.addRow(new Object[]{
                    t.getTenantId(),
                    t.getFullName(),
                    t.getPhone(),
                    t.getEmail(),
                    t.getAddress(),
                    t.getIdentificationNumber()
            });
        }
    }

    private void searchTenants() {
        String query = txtSearch.getText().trim();
        if (query.isEmpty()) {
            loadTenantsToTable();
            return;
        }

        tableModel.setRowCount(0);
        List<Tenant> tenants = tenantDAO.searchTenants(query);
        for (Tenant t : tenants) {
            tableModel.addRow(new Object[]{
                    t.getTenantId(),
                    t.getFullName(),
                    t.getPhone(),
                    t.getEmail(),
                    t.getAddress(),
                    t.getIdentificationNumber()
            });
        }
    }

    private void addTenant() {
        String name = txtName.getText().trim();
        String phone = txtPhone.getText().trim();
        String email = txtEmail.getText().trim();
        String address = txtAddress.getText().trim();
        String idNum = txtIdentification.getText().trim();

        if (ValidationUtil.isEmpty(name)) {
            JOptionPane.showMessageDialog(this, "Full Name is required.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (ValidationUtil.isEmpty(phone) || !ValidationUtil.isValidPhone(phone)) {
            JOptionPane.showMessageDialog(this, "Valid phone number is required.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (ValidationUtil.isEmpty(email) || !ValidationUtil.isValidEmail(email)) {
            JOptionPane.showMessageDialog(this, "Valid email address is required (e.g. name@domain.com).", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (ValidationUtil.isEmpty(address)) {
            JOptionPane.showMessageDialog(this, "Address is required.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (ValidationUtil.isEmpty(idNum)) {
            JOptionPane.showMessageDialog(this, "National ID / Identification number is required.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Duplicate Identification Check
        if (tenantDAO.isIdentificationNumberExists(idNum, -1)) {
            JOptionPane.showMessageDialog(this, "A tenant with National ID '" + idNum + "' already exists.", "Duplicate ID Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Tenant tenant = new Tenant(name, phone, email, address, idNum);

        if (tenantDAO.addTenant(tenant)) {
            JOptionPane.showMessageDialog(this, "Tenant added successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            clearFields();
            loadTenantsToTable();
            if (onDataChangedCallback != null) onDataChangedCallback.run();
        } else {
            JOptionPane.showMessageDialog(this, "Unable to add tenant. Please check entered information.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateTenant() {
        String idStr = txtId.getText().trim();
        if (idStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please select a tenant from the table to update.", "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int id = Integer.parseInt(idStr);
        String name = txtName.getText().trim();
        String phone = txtPhone.getText().trim();
        String email = txtEmail.getText().trim();
        String address = txtAddress.getText().trim();
        String idNum = txtIdentification.getText().trim();

        if (ValidationUtil.isEmpty(name) || ValidationUtil.isEmpty(address) || ValidationUtil.isEmpty(idNum)) {
            JOptionPane.showMessageDialog(this, "Please fill in all required fields.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!ValidationUtil.isValidEmail(email)) {
            JOptionPane.showMessageDialog(this, "Valid email address is required.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!ValidationUtil.isValidPhone(phone)) {
            JOptionPane.showMessageDialog(this, "Valid phone number is required.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Check duplicate ID excluding current tenant
        if (tenantDAO.isIdentificationNumberExists(idNum, id)) {
            JOptionPane.showMessageDialog(this, "Another tenant with National ID '" + idNum + "' already exists.", "Duplicate ID Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Tenant tenant = new Tenant(id, name, phone, email, address, idNum);

        if (tenantDAO.updateTenant(tenant)) {
            JOptionPane.showMessageDialog(this, "Tenant updated successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            clearFields();
            loadTenantsToTable();
            if (onDataChangedCallback != null) onDataChangedCallback.run();
        } else {
            JOptionPane.showMessageDialog(this, "Unable to update tenant record.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteTenant() {
        String idStr = txtId.getText().trim();
        if (idStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please select a tenant from the table to delete.", "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete this tenant record?\nThis action cannot be undone.",
                "Confirm Deletion",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            int id = Integer.parseInt(idStr);
            if (tenantDAO.deleteTenant(id)) {
                JOptionPane.showMessageDialog(this, "Tenant deleted successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                clearFields();
                loadTenantsToTable();
                if (onDataChangedCallback != null) onDataChangedCallback.run();
            } else {
                JOptionPane.showMessageDialog(this, "Unable to delete tenant. Tenant might have active leases.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void populateFormFromSelectedRow() {
        int selectedRow = tableTenants.getSelectedRow();
        if (selectedRow >= 0) {
            txtId.setText(tableModel.getValueAt(selectedRow, 0).toString());
            txtName.setText(tableModel.getValueAt(selectedRow, 1).toString());
            txtPhone.setText(tableModel.getValueAt(selectedRow, 2).toString());
            txtEmail.setText(tableModel.getValueAt(selectedRow, 3).toString());
            txtAddress.setText(tableModel.getValueAt(selectedRow, 4).toString());
            txtIdentification.setText(tableModel.getValueAt(selectedRow, 5).toString());
        }
    }

    public void clearFields() {
        txtId.setText("");
        txtName.setText("");
        txtPhone.setText("");
        txtEmail.setText("");
        txtAddress.setText("");
        txtIdentification.setText("");
        tableTenants.clearSelection();
    }

    public void refreshData() {
        loadTenantsToTable();
    }
}
