package com.example.bookingsapi.service;

import com.example.bookingsapi.data.BookingRepository;
import com.example.bookingsapi.data.GuestRepository;
import com.example.bookingsapi.data.RoomRepository;
import com.example.bookingsapi.model.Booking;
import com.example.bookingsapi.model.BookingStatus;
import com.example.bookingsapi.model.Guest;
import com.example.bookingsapi.model.Room;
import com.example.bookingsapi.web.ApiException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class BookingService {
    private static final int MAX_NIGHTS = 30;
    private final RoomRepository rooms;
    private final GuestRepository guests;
    private final BookingRepository bookings;

    BookingService(RoomRepository rooms, GuestRepository guests, BookingRepository bookings) {
        this.rooms = rooms;
        this.guests = guests;
        this.bookings = bookings;
    }

    public Booking create(int roomId, int guestId, LocalDate checkIn, LocalDate checkOut, int count) {
        if (!checkOut.isAfter(checkIn)) {
            throw new ApiException(400, "check_out must be after check_in");
        }
        if (ChronoUnit.DAYS.between(checkIn, checkOut) > MAX_NIGHTS) {
            throw new ApiException(400, "A stay cannot be longer than " + MAX_NIGHTS + " nights");
        }
        Room room = rooms.findLocked(roomId).orElseThrow(() -> new ApiException(404, "Room not found"));
        Guest guest = guests.findById(guestId).orElseThrow(() -> new ApiException(404, "Guest not found"));
        if (count > room.getCapacity()) {
            throw new ApiException(400, "Room " + room.getNumber() + " holds " + room.getCapacity() + " guests");
        }
        // a stay may start on the day another one ends
        if (bookings.existsByRoomIdAndStatusAndCheckInBeforeAndCheckOutAfter(roomId, BookingStatus.confirmed, checkOut, checkIn)) {
            throw new ApiException(409, "Room is already booked for these dates");
        }
        return bookings.save(new Booking(room, guest, checkIn, checkOut, count,
                Pricing.stayTotal(room.getNightlyRate(), checkIn, checkOut)));
    }

    public Booking cancel(int id) {
        Booking booking = get(id);
        if (booking.getStatus() == BookingStatus.cancelled) {
            throw new ApiException(409, "Booking is already cancelled");
        }
        booking.setStatus(BookingStatus.cancelled);
        return booking;
    }

    @Transactional(readOnly = true)
    public Booking get(int id) {
        return bookings.findById(id).orElseThrow(() -> new ApiException(404, "Booking not found"));
    }

    @Transactional(readOnly = true)
    public List<Booking> list(BookingStatus status, Integer roomId) {
        return bookings.findAllByOrderByCheckInAscIdAsc().stream()
                .filter(b -> status == null || b.getStatus() == status)
                .filter(b -> roomId == null || b.getRoom().getId().equals(roomId))
                .toList();
    }
}
