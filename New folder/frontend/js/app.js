// ── Config ────────────────────────────────────────────────────
const API_BASE = 'http://localhost:8080/api';

// ── Auth Helpers ─────────────────────────────────────────────
const Auth = {
  save(data) {
    localStorage.setItem('hc_token', data.token);
    localStorage.setItem('hc_user',  JSON.stringify({
      id: data.id, email: data.email,
      firstName: data.firstName, lastName: data.lastName,
      role: data.role
    }));
  },
  getToken() { return localStorage.getItem('hc_token'); },
  getUser()  {
    const u = localStorage.getItem('hc_user');
    return u ? JSON.parse(u) : null;
  },
  isLoggedIn() { return !!this.getToken() && !!this.getUser(); },
  logout() {
    localStorage.removeItem('hc_token');
    localStorage.removeItem('hc_user');
    window.location.href = '../pages/login.html';
  },
  requireAuth() {
    if (!this.isLoggedIn()) {
      window.location.href = '../pages/login.html';
      return false;
    }
    return true;
  }
};

// ── HTTP Client ───────────────────────────────────────────────
async function apiCall(endpoint, options = {}) {
  const token = Auth.getToken();
  const headers = { 'Content-Type': 'application/json', ...options.headers };
  if (token) headers['Authorization'] = `Bearer ${token}`;

  const response = await fetch(`${API_BASE}${endpoint}`, {
    ...options, headers
  });

  const data = await response.json();

  if (!response.ok) {
    throw new Error(data.message || `HTTP ${response.status}`);
  }
  return data;
}

const api = {
  get:    (url)       => apiCall(url),
  post:   (url, body) => apiCall(url, { method: 'POST',   body: JSON.stringify(body) }),
  put:    (url, body) => apiCall(url, { method: 'PUT',    body: JSON.stringify(body) }),
  patch:  (url, body) => apiCall(url, { method: 'PATCH',  body: JSON.stringify(body) }),
  delete: (url)       => apiCall(url, { method: 'DELETE' }),
};

// ── Navbar builder ────────────────────────────────────────────
function buildNavbar(activePage = '') {
  const user = Auth.getUser();
  const navEl = document.getElementById('navbar');
  if (!navEl) return;

  const links = [
    { href: '../index.html',           label: 'Home',        key: 'home' },
    { href: './doctors.html',          label: 'Find Doctors', key: 'doctors' },
    { href: './book-appointment.html', label: 'Book',        key: 'book' },
    { href: './contact.html',          label: 'Contact',     key: 'contact' },
  ];

  const userArea = user
    ? `<li><a href="./appointment-history.html" class="${activePage === 'history' ? 'active' : ''}">My Appointments</a></li>
       <li><div class="nav-avatar" onclick="Auth.logout()" title="Logout (${user.email})">${user.firstName[0]}${user.lastName[0]}</div></li>`
    : `<li><a href="./login.html" class="${activePage === 'login' ? 'active' : ''}">Login</a></li>
       <li><a href="./register.html" class="nav-cta">Get Started</a></li>`;

  navEl.innerHTML = `
    <a class="navbar-brand" href="../index.html">
      <div class="brand-icon">✦</div>MediCare
    </a>
    <ul class="nav-links" id="navLinks">
      ${links.map(l => `<li><a href="${l.href}" class="${activePage === l.key ? 'active' : ''}">${l.label}</a></li>`).join('')}
      ${userArea}
    </ul>
    <div class="hamburger" id="hamburger">
      <span></span><span></span><span></span>
    </div>`;

  document.getElementById('hamburger')?.addEventListener('click', () => {
    document.getElementById('navLinks')?.classList.toggle('open');
  });
}

// ── Toast ─────────────────────────────────────────────────────
function showToast(message, type = 'success') {
  let container = document.getElementById('toast-container');
  if (!container) {
    container = document.createElement('div');
    container.id = 'toast-container';
    container.style.cssText = `
      position: fixed; bottom: 1.5rem; right: 1.5rem;
      z-index: 9999; display: flex; flex-direction: column; gap: .5rem;`;
    document.body.appendChild(container);
  }
  const icons = { success: '✓', error: '✕', info: 'ℹ' };
  const colors = { success: '#10B981', error: '#EF4444', info: '#3B82F6' };

  const toast = document.createElement('div');
  toast.style.cssText = `
    background: #1E293B; color: #fff; padding: .75rem 1.2rem;
    border-radius: 10px; display: flex; align-items: center; gap: .6rem;
    font-family: 'DM Sans',sans-serif; font-size: .88rem;
    border-left: 4px solid ${colors[type]}; min-width: 260px; max-width: 380px;
    box-shadow: 0 8px 30px rgba(0,0,0,.25);
    animation: slideIn .3s ease;`;
  toast.innerHTML = `<span style="color:${colors[type]};font-weight:700">${icons[type]}</span>${message}`;

  if (!document.getElementById('toast-anim')) {
    const style = document.createElement('style');
    style.id = 'toast-anim';
    style.textContent = `@keyframes slideIn{from{opacity:0;transform:translateX(20px)}to{opacity:1;transform:translateX(0)}}`;
    document.head.appendChild(style);
  }

  container.appendChild(toast);
  setTimeout(() => toast.remove(), 4000);
}

// ── Format helpers ────────────────────────────────────────────
function formatDate(dateStr) {
  if (!dateStr) return '—';
  return new Date(dateStr).toLocaleDateString('en-IN', {
    day: 'numeric', month: 'long', year: 'numeric'
  });
}

function formatTime(timeStr) {
  if (!timeStr) return '—';
  const [h, m] = timeStr.split(':');
  const date = new Date();
  date.setHours(+h, +m);
  return date.toLocaleTimeString('en-IN', { hour: '2-digit', minute: '2-digit', hour12: true });
}

function statusBadge(status) {
  const map = {
    PENDING:   'badge-pending',
    CONFIRMED: 'badge-confirmed',
    CANCELLED: 'badge-cancelled',
    COMPLETED: 'badge-completed',
    NO_SHOW:   'badge-no-show',
  };
  return `<span class="badge ${map[status] || ''}">${status}</span>`;
}

function buildFooter() {
  const el = document.getElementById('footer');
  if (!el) return;
  el.innerHTML = `
    <div class="container">
      <div class="footer-grid">
        <div>
          <div class="footer-brand">✦ MediCare</div>
          <p class="mt-2" style="font-size:.88rem;max-width:260px">
            Your trusted platform for easy, reliable healthcare appointment booking.
          </p>
        </div>
        <div>
          <div class="footer-title">Quick Links</div>
          <ul class="footer-links" style="font-size:.88rem">
            <li><a href="../index.html">Home</a></li>
            <li><a href="./doctors.html">Find Doctors</a></li>
            <li><a href="./book-appointment.html">Book Appointment</a></li>
          </ul>
        </div>
        <div>
          <div class="footer-title">Specialities</div>
          <ul class="footer-links" style="font-size:.88rem">
            <li><a href="#">Cardiology</a></li>
            <li><a href="#">Neurology</a></li>
            <li><a href="#">Pediatrics</a></li>
            <li><a href="#">Orthopedics</a></li>
          </ul>
        </div>
        <div>
          <div class="footer-title">Contact</div>
          <ul class="footer-links" style="font-size:.88rem">
            <li>📍 Pune, Maharashtra</li>
            <li>📞 +91 1800-000-0000</li>
            <li>✉ hello@medicare.in</li>
          </ul>
        </div>
      </div>
      <div class="footer-bottom">
        © ${new Date().getFullYear()} MediCare. All rights reserved.
      </div>
    </div>`;
}
