    package com.reeldev.booking_ticket.controller;
    import java.util.List;

    import org.springframework.web.bind.annotation.GetMapping;
    import org.springframework.web.bind.annotation.PostMapping;
    import org.springframework.web.bind.annotation.PutMapping;
    import org.springframework.http.HttpStatus;
    import org.springframework.http.ResponseEntity;
    import org.springframework.web.bind.annotation.DeleteMapping;
    import org.springframework.web.bind.annotation.ExceptionHandler;
    import org.springframework.web.bind.annotation.PathVariable;
    import org.springframework.web.bind.annotation.RequestBody;
    import org.springframework.web.bind.annotation.RequestMapping;
    import org.springframework.web.bind.annotation.RestController;

    import com.reeldev.booking_ticket.model.Booking;
    import com.reeldev.booking_ticket.service.BookingService;
    import com.reeldev.booking_ticket.model.BookingStatus;


    @RestController
    @RequestMapping("/api/bookings")
    public class BookingController {
        private final BookingService bookingService;

        public BookingController(BookingService bookingService){
            this.bookingService = bookingService;
        }

        //Get All bookings
        @GetMapping
        public List<Booking> getAllBooking(){
            return bookingService.getAllBookings();
        }
        
        // Get a booking by ID
        @GetMapping("/{bookingId}")
        public Booking getBookingByID(@PathVariable Long bookingId){
            return bookingService.getBookingById(bookingId);
        }

        //Create a booking
        @PostMapping
        public Booking createBooking(@RequestBody Booking booking){
            return bookingService.createBooking(booking);
        }

        //Update a booking
        @PutMapping("/{bookingId}")
        public Booking updatedBooking(@PathVariable Long bookingId, @RequestBody Booking booking){
        return bookingService.updateBooking(bookingId, booking);
        }
        
        //Delete a booking
        @DeleteMapping("/{bookingId}")
        public Booking deleteBooking(@PathVariable Long bookingId){
            return bookingService.cancelBooking(bookingId); 
        }

        //Check booking status
        @GetMapping("/{bookingId}/status")
        public BookingStatus checkBookingStatus(@PathVariable Long bookingId){
            return bookingService.checkBookingStatus(bookingId);
        }

        @PostMapping ("/{bookingId}/confirm")
        public ResponseEntity<Booking> confirmBooking(@PathVariable Long bookingId) {
            return ResponseEntity.ok(bookingService.confirmBooking(bookingId));
        }

        @ExceptionHandler(IllegalStateException.class)
        public ResponseEntity<String> handleIllegalStateException(
             IllegalStateException exception) {

        return ResponseEntity
            .status(HttpStatus.CONFLICT)
            .body(exception.getMessage());
         }

    }
