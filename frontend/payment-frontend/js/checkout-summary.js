/* Order summary and seat hold timer for the checkout page. */
window.App = window.App || {};
App.summary = (function () {
  const $ = App.$;

  function normalise(b) {
    const seats = Array.isArray(b.seats) ? b.seats : [];
    const subtotal = b.ticketSubtotal != null ? Number(b.ticketSubtotal) : seats.reduce((s, x) => s + Number(x.price || 0), 0);
    const fee = Number(b.bookingFee || 0);
    const tax = Number(b.tax || 0);
    const total = b.totalAmount != null ? Number(b.totalAmount) : b.total != null ? Number(b.total) : subtotal + fee + tax;
    return Object.assign({}, b, { seats, subtotal, fee, tax, total });
  }

  function seatLines(seats) {
    const groups = new Map();
    seats.forEach((s) => {
      const key = s.row + '|' + (s.category || 'Standard');
      if (!groups.has(key)) groups.set(key, { row: s.row, category: s.category || 'Standard', nums: [] });
      groups.get(key).nums.push(Number(s.number));
    });
    return [...groups.values()].map((g) => {
      g.nums.sort((a, b) => a - b);
      const parts = [];
      let start = g.nums[0], prev = start;
      for (let i = 1; i <= g.nums.length; i++) {
        const n = g.nums[i];
        if (n !== prev + 1) { parts.push(start === prev ? String(start) : start + '\u2013' + prev); start = n; }
        prev = n;
      }
      const label = g.nums.length > 1 ? 'Seats' : 'Seat';
      return { text: 'Row ' + g.row + ', ' + label + ' ' + parts.join(', '), category: g.category };
    });
  }

  function initials(title) {
    return (title || 'CB').split(/\s+/).filter(Boolean).slice(0, 2).map((w) => w[0].toUpperCase()).join('');
  }

  function render(b) {
    $('movieTitle').textContent = b.movieTitle || 'Your booking';
    $('badgeLine').textContent = [b.rating, b.format].filter(Boolean).join(' \u2022 ');
    $('mCinema').textContent = b.cinema || '-';
    $('mHall').textContent = b.hall || '-';
    $('mDate').textContent = b.showDate || '-';
    $('mTime').textContent = b.showTime || '-';
    $('mRef').textContent = b.bookingReference || '-';

    const poster = $('poster');
    poster.textContent = initials(b.movieTitle);
    if (b.posterUrl) {
      const img = new Image();
      img.alt = '';
      img.onload = () => { poster.textContent = ''; poster.appendChild(img); };
      img.src = b.posterUrl;
    }

    const list = $('seatList');
    list.textContent = '';
    seatLines(b.seats).forEach((g) => {
      const p = document.createElement('p');
      p.className = 'seat-line num';
      p.append(g.text + ' ');
      const span = document.createElement('span');
      span.textContent = '\u2022 ' + g.category;
      p.appendChild(span);
      list.appendChild(p);
    });
    if (!b.seats.length) list.textContent = 'No seats found for this booking.';

    $('rSubtotal').textContent = App.money(b.subtotal);
    $('rFee').textContent = App.money(b.fee);
    $('rTax').textContent = App.money(b.tax);
    $('rTotal').textContent = App.money(b.total);
    $('payLabel').textContent = 'Pay ' + App.money(b.total);

    const back = b.showtimeId && b.showtimeId !== 'demo' ? '?showtimeId=' + encodeURIComponent(b.showtimeId) : '';
    $('backLink').href = APP_CONFIG.pages.seatSelection + back;
  }

  function startTimer(endsAt, onExpire) {
    let done = false;
    const tick = () => {
      const left = Math.max(0, Math.round((endsAt - Date.now()) / 1000));
      $('holdTimer').textContent = String(Math.floor(left / 60)).padStart(2, '0') + ':' + String(left % 60).padStart(2, '0');
      if (left === 0 && !done) { done = true; onExpire(); }
    };
    tick();
    setInterval(tick, 1000);
  }

  return { normalise, render, startTimer };
})();
