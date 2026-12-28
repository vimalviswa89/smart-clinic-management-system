package com.smartclinic.util;

import java.time.LocalDateTime;

/**
 * Shared appointment timing rules for Phase 3 repositories and Phase 4 services.
 * Duration is 30 minutes. Intervals are half-open: {@code [start, start + 30)}.
 * Back-to-back appointments are allowed; intersecting intervals are not.
 * {@code @Future} belongs on the Phase 4 booking request DTO, not on {@code Appointment}.
 */
public final class AppointmentRules {

    public static final int DURATION_MINUTES = 30;

    private AppointmentRules() {
    }

    public static LocalDateTime endExclusive(LocalDateTime start) {
        return start.plusMinutes(DURATION_MINUTES);
    }

    public static boolean overlaps(LocalDateTime startA, LocalDateTime startB) {
        return startA.isBefore(endExclusive(startB)) && startB.isBefore(endExclusive(startA));
    }

    /**
     * Existing active starts that can overlap {@code newStart} fall in
     * {@code (newStart - 30 minutes, newStart + 30 minutes)}.
     */
    public static LocalDateTime overlapWindowStart(LocalDateTime newStart) {
        return newStart.minusMinutes(DURATION_MINUTES);
    }

    public static LocalDateTime overlapWindowEnd(LocalDateTime newStart) {
        return newStart.plusMinutes(DURATION_MINUTES);
    }
}
