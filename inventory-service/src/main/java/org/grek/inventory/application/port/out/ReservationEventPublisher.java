package org.grek.inventory.application.port.out;

import org.grek.inventory.application.ReservationResult;

public interface ReservationEventPublisher {
    void publish(ReservationResult result);
}
