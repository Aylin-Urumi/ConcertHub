package com.concerthub;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.concerthub.application.*;
import com.concerthub.domain.entity.*;
import com.concerthub.domain.enums.*;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;
import java.util.concurrent.*;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class BookingTest {
  @Autowired MockMvc mvc;
  @Autowired BookingFacade booking;
  @Autowired ConcertService concerts;
  @Autowired Accounts accounts;
  @Autowired SeatRepository seats;
  @Autowired Tickets tickets;
  @Autowired Holds holds;
  @Autowired JdbcTemplate db;
  User a, b;
  long show, first, second;

  @BeforeEach
  void setup() {
    a = accounts.save(new User("Tester", UUID.randomUUID() + "@test.local", "unused"));
    b = accounts.save(new User("Other", UUID.randomUUID() + "@test.local", "unused"));
    show =
        concerts
            .save(
                null,
                Concert.builder()
                    .artist("Test")
                    .name("Test")
                    .venue("Salon")
                    .startsAt(Instant.now().plus(Duration.ofDays(40)))
                    .standardPrice(new BigDecimal("500"))
                    .vipPrice(new BigDecimal("1000"))
                    .build(),
                1,
                1)
            .getId();
    var list = seats.findByConcertIdOrderById(show);
    first = list.get(0).getId();
    second = list.get(1).getId();
  }

  @AfterEach
  void cleanup() {
    db.update("delete from notifications where owner_id in (?,?)", a.getId(), b.getId());
    db.update("delete from tickets where seat_id in (?,?)", first, second);
    db.update("delete from payments where owner_id in (?,?)", a.getId(), b.getId());
    db.update("delete from reservations where seat_id in (?,?)", first, second);
    db.update("delete from seats where concert_id=?", show);
    db.update("delete from concerts where id=?", show);
    db.update("delete from users where id in (?,?)", a.getId(), b.getId());
  }

  @Test
  void race() throws Exception {
    var gate = new CyclicBarrier(2);
    try (var pool = Executors.newFixedThreadPool(2)) {
      List<Callable<Boolean>> attempts =
          List.of(a, b).stream()
              .map(
                  u ->
                      (Callable<Boolean>)
                          () -> {
                            gate.await();
                            try {
                              booking.reserve(show, first, u);
                              return true;
                            } catch (IllegalStateException e) {
                              return false;
                            }
                          })
              .toList();
      int wins = 0;
      for (var f : pool.invokeAll(attempts)) if (f.get()) wins++;
      assertEquals(1, wins);
      assertEquals(1, holds.findByActiveTrueAndSeatConcertId(show).size());
    }
  }

  @Test
  void expiryAndOwnership() {
    var r = booking.reserve(show, first, a);
    var list = List.of(new BookingFacade.Selection(first, r.getId(), false));
    assertThrows(IllegalStateException.class, () -> booking.checkout(show, list, b, "card", false));
    db.update("update reservations set expires_at=now()-interval '1 second' where id=?", r.getId());
    assertThrows(IllegalStateException.class, () -> booking.checkout(show, list, a, "card", false));
    booking.reserve(show, first, b);
    booking.expire(show);
    assertEquals(1, holds.findByActiveTrueAndSeatConcertId(show).size());
  }

  @Test
  void purchase() throws Exception {
    var r = booking.reserve(show, first, a);
    var s = booking.reserve(show, second, a);
    var list =
        List.of(
            new BookingFacade.Selection(first, r.getId(), true),
            new BookingFacade.Selection(second, s.getId(), false));
    assertThrows(IllegalStateException.class, () -> booking.checkout(show, list, a, "card", true));
    assertTrue(tickets.owned(a.getId()).isEmpty());
    assertEquals(new BigDecimal("1250.00"), booking.quote(show, list, a).total());
    booking.checkout(show, list, a, "wallet", false);
    assertThrows(
        IllegalStateException.class, () -> booking.checkout(show, list, a, "wallet", false));
    var sold = tickets.owned(a.getId());
    assertEquals(2, sold.size());
    var ticket = sold.getFirst();
    mvc.perform(get("/tickets").with(user(a.getEmail()))).andExpect(status().isOk());
    mvc.perform(get("/qr/" + ticket.getQrKey()).with(user(a.getEmail())))
        .andExpect(status().isOk())
        .andExpect(content().contentType("image/png"));
    booking.cancelTicket(show, ticket.getSeat().getId(), ticket.getId(), a);
    booking.reserve(show, ticket.getSeat().getId(), b);
    booking.cancelConcert(show);
    booking.cancelConcert(show);
    assertTrue(tickets.owned(a.getId()).stream().noneMatch(Ticket::isActive));
    assertEquals(
        3,
        db.queryForObject(
            "select count(*) from notifications where owner_id=?", Integer.class, a.getId()));
  }

  @Test
  void screens() throws Exception {
    String email = a.getEmail();
    for (String url : List.of("/", "/login", "/register"))
      mvc.perform(get(url)).andExpect(status().isOk());
    mvc.perform(get("/admin").with(user(email))).andExpect(status().isForbidden());
    mvc.perform(get("/admin").with(user(email).roles("ADMIN"))).andExpect(status().isOk());
    mvc.perform(get("/admin?edit=" + show).with(user(email).roles("ADMIN")))
        .andExpect(status().isOk());
    var r = booking.reserve(show, first, a);
    mvc.perform(get("/show/" + show).with(user(email))).andExpect(status().isOk());
    mvc.perform(
            post("/show/" + show + "/checkout")
                .param("items", first + ":" + r.getId())
                .with(user(email))
                .with(csrf()))
        .andExpect(status().isOk());
  }

  @Test
  void simultaneousCheckout() throws Exception {
    var r = booking.reserve(show, first, a);
    var selection = List.of(new BookingFacade.Selection(first, r.getId(), false));
    var gate = new CyclicBarrier(2);
    Callable<Boolean> buy =
        () -> {
          gate.await();
          try {
            booking.checkout(show, selection, a, "card", false);
            return true;
          } catch (IllegalStateException ex) {
            return false;
          }
        };
    try (var pool = Executors.newFixedThreadPool(2)) {
      int wins = 0;
      for (var f : pool.invokeAll(List.of(buy, buy))) if (f.get()) wins++;
      assertEquals(1, wins);
    }
    assertEquals(1, tickets.owned(a.getId()).size());
    assertEquals(
        1,
        db.queryForObject(
            "select count(*) from payments where owner_id=?", Integer.class, a.getId()));
  }

  @Test
  void expiredPartStopsWholeSale() {
    var r = booking.reserve(show, first, a);
    var s = booking.reserve(show, second, a);
    var list =
        List.of(
            new BookingFacade.Selection(first, r.getId(), true),
            new BookingFacade.Selection(second, s.getId(), false));
    db.update("update reservations set expires_at=now() where id=?", s.getId());
    assertThrows(IllegalStateException.class, () -> booking.checkout(show, list, a, "card", false));
    assertTrue(tickets.owned(a.getId()).isEmpty());
    assertEquals(
        0,
        db.queryForObject(
            "select count(*) from payments where owner_id=?", Integer.class, a.getId()));
    booking.expire(show);
    assertEquals(1, holds.findByActiveTrueAndSeatConcertId(show).size());
  }

  @Test
  void protectedForms() throws Exception {
    mvc.perform(post("/register")).andExpect(status().isForbidden());
    mvc.perform(get("/login"))
        .andExpect(content().string(org.hamcrest.Matchers.containsString("_csrf")));
    mvc.perform(get("/register"))
        .andExpect(content().string(org.hamcrest.Matchers.containsString("_csrf")));
    mvc.perform(post("/admin/" + show + "/cancel").with(user(a.getEmail())).with(csrf()))
        .andExpect(status().isForbidden());
  }
}
