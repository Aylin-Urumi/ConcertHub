package com.concerthub.domain.entity;

import com.concerthub.domain.enums.*;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "tickets")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
public abstract class Ticket {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(unique = true, nullable = false)
  private UUID qrKey;

  @OneToOne(optional = false)
  private Reservation reservation;

  @ManyToOne(optional = false)
  private Seat seat;

  @ManyToOne(optional = false)
  private Payment payment;

  private BigDecimal paidPrice;

  @Enumerated(EnumType.STRING)
  private TicketStatus status;

  protected Ticket() {}

  protected Ticket(Reservation r, Payment p, BigDecimal price, Instant now, SeatCategory expected) {
    if (r.getSeat().getCategory() != expected)
      throw new IllegalArgumentException("Kategori uyuşmuyor.");
    r.sell(now);
    reservation = r;
    seat = r.getSeat();
    payment = p;
    paidPrice = price;
    qrKey = UUID.randomUUID();
    status = TicketStatus.ACTIVE;
  }

  public void cancel(Instant now) {
    if (!isActive() || !now.isBefore(seat.getConcert().getStartsAt()))
      throw new IllegalStateException("İptal edilemez.");
    seat.cancelTicket();
    status = TicketStatus.CANCELLED;
  }

  public boolean isActive() {
    return status == TicketStatus.ACTIVE;
  }

  public Long getId() {
    return id;
  }

  public UUID getQrKey() {
    return qrKey;
  }

  public Seat getSeat() {
    return seat;
  }

  public BigDecimal getPaidPrice() {
    return paidPrice;
  }

  public Payment getPayment() {
    return payment;
  }
}
