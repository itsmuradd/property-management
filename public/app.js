const API_BASE = '/api';

document.addEventListener('DOMContentLoaded', () => {
  initNavigation();
  initSearch();
  initFormSubmissions();
  loadAllData();
});

// Navigation Setup
function initNavigation() {
  const navButtons = document.querySelectorAll('.nav-link');
  navButtons.forEach(btn => {
    btn.addEventListener('click', () => {
      const tab = btn.getAttribute('data-tab');
      switchTab(tab);
    });
  });

  const btnQuickAdd = document.getElementById('btn-quick-add');
  if (btnQuickAdd) {
    btnQuickAdd.addEventListener('click', () => openPropertyModal());
  }
}

function switchTab(tabId) {
  document.querySelectorAll('.nav-link').forEach(b => b.classList.remove('active'));
  document.querySelectorAll('.tab-page').forEach(p => p.classList.remove('active'));

  const activeBtn = document.querySelector(`.nav-link[data-tab="${tabId}"]`);
  const activePage = document.getElementById(`tab-${tabId}`);

  if (activeBtn) activeBtn.classList.add('active');
  if (activePage) activePage.classList.add('active');

  const titleMap = {
    dashboard: ['Dashboard Overview', 'Manage properties, tenants, rental leases and payments'],
    properties: ['Property Management', 'Manage all property records, types, rent and status'],
    tenants: ['Tenant Directory', 'Manage registered tenants and contact information'],
    leases: ['Lease Agreements', 'Manage active and expired property lease contracts'],
    payments: ['Payment Records', 'Track rent payments, methods and status']
  };

  if (titleMap[tabId]) {
    document.getElementById('page-title').innerText = titleMap[tabId][0];
    document.getElementById('page-subtitle').innerText = titleMap[tabId][1];
  }

  loadAllData();
}

// Data Loaders
async function loadAllData() {
  await loadStats();
  await loadProperties();
  await loadTenants();
  await loadLeases();
  await loadPayments();
}

async function loadStats() {
  try {
    const res = await fetch(`${API_BASE}/stats`);
    const data = await res.json();

    document.getElementById('stat-total-properties').innerText = data.total_properties;
    document.getElementById('stat-available-properties').innerText = data.available_properties;
    document.getElementById('stat-rented-properties').innerText = data.rented_properties;
    document.getElementById('stat-total-tenants').innerText = data.total_tenants;
    document.getElementById('stat-active-leases').innerText = data.active_leases;
    document.getElementById('stat-total-revenue').innerText = `$${data.total_revenue.toFixed(2)}`;
  } catch (err) {
    console.error('Failed to load stats:', err);
  }
}

// Properties
async function loadProperties(search = '') {
  try {
    const res = await fetch(`${API_BASE}/properties?search=${encodeURIComponent(search)}`);
    const properties = await res.json();

    const tbody = document.getElementById('tbody-properties');
    tbody.innerHTML = '';

    properties.forEach(p => {
      const tr = document.createElement('tr');
      tr.innerHTML = `
        <td>#${p.property_id}</td>
        <td><strong>${escapeHtml(p.property_name)}</strong></td>
        <td>${escapeHtml(p.address)}</td>
        <td><span class="badge badge-info">${p.property_type}</span></td>
        <td><strong>$${parseFloat(p.monthly_rent).toFixed(2)}</strong></td>
        <td>${getStatusBadge(p.status)}</td>
        <td>${escapeHtml(p.owner_name)}</td>
        <td>
          <button class="btn btn-sm btn-secondary" onclick="editProperty(${p.property_id})"><i class="fa-solid fa-pen"></i></button>
          <button class="btn btn-sm btn-danger" onclick="deleteProperty(${p.property_id})"><i class="fa-solid fa-trash"></i></button>
        </td>
      `;
      tbody.appendChild(tr);
    });

    // Populate dashboard mini table
    const dashTbody = document.querySelector('#dash-properties-table tbody');
    if (dashTbody) {
      dashTbody.innerHTML = '';
      properties.slice(0, 5).forEach(p => {
        const tr = document.createElement('tr');
        tr.innerHTML = `
          <td>${escapeHtml(p.property_name)}</td>
          <td><span class="badge badge-info">${p.property_type}</span></td>
          <td>$${parseFloat(p.monthly_rent).toFixed(2)}</td>
          <td>${getStatusBadge(p.status)}</td>
        `;
        dashTbody.appendChild(tr);
      });
    }

    populateLeasePropertyDropdown(properties);
  } catch (err) {
    console.error('Failed to load properties:', err);
  }
}

