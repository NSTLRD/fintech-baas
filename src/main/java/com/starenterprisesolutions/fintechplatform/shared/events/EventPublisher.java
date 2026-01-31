package com.starenterprisesolutions.fintechplatform.shared.events;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class EventPublisher {
    
    private final ApplicationEventPublisher applicationEventPublisher;
    
    public void publish(DomainEvent event) {
        log.info("Publishing domain event: {} for aggregate: {}", 
                event.getEventType(), event.getAggregateId());
        
        applicationEventPublisher.publishEvent(event);
    }
}