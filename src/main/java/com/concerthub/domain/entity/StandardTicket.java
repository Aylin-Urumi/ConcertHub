package com.concerthub.domain.entity;

import com.concerthub.domain.enums.SeatCategory;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@DiscriminatorValue("STANDARD")
public class StandardTicket extends Ticket {
  protected StandardTicket() {}

  public StandardTicket(Reservation r, Payment p, BigDecimal price, Instant now) {
    super(r, p, price, now, SeatCategory.STANDARD);
  }
}
