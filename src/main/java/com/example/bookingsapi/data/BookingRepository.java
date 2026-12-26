package com.example.bookingsapi.data;

import com.example.bookingsapi.model.Booking;
import com.example.bookingsapi.model.BookingStatus;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface BookingRepository extends JpaRepository<Booking, Integer> {
    boolean existsByRoomId(Integer roomId);

    boolean existsByRoomIdAndStatusAndCheckInBeforeAndCheckOutAfter(
            Integer roomId, BookingStatus status, LocalDate checkOut, LocalDate checkIn);

    List<Booking> findAllByOrderByCheckInAscIdAsc();

    @Query("select b from Booking b join fetch b.room where b.status = :status")
    List<Booking> findWithRoom(BookingStatus status);
}
