/* Payment result page: shows one payment, found by paymentId or by bookingRef. */
(function () {
  const { $, param } = App;
  const cfg = APP_CONFIG;
  const paymentId = param('paymentId');
  const bookingRef = param('bookingRef');

  function row(label, value, cls) {
    const wrap = document.createElement('div');
    const dt = document.createElement('dt');
    dt.textContent = label;
    const dd = document.createElement('dd');
    dd.textContent = value;
    if (cls) dd.className = cls;
    wrap.append(dt, dd);
    return wrap;
  }

  function actions(children) {
    const box = $('resultActions');
    box.textContent = '';
    children.forEach((c) => box.appendChild(c));
  }

  function render(p) {
    const status = String(p.status || '').toUpperCase();
    const ok = status === 'SUCCESS';
    $('resultTitle').textContent = ok ? 'Payment received' : status === 'FAILED' ? 'Payment not completed' : 'Payment pending';
    $('resultText').textContent = ok
      ? 'Your booking is being confirmed. Your QR tickets will be sent to the email address and mobile number you gave.'
      : status === 'FAILED'
        ? 'The payment did not go through and the booking is not confirmed. Your seats may already be released, so you might need to choose them again.'
        : 'The payment is still being processed. Check again in a moment.';

    const list = $('resultDetails');
    list.textContent = '';
    list.append(
      row('Status', status || '-'),
      row('Payment ID', p.paymentId || '-', 'num'),
      row('Booking reference', p.bookingReference || '-', 'num'),
      row('Payment method', App.typeLabel(p.paymentType)),
      row('Amount', App.money(p.amount), 'num')
    );
    if (p.transactionReference) list.append(row('Transaction reference', p.transactionReference, 'num'));
    list.append(row('Date and time', App.dateTime(p.createdAt), 'num'));
    $('resultPanel').hidden = false;

    const ref = p.bookingReference || bookingRef || '';
    if (ok) {
      // The confirmation page reads "bookingId" and accepts either the numeric id or the booking reference.
      // Start with the reference, then swap in the real id once the Booking service tells us what it is.
      const a = App.link(App.pageUrl('confirmation', { bookingId: ref }), 'View booking confirmation');
      a.className = 'btn-pay';
      actions([a]);
      if (ref && !App.isDemo()) {
        App.gateway(cfg.api.booking(ref)).then((r) => {
          if (r.ok && r.data && r.data.bookingId) {
            a.href = App.pageUrl('confirmation', { bookingId: r.data.bookingId });
          }
        }).catch(() => { /* keep the reference link */ });
      }
    } else {
      const retry = App.link(App.pageUrl('checkout', { bookingRef: ref }), 'Try payment again');
      retry.className = 'btn-pay';
      const back = App.link(cfg.pages.seatSelection, 'Return to seat selection');
      back.className = 'btn-line';
      actions([retry, back]);
    }
  }

  function fail(title, text) {
    App.message($('resultNotice'), title, text, true);
    $('resultTitle').textContent = 'Payment not found';
    $('resultText').textContent = '';
  }

  async function load() {
    if (!paymentId && !bookingRef) { fail('No payment given.', 'Open this page from checkout, or look up a payment in payment history.'); return; }

    if (App.isDemo()) {
      let p = null;
      try { p = JSON.parse(sessionStorage.getItem('demoPayment')); } catch (e) { /* none stored */ }
      render(p || App.demo.payments.find((x) => x.paymentId === paymentId) || App.demo.payments[0]);
      return;
    }

    try {
      const path = paymentId ? cfg.api.paymentById(paymentId) : cfg.api.paymentByBooking(bookingRef);
      const r = await App.gateway(path);
      const found = Array.isArray(r.data) ? r.data[r.data.length - 1] : r.data;
      if (r.ok && found) { render(found); return; }
      if (r.status === 401 || r.status === 403) fail('You are not allowed to view this payment.', 'Sign in with the account that made the booking.');
      else if (r.status === 404) fail('We could not find that payment.', 'Check the payment ID or booking reference.');
      else fail('The payment could not be loaded.', 'The service returned status ' + r.status + '.');
    } catch (e) {
      fail('The payment service could not be reached.', 'Confirm that the API Gateway is running at ' + cfg.gatewayUrl + '.');
    }
  }

  load();
})();
