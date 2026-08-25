package dao;

import database.DatabaseConnection;
import enums.PaymentMethod;
import enums.PaymentStatus;
import model.Payment;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PaymentDAO {

    public boolean addPayment(Payment payment) {
        String sql = "INSERT INTO payments (lease_id, amount, payment_date, payment_method, status, description) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setInt(1, payment.getLeaseId());
            pstmt.setDouble(2, payment.getAmount());
            pstmt.setDate(3, java.sql.Date.valueOf(payment.getPaymentDate()));
            pstmt.setString(4, payment.getPaymentMethod().name());
            pstmt.setString(5, payment.getStatus().name());
            pstmt.setString(6, payment.getDescription());

            int affected = pstmt.executeUpdate();
            if (affected > 0) {
                try (ResultSet rs = pstmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        payment.setPaymentId(rs.getInt(1));
                    }
                }
                return true;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean updatePayment(Payment payment) {
        String sql = "UPDATE payments SET lease_id = ?, amount = ?, payment_date = ?, payment_method = ?, status = ?, description = ? WHERE payment_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, payment.getLeaseId());
            pstmt.setDouble(2, payment.getAmount());
            pstmt.setDate(3, java.sql.Date.valueOf(payment.getPaymentDate()));
            pstmt.setString(4, payment.getPaymentMethod().name());
            pstmt.setString(5, payment.getStatus().name());
            pstmt.setString(6, payment.getDescription());
            pstmt.setInt(7, payment.getPaymentId());

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean deletePayment(int paymentId) {
        String sql = "DELETE FROM payments WHERE payment_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, paymentId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public List<Payment> getAllPayments() {
        List<Payment> list = new ArrayList<>();
        String sql = "SELECT pay.*, CONCAT('Lease #', l.lease_id, ' - ', p.property_name, ' (', t.full_name, ')') as lease_info " +
                     "FROM payments pay " +
                     "JOIN leases l ON pay.lease_id = l.lease_id " +
                     "JOIN properties p ON l.property_id = p.property_id " +
                     "JOIN tenants t ON l.tenant_id = t.tenant_id " +
                     "ORDER BY pay.payment_id DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                list.add(mapResultSetToPayment(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<Payment> searchPayments(String query) {
        List<Payment> list = new ArrayList<>();
        String sql = "SELECT pay.*, CONCAT('Lease #', l.lease_id, ' - ', p.property_name, ' (', t.full_name, ')') as lease_info " +
                     "FROM payments pay " +
                     "JOIN leases l ON pay.lease_id = l.lease_id " +
                     "JOIN properties p ON l.property_id = p.property_id " +
                     "JOIN tenants t ON l.tenant_id = t.tenant_id " +
                     "WHERE p.property_name LIKE ? OR t.full_name LIKE ? OR pay.payment_method LIKE ? OR pay.status LIKE ? OR pay.description LIKE ? " +
                     "ORDER BY pay.payment_id DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            String pattern = "%" + query.trim() + "%";
            pstmt.setString(1, pattern);
            pstmt.setString(2, pattern);
            pstmt.setString(3, pattern);
            pstmt.setString(4, pattern);
            pstmt.setString(5, pattern);

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultSetToPayment(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public double getTotalPaymentsSum() {
        String sql = "SELECT SUM(amount) FROM payments WHERE status = 'PAID'";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            if (rs.next()) {
                return rs.getDouble(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0.0;
    }

    private Payment mapResultSetToPayment(ResultSet rs) throws SQLException {
        return new Payment(
                rs.getInt("payment_id"),
                rs.getInt("lease_id"),
                rs.getString("lease_info"),
                rs.getDouble("amount"),
                rs.getDate("payment_date").toLocalDate(),
                PaymentMethod.valueOf(rs.getString("payment_method")),
                PaymentStatus.valueOf(rs.getString("status")),
                rs.getString("description")
        );
    }
}
