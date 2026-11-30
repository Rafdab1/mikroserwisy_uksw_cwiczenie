package org.grek.orders.infrastructure.messaging;

import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validator;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

@Component
public class EventJsonMapper {
    private final JsonMapper json;
    private final Validator validator;

    public EventJsonMapper(JsonMapper json, Validator validator) {
        this.json = json;
        this.validator = validator;
    }

    public String write(Object event) { return json.writeValueAsString(event); }

    public EventType eventType(String message) {
        var document = json.readTree(message);
        if (document == null || document.get("eventType") == null) {
            throw new IllegalArgumentException("Event type is required");
        }
        return EventType.fromValue(document.get("eventType").asString());
    }

    public <T> T read(String message, Class<T> type) {
        T event = json.readValue(message, type);
        if (event == null) {
            throw new IllegalArgumentException("Event must not be null");
        }
        var violations = validator.validate(event);
        if (!violations.isEmpty()) {
            throw new ConstraintViolationException(violations);
        }
        return event;
    }
}
