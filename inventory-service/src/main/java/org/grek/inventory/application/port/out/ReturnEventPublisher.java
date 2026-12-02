package org.grek.inventory.application.port.out;

import org.grek.inventory.application.ReturnResult;

public interface ReturnEventPublisher {
    void publish(ReturnResult result);
}
