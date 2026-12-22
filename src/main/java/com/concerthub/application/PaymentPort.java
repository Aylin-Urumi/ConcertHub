package com.concerthub.application;

import java.math.BigDecimal;

public interface PaymentPort {
  boolean pay(BigDecimal total, boolean decline);
}