// Tenants
async function loadTenants(search = '') {
  try {
    const res = await fetch(`${API_BASE}/tenants?search=${encodeURIComponent(search)}`);
    const tenants = await res.json();

    const tbody = document.getElementById('tbody-tenants');
    tbody.innerHTML = '';

    tenants.forEach(t => {
      const tr = document.createElement('tr');
      tr.innerHTML = `
        <td>#${t.tenant_id}</td>
        <td><strong>${escapeHtml(t.full_name)}</strong></td>
        <td>${escapeHtml(t.phone)}</td>
        <td>${escapeHtml(t.email)}</td>
        <td>${escapeHtml(t.address)}</td>
        <td><code>${escapeHtml(t.identification_number)}</code></td>
        <td>
          <button class="btn btn-sm btn-secondary" onclick="editTenant(${t.tenant_id})"><i class="fa-solid fa-pen"></i></button>
          <button class="btn btn-sm btn-danger" onclick="deleteTenant(${t.tenant_id})"><i class="fa-solid fa-trash"></i></button>
        </td>
      `;
      tbody.appendChild(tr);
    });

    populateLeaseTenantDropdown(tenants);
  } catch (err) {
    console.error('Failed to load tenants:', err);
  }
}

// Leases
async function loadLeases(search = '') {
  try {
    const res = await fetch(`${API_BASE}/leases?search=${encodeURIComponent(search)}`);
    const leases = await res.json();

    const tbody = document.getElementById('tbody-leases');
    tbody.innerHTML = '';

    leases.forEach(l => {
      const tr = document.createElement('tr');
      tr.innerHTML = `
        <td>#${l.lease_id}</td>
        <td><strong>${escapeHtml(l.property_name)}</strong></td>
        <td>${escapeHtml(l.tenant_name)}</td>
        <td>${formatDate(l.start_date)}</td>
        <td>${formatDate(l.end_date)}</td>
        <td>$${parseFloat(l.monthly_rent).toFixed(2)}</td>
        <td>$${parseFloat(l.security_deposit).toFixed(2)}</td>
        <td>${getStatusBadge(l.status)}</td>
        <td>
          <button class="btn btn-sm btn-secondary" onclick="editLease(${l.lease_id})"><i class="fa-solid fa-pen"></i></button>
          <button class="btn btn-sm btn-danger" onclick="deleteLease(${l.lease_id})"><i class="fa-solid fa-trash"></i></button>
        </td>
      `;
      tbody.appendChild(tr);
    });

    populatePaymentLeaseDropdown(leases);
  } catch (err) {
    console.error('Failed to load leases:', err);
  }
}

// Payments
async function loadPayments(search = '') {
  try {
    const res = await fetch(`${API_BASE}/payments?search=${encodeURIComponent(search)}`);
    const payments = await res.json();

    const tbody = document.getElementById('tbody-payments');
    tbody.innerHTML = '';

    payments.forEach(p => {
      const tr = document.createElement('tr');
      tr.innerHTML = `
        <td>#${p.payment_id}</td>
        <td>${escapeHtml(p.lease_info)}</td>
        <td><strong>$${parseFloat(p.amount).toFixed(2)}</strong></td>
        <td>${formatDate(p.payment_date)}</td>
        <td><span class="badge badge-info">${p.payment_method}</span></td>
        <td>${getStatusBadge(p.status)}</td>
        <td>${escapeHtml(p.description || '')}</td>
        <td>
          <button class="btn btn-sm btn-secondary" onclick="editPayment(${p.payment_id})"><i class="fa-solid fa-pen"></i></button>
          <button class="btn btn-sm btn-danger" onclick="deletePayment(${p.payment_id})"><i class="fa-solid fa-trash"></i></button>
        </td>
      `;
      tbody.appendChild(tr);
    });

    // Populate dashboard payments table
    const dashTbody = document.querySelector('#dash-payments-table tbody');
    if (dashTbody) {
      dashTbody.innerHTML = '';
      payments.slice(0, 5).forEach(p => {
        const tr = document.createElement('tr');
        tr.innerHTML = `
          <td>${escapeHtml(p.lease_info)}</td>
          <td>$${parseFloat(p.amount).toFixed(2)}</td>
          <td>${formatDate(p.payment_date)}</td>
          <td>${getStatusBadge(p.status)}</td>
        `;
        dashTbody.appendChild(tr);
      });
    }
  } catch (err) {
    console.error('Failed to load payments:', err);
  }
}

