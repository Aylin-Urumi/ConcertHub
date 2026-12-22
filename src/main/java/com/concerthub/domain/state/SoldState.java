package com.concerthub.domain.state;

import com.concerthub.domain.enums.SeatStatus;

public final class SoldState implements SeatState {

    @Override
    public SeatStatus getStatus() {
        return SeatStatus.SOLD;
    }

    @Override
    public SeatState cancelTicket() {
        return new AvailableState();
    }
}
