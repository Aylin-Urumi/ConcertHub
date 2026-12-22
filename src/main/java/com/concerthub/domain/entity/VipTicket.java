package com.concerthub.domain.entity;

import com.concerthub.domain.enums.SeatCategory;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@DiscriminatorValue("VIP")
public class VipTicket extends Ticket {
  protected VipTicket() {}

  public VipTicket(Reservation r, Payment p, BigDecimal price, Instant now) {
    super(r, p, price, now, SeatCategory.VIP);
  }
}
