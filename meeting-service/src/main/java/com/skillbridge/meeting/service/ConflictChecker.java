package com.skillbridge.meeting.service;

import com.skillbridge.meeting.model.Meeting;
import java.time.LocalDateTime;
import java.util.List;

/** Two meetings conflict when their time ranges overlap. */
public final class ConflictChecker {
    private ConflictChecker() {}
    public static boolean overlaps(LocalDateTime aStart, int aMin, LocalDateTime bStart, int bMin) {
        LocalDateTime aEnd = aStart.plusMinutes(aMin), bEnd = bStart.plusMinutes(bMin);
        return aStart.isBefore(bEnd) && bStart.isBefore(aEnd);
    }
    public static boolean hasConflict(Meeting m, List<Meeting> existing) {
        return existing.stream().anyMatch(e -> !e.getId().equals(m.getId())
            && overlaps(m.getStartTime(), m.getDurationMinutes(), e.getStartTime(), e.getDurationMinutes()));
    }
}
