package dao;

import database.DatabaseConnection;
import model.Tenant;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TenantDAO {

    public boolean addTenant(Tenant tenant) {
        String sql = "INSERT INTO tenants (full_name, phone, email, address, identification_number) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setString(1, tenant.getFullName());
            pstmt.setString(2, tenant.getPhone());
            pstmt.setString(3, tenant.getEmail());
            pstmt.setString(4, tenant.getAddress());
            pstmt.setString(5, tenant.getIdentificationNumber());

            int affected = pstmt.executeUpdate();
            if (affected > 0) {
                try (ResultSet rs = pstmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        tenant.setTenantId(rs.getInt(1));
                    }
                }
                return true;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean updateTenant(Tenant tenant) {
        String sql = "UPDATE tenants SET full_name = ?, phone = ?, email = ?, address = ?, identification_number = ? WHERE tenant_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, tenant.getFullName());
            pstmt.setString(2, tenant.getPhone());
            pstmt.setString(3, tenant.getEmail());
            pstmt.setString(4, tenant.getAddress());
            pstmt.setString(5, tenant.getIdentificationNumber());
            pstmt.setInt(6, tenant.getTenantId());

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean deleteTenant(int tenantId) {
        String sql = "DELETE FROM tenants WHERE tenant_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, tenantId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public List<Tenant> getAllTenants() {
        List<Tenant> list = new ArrayList<>();
        String sql = "SELECT * FROM tenants ORDER BY tenant_id DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                list.add(mapResultSetToTenant(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<Tenant> searchTenants(String query) {
        List<Tenant> list = new ArrayList<>();
        String sql = "SELECT * FROM tenants WHERE full_name LIKE ? OR phone LIKE ? OR email LIKE ? OR identification_number LIKE ? ORDER BY tenant_id DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            String pattern = "%" + query.trim() + "%";
            pstmt.setString(1, pattern);
            pstmt.setString(2, pattern);
            pstmt.setString(3, pattern);
            pstmt.setString(4, pattern);

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultSetToTenant(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public Tenant getTenantById(int tenantId) {
        String sql = "SELECT * FROM tenants WHERE tenant_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, tenantId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToTenant(rs);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public boolean isIdentificationNumberExists(String idNumber, int excludeTenantId) {
        String sql = "SELECT COUNT(*) FROM tenants WHERE identification_number = ? AND tenant_id != ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, idNumber.trim());
            pstmt.setInt(2, excludeTenantId);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    private Tenant mapResultSetToTenant(ResultSet rs) throws SQLException {
        return new Tenant(
                rs.getInt("tenant_id"),
                rs.getString("full_name"),
                rs.getString("phone"),
                rs.getString("email"),
                rs.getString("address"),
                rs.getString("identification_number")
        );
    }
}
