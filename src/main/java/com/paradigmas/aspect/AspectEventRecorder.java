package com.paradigmas.aspect;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.List;
import java.util.concurrent.ConcurrentLinkedDeque;

import org.springframework.stereotype.Component;

@Component
public class AspectEventRecorder {

    public static final int MAX_EVENTS = 100;

    private final Deque<AspectEvent> events = new ConcurrentLinkedDeque<>();

    public void record(String adviceType, String method, String details) {
        if (events.size() >= MAX_EVENTS) {
            events.pollLast();
        }
        events.addFirst(new AspectEvent(LocalDateTime.now(), adviceType, method, details));
    }

    public List<AspectEvent> getEvents() {
        return Collections.unmodifiableList(new ArrayList<>(events));
    }

    public void clear() {
        events.clear();
    }

    public static class AspectEvent {
        private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("HH:mm:ss.SSS");

        private final LocalDateTime timestamp;
        private final String adviceType;
        private final String method;
        private final String details;

        public AspectEvent(LocalDateTime timestamp, String adviceType, String method, String details) {
            this.timestamp = timestamp;
            this.adviceType = adviceType;
            this.method = method;
            this.details = details;
        }

        public String getTimestamp() {
            return timestamp.format(FMT);
        }

        public String getAdviceType() {
            return adviceType;
        }

        public String getMethod() {
            return method;
        }

        public String getDetails() {
            return details;
        }

        public String getCssClass() {
            return switch (adviceType) {
                case "@Before" -> "advice-before";
                case "@AfterReturning" -> "advice-returning";
                case "@AfterThrowing" -> "advice-throwing";
                case "@After" -> "advice-after";
                case "@Around" -> "advice-around";
                default -> "";
            };
        }
    }
}
