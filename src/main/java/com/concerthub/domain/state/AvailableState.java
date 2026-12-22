package com.concerthub.domain.state;

import com.concerthub.domain.enums.SeatStatus;

public final class AvailableState implements SeatState {

    @Override
    public SeatStatus getStatus() {
        return SeatStatus.AVAILABLE;
    }

    @Override
    public SeatState reserve() {
        return new ReservedState();
    }
}