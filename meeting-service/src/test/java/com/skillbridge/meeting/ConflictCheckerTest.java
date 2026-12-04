package com.skillbridge.meeting;

import com.skillbridge.meeting.service.ConflictChecker;
import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;
import static org.junit.jupiter.api.Assertions.*;

class ConflictCheckerTest {
    LocalDateTime t = LocalDateTime.of(2026, 12, 1, 10, 0);
    @Test void overlappingMeetingsConflict() { assertTrue(ConflictChecker.overlaps(t, 60, t.plusMinutes(30), 30)); }
    @Test void backToBackMeetingsDoNotConflict() { assertFalse(ConflictChecker.overlaps(t, 60, t.plusMinutes(60), 30)); }
}
