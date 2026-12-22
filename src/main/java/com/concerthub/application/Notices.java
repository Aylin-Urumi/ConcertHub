package com.concerthub.application;

import com.concerthub.domain.entity.Notification;
import java.util.*;
import org.springframework.data.jpa.repository.JpaRepository;

public interface Notices extends JpaRepository<Notification, Long> {
  List<Notification> findByOwnerIdOrderByIdDesc(long id);
}
