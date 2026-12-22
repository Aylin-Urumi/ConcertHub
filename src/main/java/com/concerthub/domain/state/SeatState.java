package com.concerthub.domain.state;

import com.concerthub.domain.enums.SeatStatus;

public interface SeatState {

    SeatStatus getStatus();

    default SeatState reserve() {
        throw new IllegalStateException(
                "Bu koltuk rezerve edilemez."
        );
    }

    default SeatState sell() {
        throw new IllegalStateException(
                "Bu koltuk satın alınamaz."
        );
    }

    default SeatState release() {
        throw new IllegalStateException(
                "Bu koltuğun rezervasyonu bırakılamaz."
        );
    }

    default SeatState cancelTicket() {
        throw new IllegalStateException(
                "Bu koltuk için bilet iptal edilemez."
        );
    }
}