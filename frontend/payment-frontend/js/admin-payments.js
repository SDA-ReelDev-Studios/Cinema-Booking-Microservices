/* Admin payments page: lists every payment, with a status filter and a booking reference search. */
(function () {
  const { $ } = App;
  const cfg = APP_CONFIG;
  let all = [];

  function visible() {
    const status = $('statusFilter').value;
    const q = $('refSearch').value.trim().toLowerCase();
    return all.filter((p) => (!status || String(p.status).toUpperCase() === status) &&
      (!q || String(p.bookingReference || '').toLowerCase().includes(q)));
  }

  function draw() {
    const rows = visible();
    App.renderPayments($('adminBody'), rows);
    const paid = rows.filter((p) => String(p.status).toUpperCase() === 'SUCCESS').reduce((s, p) => s + Number(p.amount || 0), 0);
    $('totalsLine').textContent = rows.length + ' of ' + all.length + ' payments shown. Successful payments in this view: ' + App.money(paid) + '.';
  }

  function blocked(title, text, loginLink) {
    const el = $('adminNotice');
    App.message(el, title, text, true);
    if (loginLink) { el.append(' '); el.appendChild(App.link(cfg.pages.login, 'Sign in.')); }
    $('adminTools').hidden = true;
  }

  async function load() {
    if (App.isDemo()) {
      all = App.demo.payments.slice();
      $('adminTools').hidden = false;
      draw();
      return;
    }
    if (!App.token()) { blocked('You are not signed in.', 'Cinema Administrators must sign in to see all payments.', true); return; }
    try {
      const r = await App.gateway(cfg.api.payments);
      if (r.status === 401) { blocked('Your session has ended.', 'Sign in again to continue.', true); return; }
      if (r.status === 403) { blocked('This page is for Cinema Administrators.', 'Your account does not have access to all payments.'); return; }
      if (!r.ok) { blocked('The payments could not be loaded.', 'The service returned status ' + r.status + '.'); return; }
      all = Array.isArray(r.data) ? r.data : (r.data && r.data.content) || [];
      all.sort((a, b) => String(b.createdAt).localeCompare(String(a.createdAt)));
      $('adminTools').hidden = false;
      draw();
    } catch (e) {
      blocked('The payment service could not be reached.', 'Confirm that the API Gateway is running at ' + cfg.gatewayUrl + '.');
    }
  }

  $('statusFilter').addEventListener('change', draw);
  $('refSearch').addEventListener('input', draw);
  $('clearFilters').addEventListener('click', () => { $('statusFilter').value = ''; $('refSearch').value = ''; draw(); });
  load();
})();
