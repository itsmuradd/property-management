package gui;

import dao.PaymentDAO;
import dao.PropertyDAO;
import util.UIUtil;

import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.util.Map;

public class MainDashboard extends JFrame {
    private PropertyDAO propertyDAO = new PropertyDAO();
    private PaymentDAO paymentDAO = new PaymentDAO();

    private CardLayout cardLayout;
    private JPanel mainContentPanel;

    // Module forms
    private JPanel dashboardOverviewPanel;
    private PropertyForm propertyForm;
    private TenantForm tenantForm;
    private LeaseForm leaseForm;
    private PaymentForm paymentForm;

    // Dynamic stats labels
    private JLabel lblTotalPropertiesVal;
    private JLabel lblAvailableVal;
    private JLabel lblRentedVal;
    private JLabel lblTotalTenantsVal;
    private JLabel lblActiveLeasesVal;
    private JLabel lblTotalRevenueVal;

    // Sidebar navigation buttons
    private JButton btnNavDashboard;
    private JButton btnNavProperties;
    private JButton btnNavTenants;
    private JButton btnNavLeases;
    private JButton btnNavPayments;

    public MainDashboard() {
        setTitle("Property Management System | Java Swing + MySQL");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1280, 800);
        setMinimumSize(new Dimension(1024, 700));
        setLocationRelativeTo(null);

