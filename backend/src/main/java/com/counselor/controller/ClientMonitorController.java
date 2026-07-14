package com.counselor.controller;

import com.counselor.dto.Result;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Collections;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/monitor")
public class ClientMonitorController {
    private static final Logger log = LoggerFactory.getLogger(ClientMonitorController.class);

    @PostMapping("/client")
    public Result<Void> client(@RequestBody Object body) {
        List<?> events;
        if (body instanceof List) {
            events = (List<?>) body;
        } else if (body instanceof Map) {
            events = Collections.singletonList(body);
        } else {
            events = Collections.emptyList();
        }
        if (events.isEmpty()) {
            return Result.ok();
        }
        for (Object event : events) {
            log.info("client-monitor {}", event);
        }
        return Result.ok();
    }
}
