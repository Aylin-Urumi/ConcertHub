package com.concerthub.application;

import com.concerthub.domain.entity.Seat;
import java.util.*;

public interface SeatRepository {
  List<Seat> lockOrdered(long concert, Collection<Long> ids);

  List<Seat> findByConcertIdOrderById(long concert);

  Seat save(Seat seat);
}
