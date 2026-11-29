/* Payment lookup: by Payment ID or by Booking Reference. */
(function () {
  const { $, param } = App;
  const cfg = APP_CONFIG;

  function show(payments) {
    App.renderPayments($('historyBody'), payments);
    $('historyNotice').hidden = true;
    $('resultsWrap').hidden = false;
  }

  function problem(title, text) {
    $('resultsWrap').hidden = true;
    App.message($('historyNotice'), title, text, true);
  }

  async function lookup(path, demoFilter) {
    if (App.isDemo()) { show(App.demo.payments.filter(demoFilter)); return; }
    try {
      const r = await App.gateway(path);
      if (r.ok && r.data) { show(Array.isArray(r.data) ? r.data : [r.data]); return; }
      if (r.status === 404) problem('No payment found.', 'Check what you typed and try again.');
      else if (r.status === 401 || r.status === 403) problem('You are not allowed to view this payment.', 'Sign in with the account that made the booking.');
      else problem('The lookup failed.', 'The service returned status ' + r.status + '.');
    } catch (e) {
      problem('The payment service could not be reached.', 'Confirm that the API Gateway is running at ' + cfg.gatewayUrl + '.');
    }
  }

  function byId(id) { return lookup(cfg.api.paymentById(id), (p) => p.paymentId === id); }
  function byRef(ref) { return lookup(cfg.api.paymentByBooking(ref), (p) => p.bookingReference === ref); }

  function wire(formId, inputId, errId, run) {
    $(formId).addEventListener('submit', (e) => {
      e.preventDefault();
      const input = $(inputId);
      const value = input.value.trim();
      input.classList.toggle('is-invalid', value === '');
      $(errId).hidden = value !== '';
      if (value === '') { input.focus(); return; }
      run(value);
    });
  }

  wire('idForm', 'paymentId', 'idErr', byId);
  wire('refForm', 'bookingRef', 'refErr', byRef);

  const startRef = param('bookingRef');
  if (startRef) { $('bookingRef').value = startRef; byRef(startRef); }
})();
