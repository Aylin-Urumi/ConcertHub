package com.concerthub.application;

import com.concerthub.domain.entity.Concert;
import jakarta.persistence.LockModeType;
import java.util.*;
import org.springframework.data.jpa.repository.*;

public interface Concerts extends JpaRepository<Concert, Long> {
  @Lock(LockModeType.PESSIMISTIC_READ)
  @Query("select c from Concert c where c.id=?1")
  Optional<Concert> readLocked(long id);

  @Lock(LockModeType.PESSIMISTIC_WRITE)
  @Query("select c from Concert c where c.id=?1")
  Optional<Concert> writeLocked(long id);

  List<Concert> findAllByOrderByStartsAt();
}
