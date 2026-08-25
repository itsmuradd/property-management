package dao;

import database.DatabaseConnection;
import enums.LeaseStatus;
import enums.PropertyStatus;
import model.Lease;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class LeaseDAO {
    private PropertyDAO propertyDAO = new PropertyDAO();

    public boolean addLease(Lease lease) {
        String sql = "INSERT INTO leases (property_id, tenant_id, start_date, end_date, monthly_rent, security_deposit, status) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setInt(1, lease.getPropertyId());
            pstmt.setInt(2, lease.getTenantId());
            pstmt.setDate(3, java.sql.Date.valueOf(lease.getStartDate()));
            pstmt.setDate(4, java.sql.Date.valueOf(lease.getEndDate()));
            pstmt.setDouble(5, lease.getMonthlyRent());
            pstmt.setDouble(6, lease.getSecurityDeposit());
            pstmt.setString(7, lease.getStatus().name());

            int affected = pstmt.executeUpdate();
            if (affected > 0) {
                try (ResultSet rs = pstmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        lease.setLeaseId(rs.getInt(1));
                    }
                }
                
                // Requirement 22: Update Property Status based on Lease Status
                if (lease.getStatus() == LeaseStatus.ACTIVE) {
                    propertyDAO.updatePropertyStatus(lease.getPropertyId(), PropertyStatus.RENTED);
                }
                return true;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean updateLease(Lease lease) {
        String sql = "UPDATE leases SET property_id = ?, tenant_id = ?, start_date = ?, end_date = ?, monthly_rent = ?, security_deposit = ?, status = ? WHERE lease_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, lease.getPropertyId());
            pstmt.setInt(2, lease.getTenantId());
            pstmt.setDate(3, java.sql.Date.valueOf(lease.getStartDate()));
            pstmt.setDate(4, java.sql.Date.valueOf(lease.getEndDate()));
            pstmt.setDouble(5, lease.getMonthlyRent());
            pstmt.setDouble(6, lease.getSecurityDeposit());
            pstmt.setString(7, lease.getStatus().name());
            pstmt.setInt(8, lease.getLeaseId());

            boolean updated = pstmt.executeUpdate() > 0;
            if (updated) {
                if (lease.getStatus() == LeaseStatus.ACTIVE) {
                    propertyDAO.updatePropertyStatus(lease.getPropertyId(), PropertyStatus.RENTED);
                } else if (lease.getStatus() == LeaseStatus.TERMINATED || lease.getStatus() == LeaseStatus.EXPIRED) {
                    propertyDAO.updatePropertyStatus(lease.getPropertyId(), PropertyStatus.AVAILABLE);
                }
            }
            return updated;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean deleteLease(int leaseId) {
        Lease lease = getLeaseById(leaseId);
        String sql = "DELETE FROM leases WHERE lease_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, leaseId);
            boolean deleted = pstmt.executeUpdate() > 0;
            if (deleted && lease != null) {
                // If deleted lease was active, set property back to AVAILABLE
                propertyDAO.updatePropertyStatus(lease.getPropertyId(), PropertyStatus.AVAILABLE);
            }
            return deleted;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public List<Lease> getAllLeases() {
        List<Lease> list = new ArrayList<>();
        String sql = "SELECT l.*, p.property_name, t.full_name as tenant_name " +
                     "FROM leases l " +
                     "JOIN properties p ON l.property_id = p.property_id " +
                     "JOIN tenants t ON l.tenant_id = t.tenant_id " +
                     "ORDER BY l.lease_id DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                list.add(mapResultSetToLease(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<Lease> searchLeases(String query) {
        List<Lease> list = new ArrayList<>();
        String sql = "SELECT l.*, p.property_name, t.full_name as tenant_name " +
                     "FROM leases l " +
                     "JOIN properties p ON l.property_id = p.property_id " +
                     "JOIN tenants t ON l.tenant_id = t.tenant_id " +
                     "WHERE p.property_name LIKE ? OR t.full_name LIKE ? OR l.status LIKE ? OR CAST(l.lease_id AS CHAR) LIKE ? " +
                     "ORDER BY l.lease_id DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            String pattern = "%" + query.trim() + "%";
            pstmt.setString(1, pattern);
            pstmt.setString(2, pattern);
            pstmt.setString(3, pattern);
            pstmt.setString(4, pattern);

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultSetToLease(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public Lease getLeaseById(int leaseId) {
        String sql = "SELECT l.*, p.property_name, t.full_name as tenant_name " +
                     "FROM leases l " +
                     "JOIN properties p ON l.property_id = p.property_id " +
                     "JOIN tenants t ON l.tenant_id = t.tenant_id " +
                     "WHERE l.lease_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, leaseId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToLease(rs);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    private Lease mapResultSetToLease(ResultSet rs) throws SQLException {
        return new Lease(
                rs.getInt("lease_id"),
                rs.getInt("property_id"),
                rs.getInt("tenant_id"),
                rs.getString("property_name"),
                rs.getString("tenant_name"),
                rs.getDate("start_date").toLocalDate(),
                rs.getDate("end_date").toLocalDate(),
                rs.getDouble("monthly_rent"),
                rs.getDouble("security_deposit"),
                LeaseStatus.valueOf(rs.getString("status"))
        );
    }
}
