package com.concerthub.domain.entity;

import com.concerthub.domain.enums.SeatCategory;
import com.concerthub.domain.enums.SeatStatus;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

class SeatTest {

    private Seat seat;

    @BeforeEach
    void setUp() {

        Concert concert = Concert.builder()
                .name("Rock Night")
                .artist("Duman")
                .venue("İstanbul Arena")
                .startsAt(Instant.parse("2027-06-15T17:00:00Z"))
                .standardPrice(new BigDecimal("500.00"))
                .vipPrice(new BigDecimal("1000.00"))
                .build();

        seat = new Seat(
                concert,
                "A1",
                SeatCategory.STANDARD
        );
    }

    @Test
    void newSeatShouldBeAvailable() {

        assertEquals(SeatStatus.AVAILABLE, seat.getStatus());
        assertTrue(seat.isAvailable());
    }

    @Test
    void shouldReserveAvailableSeat() {

        seat.reserve();

        assertEquals(SeatStatus.RESERVED, seat.getStatus());
        assertFalse(seat.isAvailable());
    }

    @Test
    void shouldPreventDoubleReservation() {

        seat.reserve();

        assertThrows(
                IllegalStateException.class,
                () -> seat.reserve()
        );

        assertEquals(SeatStatus.RESERVED, seat.getStatus());
    }

    @Test
    void shouldReleaseReservedSeat() {

        seat.reserve();
        seat.release();

        assertEquals(SeatStatus.AVAILABLE, seat.getStatus());
    }

    @Test
    void shouldPreventSellingAvailableSeat() {

        assertThrows(
                IllegalStateException.class,
                () -> seat.sell()
        );

        assertEquals(SeatStatus.AVAILABLE, seat.getStatus());
    }

    @Test
    void shouldSellAndCancelTicketSuccessfully() {

        seat.reserve();
        seat.sell();

        assertEquals(SeatStatus.SOLD, seat.getStatus());

        assertThrows(
                IllegalStateException.class,
                () -> seat.reserve()
        );

        assertThrows(
                IllegalStateException.class,
                () -> seat.sell()
        );

        seat.cancelTicket();

        assertEquals(SeatStatus.AVAILABLE, seat.getStatus());
    }
}
