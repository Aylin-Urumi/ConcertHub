package com.concerthub.infrastructure;

import com.concerthub.application.SeatRepository;
import com.concerthub.domain.entity.Seat;
import jakarta.persistence.LockModeType;
import java.util.*;
import org.springframework.data.jpa.repository.*;

public interface JpaSeatRepository
    extends SeatRepository, org.springframework.data.repository.Repository<Seat, Long> {
  @Lock(LockModeType.PESSIMISTIC_WRITE)
  @Query("select s from Seat s where s.concert.id=?1 and s.id in ?2 order by s.id")
  List<Seat> lockOrdered(long concert, Collection<Long> ids);
}
