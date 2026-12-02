document.addEventListener("DOMContentLoaded", () => {
    const bookingLink = document.getElementById("myBookingsLink");

    if (bookingLink) {
        bookingLink.addEventListener("click", (event) => {
            event.preventDefault();
            window.location.href =
                "http://localhost:8085/frontend/my-bookings.html";
        });
    }
});
