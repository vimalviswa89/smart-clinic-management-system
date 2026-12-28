package com.smartclinic.util;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AppointmentRulesTest {

    private final LocalDateTime nine = LocalDateTime.of(2027, 1, 12, 9, 0);

    @Test
    void identicalStartsOverlap() {
        assertTrue(AppointmentRules.overlaps(nine, nine));
    }

    @Test
    void partialOverlapIsRejected() {
        assertTrue(AppointmentRules.overlaps(nine, nine.plusMinutes(15)));
    }

    @Test
    void backToBackAppointmentsAreAllowed() {
        assertFalse(AppointmentRules.overlaps(nine, nine.plusMinutes(30)));
        assertFalse(AppointmentRules.overlaps(nine.plusMinutes(30), nine));
    }
}