// Search Handler
function initSearch() {
  document.getElementById('search-properties')?.addEventListener('input', e => loadProperties(e.target.value));
  document.getElementById('search-tenants')?.addEventListener('input', e => loadTenants(e.target.value));
  document.getElementById('search-leases')?.addEventListener('input', e => loadLeases(e.target.value));
  document.getElementById('search-payments')?.addEventListener('input', e => loadPayments(e.target.value));
}

// Dropdown Populators
function populateLeasePropertyDropdown(properties) {
  const select = document.getElementById('lease-prop');
  if (!select) return;
  select.innerHTML = '<option value="">-- Select Property --</option>';
  properties.forEach(p => {
    select.innerHTML += `<option value="${p.property_id}">${escapeHtml(p.property_name)} (#${p.property_id} - $${p.monthly_rent})</option>`;
  });
}

function populateLeaseTenantDropdown(tenants) {
  const select = document.getElementById('lease-tenant');
  if (!select) return;
  select.innerHTML = '<option value="">-- Select Tenant --</option>';
  tenants.forEach(t => {
    select.innerHTML += `<option value="${t.tenant_id}">${escapeHtml(t.full_name)} (#${t.tenant_id})</option>`;
  });
}

function populatePaymentLeaseDropdown(leases) {
  const select = document.getElementById('pay-lease');
  if (!select) return;
  select.innerHTML = '<option value="">-- Select Lease --</option>';
  leases.forEach(l => {
    select.innerHTML += `<option value="${l.lease_id}">Lease #${l.lease_id} - ${escapeHtml(l.property_name)} (${escapeHtml(l.tenant_name)})</option>`;
  });
}

