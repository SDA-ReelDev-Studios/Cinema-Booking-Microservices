/* Field rules for the checkout form. Each rule returns true when the value is acceptable. */
window.App = window.App || {};
App.validators = (function () {
  function luhn(num) {
    let sum = 0, alt = false;
    for (let i = num.length - 1; i >= 0; i--) {
      let n = Number(num[i]);
      if (alt) { n *= 2; if (n > 9) n -= 9; }
      sum += n;
      alt = !alt;
    }
    return sum % 10 === 0;
  }

  function expiry(v) {
    const m = v.match(/^(\d{2})\/(\d{2})$/);
    if (!m) return false;
    const month = Number(m[1]), year = 2000 + Number(m[2]);
    if (month < 1 || month > 12) return false;
    const now = new Date();
    return year > now.getFullYear() || (year === now.getFullYear() && month >= now.getMonth() + 1);
  }

  return {
    email: (v) => /^[^\s@]+@[^\s@]+\.[^\s@]{2,}$/.test(v.trim()),
    phone: (v) => /^\+?\d{8,15}$/.test(v.replace(/[\s\-()]/g, '')),
    cardName: (v) => v.trim().length >= 2,
    cardNumber: (v) => { const d = v.replace(/\s/g, ''); return /^\d{13,19}$/.test(d) && luhn(d); },
    cardExpiry: expiry,
    cardCvc: (v) => /^\d{3,4}$/.test(v),
    walletProvider: (v) => v !== '',
    bankName: (v) => v !== ''
  };
})();
