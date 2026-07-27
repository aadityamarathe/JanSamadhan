package com.jansamadhan.complaint;

import org.springframework.stereotype.Component;

import java.time.Year;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Generates unique tracking codes for complaints.
 * Thread-safe implementation using AtomicLong.
 */
@Component
public class TrackingCodeGenerator {

    private final AtomicLong sequence = new AtomicLong(1);
    
    /**
     * Generates a unique tracking code in the format JS-YYYY-XXXXXX
     * @return The generated tracking code
     */
    public String generateTrackingCode() {
        long nextId = sequence.getAndIncrement();
        int year = Year.now().getValue();
        return String.format("JS-%d-%06d", year, nextId);
    }
}
