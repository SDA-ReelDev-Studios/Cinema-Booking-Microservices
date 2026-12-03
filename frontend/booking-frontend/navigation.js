document.addEventListener("DOMContentLoaded", () => {
    const bookingLink = document.getElementById("myBookingsLink");

    if (bookingLink) {
        bookingLink.addEventListener("click", (event) => {
            event.preventDefault();
            window.location.href =
                "my-bookings.html";
        });
    }
});
