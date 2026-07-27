package com.jansamadhan.complaint;

import com.jansamadhan.enums.ComplaintStatus;
import com.jansamadhan.exception.InvalidStateTransitionException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

class ComplaintStateMachineTest {

    private ComplaintStateMachine stateMachine;

    @BeforeEach
    void setUp() {
        stateMachine = new ComplaintStateMachine();
    }

    @ParameterizedTest
    @MethodSource("provideValidTransitions")
    void shouldAllowValidTransitions(ComplaintStatus from, ComplaintStatus to) {
        assertTrue(stateMachine.isValidTransition(from, to));
        assertDoesNotThrow(() -> stateMachine.validateTransition(from, to));
    }

    @ParameterizedTest
    @MethodSource("provideInvalidTransitions")
    void shouldRejectInvalidTransitions(ComplaintStatus from, ComplaintStatus to) {
        assertFalse(stateMachine.isValidTransition(from, to));
        InvalidStateTransitionException exception = assertThrows(InvalidStateTransitionException.class, 
            () -> stateMachine.validateTransition(from, to));
        assertTrue(exception.getMessage().contains(from.toString()));
        assertTrue(exception.getMessage().contains(to.toString()));
    }

    @Test
    void shouldReturnCorrectNextStates() {
        assertTrue(stateMachine.getNextStates(ComplaintStatus.SUBMITTED).contains(ComplaintStatus.CATEGORY_ASSIGNED));
        assertEquals(1, stateMachine.getNextStates(ComplaintStatus.SUBMITTED).size());

        assertTrue(stateMachine.getNextStates(ComplaintStatus.IN_PROGRESS).contains(ComplaintStatus.RESOLVED));
        assertTrue(stateMachine.getNextStates(ComplaintStatus.IN_PROGRESS).contains(ComplaintStatus.ESCALATED));
        assertEquals(2, stateMachine.getNextStates(ComplaintStatus.IN_PROGRESS).size());
    }

    private static Stream<Arguments> provideValidTransitions() {
        return Stream.of(
                Arguments.of(ComplaintStatus.SUBMITTED, ComplaintStatus.CATEGORY_ASSIGNED),
                Arguments.of(ComplaintStatus.CATEGORY_ASSIGNED, ComplaintStatus.DEPARTMENT_ASSIGNED),
                Arguments.of(ComplaintStatus.DEPARTMENT_ASSIGNED, ComplaintStatus.OFFICER_ASSIGNED),
                Arguments.of(ComplaintStatus.OFFICER_ASSIGNED, ComplaintStatus.UNDER_REVIEW),
                Arguments.of(ComplaintStatus.UNDER_REVIEW, ComplaintStatus.IN_PROGRESS),
                Arguments.of(ComplaintStatus.UNDER_REVIEW, ComplaintStatus.ESCALATED),
                Arguments.of(ComplaintStatus.IN_PROGRESS, ComplaintStatus.RESOLVED),
                Arguments.of(ComplaintStatus.IN_PROGRESS, ComplaintStatus.ESCALATED),
                Arguments.of(ComplaintStatus.RESOLVED, ComplaintStatus.CLOSED),
                Arguments.of(ComplaintStatus.RESOLVED, ComplaintStatus.REOPENED),
                Arguments.of(ComplaintStatus.REOPENED, ComplaintStatus.IN_PROGRESS),
                Arguments.of(ComplaintStatus.ESCALATED, ComplaintStatus.OFFICER_ASSIGNED)
        );
    }

    private static Stream<Arguments> provideInvalidTransitions() {
        return Stream.of(
                Arguments.of(ComplaintStatus.SUBMITTED, ComplaintStatus.RESOLVED),
                Arguments.of(ComplaintStatus.CLOSED, ComplaintStatus.IN_PROGRESS), // can't reopen directly from closed maybe?
                Arguments.of(ComplaintStatus.IN_PROGRESS, ComplaintStatus.CLOSED),
                Arguments.of(ComplaintStatus.CATEGORY_ASSIGNED, ComplaintStatus.OFFICER_ASSIGNED)
        );
    }
}
