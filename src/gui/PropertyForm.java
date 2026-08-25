package gui;

import dao.PropertyDAO;
import enums.PropertyStatus;
import enums.PropertyType;
import model.Property;
import util.UIUtil;
import util.ValidationUtil;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

public class PropertyForm extends JPanel {
    private PropertyDAO propertyDAO = new PropertyDAO();

    private JTextField txtId;
    private JTextField txtName;
    private JTextField txtAddress;
    private JComboBox<PropertyType> comboType;
    private JTextField txtRent;
    private JTextField txtOwner;
    private JTextField txtSearch;

    // Radio buttons for Property Status (Requirement 6)
    private JRadioButton rbAvailable;
    private JRadioButton rbRented;
    private JRadioButton rbMaintenance;
    private ButtonGroup statusGroup;

    private JTable tableProperties;
    private DefaultTableModel tableModel;

    private Runnable onDataChangedCallback;

    public PropertyForm(Runnable onDataChangedCallback) {
        this.onDataChangedCallback = onDataChangedCallback;
        setLayout(new BorderLayout(15, 15));
        setBackground(UIUtil.BG_LIGHT);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        initComponents();
        loadPropertiesToTable();
    }

    private void initComponents() {
        // Form Panel (Left Card)
        JPanel formCard = UIUtil.createCardPanel();
        formCard.setLayout(new BorderLayout(10, 10));
        formCard.setPreferredSize(new Dimension(380, 0));

        JLabel lblFormTitle = new JLabel("Property Details");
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

        // ID Field
        gbc.gridx = 0; gbc.gridy = row++;
        fieldsPanel.add(new JLabel("Property ID:"), gbc);
        txtId = new JTextField();
        txtId.setEditable(false);
        txtId.setFont(UIUtil.FONT_BODY);
        gbc.gridy = row++;
        fieldsPanel.add(txtId, gbc);

        // Name Field
        gbc.gridy = row++;
        fieldsPanel.add(new JLabel("Property Name *"), gbc);
        txtName = new JTextField();
        txtName.setFont(UIUtil.FONT_BODY);
        gbc.gridy = row++;
        fieldsPanel.add(txtName, gbc);

        // Address Field
        gbc.gridy = row++;
        fieldsPanel.add(new JLabel("Address *"), gbc);
        txtAddress = new JTextField();
        txtAddress.setFont(UIUtil.FONT_BODY);
        gbc.gridy = row++;
        fieldsPanel.add(txtAddress, gbc);

        // Property Type Field
        gbc.gridy = row++;
        fieldsPanel.add(new JLabel("Property Type *"), gbc);
        comboType = new JComboBox<>(PropertyType.values());
        comboType.setFont(UIUtil.FONT_BODY);
        gbc.gridy = row++;
        fieldsPanel.add(comboType, gbc);

        // Monthly Rent Field
        gbc.gridy = row++;
        fieldsPanel.add(new JLabel("Monthly Rent ($) *"), gbc);
        txtRent = new JTextField();
        txtRent.setFont(UIUtil.FONT_BODY);
        gbc.gridy = row++;
        fieldsPanel.add(txtRent, gbc);

        // Owner Name Field
        gbc.gridy = row++;
        fieldsPanel.add(new JLabel("Owner Name *"), gbc);
        txtOwner = new JTextField();
        txtOwner.setFont(UIUtil.FONT_BODY);
        gbc.gridy = row++;
        fieldsPanel.add(txtOwner, gbc);

        // Status Radio Buttons (Requirement 6)
        gbc.gridy = row++;
        fieldsPanel.add(new JLabel("Property Status *"), gbc);

        JPanel radioPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        radioPanel.setOpaque(false);
        rbAvailable = new JRadioButton("Available");
        rbRented = new JRadioButton("Rented");
        rbMaintenance = new JRadioButton("Maintenance");

        rbAvailable.setFont(UIUtil.FONT_BODY);
        rbRented.setFont(UIUtil.FONT_BODY);
        rbMaintenance.setFont(UIUtil.FONT_BODY);

        rbAvailable.setSelected(true);

        statusGroup = new ButtonGroup();
        statusGroup.add(rbAvailable);
        statusGroup.add(rbRented);
        statusGroup.add(rbMaintenance);

        radioPanel.add(rbAvailable);
        radioPanel.add(rbRented);
        radioPanel.add(rbMaintenance);

        gbc.gridy = row++;
        fieldsPanel.add(radioPanel, gbc);

        formCard.add(fieldsPanel, BorderLayout.CENTER);

        // Buttons Panel
        JPanel buttonsPanel = new JPanel(new GridLayout(2, 2, 8, 8));
        buttonsPanel.setOpaque(false);
        buttonsPanel.setBorder(BorderFactory.createEmptyBorder(15, 0, 0, 0));

        JButton btnAdd = UIUtil.createPrimaryButton("Add Property");
        JButton btnUpdate = UIUtil.createSuccessButton("Update");
        JButton btnDelete = UIUtil.createDangerButton("Delete");
        JButton btnClear = UIUtil.createSecondaryButton("Clear");

        btnAdd.addActionListener(e -> addProperty());
        btnUpdate.addActionListener(e -> updateProperty());
        btnDelete.addActionListener(e -> deleteProperty());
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

        // Top Search Header
        JPanel searchPanel = new JPanel(new BorderLayout(10, 0));
        searchPanel.setOpaque(false);

        JLabel lblSearch = new JLabel("Search Properties:");
        lblSearch.setFont(UIUtil.FONT_BOLD);
        txtSearch = new JTextField();
        txtSearch.setFont(UIUtil.FONT_BODY);

        JButton btnSearch = UIUtil.createPrimaryButton("Search");
        JButton btnRefresh = UIUtil.createSecondaryButton("Refresh");

        btnSearch.addActionListener(e -> searchProperties());
        btnRefresh.addActionListener(e -> {
            txtSearch.setText("");
            loadPropertiesToTable();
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
        String[] columns = {"ID", "Name", "Address", "Type", "Rent ($)", "Status", "Owner"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Non-editable requirement
            }
        };

        tableProperties = new JTable(tableModel);
        UIUtil.styleTable(tableProperties);

        tableProperties.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                populateFormFromSelectedRow();
            }
        });

        JScrollPane scrollPane = new JScrollPane(tableProperties);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        tableCard.add(scrollPane, BorderLayout.CENTER);

        add(tableCard, BorderLayout.CENTER);
    }

    private PropertyStatus getSelectedStatus() {
        if (rbRented.isSelected()) return PropertyStatus.RENTED;
        if (rbMaintenance.isSelected()) return PropertyStatus.MAINTENANCE;
        return PropertyStatus.AVAILABLE;
    }

    private void setSelectedStatus(PropertyStatus status) {
        if (status == PropertyStatus.RENTED) rbRented.setSelected(true);
        else if (status == PropertyStatus.MAINTENANCE) rbMaintenance.setSelected(true);
        else rbAvailable.setSelected(true);
    }

    private void loadPropertiesToTable() {
        tableModel.setRowCount(0);
        List<Property> properties = propertyDAO.getAllProperties();
        for (Property p : properties) {
            tableModel.addRow(new Object[]{
                    p.getPropertyId(),
                    p.getPropertyName(),
                    p.getAddress(),
                    p.getPropertyType(),
                    String.format("%.2f", p.getMonthlyRent()),
                    p.getStatus(),
                    p.getOwnerName()
            });
        }
    }

    private void searchProperties() {
        String query = txtSearch.getText().trim();
        if (query.isEmpty()) {
            loadPropertiesToTable();
            return;
        }

        tableModel.setRowCount(0);
        List<Property> properties = propertyDAO.searchProperties(query);
        for (Property p : properties) {
            tableModel.addRow(new Object[]{
                    p.getPropertyId(),
                    p.getPropertyName(),
                    p.getAddress(),
                    p.getPropertyType(),
                    String.format("%.2f", p.getMonthlyRent()),
                    p.getStatus(),
                    p.getOwnerName()
            });
        }
    }

    private void addProperty() {
        String name = txtName.getText().trim();
        String address = txtAddress.getText().trim();
        PropertyType type = (PropertyType) comboType.getSelectedItem();
        String rentStr = txtRent.getText().trim();
        String owner = txtOwner.getText().trim();
        PropertyStatus status = getSelectedStatus();

        if (ValidationUtil.isEmpty(name)) {
            JOptionPane.showMessageDialog(this, "Property name is required.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (ValidationUtil.isEmpty(address)) {
            JOptionPane.showMessageDialog(this, "Property address is required.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!ValidationUtil.isPositiveDouble(rentStr)) {
            JOptionPane.showMessageDialog(this, "Monthly rent must be a positive number greater than 0.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (ValidationUtil.isEmpty(owner)) {
            JOptionPane.showMessageDialog(this, "Owner name is required.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        double rent = Double.parseDouble(rentStr);
        Property property = new Property(name, address, type, rent, status, owner);

        if (propertyDAO.addProperty(property)) {
            JOptionPane.showMessageDialog(this, "Property added successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            clearFields();
            loadPropertiesToTable();
            if (onDataChangedCallback != null) onDataChangedCallback.run();
        } else {
            JOptionPane.showMessageDialog(this, "Unable to save property record. Please check the entered data.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateProperty() {
        String idStr = txtId.getText().trim();
        if (idStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please select a property from the table to update.", "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int id = Integer.parseInt(idStr);
        String name = txtName.getText().trim();
        String address = txtAddress.getText().trim();
        PropertyType type = (PropertyType) comboType.getSelectedItem();
        String rentStr = txtRent.getText().trim();
        String owner = txtOwner.getText().trim();
        PropertyStatus status = getSelectedStatus();

        if (ValidationUtil.isEmpty(name) || ValidationUtil.isEmpty(address) || ValidationUtil.isEmpty(owner)) {
            JOptionPane.showMessageDialog(this, "Please fill in all required fields.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!ValidationUtil.isPositiveDouble(rentStr)) {
            JOptionPane.showMessageDialog(this, "Monthly rent must be a positive number.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Property property = new Property(id, name, address, type, Double.parseDouble(rentStr), status, owner);

        if (propertyDAO.updateProperty(property)) {
            JOptionPane.showMessageDialog(this, "Property updated successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            clearFields();
            loadPropertiesToTable();
            if (onDataChangedCallback != null) onDataChangedCallback.run();
        } else {
            JOptionPane.showMessageDialog(this, "Unable to update property. Please try again.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteProperty() {
        String idStr = txtId.getText().trim();
        if (idStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please select a property from the table to delete.", "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete this property record?\nThis action cannot be undone.",
                "Confirm Deletion",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            int id = Integer.parseInt(idStr);
            if (propertyDAO.deleteProperty(id)) {
                JOptionPane.showMessageDialog(this, "Property deleted successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                clearFields();
                loadPropertiesToTable();
                if (onDataChangedCallback != null) onDataChangedCallback.run();
            } else {
                JOptionPane.showMessageDialog(this, "Unable to delete property. It may be linked to active leases.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void populateFormFromSelectedRow() {
        int selectedRow = tableProperties.getSelectedRow();
        if (selectedRow >= 0) {
            txtId.setText(tableModel.getValueAt(selectedRow, 0).toString());
            txtName.setText(tableModel.getValueAt(selectedRow, 1).toString());
            txtAddress.setText(tableModel.getValueAt(selectedRow, 2).toString());

            Object typeObj = tableModel.getValueAt(selectedRow, 3);
            if (typeObj instanceof PropertyType) {
                comboType.setSelectedItem(typeObj);
            }

            txtRent.setText(tableModel.getValueAt(selectedRow, 4).toString());

            Object statusObj = tableModel.getValueAt(selectedRow, 5);
            if (statusObj instanceof PropertyStatus) {
                setSelectedStatus((PropertyStatus) statusObj);
            }

            txtOwner.setText(tableModel.getValueAt(selectedRow, 6).toString());
        }
    }

    public void clearFields() {
        txtId.setText("");
        txtName.setText("");
        txtAddress.setText("");
        comboType.setSelectedIndex(0);
        txtRent.setText("");
        txtOwner.setText("");
        rbAvailable.setSelected(true);
        tableProperties.clearSelection();
    }

    public void refreshData() {
        loadPropertiesToTable();
    }
}
