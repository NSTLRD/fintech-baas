package com.starenterprisesolutions.fintechplatform.shared.events;

import lombok.Getter;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
public abstract class DomainEvent {
    
    private final String eventId;
    private final LocalDateTime occurredAt;
    private final String eventType;
    
    protected DomainEvent(String eventType) {
        this.eventId = UUID.randomUUID().toString();
        this.occurredAt = LocalDateTime.now();
        this.eventType = eventType;
    }
    
    public abstract String getAggregateId();
}