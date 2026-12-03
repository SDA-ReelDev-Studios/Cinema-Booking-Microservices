document.addEventListener("DOMContentLoaded", () => {
    const bookingLink = document.getElementById("myBookingsLink");

    if (bookingLink) {
        bookingLink.addEventListener("click", (event) => {
            event.preventDefault();
            window.location.href =
                "../booking-frontend/my-bookings.html";
        });
    }
});
