/* Checkout page: form behaviour and payment request. */
(function () {
  const { $, param, money } = App;
  const cfg = APP_CONFIG;

const bookingRef = param('bookingRef');  
const demo = false; // disable demo mode, use real api

  let booking = null;
  let expired = false;
  let busy = false;
  let key = newKey();

  function newKey() {
    return window.crypto && crypto.randomUUID ? crypto.randomUUID() : 'key-' + Date.now() + '-' + Math.random().toString(16).slice(2);
  }

  const method = () => document.querySelector('input[name="method"]:checked').value;

  /* ---- payment method panels ---- */
  document.querySelectorAll('input[name="method"]').forEach((radio) => {
    radio.addEventListener('change', () => {
      document.querySelectorAll('.method').forEach((m) => {
        const on = m.dataset.method === method();
        m.classList.toggle('active', on);
        m.querySelector('.method-body').hidden = !on;
      });
      $('payError').hidden = true;
    });
  });

  /* ---- input formatting ---- */
  $('cardNumber').addEventListener('input', (e) => {
    e.target.value = e.target.value.replace(/\D/g, '').slice(0, 19).replace(/(.{4})/g, '$1 ').trim();
  });
  $('cardExpiry').addEventListener('input', (e) => {
    let d = e.target.value.replace(/\D/g, '').slice(0, 4);
    if (d.length >= 3) d = d.slice(0, 2) + '/' + d.slice(2);
    e.target.value = d;
  });
  $('cardCvc').addEventListener('input', (e) => { e.target.value = e.target.value.replace(/\D/g, '').slice(0, 4); });

  /* ---- validation ---- */
  function fieldsFor(m) {
    const base = ['email', 'phone'];
    if (m === 'CARD') return base.concat(['cardName', 'cardNumber', 'cardExpiry', 'cardCvc']);
    if (m === 'E_WALLET') return base.concat(['walletProvider']);
    return base.concat(['bankName']);
  }

  function check(id) {
    const el = $(id);
    const ok = App.validators[id](el.value);
    el.classList.toggle('is-invalid', !ok);
    el.setAttribute('aria-invalid', ok ? 'false' : 'true');
    return ok;
  }

  Object.keys(App.validators).forEach((id) => {
    const el = $(id);
    el.addEventListener('blur', () => { if (el.value !== '' || el.classList.contains('is-invalid')) check(id); });
    ['input', 'change'].forEach((ev) => el.addEventListener(ev, () => { if (el.classList.contains('is-invalid')) check(id); }));
  });

  /* ---- request ---- */
  function buildRequest() {
    const m = method();
    const req = {
      bookingReference: booking.bookingReference,
      amount: Number(booking.total.toFixed(2)),
      paymentType: m,
      customerEmail: $('email').value.trim(),
      customerPhone: $('phone').value.replace(/[\s\-()]/g, '')
    };
    // Lets the notification service know whose payment this is.
    try {
      const user = JSON.parse(localStorage.getItem('movie_user'));
      if (user && user.id) req.userId = Number(user.id);
    } catch (e) { /* not signed in */ }
    // The full card number and CVC stay in the browser. Only the last four digits are sent.
    if (m === 'CARD') {
      req.cardholderName = $('cardName').value.trim();
      req.cardLast4 = $('cardNumber').value.replace(/\s/g, '').slice(-4);
    }
    if (m === 'E_WALLET') req.provider = $('walletProvider').value;
    if (m === 'ONLINE_BANKING') req.provider = $('bankName').value;
    return req;
  }

  function setBusy(on) {
    busy = on;
    $('payBtn').disabled = on || expired;
    $('payLabel').textContent = on ? 'Processing payment' : 'Pay ' + money(booking.total);
  }

  function showError(title, text, extraLink) {
    const el = $('payError');
    App.message(el, title, text, true);
    if (extraLink) { el.append(' '); el.appendChild(extraLink); }
    el.scrollIntoView({ block: 'nearest', behavior: 'smooth' });
  }

  $('payForm').addEventListener('submit', async (e) => {
    e.preventDefault();
    if (busy || expired || !booking) return;
    $('payError').hidden = true;

    const results = fieldsFor(method()).map((id) => [id, check(id)]);
    const bad = results.find((r) => !r[1]);
    if (bad) { $(bad[0]).focus(); return; }

    setBusy(true);
    const req = buildRequest();
    try {
      // call Payment API
      const r = await App.gateway(cfg.api.payments, {
        method: 'POST', 
        headers: { 'Idempotency-Key': key }, 
        body: JSON.stringify(req)
      });
      const d = r.data || {};
      
      // if success, jump to result page
      if (r.ok && d.paymentId) {
        location.href = App.pageUrl('result', { paymentId: d.paymentId });
        return;
      }
      
      // handle error
      if (r.status === 409) {
        showError('This booking has already been paid.', 'You can check the payment in', App.link(App.pageUrl('history', { bookingRef: booking.bookingReference }), 'payment history.'));
      } else {
        key = newKey(); // a new attempt after an error response needs a new key
        showError('Payment could not be processed.', d.message || 'The payment service returned an error. Try again while your seats are held.');
      }
    } catch (err) {
      showError('The payment service could not be reached.', 'Check your connection and try again. Confirm that the Payment service (port 8086) is running.');
    }
    setBusy(false);
  });

  /* ---- start ---- */
  function onExpire() {
    expired = true;
    $('holdBox').classList.add('expired');
    $('payBtn').disabled = true;
    App.message($('pageNotice'), 'Your seat hold has ended.', 'The seats were released for other customers. Go back to seat selection to choose seats again.', true);
  }

    (async function init() {
    let raw;
    
    // If the URL does not contain a bookingRef, block it 
    if (!bookingRef) {
        $('movieTitle').textContent = 'No booking found';
        $('payBtn').disabled = true;
        App.message($('pageNotice'), 'Missing booking reference.', 'Please select seats first.', true);
        return;
    }

    try {
      // Booking service first; if it has no record, use the seats saved by seat-selection.html
      const found = await App.bookingSource.load(bookingRef);
      if (!found) {
        throw new Error('No booking details found for ' + bookingRef);
      }
      raw = found.raw;

      const note = $('demoNote');
      if (note) {
        note.hidden = found.source !== 'seat-selection';
        note.textContent = 'These details come from the seats you just locked. The Booking service has no record of this reference yet.';
      }

    } catch (err) {
      console.error(err);
      $('movieTitle').textContent = 'Booking not available';
      $('payBtn').disabled = true;
      App.message($('pageNotice'), 'The booking could not be loaded.', 'Open this page from the seat selection page, or check that the Booking service (8085) is running.', true);
      return;
    }

    booking = App.summary.normalise(raw);
    App.summary.render(booking);
    
    if (raw.email && !$('email').value) $('email').value = raw.email;
    
    const fromServer = raw.holdExpiresAt ? Date.parse(raw.holdExpiresAt) : NaN;
    App.summary.startTimer(Number.isFinite(fromServer) ? fromServer : Date.now() + cfg.holdSeconds * 1000, onExpire);
  })();
})();