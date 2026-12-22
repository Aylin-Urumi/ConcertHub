package com.concerthub.application;

import com.concerthub.domain.entity.*;
import com.concerthub.domain.enums.*;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ConcertService {
  private final Concerts concerts;
  private final SeatRepository seats;
  private final Tickets tickets;
  private final Clock clock;

  public ConcertService(Concerts concerts, SeatRepository seats, Tickets tickets, Clock clock) {
    this.concerts = concerts;
    this.seats = seats;
    this.tickets = tickets;
    this.clock = clock;
  }

  @Transactional
  public Concert save(Long id, Concert data, int vip, int standard) {
    if (!data.isOpenForSale(clock.instant())
        || vip < 0
        || standard < 0
        || vip > 500
        || standard > 500
        || vip + standard == 0)
      throw new IllegalArgumentException(
          "Gelecek tarih ve en az bir koltuk seç. Kategori başına en fazla 500 koltuk.");
    var c = id == null ? concerts.save(data) : concerts.writeLocked(id).orElseThrow();
    if (id != null) {
      if (!c.isOpenForSale(clock.instant()))
        throw new IllegalStateException("Konser satışa kapalı.");
      c.revise(data);
    }
    var existing = seats.findByConcertIdOrderById(c.getId());
    resize(existing, c, SeatCategory.VIP, vip, "V");
    resize(existing, c, SeatCategory.STANDARD, standard, "S");
    return c;
  }

  private void resize(List<Seat> all, Concert c, SeatCategory cat, int count, String prefix) {
    var rows = all.stream().filter(s -> s.getCategory() == cat).toList();
    for (int i = 0; i < rows.size(); i++) rows.get(i).enable(i < count);
    for (int i = rows.size(); i < count; i++) seats.save(new Seat(c, prefix + (i + 1), cat));
  }

  public record Stats(SeatCategory category, int capacity, int sold, BigDecimal revenue) {
    public int occupancy() {
      return capacity == 0 ? 0 : Math.round(100f * sold / capacity);
    }
  }

  @Transactional(readOnly = true)
  public List<Stats> stats(long id) {
    var rows = seats.findByConcertIdOrderById(id);
    var sales = tickets.findBySeatConcertId(id);
    return Arrays.stream(SeatCategory.values())
        .map(
            cat -> {
              int capacity =
                  (int) rows.stream().filter(s -> s.isEnabled() && s.getCategory() == cat).count();
              var sold =
                  sales.stream()
                      .filter(t -> t.isActive() && t.getSeat().getCategory() == cat)
                      .toList();
              return new Stats(
                  cat,
                  capacity,
                  sold.size(),
                  sold.stream().map(Ticket::getPaidPrice).reduce(BigDecimal.ZERO, BigDecimal::add));
            })
        .toList();
  }
}
