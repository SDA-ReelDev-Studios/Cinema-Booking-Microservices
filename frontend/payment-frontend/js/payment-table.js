/* Renders payment rows into a table body. Shared by payment history and admin pages. */
window.App = window.App || {};
App.renderPayments = function (tbody, payments) {
  tbody.textContent = '';
  if (!payments.length) {
    const tr = document.createElement('tr');
    const td = document.createElement('td');
    td.colSpan = 7;
    td.className = 'empty-row';
    td.textContent = 'No payments to show.';
    tr.appendChild(td);
    tbody.appendChild(tr);
    return;
  }
  payments.forEach((p) => {
    const tr = document.createElement('tr');
    const cell = (child, cls) => {
      const td = document.createElement('td');
      if (cls) td.className = cls;
      if (typeof child === 'string') td.textContent = child; else td.appendChild(child);
      tr.appendChild(td);
    };
    cell(App.link(App.pageUrl('result', { paymentId: p.paymentId }), p.paymentId), 'num');
    cell(p.bookingReference || '-', 'num');
    cell(App.typeLabel(p.paymentType));
    cell(App.money(p.amount), 'num right');
    const pill = document.createElement('span');
    const status = String(p.status || '').toUpperCase();
    pill.className = 'status-pill ' + status.toLowerCase();
    pill.textContent = status || '-';
    cell(pill);
    cell(p.transactionReference || '-', 'num');
    cell(App.dateTime(p.createdAt), 'num');
    tbody.appendChild(tr);
  });
};
