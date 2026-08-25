const express = require('express');
const mysql = require('mysql2/promise');
const cors = require('cors');
const path = require('path');

const app = express();
const PORT = 3000;

app.use(cors());
app.use(express.json());
app.use(express.static(path.join(__dirname, 'public')));

// MySQL Connection Pool
const db = mysql.createPool({
  host: 'localhost',
  user: 'root',
  password: '',
  database: 'property_management',
  waitForConnections: true,
  connectionLimit: 10,
  queueLimit: 0
});

// Dashboard Stats Endpoint
app.get('/api/stats', async (req, res) => {
  try {
    const [[props]] = await db.query(`
      SELECT 
        COUNT(*) as total_properties,
        SUM(CASE WHEN status = 'AVAILABLE' THEN 1 ELSE 0 END) as available_properties,
        SUM(CASE WHEN status = 'RENTED' THEN 1 ELSE 0 END) as rented_properties
      FROM properties
    `);

    const [[tenants]] = await db.query(`SELECT COUNT(*) as total_tenants FROM tenants`);
    const [[leases]] = await db.query(`SELECT COUNT(*) as active_leases FROM leases WHERE status = 'ACTIVE'`);
    const [[payments]] = await db.query(`SELECT COALESCE(SUM(amount), 0) as total_revenue FROM payments WHERE status = 'PAID'`);

    res.json({
      total_properties: props.total_properties || 0,
      available_properties: props.available_properties || 0,
      rented_properties: props.rented_properties || 0,
      total_tenants: tenants.total_tenants || 0,
      active_leases: leases.active_leases || 0,
      total_revenue: parseFloat(payments.total_revenue || 0)
    });
  } catch (err) {
    res.status(500).json({ error: err.message });
  }
});

// Properties Endpoints
app.get('/api/properties', async (req, res) => {
  try {
    const { search } = req.query;
    let sql = 'SELECT * FROM properties';
    let params = [];
    if (search) {
      sql += ' WHERE property_name LIKE ? OR address LIKE ? OR owner_name LIKE ? OR property_type LIKE ? OR status LIKE ?';
      const p = `%${search}%`;
      params = [p, p, p, p, p];
    }
    sql += ' ORDER BY property_id DESC';
    const [rows] = await db.query(sql, params);
    res.json(rows);
  } catch (err) {
    res.status(500).json({ error: err.message });
  }
});

app.post('/api/properties', async (req, res) => {
  try {
    const { property_name, address, property_type, monthly_rent, status, owner_name } = req.body;
    const [result] = await db.query(
      'INSERT INTO properties (property_name, address, property_type, monthly_rent, status, owner_name) VALUES (?, ?, ?, ?, ?, ?)',
      [property_name, address, property_type, monthly_rent, status, owner_name]
    );
    res.json({ id: result.insertId, message: 'Property added successfully' });
  } catch (err) {
    res.status(500).json({ error: err.message });
  }
});

app.put('/api/properties/:id', async (req, res) => {
  try {
    const { property_name, address, property_type, monthly_rent, status, owner_name } = req.body;
    await db.query(
      'UPDATE properties SET property_name = ?, address = ?, property_type = ?, monthly_rent = ?, status = ?, owner_name = ? WHERE property_id = ?',
      [property_name, address, property_type, monthly_rent, status, owner_name, req.params.id]
    );
    res.json({ message: 'Property updated successfully' });
  } catch (err) {
    res.status(500).json({ error: err.message });
  }
});

app.delete('/api/properties/:id', async (req, res) => {
  try {
    await db.query('DELETE FROM properties WHERE property_id = ?', [req.params.id]);
    res.json({ message: 'Property deleted successfully' });
  } catch (err) {
    res.status(500).json({ error: err.message });
  }
});

// Tenants Endpoints
app.get('/api/tenants', async (req, res) => {
  try {
    const { search } = req.query;
    let sql = 'SELECT * FROM tenants';
    let params = [];
    if (search) {
      sql += ' WHERE full_name LIKE ? OR phone LIKE ? OR email LIKE ? OR identification_number LIKE ?';
      const p = `%${search}%`;
      params = [p, p, p, p];
    }
    sql += ' ORDER BY tenant_id DESC';
    const [rows] = await db.query(sql, params);
    res.json(rows);
  } catch (err) {
    res.status(500).json({ error: err.message });
  }
});

app.post('/api/tenants', async (req, res) => {
  try {
    const { full_name, phone, email, address, identification_number } = req.body;
    const [result] = await db.query(
      'INSERT INTO tenants (full_name, phone, email, address, identification_number) VALUES (?, ?, ?, ?, ?)',
      [full_name, phone, email, address, identification_number]
    );
    res.json({ id: result.insertId, message: 'Tenant added successfully' });
  } catch (err) {
    res.status(500).json({ error: err.message });
  }
});

app.put('/api/tenants/:id', async (req, res) => {
  try {
    const { full_name, phone, email, address, identification_number } = req.body;
    await db.query(
      'UPDATE tenants SET full_name = ?, phone = ?, email = ?, address = ?, identification_number = ? WHERE tenant_id = ?',
      [full_name, phone, email, address, identification_number, req.params.id]
    );
    res.json({ message: 'Tenant updated successfully' });
  } catch (err) {
    res.status(500).json({ error: err.message });
  }
});

app.delete('/api/tenants/:id', async (req, res) => {
  try {
    await db.query('DELETE FROM tenants WHERE tenant_id = ?', [req.params.id]);
    res.json({ message: 'Tenant deleted successfully' });
  } catch (err) {
    res.status(500).json({ error: err.message });
  }
});

