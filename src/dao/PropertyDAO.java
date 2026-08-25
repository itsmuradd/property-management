package dao;

import database.DatabaseConnection;
import enums.PropertyStatus;
import enums.PropertyType;
import model.Property;

import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class PropertyDAO {

    public boolean addProperty(Property property) {
        String sql = "INSERT INTO properties (property_name, address, property_type, monthly_rent, status, owner_name) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            pstmt.setString(1, property.getPropertyName());
            pstmt.setString(2, property.getAddress());
            pstmt.setString(3, property.getPropertyType().name());
            pstmt.setDouble(4, property.getMonthlyRent());
            pstmt.setString(5, property.getStatus().name());
            pstmt.setString(6, property.getOwnerName());

            int affected = pstmt.executeUpdate();
            if (affected > 0) {
                try (ResultSet rs = pstmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        property.setPropertyId(rs.getInt(1));
                    }
                }
                return true;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean updateProperty(Property property) {
        String sql = "UPDATE properties SET property_name = ?, address = ?, property_type = ?, monthly_rent = ?, status = ?, owner_name = ? WHERE property_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, property.getPropertyName());
            pstmt.setString(2, property.getAddress());
            pstmt.setString(3, property.getPropertyType().name());
            pstmt.setDouble(4, property.getMonthlyRent());
            pstmt.setString(5, property.getStatus().name());
            pstmt.setString(6, property.getOwnerName());
            pstmt.setInt(7, property.getPropertyId());

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean deleteProperty(int propertyId) {
        String sql = "DELETE FROM properties WHERE property_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, propertyId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public List<Property> getAllProperties() {
        List<Property> list = new ArrayList<>();
        String sql = "SELECT * FROM properties ORDER BY property_id DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                list.add(mapResultSetToProperty(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<Property> searchProperties(String query) {
        List<Property> list = new ArrayList<>();
        String sql = "SELECT * FROM properties WHERE property_name LIKE ? OR address LIKE ? OR owner_name LIKE ? OR property_type LIKE ? OR status LIKE ? ORDER BY property_id DESC";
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
                    list.add(mapResultSetToProperty(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public Property getPropertyById(int propertyId) {
        String sql = "SELECT * FROM properties WHERE property_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, propertyId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToProperty(rs);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public boolean updatePropertyStatus(int propertyId, PropertyStatus status) {
        String sql = "UPDATE properties SET status = ? WHERE property_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, status.name());
            pstmt.setInt(2, propertyId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public Map<String, Integer> getDashboardStats() {
        Map<String, Integer> stats = new HashMap<>();
        stats.put("total_properties", 0);
        stats.put("available_properties", 0);
        stats.put("rented_properties", 0);
        stats.put("total_tenants", 0);
        stats.put("active_leases", 0);

        String sqlProperties = "SELECT COUNT(*) as total, " +
                "SUM(CASE WHEN status = 'AVAILABLE' THEN 1 ELSE 0 END) as available, " +
                "SUM(CASE WHEN status = 'RENTED' THEN 1 ELSE 0 END) as rented FROM properties";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sqlProperties);
             ResultSet rs = pstmt.executeQuery()) {

            if (rs.next()) {
                stats.put("total_properties", rs.getInt("total"));
                stats.put("available_properties", rs.getInt("available"));
                stats.put("rented_properties", rs.getInt("rented"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        String sqlTenants = "SELECT COUNT(*) FROM tenants";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sqlTenants);
             ResultSet rs = pstmt.executeQuery()) {

            if (rs.next()) {
                stats.put("total_tenants", rs.getInt(1));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        String sqlLeases = "SELECT COUNT(*) FROM leases WHERE status = 'ACTIVE'";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sqlLeases);
             ResultSet rs = pstmt.executeQuery()) {

            if (rs.next()) {
                stats.put("active_leases", rs.getInt(1));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return stats;
    }

    private Property mapResultSetToProperty(ResultSet rs) throws SQLException {
        return new Property(
                rs.getInt("property_id"),
                rs.getString("property_name"),
                rs.getString("address"),
                PropertyType.valueOf(rs.getString("property_type")),
                rs.getDouble("monthly_rent"),
                PropertyStatus.valueOf(rs.getString("status")),
                rs.getString("owner_name")
        );
    }
}
