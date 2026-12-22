package com.concerthub.domain.entity;

import com.concerthub.domain.enums.SeatCategory;
import com.concerthub.domain.enums.SeatStatus;
import com.concerthub.domain.state.AvailableState;
import com.concerthub.domain.state.ReservedState;
import com.concerthub.domain.state.SeatState;
import com.concerthub.domain.state.SoldState;
import jakarta.persistence.*;

import java.util.Objects;

@Entity
@Table(
        name = "seats",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uq_concert_seat_code",
                        columnNames = {"concert_id", "code"}
                )
        }
)
public class Seat {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "concert_id", nullable = false)
    private Concert concert;

    @Column(nullable = false, length = 20)
    private String code;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private SeatCategory category;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private SeatStatus status;

    protected Seat() {
    }

    public Seat(
            Concert concert,
            String code,
            SeatCategory category
    ) {

        if (code == null || code.isBlank()) {
            throw new IllegalArgumentException(
                    "Koltuk kodu boş olamaz."
            );
        }

        this.concert = Objects.requireNonNull(concert);
        this.code = code.trim();
        this.category = Objects.requireNonNull(category);
        this.status = SeatStatus.AVAILABLE;
    }

    private SeatState currentState() {
        return switch (status) {
            case AVAILABLE -> new AvailableState();
            case RESERVED -> new ReservedState();
            case SOLD -> new SoldState();
        };
    }

    public void reserve() {
        SeatState nextState = currentState().reserve();
        this.status = nextState.getStatus();
    }

    public void sell() {
        SeatState nextState = currentState().sell();
        this.status = nextState.getStatus();
    }

    public void release() {
        SeatState nextState = currentState().release();
        this.status = nextState.getStatus();
    }

    public void cancelTicket() {
        SeatState nextState = currentState().cancelTicket();
        this.status = nextState.getStatus();
    }

    public boolean isAvailable() {
        return status == SeatStatus.AVAILABLE;
    }

    public Long getId() {
        return id;
    }

    public Concert getConcert() {
        return concert;
    }

    public String getCode() {
        return code;
    }

    public SeatCategory getCategory() {
        return category;
    }

    public SeatStatus getStatus() {
        return status;
    }
}