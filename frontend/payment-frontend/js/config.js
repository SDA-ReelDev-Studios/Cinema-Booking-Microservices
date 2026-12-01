/* frontend only talks to the API Gateway. */
window.APP_CONFIG = {
  gatewayUrl: 'http://localhost:8086',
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
    // no booking serice yet***
    booking: (ref) => '/api/bookings/' + encodeURIComponent(ref), 
    
    // Payment
    payments: '/api/payments',
    paymentById: (id) => '/api/payments/' + encodeURIComponent(id),
    paymentByBooking: (ref) => '/api/payments/booking/' + encodeURIComponent(ref)
  }
};