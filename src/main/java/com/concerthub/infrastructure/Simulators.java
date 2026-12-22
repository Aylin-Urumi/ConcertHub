package com.concerthub.infrastructure;

import com.concerthub.application.PaymentPort;
import java.math.BigDecimal;
import org.springframework.stereotype.Component;

class CardSimulator {
  int charge(long cents, boolean reject) {
    return cents > 0 && !reject ? 200 : 402;
  }
}

class WalletSimulator {
  boolean transfer(BigDecimal lira, boolean reject) {
    return !reject && lira.signum() > 0;
  }
}

@Component("card")
class CardAdapter implements PaymentPort {
  private final CardSimulator api = new CardSimulator();

  public boolean pay(BigDecimal total, boolean decline) {
    return api.charge(total.movePointRight(2).longValueExact(), decline) == 200;
  }
}

@Component("wallet")
class WalletAdapter implements PaymentPort {
  private final WalletSimulator api = new WalletSimulator();

  public boolean pay(BigDecimal total, boolean decline) {
    return api.transfer(total, decline);
  }
}