// Form Submission Handlers
function initFormSubmissions() {
  // Property Form
  document.getElementById('form-property')?.addEventListener('submit', async e => {
    e.preventDefault();
    const id = document.getElementById('prop-id').value;
    const body = {
      property_name: document.getElementById('prop-name').value,
      address: document.getElementById('prop-address').value,
      property_type: document.getElementById('prop-type').value,
      monthly_rent: parseFloat(document.getElementById('prop-rent').value),
      status: document.querySelector('input[name="prop-status"]:checked').value,
      owner_name: document.getElementById('prop-owner').value
    };

    const url = id ? `${API_BASE}/properties/${id}` : `${API_BASE}/properties`;
    const method = id ? 'PUT' : 'POST';

    await fetch(url, { method, headers: { 'Content-Type': 'application/json' }, body: JSON.stringify(body) });
    closeModal('modal-property');
    loadAllData();
  });

  // Tenant Form
  document.getElementById('form-tenant')?.addEventListener('submit', async e => {
    e.preventDefault();
    const id = document.getElementById('tenant-id').value;
    const body = {
      full_name: document.getElementById('tenant-name').value,
      phone: document.getElementById('tenant-phone').value,
      email: document.getElementById('tenant-email').value,
      address: document.getElementById('tenant-address').value,
      identification_number: document.getElementById('tenant-idnum').value
    };

    const url = id ? `${API_BASE}/tenants/${id}` : `${API_BASE}/tenants`;
    const method = id ? 'PUT' : 'POST';

    await fetch(url, { method, headers: { 'Content-Type': 'application/json' }, body: JSON.stringify(body) });
    closeModal('modal-tenant');
    loadAllData();
  });

  // Lease Form
  document.getElementById('form-lease')?.addEventListener('submit', async e => {
    e.preventDefault();
    const id = document.getElementById('lease-id').value;
    const body = {
      property_id: parseInt(document.getElementById('lease-prop').value),
      tenant_id: parseInt(document.getElementById('lease-tenant').value),
      start_date: document.getElementById('lease-start').value,
      end_date: document.getElementById('lease-end').value,
      monthly_rent: parseFloat(document.getElementById('lease-rent').value),
      security_deposit: parseFloat(document.getElementById('lease-deposit').value),
      status: document.getElementById('lease-status').value
    };

    if (new Date(body.end_date) <= new Date(body.start_date)) {
      alert('End Date must be after Start Date.');
      return;
    }

    const url = id ? `${API_BASE}/leases/${id}` : `${API_BASE}/leases`;
    const method = id ? 'PUT' : 'POST';

    await fetch(url, { method, headers: { 'Content-Type': 'application/json' }, body: JSON.stringify(body) });
    closeModal('modal-lease');
    loadAllData();
  });

  // Payment Form
  document.getElementById('form-payment')?.addEventListener('submit', async e => {
    e.preventDefault();
    const id = document.getElementById('pay-id').value;
    const body = {
      lease_id: parseInt(document.getElementById('pay-lease').value),
      amount: parseFloat(document.getElementById('pay-amount').value),
      payment_date: document.getElementById('pay-date').value,
      payment_method: document.getElementById('pay-method').value,
      status: document.querySelector('input[name="pay-status"]:checked').value,
      description: document.getElementById('pay-desc').value
    };

    const url = id ? `${API_BASE}/payments/${id}` : `${API_BASE}/payments`;
    const method = id ? 'PUT' : 'POST';

    await fetch(url, { method, headers: { 'Content-Type': 'application/json' }, body: JSON.stringify(body) });
    closeModal('modal-payment');
    loadAllData();
  });
}

// Modals Open / Edit / Delete Helpers
function openPropertyModal(id = null) {
  document.getElementById('form-property').reset();
  document.getElementById('prop-id').value = '';
  document.getElementById('modal-property-title').innerText = 'Add New Property';

  if (id) {
    fetch(`${API_BASE}/properties`)
      .then(res => res.json())
      .then(props => {
        const p = props.find(x => x.property_id === id);
        if (p) {
          document.getElementById('modal-property-title').innerText = 'Edit Property';
          document.getElementById('prop-id').value = p.property_id;
          document.getElementById('prop-name').value = p.property_name;
          document.getElementById('prop-address').value = p.address;
          document.getElementById('prop-type').value = p.property_type;
          document.getElementById('prop-rent').value = p.monthly_rent;
          document.getElementById('prop-owner').value = p.owner_name;
          const radio = document.querySelector(`input[name="prop-status"][value="${p.status}"]`);
          if (radio) radio.checked = true;
        }
      });
  }
  openModal('modal-property');
}

function openTenantModal(id = null) {
  document.getElementById('form-tenant').reset();
  document.getElementById('tenant-id').value = '';
  document.getElementById('modal-tenant-title').innerText = 'Add New Tenant';

  if (id) {
    fetch(`${API_BASE}/tenants`)
      .then(res => res.json())
      .then(tenants => {
        const t = tenants.find(x => x.tenant_id === id);
        if (t) {
          document.getElementById('modal-tenant-title').innerText = 'Edit Tenant';
          document.getElementById('tenant-id').value = t.tenant_id;
          document.getElementById('tenant-name').value = t.full_name;
          document.getElementById('tenant-phone').value = t.phone;
          document.getElementById('tenant-email').value = t.email;
          document.getElementById('tenant-address').value = t.address;
          document.getElementById('tenant-idnum').value = t.identification_number;
        }
      });
  }
  openModal('modal-tenant');
}

