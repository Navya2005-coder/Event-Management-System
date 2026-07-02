/* ================================================================
   Event Management System – JavaScript Utilities & Validation
   ================================================================ */

// ── Session / Auth Helpers ───────────────────────────────────────
const Session = {
  set(user) { localStorage.setItem('ems_user', JSON.stringify(user)); },
  get()     { try { return JSON.parse(localStorage.getItem('ems_user')); } catch { return null; } },
  clear()   { localStorage.removeItem('ems_user'); },
  isLoggedIn() { return !!this.get(); },
  isAdmin()    { const u = this.get(); return u && u.role === 'admin'; }
};

// ── Toast Notifications ──────────────────────────────────────────
const Toast = {
  container: null,
  init() {
    if (!this.container) {
      this.container = document.createElement('div');
      this.container.className = 'toast-container';
      document.body.appendChild(this.container);
    }
  },
  show(message, type = 'info', duration = 3500) {
    this.init();
    const icons = { success: '✓', error: '✕', info: 'ℹ' };
    const t = document.createElement('div');
    t.className = `toast ${type}`;
    t.innerHTML = `<span>${icons[type] || 'ℹ'}</span><span>${message}</span>`;
    this.container.appendChild(t);
    setTimeout(() => { t.style.opacity = '0'; t.style.transition = 'opacity 0.3s'; setTimeout(() => t.remove(), 300); }, duration);
  },
  success(msg) { this.show(msg, 'success'); },
  error(msg)   { this.show(msg, 'error'); },
  info(msg)    { this.show(msg, 'info'); }
};

// ── Form Validation ──────────────────────────────────────────────
const Validator = {
  rules: {
    required:  (v) => v.trim() !== '',
    email:     (v) => /^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(v),
    minLen:    (v, n) => v.trim().length >= n,
    maxLen:    (v, n) => v.trim().length <= n,
    phone:     (v) => /^[6-9]\d{9}$/.test(v.replace(/\s/g, '')),
    password:  (v) => v.length >= 6,
    match:     (v, other) => v === other,
    future:    (v) => new Date(v) >= new Date(new Date().toDateString()),
    positive:  (v) => parseInt(v) > 0,
  },

  messages: {
    required:  'This field is required.',
    email:     'Please enter a valid email address.',
    phone:     'Enter a valid 10-digit Indian mobile number.',
    password:  'Password must be at least 6 characters.',
    minLen:    (n) => `Must be at least ${n} characters.`,
    maxLen:    (n) => `Must not exceed ${n} characters.`,
    match:     'Passwords do not match.',
    future:    'Date must be today or in the future.',
    positive:  'Must be a positive number.',
  },

  /** Validate a single field; returns error string or null. */
  validateField(value, fieldRules) {
    for (const rule of fieldRules) {
      const [name, param] = Array.isArray(rule) ? rule : [rule];
      const fn = this.rules[name];
      if (!fn) continue;
      const pass = param !== undefined ? fn(value, param) : fn(value);
      if (!pass) {
        const msg = this.messages[name];
        return typeof msg === 'function' ? msg(param) : msg;
      }
    }
    return null;
  },

  /** Attach live validation to a form.
   *  fieldMap: { fieldId: [rules...] }
   *  Returns a validate() function that checks all fields.
   */
  attach(formId, fieldMap) {
    const form = document.getElementById(formId);
    if (!form) return () => false;

    // Attach blur listeners
    Object.entries(fieldMap).forEach(([id, rules]) => {
      const el = document.getElementById(id);
      if (!el) return;
      el.addEventListener('blur', () => this._showFieldState(el, rules, fieldMap));
      el.addEventListener('input', () => {
        if (el.classList.contains('error')) this._showFieldState(el, rules, fieldMap);
      });
    });

    // Return a validate-all function
    return () => {
      let valid = true;
      Object.entries(fieldMap).forEach(([id, rules]) => {
        const el = document.getElementById(id);
        if (!el) return;
        const err = this._showFieldState(el, rules, fieldMap);
        if (err) valid = false;
      });
      return valid;
    };
  },

  _showFieldState(el, rules, fieldMap) {
    // resolve 'match' rule param to the other field's value
    const resolvedRules = rules.map(r => {
      if (r === 'match' || (Array.isArray(r) && r[0] === 'match')) {
        const otherId = Array.isArray(r) ? r[1] : Object.keys(fieldMap).find(k => k.includes('password') && k !== el.id);
        const otherEl = document.getElementById(otherId);
        return ['match', otherEl ? otherEl.value : ''];
      }
      return r;
    });
    const err = this.validateField(el.value, resolvedRules);
    const errEl = el.parentElement.querySelector('.error-msg');
    if (err) {
      el.classList.add('error');
      if (errEl) { errEl.textContent = err; errEl.classList.add('visible'); }
    } else {
      el.classList.remove('error');
      if (errEl) errEl.classList.remove('visible');
    }
    return err;
  }
};

