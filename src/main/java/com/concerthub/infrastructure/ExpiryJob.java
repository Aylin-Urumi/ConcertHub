package com.concerthub.infrastructure;

import com.concerthub.application.*;
import java.time.Clock;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public record ExpiryJob(Holds holds, BookingFacade booking, Clock clock) {
  @Scheduled(fixedDelay = 15000)
  public void release() {
    holds.expiredShows(clock.instant()).forEach(booking::expire);
  }
}
