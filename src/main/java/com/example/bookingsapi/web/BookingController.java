package com.example.bookingsapi.web;

import com.example.bookingsapi.model.Booking;
import com.example.bookingsapi.model.BookingStatus;
import com.example.bookingsapi.service.BookingService;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import tools.jackson.databind.JsonNode;

@RestController
@RequestMapping("/bookings")
public class BookingController {
    record BookingOut(@JsonProperty("room_id") int roomId, @JsonProperty("guest_id") int guestId,
            @JsonProperty("check_in") LocalDate checkIn, @JsonProperty("check_out") LocalDate checkOut, int guests,
            int id, String total, BookingStatus status, @JsonProperty("created_on") Instant createdOn) {
        static BookingOut of(Booking b) {
            return new BookingOut(b.getRoom().getId(), b.getGuest().getId(), b.getCheckIn(), b.getCheckOut(), b.getGuests(),
                    b.getId(), b.getTotal().toPlainString(), b.getStatus(), b.getCreatedOn());
        }
    }

    private final BookingService service;

    BookingController(BookingService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    BookingOut create(@RequestBody(required = false) JsonNode body) {
        Input in = new Input().body(body);
        Integer room = in.integer("room_id", null, null, null);
        Integer guest = in.integer("guest_id", null, null, null);
        LocalDate checkIn = in.date("check_in");
        LocalDate checkOut = in.date("check_out");
        Integer guests = in.integer("guests", 1, 1, null);
        in.check();
        return BookingOut.of(service.create(room, guest, checkIn, checkOut, guests));
    }

    @GetMapping
    List<BookingOut> list(@RequestParam(required = false) String status,
            @RequestParam(name = "room_id", required = false) String roomId) {
        Input in = new Input();
        BookingStatus wanted = in.choice("status", status, BookingStatus.class);
        Integer room = in.query("room_id", roomId, null, null, null);
        in.check();
        return service.list(wanted, room).stream().map(BookingOut::of).toList();
    }

    @GetMapping("/{id}")
    BookingOut get(@PathVariable String id) {
        return BookingOut.of(service.get(readId(id)));
    }

    @PostMapping("/{id}/cancel")
    BookingOut cancel(@PathVariable String id) {
        return BookingOut.of(service.cancel(readId(id)));
    }

    private static int readId(String raw) {
        Input in = new Input();
        Integer id = in.pathId("booking_id", raw);
        in.check();
        return id;
    }
}
