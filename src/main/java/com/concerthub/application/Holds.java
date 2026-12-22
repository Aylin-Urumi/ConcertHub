package com.concerthub.application;

import com.concerthub.domain.entity.Reservation;
import java.time.Instant;
import java.util.*;
import org.springframework.data.jpa.repository.*;

public interface Holds extends JpaRepository<Reservation, UUID> {
  List<Reservation> findByActiveTrueAndSeatConcertId(long id);

  List<Reservation> findByActiveTrueAndSeatIdIn(Collection<Long> ids);

  @Query(
      "select distinct r.seat.concert.id from Reservation r where r.active=true and"
          + " r.expiresAt<=?1")
  List<Long> expiredShows(Instant now);
}
