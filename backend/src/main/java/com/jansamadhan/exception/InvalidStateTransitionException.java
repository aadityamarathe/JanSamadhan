package com.jansamadhan.exception;

import com.jansamadhan.enums.ComplaintStatus;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * 409 Conflict — thrown when a complaint status transition violates
 * the state machine rules (e.g., SUBMITTED → RESOLVED directly).
 */
@ResponseStatus(HttpStatus.CONFLICT)
public class InvalidStateTransitionException extends RuntimeException {

    private final ComplaintStatus fromStatus;
    private final ComplaintStatus toStatus;

    public InvalidStateTransitionException(ComplaintStatus from, ComplaintStatus to) {
        super(String.format("Invalid status transition from %s to %s", from, to));
        this.fromStatus = from;
        this.toStatus = to;
    }

    public ComplaintStatus getFromStatus() { return fromStatus; }
    public ComplaintStatus getToStatus() { return toStatus; }
}
