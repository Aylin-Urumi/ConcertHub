package com.concerthub.presentation;

import com.concerthub.application.*;
import com.concerthub.domain.entity.*;
import com.concerthub.domain.enums.*;
import com.google.zxing.*;
import java.awt.image.BufferedImage;
import java.io.*;
import java.math.BigDecimal;
import java.security.Principal;
import java.time.*;
import java.util.*;
import javax.imageio.ImageIO;
import org.springframework.http.*;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class Web {
  private final Accounts users;
  private final Concerts concerts;
  private final ConcertService management;
  private final BookingFacade booking;
  private final SeatRepository seats;
  private final Holds holds;
  private final Tickets tickets;
  private final Notices notices;
  private final BCryptPasswordEncoder encoder;
  private final PricingService pricing;
  private final Clock clock;
  static final ZoneId TR = ZoneId.of("Europe/Istanbul");
  static final Locale LOCALE = Locale.forLanguageTag("tr");

  public Web(
      Accounts users,
      Concerts concerts,
      ConcertService management,
      BookingFacade booking,
      SeatRepository seats,
      Holds holds,
      Tickets tickets,
      Notices notices,
      BCryptPasswordEncoder encoder,
      PricingService pricing,
      Clock clock) {
    this.users = users;
    this.concerts = concerts;
    this.management = management;
    this.booking = booking;
    this.seats = seats;
    this.holds = holds;
    this.tickets = tickets;
    this.notices = notices;
    this.encoder = encoder;
    this.pricing = pricing;
    this.clock = clock;
  }

  @ModelAttribute("me")
  User me(Principal p) {
    return p == null ? null : users.findByEmail(p.getName()).orElseThrow();
  }

  @ModelAttribute("now")
  Instant now() {
    return clock.instant();
  }

  @ExceptionHandler({
    IllegalArgumentException.class,
    IllegalStateException.class,
    NoSuchElementException.class,
    org.springframework.dao.DataAccessException.class,
    ArithmeticException.class
  })
  String failure(Exception ex, RedirectAttributes flash) {
    flash.addFlashAttribute("notice", message(ex));
    return "redirect:/";
  }

  private String message(Exception ex) {
    return ex instanceof IllegalStateException || ex.getClass() == IllegalArgumentException.class
        ? ex.getMessage()
        : "İşlem tamamlanamadı. Bilgileri kontrol edip tekrar dene.";
  }

  @GetMapping("/")
  String home(
      Model m,
      @RequestParam(defaultValue = "") String q,
      @RequestParam(defaultValue = "") String venue,
      @RequestParam(defaultValue = "") String date) {
    var all =
        concerts.findAllByOrderByStartsAt().stream().filter(c -> c.isOpenForSale(now())).toList();
    m.addAttribute("venues", all.stream().map(Concert::getVenue).distinct().toList());
    m.addAttribute("q", q);
    m.addAttribute("venue", venue);
    m.addAttribute("date", date);
    var results =
        all.stream()
            .filter(
                c ->
                    (c.getArtist() + " " + c.getName())
                        .toLowerCase(LOCALE)
                        .contains(q.strip().toLowerCase(LOCALE)))
            .filter(c -> venue.isBlank() || venue.equals(c.getVenue()))
            .filter(
                c ->
                    date.isBlank()
                        || c.getStartsAt().atZone(TR).toLocalDate().toString().equals(date))
            .toList();
    m.addAttribute("shows", results);
    m.addAttribute("featured", results.stream().limit(4).toList());
    return "home";
  }

  @GetMapping({"/login", "/register"})
  String login(jakarta.servlet.http.HttpServletRequest req, Model m) {
    m.addAttribute("signup", req.getRequestURI().equals("/register"));
    return "login";
  }

  @PostMapping("/register")
  String register(
      @RequestParam String name,
      @RequestParam String email,
      @RequestParam String password,
      RedirectAttributes flash) {
    if (name.isBlank()
        || name.length() > 100
        || !email.matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+")
        || email.length() > 255
        || password.length() < 8
        || password.getBytes(java.nio.charset.StandardCharsets.UTF_8).length > 72) {
      flash.addFlashAttribute("notice", "Ad, geçerli e-posta ve en az 8 karakterli parola gir.");
      return "redirect:/register";
    }
    try {
      users.save(new User(name, email, encoder.encode(password)));
    } catch (org.springframework.dao.DataIntegrityViolationException e) {
      flash.addFlashAttribute("notice", "Bu e-posta zaten kayıtlı.");
      return "redirect:/register";
    }
    flash.addFlashAttribute("notice", "Hesabın oluşturuldu. Giriş yapabilirsin.");
    return "redirect:/login";
  }

  @GetMapping("/show/{id}")
  String plan(@PathVariable long id, @ModelAttribute("me") User u, Model m) {
    var c = concerts.findById(id).orElseThrow();
    if (!c.isOpenForSale(now())) throw new IllegalStateException("Satış kapalı.");
    m.addAttribute("c", c);
    var active = holds.findByActiveTrueAndSeatConcertId(id);
    Map<Long, Reservation> mine = new LinkedHashMap<>();
    Set<Long> expired = new HashSet<>();
    for (var r : active) {
      if (!r.validAt(now())) expired.add(r.getSeat().getId());
      else if (r.getOwner().getId().equals(u.getId())) mine.put(r.getSeat().getId(), r);
    }
    m.addAttribute("expired", expired);
    m.addAttribute("mine", mine);
    m.addAttribute("prices", pricing);
    m.addAttribute(
        "rows", seats.findByConcertIdOrderById(id).stream().filter(Seat::isEnabled).toList());
    return "plan";
  }

  @PostMapping("/show/{id}/select")
  String select(
      @PathVariable long id,
      @RequestParam long seat,
      @RequestParam(required = false) UUID key,
      @ModelAttribute("me") User u,
      RedirectAttributes flash) {
    try {
      if (key == null) booking.reserve(id, seat, u);
      else booking.release(id, seat, key, u);
    } catch (RuntimeException e) {
      flash.addFlashAttribute("notice", message(e));
    }
    return "redirect:/show/" + id;
  }

  private List<BookingFacade.Selection> selections(List<String> items, List<UUID> students) {
    return items.stream()
        .map(
            s -> {
              String[] parts = s.split(":");
              if (parts.length != 2) throw new IllegalArgumentException("Seçim geçersiz.");
              UUID key = UUID.fromString(parts[1]);
              return new BookingFacade.Selection(
                  Long.parseLong(parts[0]), key, students.contains(key));
            })
        .toList();
  }

  @PostMapping("/show/{id}/checkout")
  String checkout(
      @PathVariable long id,
      @RequestParam List<String> items,
      @RequestParam(defaultValue = "") List<UUID> students,
      @RequestParam(required = false) String provider,
      @RequestParam(defaultValue = "false") boolean decline,
      @ModelAttribute("me") User u,
      Model m,
      RedirectAttributes flash) {
    try {
      var selected = selections(items, students);
      if (provider == null) {
        m.addAttribute("quote", booking.quote(id, selected, u));
        m.addAttribute("id", id);
        return "checkout";
      }
      booking.checkout(id, selected, u, provider, decline);
      flash.addFlashAttribute("notice", "Ödeme onaylandı. Biletlerin hazır.");
      return "redirect:/tickets";
    } catch (RuntimeException e) {
      flash.addFlashAttribute("notice", message(e));
      return "redirect:/show/" + id;
    }
  }

  @GetMapping("/tickets")
  String list(@ModelAttribute("me") User user, Model m) {
    m.addAttribute("tickets", tickets.owned(user.getId()));
    m.addAttribute("notes", notices.findByOwnerIdOrderByIdDesc(user.getId()));
    return "tickets";
  }

  @PostMapping("/tickets/{id}/cancel")
  String cancel(
      @PathVariable long id,
      @RequestParam long show,
      @RequestParam long seat,
      @ModelAttribute("me") User u,
      RedirectAttributes flash) {
    booking.cancelTicket(show, seat, id, u);
    flash.addFlashAttribute("notice", "Bilet iptal edildi.");
    return "redirect:/tickets";
  }

  @GetMapping(value = "/qr/{key}", produces = "image/png")
  @ResponseBody
  byte[] qr(@PathVariable UUID key, @ModelAttribute("me") User u) throws Exception {
    tickets
        .findByQrKeyAndPaymentOwnerId(key, u.getId())
        .filter(Ticket::isActive)
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    var bits = new MultiFormatWriter().encode("ConcertHub:" + key, BarcodeFormat.QR_CODE, 240, 240);
    var image = new BufferedImage(240, 240, BufferedImage.TYPE_BYTE_BINARY);
    for (int y = 0; y < 240; y++)
      for (int x = 0; x < 240; x++) image.setRGB(x, y, bits.get(x, y) ? 0 : 0xffffff);
    var out = new ByteArrayOutputStream();
    ImageIO.write(image, "png", out);
    return out.toByteArray();
  }

  @GetMapping("/admin")
  String admin(@RequestParam(required = false) Long edit, Model m) {
    var all = concerts.findAllByOrderByStartsAt();
    m.addAttribute("shows", all);
    Map<Long, List<ConcertService.Stats>> stats = new LinkedHashMap<>();
    all.forEach(c -> stats.put(c.getId(), management.stats(c.getId())));
    m.addAttribute("stats", stats);
    if (edit != null) m.addAttribute("edit", concerts.findById(edit).orElseThrow());
    return "admin";
  }

  @PostMapping("/admin/save")
  String save(
      @RequestParam(required = false) Long id,
      @RequestParam String name,
      @RequestParam String artist,
      @RequestParam String venue,
      @RequestParam LocalDateTime start,
      @RequestParam BigDecimal standardPrice,
      @RequestParam BigDecimal vipPrice,
      @RequestParam int standard,
      @RequestParam int vip,
      @RequestParam int art,
      RedirectAttributes flash) {
    try {
      Concert c =
          Concert.builder()
              .name(name)
              .artist(artist)
              .venue(venue)
              .startsAt(start.atZone(TR).toInstant())
              .standardPrice(standardPrice)
              .vipPrice(vipPrice)
              .build();
      c.setArtwork(Math.floorMod(art, 6));
      management.save(id, c, vip, standard);
      flash.addFlashAttribute("notice", "Konser kaydedildi.");
    } catch (RuntimeException e) {
      flash.addFlashAttribute("notice", message(e));
    }
    return "redirect:/admin";
  }

  @PostMapping("/admin/{id}/cancel")
  String cancelShow(@PathVariable long id, RedirectAttributes flash) {
    booking.cancelConcert(id);
    flash.addFlashAttribute("notice", "Konser iptal edildi.");
    return "redirect:/admin";
  }
}
