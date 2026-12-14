package com.smurfchad.flow_manager.service;

import java.util.List;
import java.util.concurrent.TimeUnit;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import com.smurfchad.flow_manager.db.entity.Outbox;
import com.smurfchad.flow_manager.producer.FileConversionRequestProducer;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class ScheduledService {

    private final FileRequestService service;
    private final FileConversionRequestProducer producer;

    @Scheduled(fixedDelay = 5000)
    public void process() {
        List<Outbox> events = service.findAllByStatusNew();
        if (events.isEmpty()) {
            return;
        }
        for (Outbox event : events) {
            try {
                producer.send(event).get(5, TimeUnit.SECONDS);
                service.markPublished(event);;
                log.info("Событие с id {} отправлено", event.getEventId());
            } catch (Exception e) {
                log.error("Ошибка отправки в outbox, id = {}, попытка",
                        event.getEventId(),
                        event.getRetryCount() + 1,
                        e);
                service.markFailed(event);;
            }
        }
        service.saveAll(events);

    }

}
