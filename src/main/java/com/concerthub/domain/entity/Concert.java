package com.concerthub.domain.entity;

import com.concerthub.domain.enums.ConcertStatus;
import com.concerthub.domain.enums.SeatCategory;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.Objects;

@Entity
@Table(name = "concerts")
public class Concert {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String name;

    @Column(nullable = false, length = 150)
    private String artist;

    @Column(nullable = false, length = 200)
    private String venue;

    @Column(nullable = false)
    private Instant startsAt;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal standardPrice;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal vipPrice;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ConcertStatus status;

    protected Concert() {
    }

    private Concert(Builder builder) {
        this.name = validateText(builder.name, "Konser adı");
        this.artist = validateText(builder.artist, "Sanatçı");
        this.venue = validateText(builder.venue, "Mekân");

        this.startsAt = Objects.requireNonNull(
                builder.startsAt,
                "Konser tarihi zorunludur."
        );

        this.standardPrice = validatePrice(builder.standardPrice);
        this.vipPrice = validatePrice(builder.vipPrice);
        this.status = ConcertStatus.ACTIVE;
    }

    private static String validateText(String value, String field) {

        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(
                    field + " boş olamaz."
            );
        }

        return value.trim();
    }

    private static BigDecimal validatePrice(BigDecimal price) {

        if (price == null || price.signum() <= 0) {
            throw new IllegalArgumentException(
                    "Bilet fiyatı sıfırdan büyük olmalıdır."
            );
        }

        return price.setScale(2, RoundingMode.UNNECESSARY);
    }

    public static Builder builder() {
        return new Builder();
    }

    public void cancel() {

        if (status == ConcertStatus.CANCELLED) {
            throw new IllegalStateException(
                    "Konser zaten iptal edilmiş."
            );
        }

        this.status = ConcertStatus.CANCELLED;
    }

    public boolean isOpenForSale(Instant now) {
        return status == ConcertStatus.ACTIVE
                && now.isBefore(startsAt);
    }

    public BigDecimal getPriceFor(SeatCategory category) {
        return switch (category) {
            case STANDARD -> standardPrice;
            case VIP -> vipPrice;
        };
    }

    public void updatePrices(
            BigDecimal standardPrice,
            BigDecimal vipPrice
    ) {
        BigDecimal validStandard = validatePrice(standardPrice);
        BigDecimal validVip = validatePrice(vipPrice);

        this.standardPrice = validStandard;
        this.vipPrice = validVip;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getArtist() {
        return artist;
    }

    public String getVenue() {
        return venue;
    }

    public Instant getStartsAt() {
        return startsAt;
    }

    public BigDecimal getStandardPrice() {
        return standardPrice;
    }

    public BigDecimal getVipPrice() {
        return vipPrice;
    }

    public ConcertStatus getStatus() {
        return status;
    }

    // Builder Pattern

    public static final class Builder {

        private String name;
        private String artist;
        private String venue;
        private Instant startsAt;
        private BigDecimal standardPrice;
        private BigDecimal vipPrice;

        private Builder() {
        }

        public Builder name(String name) {
            this.name = name;
            return this;
        }

        public Builder artist(String artist) {
            this.artist = artist;
            return this;
        }

        public Builder venue(String venue) {
            this.venue = venue;
            return this;
        }

        public Builder startsAt(Instant startsAt) {
            this.startsAt = startsAt;
            return this;
        }

        public Builder standardPrice(BigDecimal standardPrice) {
            this.standardPrice = standardPrice;
            return this;
        }

        public Builder vipPrice(BigDecimal vipPrice) {
            this.vipPrice = vipPrice;
            return this;
        }

        public Concert build() {
            return new Concert(this);
        }
    }
}
