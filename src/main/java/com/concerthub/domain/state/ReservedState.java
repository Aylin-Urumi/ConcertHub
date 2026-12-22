package com.concerthub.domain.state;

import com.concerthub.domain.enums.SeatStatus;

public final class ReservedState implements SeatState {

    @Override
    public SeatStatus getStatus() {
        return SeatStatus.RESERVED;
    }

    @Override
    public SeatState sell() {
        return new SoldState();
    }

    @Override
    public SeatState release() {
        return new AvailableState();
    }
}
