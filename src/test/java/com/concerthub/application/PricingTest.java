package com.concerthub.application;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.concerthub.domain.entity.*;
import com.concerthub.domain.enums.*;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;
import org.junit.jupiter.api.Test;

class PricingTest {
  @Test
  void thirtyDayBoundary() {
    var now = Instant.parse("2027-01-01T10:00:00Z");
    var c =
        Concert.builder()
            .name("A")
            .artist("B")
            .venue("C")
            .startsAt(now.plus(Duration.ofDays(30)))
            .vipPrice(BigDecimal.TEN)
            .standardPrice(BigDecimal.TEN)
            .build();
    var user = mock(User.class);
    var early = new Reservation(user, new Seat(c, "A1", SeatCategory.VIP), now);
    var regular = new Reservation(user, new Seat(c, "A2", SeatCategory.VIP), now.plusSeconds(1));
    PricingService pricing =
        new PricingService(List.of(new Normal(), new Student(), new EarlyBird()));
    assertEquals(new BigDecimal("9.00"), pricing.price(early, false));
    assertEquals(new BigDecimal("8.00"), pricing.price(early, true));
    assertEquals(new BigDecimal("10.00"), pricing.price(regular, false));
    assertFalse(early.validAt(now.plusSeconds(600)));
  }
}