// ── API Helper (talks to Java Servlet backend) ───────────────────
const API = {
  base: '',   // VS Code HttpServer serves API at root, e.g. http://localhost:8080/api/...

  async request(url, method = 'GET', body = null) {
    const opts = {
      method,
      headers: { 'Content-Type': 'application/json' },
    };
    if (body) opts.body = JSON.stringify(body);
    const res = await fetch(this.base + url, opts);
    if (!res.ok) throw new Error(`HTTP ${res.status}`);
    return res.json();
  },

  // User endpoints
  register:    (data)    => API.request('/api/users/register',     'POST', data),
  login:       (data)    => API.request('/api/users/login',        'POST', data),
  adminLogin:  (data)    => API.request('/api/users/admin-login',  'POST', data),
  getProfile:  (id)      => API.request(`/api/users/${id}`),
  updateProfile:(id, d)  => API.request(`/api/users/${id}`,        'PUT', d),
  getAllUsers:  ()        => API.request('/api/users'),
  deleteUser:  (id)      => API.request(`/api/users/${id}`,        'DELETE'),

  // Event endpoints
  getEvents:   (q='')    => API.request(`/api/events${q ? '?q='+encodeURIComponent(q) : ''}`),
  getEvent:    (id)      => API.request(`/api/events/${id}`),
  createEvent: (data)    => API.request('/api/events',             'POST', data),
  updateEvent: (id, d)   => API.request(`/api/events/${id}`,       'PUT', d),
  deleteEvent: (id)      => API.request(`/api/events/${id}`,       'DELETE'),
  searchEvents:(q, type) => API.request(`/api/events/search?q=${encodeURIComponent(q)}&type=${type}`),

  // Booking endpoints
  bookEvent:     (data)  => API.request('/api/bookings',           'POST', data),
  cancelBooking: (id)    => API.request(`/api/bookings/${id}`,     'DELETE'),
  myBookings:    (uid)   => API.request(`/api/bookings/user/${uid}`),
  allBookings:   ()      => API.request('/api/bookings'),
};

// ── Navbar Active Link ───────────────────────────────────────────
function setActiveNav() {
  const path = window.location.pathname.split('/').pop();
  document.querySelectorAll('.nav-links a').forEach(a => {
    a.classList.toggle('active', a.getAttribute('href') === path);
  });
}

// ── Mobile hamburger ──────────────────────────────────────────────
function initHamburger() {
  const btn = document.querySelector('.hamburger');
  const links = document.querySelector('.nav-links');
  if (btn && links) {
    btn.addEventListener('click', () => links.classList.toggle('open'));
  }
}

// ── Render Navbar based on session ───────────────────────────────
function renderNavAuth() {
  const authZone = document.getElementById('nav-auth');
  if (!authZone) return;
  const user = Session.get();
  if (user) {
    authZone.innerHTML = `
      <span style="color:var(--text-secondary);font-size:.85rem">Hi, ${user.name.split(' ')[0]}</span>
      <a href="${user.role==='admin'?'admin-dashboard.html':'my-bookings.html'}" class="btn btn-outline btn-sm">Dashboard</a>
      <button class="btn btn-sm" onclick="logout()" style="background:rgba(248,81,73,.12);color:var(--danger);border:1px solid var(--danger)">Logout</button>`;
  } else {
    authZone.innerHTML = `
      <a href="login.html" class="btn btn-outline btn-sm">Login</a>
      <a href="register.html" class="btn btn-primary btn-sm">Sign Up</a>`;
  }
}

function logout() {
  Session.clear();
  Toast.info('You have been logged out.');
  setTimeout(() => window.location.href = 'index.html', 800);
}

// ── Date Formatting ───────────────────────────────────────────────
function fmtDate(dateStr) {
  if (!dateStr) return '—';
  return new Date(dateStr).toLocaleDateString('en-IN', { day:'numeric', month:'short', year:'numeric' });
}

// ── Capacity fill colour ──────────────────────────────────────────
function capacityColor(pct) {
  if (pct >= 90) return 'var(--danger)';
  if (pct >= 70) return 'var(--warning)';
  return 'linear-gradient(90deg, var(--accent), var(--accent-light))';
}

// ── Modal helper ──────────────────────────────────────────────────
function openModal(id)  { document.getElementById(id)?.classList.add('open'); }
function closeModal(id) { document.getElementById(id)?.classList.remove('open'); }

// ── Guard: redirect if not logged in ─────────────────────────────
function requireLogin(redirectTo = 'login.html') {
  if (!Session.isLoggedIn()) { window.location.href = redirectTo; return false; }
  return true;
}
function requireAdmin(redirectTo = 'login.html') {
  if (!Session.isAdmin()) { window.location.href = redirectTo; return false; }
  return true;
}

// ── Init on every page ────────────────────────────────────────────
document.addEventListener('DOMContentLoaded', () => {
  renderNavAuth();
  setActiveNav();
  initHamburger();
});
