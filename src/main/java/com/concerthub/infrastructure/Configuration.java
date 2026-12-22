package com.concerthub.infrastructure;

import com.concerthub.application.*;
import com.concerthub.domain.entity.*;
import java.math.BigDecimal;
import java.time.*;
import java.util.Locale;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.*;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@org.springframework.context.annotation.Configuration
public class Configuration {
  @Bean
  Clock clock() {
    return Clock.systemUTC();
  }

  @Bean
  BCryptPasswordEncoder encoder() {
    return new BCryptPasswordEncoder();
  }

  @Bean
  SecurityFilterChain security(HttpSecurity http) throws Exception {
    return http.authorizeHttpRequests(
            a ->
                a.requestMatchers(
                        "/",
                        "/register",
                        "/error",
                        "/style.css",
                        "/live.png", "/arena.png",
                        "/app.js",
                        "/webjars/**")
                    .permitAll()
                    .requestMatchers("/admin", "/admin/**")
                    .hasRole("ADMIN")
                    .anyRequest()
                    .authenticated())
        .formLogin(f -> f.loginPage("/login").defaultSuccessUrl("/").permitAll())
        .logout(l -> l.logoutSuccessUrl("/"))
        .build();
  }

  @Bean
  UserDetailsService login(Accounts accounts) {
    return email -> {
      var u =
          accounts
              .findByEmail(email.trim().toLowerCase(Locale.ROOT))
              .orElseThrow(() -> new UsernameNotFoundException("Üye yok"));
      return org.springframework.security.core.userdetails.User.withUsername(u.getEmail())
          .password(u.getPasswordHash())
          .roles(u.getRole().name())
          .build();
    };
  }

  @Bean
  ApplicationRunner demo(
      Accounts users,
      Concerts concerts,
      ConcertService service,
      BCryptPasswordEncoder encoder,
      @Value("${CONCERTHUB_ADMIN_PASSWORD:}") String password) {
    return args -> {
      String admin = "admin@concerthub.local";
      if (!password.isBlank() && users.findByEmail(admin).isEmpty())
        users.save(
            com.concerthub.domain.entity.User.administrator(admin, encoder.encode(password)));
      if (concerts.count() != 0) return;
      String[] names = {
        "Kızıl Gece", "Yankı", "Pembe Frekans", "Gece Cazı", "After Hours", "Yaylılar"
      };
      String[] artists = {"Lara Deniz", "Atlas", "Mira", "Can Erdem Quartet", "Nova", "İdil Akın"};
      String[] venues = {
        "Harbiye Açıkhava, İstanbul",
        "KüçükÇiftlik Park, İstanbul",
        "Kültürpark, İzmir",
        "CerModern, Ankara",
        "Klein Phönix, İstanbul",
        "CSO Ada, Ankara"
      };
      int[] prices = {750, 550, 650, 450, 850, 500};
      for (int i = 0; i < 6; i++) {
        var date =
            LocalDate.now(ZoneId.of("Europe/Istanbul"))
                .plusDays(9 + i * 8)
                .atTime(21, 0)
                .atZone(ZoneId.of("Europe/Istanbul"));
        var c =
            Concert.builder()
                .name(names[i])
                .artist(artists[i])
                .venue(venues[i])
                .startsAt(date.toInstant())
                .standardPrice(BigDecimal.valueOf(prices[i]))
                .vipPrice(BigDecimal.valueOf(prices[i] * 2))
                .build();
        c.setArtwork(i);
        service.save(null, c, 16, 48);
      }
    };
  }
}
