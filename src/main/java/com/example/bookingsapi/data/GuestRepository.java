package com.example.bookingsapi.data;

import com.example.bookingsapi.model.Guest;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GuestRepository extends JpaRepository<Guest, Integer> {
    boolean existsByEmailIgnoreCase(String email);
}
