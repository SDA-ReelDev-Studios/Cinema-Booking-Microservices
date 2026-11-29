/* Shared helpers used by every page. Load config.js first. */
(function () {
  const cfg = window.APP_CONFIG;
  const App = (window.App = window.App || {});

  App.$ = (id) => document.getElementById(id);
  App.param = (name) => new URLSearchParams(location.search).get(name);
  App.isDemo = () => App.param('demo') === '1';
  App.money = (n) => cfg.currency + ' ' + Number(n || 0).toFixed(2);

  App.dateTime = (iso) => {
    const d = new Date(iso);
    if (isNaN(d)) return '-';
    return d.toLocaleString('en-MY', { day: '2-digit', month: 'short', year: 'numeric', hour: '2-digit', minute: '2-digit' });
  };

  App.typeLabel = (t) => ({ CARD: 'Credit or debit card', E_WALLET: 'E-wallet', ONLINE_BANKING: 'Online banking' }[t] || t || '-');

  App.pageUrl = (name, params) => {
    const q = new URLSearchParams(params || {});
    if (App.isDemo()) q.set('demo', '1');
    const s = q.toString();
    return cfg.pages[name] + (s ? '?' + s : '');
  };

  App.token = () => {
    try { return localStorage.getItem('token'); } catch (e) { return null; }
  };

  /* Reads the role from the JWT payload. This only decides what the page shows;
     the Payment Service still enforces access on the server. */
  App.role = () => {
    const t = App.token();
    if (!t) return '';
    try {
      const body = t.split('.')[1].replace(/-/g, '+').replace(/_/g, '/');
      const p = JSON.parse(atob(body));
      const r = p.role || (Array.isArray(p.roles) ? p.roles[0] : p.roles) || '';
      return String(r).replace(/^ROLE_/, '').toUpperCase();
    } catch (e) { return ''; }
  };

  App.gateway = async (path, options) => {
    const opts = options || {};
    const headers = Object.assign({ 'Content-Type': 'application/json' }, opts.headers || {});
    const token = App.token();
    if (token) headers.Authorization = 'Bearer ' + token;
    const res = await fetch(cfg.gatewayUrl + path, Object.assign({}, opts, { headers }));
    let data = null;
    try { data = await res.json(); } catch (e) { /* empty body */ }
    return { ok: res.ok, status: res.status, data };
  };

  /* Writes a notice with a bold title and plain text. Uses textContent, never innerHTML. */
  App.message = (el, title, text, isError) => {
    el.textContent = '';
    const s = document.createElement('strong');
    s.textContent = title;
    el.append(s, ' ' + text);
    el.classList.toggle('is-error', !!isError);
    el.hidden = false;
  };

  App.link = (href, text) => {
    const a = document.createElement('a');
    a.href = href;
    a.textContent = text;
    return a;
  };

  App.initNav = () => {
    const admin = document.querySelector('[data-admin-only]');
    if (admin && (App.role() === 'ADMIN' || App.isDemo())) admin.hidden = false;
    document.querySelectorAll('[data-keep-demo]').forEach((a) => {
      if (App.isDemo()) a.href += (a.href.includes('?') ? '&' : '?') + 'demo=1';
    });
  };

  document.addEventListener('DOMContentLoaded', App.initNav);
})();
