window.APP_CONFIG = {
  // As there is no Gateway now, leave it empty,
  // directly specify the Port in the api below
  gatewayUrl: '', 
  currency: 'RM',
  currencyCode: 'MYR',
  holdSeconds: 300,
  pages: {
    seatSelection: '../seat-selection.html',
    checkout: 'checkout.html',
    result: 'payment-result.html',
    history: 'payment-history.html',
    admin: 'admin-payments.html',
    confirmation: 'booking-confirmation.html',
    login: 'login.html'
  },
  api: {
    // booking service (8085)
    booking: (ref) => 'http://localhost:8085/api/bookings/' + encodeURIComponent(ref),
    
    // payment Service (8086)
    payments: 'http://localhost:8086/api/payments',
    paymentById: (id) => 'http://localhost:8086/api/payments/' + encodeURIComponent(id),
    paymentByBooking: (ref) => 'http://localhost:8086/api/payments/booking/' + encodeURIComponent(ref)
  }
};