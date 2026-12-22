package com.concerthub.presentation;

import java.math.BigDecimal;
import java.time.*;
import java.time.format.DateTimeFormatter;
import org.springframework.stereotype.Component;

@Component("fmt")
public class Format {
  public String date(Instant instant, String format) {
    return DateTimeFormatter.ofPattern(format, Web.LOCALE).withZone(Web.TR).format(instant);
  }

  public String money(BigDecimal value) {
    return java.text.NumberFormat.getNumberInstance(Web.LOCALE).format(value) + " ₺";
  }

  public String input(Instant time) {
    return date(time, "yyyy-MM-dd'T'HH:mm");
  }
}
