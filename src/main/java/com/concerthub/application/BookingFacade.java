package com.concerthub.application;

import com.concerthub.domain.*;
import com.concerthub.domain.entity.*;
import com.concerthub.domain.enums.*;
import com.concerthub.domain.factory.*;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class BookingFacade {
  private final Concerts concerts;
  private final SeatRepository seats;
  private final Holds holds;
  private final Payments payments;
  private final Tickets tickets;
  private final PricingService pricing;
  private final Map<String, PaymentPort> ports;
  private final ApplicationEventPublisher events;
  private final Clock clock;
  private final Map<SeatCategory, TicketCreator> creators =
      Map.of(SeatCategory.STANDARD, new StandardCreator(), SeatCategory.VIP, new VipCreator());

  public BookingFacade(
      Concerts concerts,
      SeatRepository seats,
      Holds holds,
      Payments payments,
      Tickets tickets,
      PricingService pricing,
      Map<String, PaymentPort> ports,
      ApplicationEventPublisher events,
      Clock clock) {
    this.concerts = concerts;
    this.seats = seats;
    this.holds = holds;
    this.payments = payments;
    this.tickets = tickets;
    this.pricing = pricing;
    this.ports = ports;
    this.events = events;
    this.clock = clock;
  }

  private Concert lock(long id) {
    return concerts.readLocked(id).orElseThrow();
  }

  public Reservation reserve(long show, long seatId, User owner) {
    lock(show);
    Seat seat = seats.lockOrdered(show, List.of(seatId)).getFirst();
    Instant now = clock.instant();
    for (var old : holds.findByActiveTrueAndSeatIdIn(List.of(seatId))) {
      if (old.validAt(now))
        throw new IllegalStateException("Koltuk az önce ayrıldı. Planı yeniledik.");
      old.release();
    }
    holds.flush();
    return holds.save(new Reservation(owner, seat, now));
  }

  public void release(long show, long seatId, UUID key, User user) {
    lock(show);
    seats.lockOrdered(show, List.of(seatId)).getFirst();
    var r = holds.findById(key).orElseThrow();
    if (!r.getSeat().getId().equals(seatId) || !r.getOwner().getId().equals(user.getId()))
      throw new IllegalArgumentException("Seçim sana ait değil.");
    r.release();
  }

  public record Selection(long seat, UUID key, boolean student) {}

  public record Line(Reservation reservation, boolean student, BigDecimal price) {}

  public record Quote(List<Line> lines, BigDecimal total) {}

  public Quote quote(long show, List<Selection> selections, User user) {
    Concert concert = lock(show);
    if (selections.isEmpty()) throw new IllegalArgumentException("Koltuk seçmelisin.");
    List<Long> ids = selections.stream().map(Selection::seat).distinct().sorted().toList();
    if (ids.size() != selections.size() || seats.lockOrdered(show, ids).size() != ids.size())
      throw new IllegalArgumentException("Geçersiz koltuk listesi.");
    var current = holds.findByActiveTrueAndSeatIdIn(ids);
    Instant now = clock.instant();
    if (!concert.isOpenForSale(now)) throw new IllegalStateException("Satış kapalı.");
    List<Line> lines = new ArrayList<>();
    for (var item : selections) {
      var r =
          current.stream()
              .filter(
                  h ->
                      h.getId().equals(item.key())
                          && h.getSeat().getId() == item.seat()
                          && h.getOwner().getId().equals(user.getId())
                          && h.validAt(now)
                          && h.getSeat().getStatus() == SeatStatus.RESERVED)
              .findFirst()
              .orElseThrow(
                  () ->
                      new IllegalStateException(
                          "Seçim geçersiz veya süresi doldu. Koltukları tekrar kontrol et."));
      lines.add(new Line(r, item.student(), pricing.price(r, item.student())));
    }
    return new Quote(
        lines, lines.stream().map(Line::price).reduce(BigDecimal.ZERO, BigDecimal::add));
  }

  public void checkout(
      long show, List<Selection> selections, User user, String provider, boolean decline) {
    Quote q = quote(show, selections, user);
    if (!ports.containsKey(provider) || !ports.get(provider).pay(q.total(), decline))
      throw new IllegalStateException("Ödeme reddedildi. Süre dolmadan tekrar deneyebilirsin.");
    Instant now = clock.instant();
    Payment p = payments.save(new Payment(user, q.total(), provider));
    for (Line line : q.lines()) {
      Reservation r = line.reservation();
      tickets.save(creators.get(r.getSeat().getCategory()).issue(r, p, line.price(), now));
    }
    events.publishEvent(new PurchaseCompleted(user.getId(), p.getId(), q.lines().size()));
  }

  public void cancelTicket(long show, long seatId, long ticketId, User user) {
    lock(show);
    seats.lockOrdered(show, List.of(seatId)).getFirst();
    Ticket t = tickets.findById(ticketId).orElseThrow();
    if (!t.getSeat().getId().equals(seatId)
        || !t.getPayment().getOwner().getId().equals(user.getId()))
      throw new IllegalArgumentException("Bilet sana ait değil.");
    cancel(t, clock.instant());
  }

  private void cancel(Ticket t, Instant now) {
    t.cancel(now);
    events.publishEvent(
        new TicketCancelled(
            t.getPayment().getOwner().getId(),
            t.getSeat().getConcert().getName(),
            t.getSeat().getCode()));
  }

  public void cancelConcert(long show) {
    Concert c = concerts.writeLocked(show).orElseThrow();
    if (c.getStatus() == ConcertStatus.CANCELLED) return;
    Instant now = clock.instant();
    if (!c.isOpenForSale(now)) throw new IllegalStateException("Başlamış konser iptal edilemez.");
    c.cancel();
    holds.findByActiveTrueAndSeatConcertId(show).forEach(Reservation::release);
    tickets.findBySeatConcertId(show).stream()
        .filter(Ticket::isActive)
        .forEach(t -> cancel(t, now));
  }

  public void expire(long show) {
    Concert c = concerts.writeLocked(show).orElseThrow();
    Instant now = clock.instant();
    holds.findByActiveTrueAndSeatConcertId(show).stream()
        .filter(r -> !r.validAt(now) || !c.isOpenForSale(now))
        .forEach(Reservation::release);
  }
}
