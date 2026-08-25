-- Property Management System - Database Schema & Sample Data

CREATE DATABASE IF NOT EXISTS property_management;
USE property_management;

-- 1. Properties Table
DROP TABLE IF EXISTS payments;
DROP TABLE IF EXISTS leases;
DROP TABLE IF EXISTS tenants;
DROP TABLE IF EXISTS properties;

CREATE TABLE properties (
    property_id INT PRIMARY KEY AUTO_INCREMENT,
    property_name VARCHAR(150) NOT NULL,
    address VARCHAR(255) NOT NULL,
    property_type VARCHAR(50) NOT NULL,
    monthly_rent DECIMAL(10,2) NOT NULL,
    status VARCHAR(50) NOT NULL,
    owner_name VARCHAR(100) NOT NULL
);

-- 2. Tenants Table
CREATE TABLE tenants (
    tenant_id INT PRIMARY KEY AUTO_INCREMENT,
    full_name VARCHAR(100) NOT NULL,
    phone VARCHAR(20) NOT NULL,
    email VARCHAR(100) NOT NULL,
    address VARCHAR(255) NOT NULL,
    identification_number VARCHAR(50) NOT NULL UNIQUE
);

-- 3. Leases Table
CREATE TABLE leases (
    lease_id INT PRIMARY KEY AUTO_INCREMENT,
    property_id INT NOT NULL,
    tenant_id INT NOT NULL,
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    monthly_rent DECIMAL(10,2) NOT NULL,
    security_deposit DECIMAL(10,2) NOT NULL,
    status VARCHAR(50) NOT NULL,
    FOREIGN KEY (property_id) REFERENCES properties(property_id) ON DELETE CASCADE,
    FOREIGN KEY (tenant_id) REFERENCES tenants(tenant_id) ON DELETE CASCADE
);

-- 4. Payments Table
CREATE TABLE payments (
    payment_id INT PRIMARY KEY AUTO_INCREMENT,
    lease_id INT NOT NULL,
    amount DECIMAL(10,2) NOT NULL,
    payment_date DATE NOT NULL,
    payment_method VARCHAR(50) NOT NULL,
    status VARCHAR(50) NOT NULL,
    description VARCHAR(255),
    FOREIGN KEY (lease_id) REFERENCES leases(lease_id) ON DELETE CASCADE
);

-- Insert Sample Properties
INSERT INTO properties (property_name, address, property_type, monthly_rent, status, owner_name) VALUES
('Grand View Apartment 4B', '102 University Avenue, Suite 4B', 'APARTMENT', 1200.00, 'RENTED', 'Robert Sterling'),
('Green Valley Villa', '45 Parkside Lane', 'HOUSE', 2500.00, 'AVAILABLE', 'Eleanor Vance'),
('Downtown Tech Hub Office 301', '88 Financial Plaza, 3rd Floor', 'OFFICE', 3500.00, 'RENTED', 'Metropolis Properties Inc.'),
('Sunset Arcade Shop #12', '500 Commerce Street', 'SHOP', 1800.00, 'MAINTENANCE', 'Robert Sterling'),
('Oakridge Manor 12A', '12 Oak Ridge Road', 'APARTMENT', 950.00, 'AVAILABLE', 'David Miller');

-- Insert Sample Tenants
INSERT INTO tenants (full_name, phone, email, address, identification_number) VALUES
('Alexander Wright', '+1-555-0192', 'alex.wright@example.com', '102 University Avenue, Apt 4B', 'NID-987654321'),
('Sophia Martinez', '+1-555-0144', 'sophia.m@example.com', '78 Horizon Boulevard', 'NID-876543210'),
('Marcus Chen', '+1-555-0188', 'm.chen@techhub.org', '88 Financial Plaza, Rm 301', 'NID-765432109');

-- Insert Sample Leases
INSERT INTO leases (property_id, tenant_id, start_date, end_date, monthly_rent, security_deposit, status) VALUES
(1, 1, '2026-01-01', '2026-12-31', 1200.00, 2400.00, 'ACTIVE'),
(3, 3, '2025-06-01', '2026-05-31', 3500.00, 7000.00, 'ACTIVE');

-- Insert Sample Payments
INSERT INTO payments (lease_id, amount, payment_date, payment_method, status, description) VALUES
(1, 1200.00, '2026-01-02', 'BANK_TRANSFER', 'PAID', 'January 2026 Monthly Rent'),
(1, 1200.00, '2026-02-01', 'CASH', 'PAID', 'February 2026 Monthly Rent'),
(2, 3500.00, '2026-02-05', 'MOBILE_BANKING', 'PAID', 'February 2026 Office Lease Rent'),
(1, 1200.00, '2026-03-01', 'BANK_TRANSFER', 'PENDING', 'March 2026 Rent Payment');
