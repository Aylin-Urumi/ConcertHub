package com.concerthub.infrastructure;

import com.concerthub.application.Notices;
import com.concerthub.domain.*;
import com.concerthub.domain.entity.*;
import jakarta.persistence.EntityManager;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.*;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
public class NotificationListener {
  private final Notices notices;
  private final EntityManager em;

  public NotificationListener(Notices notices, EntityManager em) {
    this.notices = notices;
    this.em = em;
  }

  @TransactionalEventListener
  @Transactional(propagation = Propagation.REQUIRES_NEW)
  public void purchase(PurchaseCompleted e) {
    save(e.user(), "Ödeme #" + e.payment() + " onaylandı. " + e.count() + " biletin hazır.");
  }

  @TransactionalEventListener
  @Transactional(propagation = Propagation.REQUIRES_NEW)
  public void cancel(TicketCancelled e) {
    save(e.user(), e.concert() + " · " + e.seat() + " biletin iptal edildi.");
  }

  private void save(long id, String text) {
    notices.save(new Notification(em.getReference(User.class, id), text));
  }
}
