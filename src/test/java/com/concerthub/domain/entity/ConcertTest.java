package com.concerthub.domain.entity;

import com.concerthub.domain.enums.ConcertStatus;
import com.concerthub.domain.enums.SeatCategory;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

class ConcertTest {

    private static final Instant START_TIME =
            Instant.parse("2027-06-15T17:00:00Z");

    private Concert.Builder validConcertBuilder() {
        return Concert.builder()
                .name("Rock Night")
                .artist("Duman")
                .venue("İstanbul Arena")
                .startsAt(START_TIME)
                .standardPrice(new BigDecimal("500.00"))
                .vipPrice(new BigDecimal("1000.00"));
    }

    @Test
    void shouldCreateConcertSuccessfully() {

        Concert concert = validConcertBuilder().build();

        assertEquals("Rock Night", concert.getName());
        assertEquals("Duman", concert.getArtist());
        assertEquals("İstanbul Arena", concert.getVenue());
        assertEquals(ConcertStatus.ACTIVE, concert.getStatus());
    }

    @Test
    void shouldRejectEmptyConcertName() {

        assertThrows(IllegalArgumentException.class, () ->
                validConcertBuilder()
                        .name("")
                        .build()
        );
    }

    @Test
    void shouldRejectNegativePrice() {

        assertThrows(IllegalArgumentException.class, () ->
                validConcertBuilder()
                        .standardPrice(new BigDecimal("-100.00"))
                        .build()
        );
    }

    @Test
    void shouldReturnCorrectCategoryPrices() {

        Concert concert = validConcertBuilder().build();

        assertEquals(
                new BigDecimal("500.00"),
                concert.getPriceFor(SeatCategory.STANDARD)
        );

        assertEquals(
                new BigDecimal("1000.00"),
                concert.getPriceFor(SeatCategory.VIP)
        );
    }

    @Test
    void shouldCloseSalesWhenConcertStarts() {

        Concert concert = validConcertBuilder().build();

        assertTrue(concert.isOpenForSale(
                START_TIME.minusSeconds(1)
        ));

        assertFalse(concert.isOpenForSale(START_TIME));

        assertFalse(concert.isOpenForSale(
                START_TIME.plusSeconds(1)
        ));
    }

    @Test
    void shouldPreventSalesAfterCancellation() {

        Concert concert = validConcertBuilder().build();

        concert.cancel();

        assertEquals(
                ConcertStatus.CANCELLED,
                concert.getStatus()
        );

        assertFalse(concert.isOpenForSale(
                START_TIME.minusSeconds(3600)
        ));
    }
}