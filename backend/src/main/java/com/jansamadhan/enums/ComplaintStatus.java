package com.jansamadhan.enums;

/**
 * Complaint lifecycle states — mirrors the state machine diagram.
 * Every transition between states is validated by ComplaintStateMachine.
 */
public enum ComplaintStatus {
    SUBMITTED,
    CATEGORY_ASSIGNED,
    DEPARTMENT_ASSIGNED,
    OFFICER_ASSIGNED,
    UNDER_REVIEW,
    IN_PROGRESS,
    RESOLVED,
    CLOSED,
    REOPENED,
    ESCALATED
}
