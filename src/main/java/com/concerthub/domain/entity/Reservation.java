package com.concerthub.domain.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;

@Entity
@Table(name = "reservations")
public class Reservation {
  @Id private UUID id;

  @ManyToOne(optional = false)
  private User owner;

  @ManyToOne(optional = false)
  private Seat seat;

  private Instant expiresAt;
  private BigDecimal basePrice;
  private boolean early;
  private boolean active;

  protected Reservation() {}

  public Reservation(User owner, Seat seat, Instant now) {
    if (!seat.isEnabled() || !seat.getConcert().isOpenForSale(now))
      throw new IllegalStateException("Satış kapalı.");
    seat.reserve();
    this.owner = owner;
    this.seat = seat;
    id = UUID.randomUUID();
    active = true;
    expiresAt = now.plusSeconds(600);
    basePrice = seat.getConcert().getPriceFor(seat.getCategory());
    early = !now.plus(Duration.ofDays(30)).isAfter(seat.getConcert().getStartsAt());
  }

  public boolean validAt(Instant now) {
    return active && now.isBefore(expiresAt);
  }

  public void release() {
    if (active) {
      seat.release();
      active = false;
    }
  }

  void sell(Instant now) {
    if (!validAt(now) || !seat.getConcert().isOpenForSale(now))
      throw new IllegalStateException("Rezervasyon sona erdi.");
    seat.sell();
    active = false;
  }

  public UUID getId() {
    return id;
  }

  public User getOwner() {
    return owner;
  }

  public Seat getSeat() {
    return seat;
  }

  public Instant getExpiresAt() {
    return expiresAt;
  }

  public BigDecimal getBasePrice() {
    return basePrice;
  }

  public boolean isEarly() {
    return early;
  }
}