        initComponents();
        refreshDashboardStats();
    }

    private void initComponents() {
        JPanel rootPanel = new JPanel(new BorderLayout());
        rootPanel.setBackground(UIUtil.BG_LIGHT);

        // 1. Top Header Banner
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(UIUtil.PRIMARY);
        headerPanel.setBorder(new EmptyBorder(16, 24, 16, 24));

        JLabel lblTitle = new JLabel("PROPERTY MANAGEMENT SYSTEM");
        lblTitle.setFont(UIUtil.FONT_HEADER);
        lblTitle.setForeground(Color.WHITE);

        JLabel lblSubtitle = new JLabel("Manage properties, tenants, leases and rent payments seamlessly");
        lblSubtitle.setFont(UIUtil.FONT_SUBTITLE);
        lblSubtitle.setForeground(new Color(203, 213, 225));

        JPanel headerTextPanel = new JPanel(new GridLayout(2, 1, 0, 4));
        headerTextPanel.setOpaque(false);
        headerTextPanel.add(lblTitle);
        headerTextPanel.add(lblSubtitle);

        headerPanel.add(headerTextPanel, BorderLayout.WEST);

        JLabel lblBadge = new JLabel("MySQL Connected ");
        lblBadge.setFont(UIUtil.FONT_BOLD);
        lblBadge.setForeground(UIUtil.SUCCESS);
        headerPanel.add(lblBadge, BorderLayout.EAST);

        rootPanel.add(headerPanel, BorderLayout.NORTH);

        // 2. Left Sidebar Navigation
        JPanel sidebarPanel = new JPanel();
        sidebarPanel.setLayout(new BoxLayout(sidebarPanel, BoxLayout.Y_AXIS));
        sidebarPanel.setBackground(UIUtil.PRIMARY);
        sidebarPanel.setPreferredSize(new Dimension(230, 0));
        sidebarPanel.setBorder(new EmptyBorder(15, 10, 15, 10));

        btnNavDashboard = createNavButton("Dashboard");
        btnNavProperties = createNavButton("Properties");
        btnNavTenants = createNavButton("Tenants");
        btnNavLeases = createNavButton("Leases");
        btnNavPayments = createNavButton("Payments");

        JButton btnExit = createNavButton("Exit System");
        btnExit.setForeground(new Color(248, 113, 113));

        btnNavDashboard.addActionListener(e -> showCard("DASHBOARD"));
        btnNavProperties.addActionListener(e -> showCard("PROPERTIES"));
        btnNavTenants.addActionListener(e -> showCard("TENANTS"));
        btnNavLeases.addActionListener(e -> showCard("LEASES"));
        btnNavPayments.addActionListener(e -> showCard("PAYMENTS"));
        btnExit.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to exit?", "Exit System", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                System.exit(0);
            }
        });

        sidebarPanel.add(btnNavDashboard);
        sidebarPanel.add(Box.createRigidArea(new Dimension(0, 8)));
        sidebarPanel.add(btnNavProperties);
        sidebarPanel.add(Box.createRigidArea(new Dimension(0, 8)));
        sidebarPanel.add(btnNavTenants);
        sidebarPanel.add(Box.createRigidArea(new Dimension(0, 8)));
        sidebarPanel.add(btnNavLeases);
        sidebarPanel.add(Box.createRigidArea(new Dimension(0, 8)));
        sidebarPanel.add(btnNavPayments);
        sidebarPanel.add(Box.createVerticalGlue());
        sidebarPanel.add(btnExit);

        rootPanel.add(sidebarPanel, BorderLayout.WEST);

        // 3. Center Content (CardLayout)
        cardLayout = new CardLayout();
        mainContentPanel = new JPanel(cardLayout);
        mainContentPanel.setOpaque(false);

        Runnable dataChangeCallback = () -> {
            refreshDashboardStats();
            if (propertyForm != null) propertyForm.refreshData();
            if (tenantForm != null) tenantForm.refreshData();
            if (leaseForm != null) leaseForm.refreshData();
            if (paymentForm != null) paymentForm.refreshData();
        };

        // Build forms
        dashboardOverviewPanel = createDashboardOverviewPanel();
        propertyForm = new PropertyForm(dataChangeCallback);
        tenantForm = new TenantForm(dataChangeCallback);
        leaseForm = new LeaseForm(dataChangeCallback);
        paymentForm = new PaymentForm(dataChangeCallback);

        mainContentPanel.add(dashboardOverviewPanel, "DASHBOARD");
        mainContentPanel.add(propertyForm, "PROPERTIES");
        mainContentPanel.add(tenantForm, "TENANTS");
        mainContentPanel.add(leaseForm, "LEASES");
        mainContentPanel.add(paymentForm, "PAYMENTS");

        rootPanel.add(mainContentPanel, BorderLayout.CENTER);

        setContentPane(rootPanel);
        setNavActive(btnNavDashboard);
    }

    private JButton createNavButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 15));
        btn.setForeground(new Color(226, 232, 240));
        btn.setBackground(UIUtil.PRIMARY);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setMaximumSize(new Dimension(210, 45));
        btn.setPreferredSize(new Dimension(210, 45));
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setBorder(new EmptyBorder(10, 20, 10, 20));
        return btn;
    }

    private void setNavActive(JButton activeBtn) {
        JButton[] navBtns = {btnNavDashboard, btnNavProperties, btnNavTenants, btnNavLeases, btnNavPayments};
        for (JButton b : navBtns) {
            b.setBackground(UIUtil.PRIMARY);
            b.setForeground(new Color(226, 232, 240));
        }
        activeBtn.setBackground(UIUtil.ACCENT);
        activeBtn.setForeground(Color.WHITE);
    }

    private void showCard(String cardName) {
        cardLayout.show(mainContentPanel, cardName);
        switch (cardName) {
            case "DASHBOARD":
                setNavActive(btnNavDashboard);
                refreshDashboardStats();
                break;
            case "PROPERTIES":
                setNavActive(btnNavProperties);
                propertyForm.refreshData();
                break;
            case "TENANTS":
                setNavActive(btnNavTenants);
                tenantForm.refreshData();
                break;
            case "LEASES":
                setNavActive(btnNavLeases);
                leaseForm.refreshData();
                break;
            case "PAYMENTS":
                setNavActive(btnNavPayments);
                paymentForm.refreshData();
                break;
        }
    }

    private JPanel createDashboardOverviewPanel() {
        JPanel panel = new JPanel(new BorderLayout(20, 20));
        panel.setBackground(UIUtil.BG_LIGHT);
        panel.setBorder(new EmptyBorder(25, 25, 25, 25));

        // Welcome Header
        JLabel lblHeader = new JLabel("System Overview & Live Metrics");
        lblHeader.setFont(UIUtil.FONT_HEADER);
        lblHeader.setForeground(UIUtil.PRIMARY);
        panel.add(lblHeader, BorderLayout.NORTH);

        // Dashboard Stats Grid (Requirement 10)
        JPanel grid = new JPanel(new GridLayout(2, 3, 20, 20));
        grid.setOpaque(false);

        lblTotalPropertiesVal = new JLabel("0", SwingConstants.CENTER);
        lblAvailableVal = new JLabel("0", SwingConstants.CENTER);
        lblRentedVal = new JLabel("0", SwingConstants.CENTER);
        lblTotalTenantsVal = new JLabel("0", SwingConstants.CENTER);
        lblActiveLeasesVal = new JLabel("0", SwingConstants.CENTER);
        lblTotalRevenueVal = new JLabel("$0.00", SwingConstants.CENTER);

        grid.add(createMetricCard("Total Properties", lblTotalPropertiesVal, new Color(59, 130, 246)));
        grid.add(createMetricCard("Available Properties", lblAvailableVal, new Color(16, 185, 129)));
        grid.add(createMetricCard("Rented Properties", lblRentedVal, new Color(245, 158, 11)));
        grid.add(createMetricCard("Registered Tenants", lblTotalTenantsVal, new Color(139, 92, 246)));
        grid.add(createMetricCard("Active Leases", lblActiveLeasesVal, new Color(236, 72, 153)));
        grid.add(createMetricCard("Total Revenue Collected", lblTotalRevenueVal, new Color(16, 185, 129)));

        panel.add(grid, BorderLayout.CENTER);

        // Footer Info Banner
        JPanel footerCard = UIUtil.createCardPanel();
        footerCard.setLayout(new BorderLayout());
        JLabel lblFooter = new JLabel("<html><b>Property Management System v1.0</b> | University Java GUI & MySQL Course Project | Real-Time JDBC Sync Active</html>");
        lblFooter.setFont(UIUtil.FONT_BODY);
        lblFooter.setForeground(UIUtil.TEXT_MUTED);
        footerCard.add(lblFooter, BorderLayout.CENTER);

        panel.add(footerCard, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createMetricCard(String title, JLabel valueLabel, Color accentColor) {
        JPanel card = new JPanel(new BorderLayout(10, 10));
        card.setBackground(UIUtil.CARD_BG);
        card.setBorder(new CompoundBorder(
                new LineBorder(UIUtil.BORDER_COLOR, 1, true),
                new EmptyBorder(20, 20, 20, 20)
        ));

        // Top Color Stripe
        JPanel stripe = new JPanel();
        stripe.setBackground(accentColor);
        stripe.setPreferredSize(new Dimension(0, 4));
        card.add(stripe, BorderLayout.NORTH);

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(UIUtil.FONT_BOLD);
        lblTitle.setForeground(UIUtil.TEXT_MUTED);

        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 32));
        valueLabel.setForeground(UIUtil.TEXT_DARK);

        JPanel centerPanel = new JPanel(new GridLayout(2, 1, 0, 5));
        centerPanel.setOpaque(false);
        centerPanel.add(lblTitle);
        centerPanel.add(valueLabel);

        card.add(centerPanel, BorderLayout.CENTER);
        return card;
    }

    public void refreshDashboardStats() {
        Map<String, Integer> stats = propertyDAO.getDashboardStats();
        double totalRev = paymentDAO.getTotalPaymentsSum();

        lblTotalPropertiesVal.setText(String.valueOf(stats.getOrDefault("total_properties", 0)));
        lblAvailableVal.setText(String.valueOf(stats.getOrDefault("available_properties", 0)));
        lblRentedVal.setText(String.valueOf(stats.getOrDefault("rented_properties", 0)));
        lblTotalTenantsVal.setText(String.valueOf(stats.getOrDefault("total_tenants", 0)));
        lblActiveLeasesVal.setText(String.valueOf(stats.getOrDefault("active_leases", 0)));
        lblTotalRevenueVal.setText(String.format("$%.2f", totalRev));
    }
}
