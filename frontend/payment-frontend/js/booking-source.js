/* Where the checkout page gets its booking details.
   1. The Booking service (8085), once seat selection creates real bookings there.
   2. Otherwise the booking that seat-selection.html saved in sessionStorage when it locked the seats. */
window.App = window.App || {};
App.bookingSource = (function () {
  const cfg = window.APP_CONFIG;
  const HOLD_MS = (cfg.holdSeconds || 300) * 1000;

  function readPending(bookingRef) {
    try {
      const saved = JSON.parse(sessionStorage.getItem('pendingBooking'));
      return saved && saved.bookingRef === bookingRef ? saved : null;
    } catch (e) {
      return null;
    }
  }

  /* The seat service returns its expiry time without a time zone, so it cannot be compared with the
     browser clock safely. Count the hold from the first time this tab opened checkout instead. */
  function holdEndsAt(bookingRef) {
    const key = 'holdStartedAt:' + bookingRef;
    let started = Number(sessionStorage.getItem(key));
    if (!started) {
      started = Date.now();
      sessionStorage.setItem(key, String(started));
    }
    return new Date(started + HOLD_MS).toISOString();
  }

  async function getJson(url) {
    try {
      const r = await App.gateway(url);
      return r.ok ? r.data : null;
    } catch (e) {
      return null;
    }
  }

  async function fromSeatSelection(pending) {
    const raw = {
      bookingReference: pending.bookingRef,
      showtimeId: pending.showtimeId,
      seatNumbers: pending.seatNumbers,
      totalAmount: pending.totalAmount,
      holdExpiresAt: holdEndsAt(pending.bookingRef),
      cinema: 'ReelDev Cinema'
    };
    const showtime = await getJson(cfg.api.showtime(pending.showtimeId));
    if (showtime) {
      raw.showTime = showtime.startTime;
      raw.hall = 'Hall ' + showtime.hallId;
      const movie = await getJson(cfg.api.movie(showtime.movieId));
      if (movie) {
        raw.movieTitle = movie.title;
        raw.rating = movie.ageRating;
        raw.posterUrl = movie.posterUrl;
      }
    }
    return raw;
  }

  async function load(bookingRef) {
    const booking = await getJson(cfg.api.booking(bookingRef));
    if (booking) return { raw: booking, source: 'booking-service' };

    const pending = readPending(bookingRef);
    if (pending) return { raw: await fromSeatSelection(pending), source: 'seat-selection' };

    return null;
  }

  return { load };
})();