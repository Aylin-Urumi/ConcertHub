package com.concerthub.domain.factory;

import com.concerthub.domain.entity.*;
import java.math.BigDecimal;
import java.time.Instant;

public abstract class TicketCreator {
  public final Ticket issue(Reservation r, Payment p, BigDecimal price, Instant now) {
    if (!r.getOwner().getId().equals(p.getOwner().getId())
        || price.signum() < 0
        || price.compareTo(r.getBasePrice()) > 0)
      throw new IllegalArgumentException("Bilet bilgisi geçersiz.");
    return createTicket(r, p, price, now);
  }

  protected abstract Ticket createTicket(Reservation r, Payment p, BigDecimal price, Instant now);
}
