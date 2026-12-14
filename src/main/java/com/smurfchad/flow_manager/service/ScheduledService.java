package com.smurfchad.flow_manager.service;


import java.util.List;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import com.smurfchad.flow_manager.db.entity.Outbox;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ScheduledService {

    private final FileRequestService service;

    @Scheduled(fixedDelay = 5000)
    public void process() {
        List<Outbox> events = service.findAllByStatusNew();
        if (events.isEmpty()){
            return;
        }

        service.sendAllUnpublishedEvents(events);
    }

}
