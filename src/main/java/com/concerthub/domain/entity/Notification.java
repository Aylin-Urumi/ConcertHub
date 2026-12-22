package com.concerthub.domain.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "notifications")
public class Notification {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(optional = false)
  private User owner;

  private String message;
  private Instant createdAt;

  protected Notification() {}

  public Notification(User owner, String message) {
    this.owner = owner;
    this.message = message;
    createdAt = Instant.now();
  }

  public String getMessage() {
    return message;
  }

  public Instant getCreatedAt() {
    return createdAt;
  }
}
