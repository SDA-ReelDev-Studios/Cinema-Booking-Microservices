/* frontend only talks to the API Gateway. */
window.APP_CONFIG = {
  gatewayUrl: 'http://localhost:8086',
  currency: 'RM',
  currencyCode: 'MYR',
  holdSeconds: 300,
  pages: {
    seatSelection: 'payment-frontend/seat-selection.html',
    checkout: 'payment-frontend/checkout.html',
    result: 'payment-frontend/payment-result.html',
    history: 'payment-frontend/payment-history.html',
    admin: 'payment-frontend/admin-payments.html',
    confirmation: 'payment-frontend/booking-confirmation.html',
    login: 'payment-frontend/login.html'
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