// Leases Endpoints
app.get('/api/leases', async (req, res) => {
  try {
    const { search } = req.query;
    let sql = `
      SELECT l.*, p.property_name, t.full_name as tenant_name 
      FROM leases l 
      JOIN properties p ON l.property_id = p.property_id 
      JOIN tenants t ON l.tenant_id = t.tenant_id
    `;
    let params = [];
    if (search) {
      sql += ' WHERE p.property_name LIKE ? OR t.full_name LIKE ? OR l.status LIKE ?';
      const p = `%${search}%`;
      params = [p, p, p];
    }
    sql += ' ORDER BY l.lease_id DESC';
    const [rows] = await db.query(sql, params);
    res.json(rows);
  } catch (err) {
    res.status(500).json({ error: err.message });
  }
});

app.post('/api/leases', async (req, res) => {
  try {
    const { property_id, tenant_id, start_date, end_date, monthly_rent, security_deposit, status } = req.body;
    const [result] = await db.query(
      'INSERT INTO leases (property_id, tenant_id, start_date, end_date, monthly_rent, security_deposit, status) VALUES (?, ?, ?, ?, ?, ?, ?)',
      [property_id, tenant_id, start_date, end_date, monthly_rent, security_deposit, status]
    );

    if (status === 'ACTIVE') {
      await db.query("UPDATE properties SET status = 'RENTED' WHERE property_id = ?", [property_id]);
    }
    res.json({ id: result.insertId, message: 'Lease created successfully' });
  } catch (err) {
    res.status(500).json({ error: err.message });
  }
});

app.put('/api/leases/:id', async (req, res) => {
  try {
    const { property_id, tenant_id, start_date, end_date, monthly_rent, security_deposit, status } = req.body;
    await db.query(
      'UPDATE leases SET property_id = ?, tenant_id = ?, start_date = ?, end_date = ?, monthly_rent = ?, security_deposit = ?, status = ? WHERE lease_id = ?',
      [property_id, tenant_id, start_date, end_date, monthly_rent, security_deposit, status, req.params.id]
    );

    if (status === 'ACTIVE') {
      await db.query("UPDATE properties SET status = 'RENTED' WHERE property_id = ?", [property_id]);
    } else if (status === 'TERMINATED' || status === 'EXPIRED') {
      await db.query("UPDATE properties SET status = 'AVAILABLE' WHERE property_id = ?", [property_id]);
    }
    res.json({ message: 'Lease updated successfully' });
  } catch (err) {
    res.status(500).json({ error: err.message });
  }
});

app.delete('/api/leases/:id', async (req, res) => {
  try {
    const [[lease]] = await db.query('SELECT * FROM leases WHERE lease_id = ?', [req.params.id]);
    await db.query('DELETE FROM leases WHERE lease_id = ?', [req.params.id]);
    if (lease && lease.property_id) {
      await db.query("UPDATE properties SET status = 'AVAILABLE' WHERE property_id = ?", [lease.property_id]);
    }
    res.json({ message: 'Lease deleted successfully' });
  } catch (err) {
    res.status(500).json({ error: err.message });
  }
});

// Payments Endpoints
app.get('/api/payments', async (req, res) => {
  try {
    const { search } = req.query;
    let sql = `
      SELECT pay.*, CONCAT('Lease #', l.lease_id, ' - ', p.property_name, ' (', t.full_name, ')') as lease_info 
      FROM payments pay 
      JOIN leases l ON pay.lease_id = l.lease_id 
      JOIN properties p ON l.property_id = p.property_id 
      JOIN tenants t ON l.tenant_id = t.tenant_id
    `;
    let params = [];
    if (search) {
      sql += ' WHERE p.property_name LIKE ? OR t.full_name LIKE ? OR pay.payment_method LIKE ? OR pay.status LIKE ? OR pay.description LIKE ?';
      const p = `%${search}%`;
      params = [p, p, p, p, p];
    }
    sql += ' ORDER BY pay.payment_id DESC';
    const [rows] = await db.query(sql, params);
    res.json(rows);
  } catch (err) {
    res.status(500).json({ error: err.message });
  }
});

app.post('/api/payments', async (req, res) => {
  try {
    const { lease_id, amount, payment_date, payment_method, status, description } = req.body;
    const [result] = await db.query(
      'INSERT INTO payments (lease_id, amount, payment_date, payment_method, status, description) VALUES (?, ?, ?, ?, ?, ?)',
      [lease_id, amount, payment_date, payment_method, status, description]
    );
    res.json({ id: result.insertId, message: 'Payment recorded successfully' });
  } catch (err) {
    res.status(500).json({ error: err.message });
  }
});

app.put('/api/payments/:id', async (req, res) => {
  try {
    const { lease_id, amount, payment_date, payment_method, status, description } = req.body;
    await db.query(
      'UPDATE payments SET lease_id = ?, amount = ?, payment_date = ?, payment_method = ?, status = ?, description = ? WHERE payment_id = ?',
      [lease_id, amount, payment_date, payment_method, status, description, req.params.id]
    );
    res.json({ message: 'Payment updated successfully' });
  } catch (err) {
    res.status(500).json({ error: err.message });
  }
});

app.delete('/api/payments/:id', async (req, res) => {
  try {
    await db.query('DELETE FROM payments WHERE payment_id = ?', [req.params.id]);
    res.json({ message: 'Payment deleted successfully' });
  } catch (err) {
    res.status(500).json({ error: err.message });
  }
});

// Fallback to index.html
app.get('*', (req, res) => {
  res.sendFile(path.join(__dirname, 'public', 'index.html'));
});

app.listen(PORT, () => {
  console.log(`Property Management Web App server running on http://localhost:${PORT}`);
});