function openLeaseModal(id = null) {
  document.getElementById('form-lease').reset();
  document.getElementById('lease-id').value = '';
  document.getElementById('modal-lease-title').innerText = 'Create Lease Agreement';
  document.getElementById('lease-start').value = new Date().toISOString().split('T')[0];

  const nextYear = new Date();
  nextYear.setFullYear(nextYear.getFullYear() + 1);
  document.getElementById('lease-end').value = nextYear.toISOString().split('T')[0];

  if (id) {
    fetch(`${API_BASE}/leases`)
      .then(res => res.json())
      .then(leases => {
        const l = leases.find(x => x.lease_id === id);
        if (l) {
          document.getElementById('modal-lease-title').innerText = 'Edit Lease Agreement';
          document.getElementById('lease-id').value = l.lease_id;
          document.getElementById('lease-prop').value = l.property_id;
          document.getElementById('lease-tenant').value = l.tenant_id;
          document.getElementById('lease-start').value = l.start_date.split('T')[0];
          document.getElementById('lease-end').value = l.end_date.split('T')[0];
          document.getElementById('lease-rent').value = l.monthly_rent;
          document.getElementById('lease-deposit').value = l.security_deposit;
          document.getElementById('lease-status').value = l.status;
        }
      });
  }
  openModal('modal-lease');
}

function openPaymentModal(id = null) {
  document.getElementById('form-payment').reset();
  document.getElementById('pay-id').value = '';
  document.getElementById('modal-payment-title').innerText = 'Record Rent Payment';
  document.getElementById('pay-date').value = new Date().toISOString().split('T')[0];

  if (id) {
    fetch(`${API_BASE}/payments`)
      .then(res => res.json())
      .then(payments => {
        const p = payments.find(x => x.payment_id === id);
        if (p) {
          document.getElementById('modal-payment-title').innerText = 'Edit Payment Record';
          document.getElementById('pay-id').value = p.payment_id;
          document.getElementById('pay-lease').value = p.lease_id;
          document.getElementById('pay-amount').value = p.amount;
          document.getElementById('pay-date').value = p.payment_date.split('T')[0];
          document.getElementById('pay-method').value = p.payment_method;
          document.getElementById('pay-desc').value = p.description || '';
          const radio = document.querySelector(`input[name="pay-status"][value="${p.status}"]`);
          if (radio) radio.checked = true;
        }
      });
  }
  openModal('modal-payment');
}

function editProperty(id) { openPropertyModal(id); }
function editTenant(id) { openTenantModal(id); }
function editLease(id) { openLeaseModal(id); }
function editPayment(id) { openPaymentModal(id); }

async function deleteProperty(id) {
  if (confirm('Are you sure you want to delete this property record?')) {
    await fetch(`${API_BASE}/properties/${id}`, { method: 'DELETE' });
    loadAllData();
  }
}

async function deleteTenant(id) {
  if (confirm('Are you sure you want to delete this tenant record?')) {
    await fetch(`${API_BASE}/tenants/${id}`, { method: 'DELETE' });
    loadAllData();
  }
}

async function deleteLease(id) {
  if (confirm('Are you sure you want to delete this lease record?')) {
    await fetch(`${API_BASE}/leases/${id}`, { method: 'DELETE' });
    loadAllData();
  }
}

async function deletePayment(id) {
  if (confirm('Are you sure you want to delete this payment record?')) {
    await fetch(`${API_BASE}/payments/${id}`, { method: 'DELETE' });
    loadAllData();
  }
}

function openModal(id) {
  document.getElementById(id)?.classList.add('active');
}

function closeModal(id) {
  document.getElementById(id)?.classList.remove('active');
}

// Formatters
function getStatusBadge(status) {
  switch (status) {
    case 'AVAILABLE':
    case 'PAID':
    case 'ACTIVE':
      return `<span class="badge badge-success">${status}</span>`;
    case 'RENTED':
    case 'PENDING':
      return `<span class="badge badge-warning">${status}</span>`;
    case 'MAINTENANCE':
    case 'EXPIRED':
    case 'TERMINATED':
      return `<span class="badge badge-danger">${status}</span>`;
    default:
      return `<span class="badge badge-info">${status}</span>`;
  }
}

function formatDate(dateStr) {
  if (!dateStr) return '';
  return dateStr.split('T')[0];
}

function escapeHtml(str) {
  if (!str) return '';
  return str.replace(/[&<>"']/g, m => ({
    '&': '&amp;',
    '<': '&lt;',
    '>': '&gt;',
    '"': '&quot;',
    "'": '&#039;'
  })[m]);
}
