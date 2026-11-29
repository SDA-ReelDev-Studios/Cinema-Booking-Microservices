/* Sample data for demo mode (add ?demo=1 to any page). No request is sent to the gateway. */
window.App = window.App || {};
App.demo = {
  booking: {
    bookingReference: 'BK-20261128-0042', showtimeId: 'demo',
    movieTitle: 'The Last Reel', posterUrl: '', rating: 'PG-13', format: 'IMAX 2D',
    cinema: 'Cinema Booking Gurney Plaza', hall: 'Hall 3',
    showDate: 'Sat, 28 Nov 2026', showTime: '8:30 PM',
    seats: [
      { row: 'G', number: 11, category: 'Standard Adult', price: 15.0 },
      { row: 'G', number: 12, category: 'Standard Adult', price: 15.0 }
    ],
    bookingFee: 2.0, tax: 1.5
  },
  payments: [
    { paymentId: 'PAY-0006', bookingReference: 'BK-20261128-0042', amount: 33.5, paymentType: 'CARD', status: 'SUCCESS', transactionReference: 'TXN-8F2K1Q', createdAt: '2026-11-26T09:42:00' },
    { paymentId: 'PAY-0005', bookingReference: 'BK-20261128-0039', amount: 18.0, paymentType: 'E_WALLET', status: 'SUCCESS', transactionReference: 'TXN-5D9M4A', createdAt: '2026-11-26T09:31:00' },
    { paymentId: 'PAY-0004', bookingReference: 'BK-20261127-0031', amount: 49.5, paymentType: 'CARD', status: 'FAILED', transactionReference: '', createdAt: '2026-11-26T09:12:00' },
    { paymentId: 'PAY-0003', bookingReference: 'BK-20261127-0031', amount: 49.5, paymentType: 'ONLINE_BANKING', status: 'SUCCESS', transactionReference: 'TXN-2B7C9X', createdAt: '2026-11-26T09:15:00' },
    { paymentId: 'PAY-0002', bookingReference: 'BK-20261126-0017', amount: 24.0, paymentType: 'ONLINE_BANKING', status: 'SUCCESS', transactionReference: 'TXN-7H3P8R', createdAt: '2026-11-25T20:05:00' },
    { paymentId: 'PAY-0001', bookingReference: 'BK-20261126-0012', amount: 66.0, paymentType: 'CARD', status: 'FAILED', transactionReference: '', createdAt: '2026-11-25T19:48:00' }
  ]
};
