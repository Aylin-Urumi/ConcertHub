package com.concerthub.application;

import com.concerthub.domain.entity.Ticket;
import java.util.*;
import org.springframework.data.jpa.repository.*;

public interface Tickets extends JpaRepository<Ticket, Long> {
  @Query(
      "select t from Ticket t join fetch t.seat s join fetch s.concert where t.payment.owner.id=?1"
          + " order by t.id desc")
  List<Ticket> owned(long id);

  List<Ticket> findBySeatConcertId(long id);

  Optional<Ticket> findByQrKeyAndPaymentOwnerId(UUID key, long owner);
}
