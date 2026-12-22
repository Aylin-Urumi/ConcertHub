package com.concerthub.application;

import com.concerthub.domain.entity.Reservation;
import java.math.*;
import java.util.*;
import org.springframework.stereotype.*;

interface PriceRule {
  int discount(boolean student, boolean early);
}

@Component
class Normal implements PriceRule {
  public int discount(boolean student, boolean early) {
    return 0;
  }
}

@Component
class Student implements PriceRule {
  public int discount(boolean student, boolean early) {
    return student ? 20 : 0;
  }
}

@Component
class EarlyBird implements PriceRule {
  public int discount(boolean student, boolean early) {
    return early ? 10 : 0;
  }
}

@Service
public class PricingService {
  private final List<PriceRule> rules;

  public PricingService(List<PriceRule> rules) {
    this.rules = rules;
  }

  public BigDecimal price(Reservation r, boolean student) {
    int discount =
        rules.stream().mapToInt(rule -> rule.discount(student, r.isEarly())).max().orElse(0);
    return r.getBasePrice()
        .multiply(BigDecimal.valueOf(100 - discount, 2))
        .setScale(2, RoundingMode.HALF_UP);
  }
}
