package com.concerthub.application;

import com.concerthub.domain.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;

public interface Payments extends JpaRepository<Payment, Long> {}
