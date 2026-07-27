package com.jansamadhan.complaint;

import com.jansamadhan.enums.ComplaintStatus;
import com.jansamadhan.exception.InvalidStateTransitionException;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.Map;
import java.util.Set;

/**
 * Manages the legal state transitions for complaints.
 */
@Component
public class ComplaintStateMachine {

    private static final Map<ComplaintStatus, Set<ComplaintStatus>> TRANSITIONS = Map.of(
            ComplaintStatus.SUBMITTED, Set.of(ComplaintStatus.CATEGORY_ASSIGNED),
            ComplaintStatus.CATEGORY_ASSIGNED, Set.of(ComplaintStatus.DEPARTMENT_ASSIGNED),
            ComplaintStatus.DEPARTMENT_ASSIGNED, Set.of(ComplaintStatus.OFFICER_ASSIGNED),
            ComplaintStatus.OFFICER_ASSIGNED, Set.of(ComplaintStatus.UNDER_REVIEW),
            ComplaintStatus.UNDER_REVIEW, Set.of(ComplaintStatus.IN_PROGRESS, ComplaintStatus.ESCALATED),
            ComplaintStatus.IN_PROGRESS, Set.of(ComplaintStatus.RESOLVED, ComplaintStatus.ESCALATED),
            ComplaintStatus.RESOLVED, Set.of(ComplaintStatus.CLOSED, ComplaintStatus.REOPENED),
            ComplaintStatus.REOPENED, Set.of(ComplaintStatus.IN_PROGRESS),
            ComplaintStatus.ESCALATED, Set.of(ComplaintStatus.OFFICER_ASSIGNED)
    );

    /**
     * Validates if a transition from current to target status is legal.
     * @param from The current status
     * @param to The desired next status
     * @throws InvalidStateTransitionException if the transition is not allowed
     */
    public void validateTransition(ComplaintStatus from, ComplaintStatus to) {
        if (!isValidTransition(from, to)) {
            throw new InvalidStateTransitionException(from, to);
        }
    }

    /**
     * Checks if a transition is legal.
     * @param from The current status
     * @param to The desired next status
     * @return true if valid, false otherwise
     */
    public boolean isValidTransition(ComplaintStatus from, ComplaintStatus to) {
        return getNextStates(from).contains(to);
    }

    /**
     * Returns the allowed next states for a given status.
     * @param current The current status
     * @return Set of allowed next states
     */
    public Set<ComplaintStatus> getNextStates(ComplaintStatus current) {
        return TRANSITIONS.getOrDefault(current, Collections.emptySet());
    }
}
