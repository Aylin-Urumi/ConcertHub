package com.concerthub.domain.factory;

import com.concerthub.domain.entity.*;
import java.math.BigDecimal;
import java.time.Instant;

public final class VipCreator extends TicketCreator {
  @Override
  protected Ticket createTicket(Reservation r, Payment p, BigDecimal price, Instant now) {
    return new VipTicket(r, p, price, now);
  }
}
