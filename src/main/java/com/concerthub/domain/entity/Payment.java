package com.concerthub.domain.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "payments")
public class Payment {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(optional = false)
  private User owner;

  private BigDecimal total;
  private String provider;

  protected Payment() {}

  public Payment(User owner, BigDecimal total, String provider) {
    this.owner = owner;
    this.total = total;
    this.provider = provider;
  }

  public User getOwner() {
    return owner;
  }

  public Long getId() {
    return id;
  }

  public BigDecimal getTotal() {
    return total;
  }
}
